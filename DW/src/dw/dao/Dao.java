package dw.dao;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

import org.hibernate.ejb.HibernateEntityManager;


public class Dao
{
	private class TableName
	{
		TableName(String catalog, String schema, String name)
		{
			this.catalog = catalog;
			this.schema = schema;
			this.name = name;
		}

		String catalog;
		String schema;
		String name;
	}

	@SuppressWarnings("unchecked")
	public Dao(Properties properties) throws DaoException
	{
		try
		{
			if (emf == null)
			{
				HashMap map = new HashMap();

				for (Enumeration e = properties.propertyNames(); e.hasMoreElements(); )
				{
					String s = e.nextElement().toString();

					if (s.startsWith("hibernate."))
						map.put(s, properties.getProperty(s));
				}

				emf = Persistence.createEntityManagerFactory("dw", map);
			}

			em = emf.createEntityManager();
		}
		catch (Exception e)
		{
			throw new DaoException(e);
		}
	}

	@SuppressWarnings("deprecation")
	public Connection getConnection() throws DaoException
	{
		try
		{
			Connection conn = ((HibernateEntityManager) em).getSession().connection();
			conn.setAutoCommit(false);
			return conn;
		}
		catch (Exception e)
		{
			throw new DaoException(e);
		}
	}

	public void close()
	{
		try
		{
			em.close();
		}
		catch (Exception e)
		{
			throw new RuntimeException(e);
		}
	}

	public void reconnect() throws DaoException
	{
		try
		{
			close();
			em = emf.createEntityManager();
		}
		catch (Exception e)
		{
			throw new DaoException(e);
		}
	}

	public void importMetaDados(BancoDados bd, ActionListener listener) throws DaoException
	{
		try
		{
			try
			{
				Connection conn = getConnection();
				em.getTransaction().begin();

				PreparedStatement stmt = null, stmt2 = null, stmt3 = null, stmt4 = null;
				MetaDataExtractor extractor = new MetaDataExtractor(bd);
				try
				{
					if (listener != null)
						listener.actionPerformed(new ActionEvent(this, 0, "Apagando dados anteriores"));

					stmt = conn.prepareStatement(
						"delete from tabelas_origem where id_banco = ?");
					stmt.setInt(1, bd.getId());
					stmt.execute();
					stmt.close();

					/***
					stmt = conn.prepareStatement(
						"insert into tabelas_origem (id_banco, owner, nome, descricao)\n" +
						"	values (?, ?, ?, ?)\n" +
						"	returning id_tabela_origem");
					***/
					stmt = conn.prepareStatement(
						"execute block (\n" +
						"	banco_dados integer = ?,\n" +
						"	owner varchar(256) character set iso8859_1 = ?,\n" +
						"	nome varchar(256) character set iso8859_1 = ?,\n" +
						"	descricao varchar(256) character set iso8859_1 = ?\n" +
						")\n" +
						"returns (\n" +
						"	id integer\n" +
						")\n" +
						"as\n" +
						"begin\n" +
						"	insert into tabelas_origem (id_banco, owner, nome, descricao)\n" +
						"		values (:banco_dados, :owner, :nome, :descricao)\n" +
						"		returning id_tabela_origem into :id;\n" +
						"	suspend;\n" +
						"end\n");

					stmt2 = conn.prepareStatement(
						"insert into colunas_origem (id_tabela_origem, nome, descricao, tipo, tamanho, decimais)\n" +
						"	values (?, ?, ?, ?, ?, ?)");

					stmt3 = conn.prepareStatement(
							"insert into restricoes_origem (id_coluna1, tipo)\n" +
							"	values ((select colori.id_coluna_origem\n" +
							"				from colunas_origem colori\n" +
							"				join tabelas_origem tabori\n" +
							"					on tabori.id_tabela_origem = colori.id_tabela_origem\n" +
							"				where tabori.nome = ? and\n" +
							"					  tabori.owner is not distinct from ? and\n" +
							"					  tabori.id_banco = ? and\n" +
							"					  colori.nome = ?\n" +
							"			), 'PK')");

					stmt4 = conn.prepareStatement(
							"insert into restricoes_origem (id_coluna2, id_coluna1, tipo)\n" +
							"	values ((select colori.id_coluna_origem\n" +
							"				from colunas_origem colori\n" +
							"				join tabelas_origem tabori\n" +
							"					on tabori.id_tabela_origem = colori.id_tabela_origem\n" +
							"				where tabori.nome = ? and\n" +
							"					  tabori.owner is not distinct from ? and\n" +
							"					  tabori.id_banco = ? and\n" +
							"					  colori.nome = ?\n" +
							"			),\n" +
							"			(select colori.id_coluna_origem\n" +
							"				from colunas_origem colori\n" +
							"				join tabelas_origem tabori\n" +
							"					on tabori.id_tabela_origem = colori.id_tabela_origem\n" +
							"				where tabori.nome = ? and\n" +
							"					  tabori.owner is not distinct from ? and\n" +
							"					  tabori.id_banco = ? and\n" +
							"					  colori.nome = ?\n" +
							"			), 'FK')");

					stmt.setInt(1, bd.getId());
					
					ArrayList<TableName> tables = new ArrayList<TableName>();

					if (listener != null)
						listener.actionPerformed(new ActionEvent(this, 0, "Obtendo metadados"));

					ResultSet rs = extractor.getTables();
					while (rs.next())
					{
						// Evita erro do driver JDBC da Oracle
						if ("Oracle".equals(bd.getTipo()) &&
							rs.getString("TABLE_NAME").indexOf('$') != -1)
						{
							continue;
						}

						if (listener != null)
						{
							listener.actionPerformed(new ActionEvent(
								this, 0, "Importando tabela " + rs.getString("TABLE_NAME")));
						}

						TableName table = new TableName(rs.getString("TABLE_CAT"),
								rs.getString("TABLE_SCHEM"), rs.getString("TABLE_NAME"));
						// Adia processamento das chaves extrangeiras pois os registros de todas
						// as tabelas necessárias não existirão neste momento.
						tables.add(table);

						stmt.setString(2, table.schema);
						stmt.setString(3, table.name);
						stmt.setString(4, rs.getString("REMARKS"));
						ResultSet rs2 = stmt.executeQuery();

						rs2.next();
						stmt2.setInt(1, rs2.getInt(1));
						rs2.close();

						rs2 = extractor.getColumns(table.catalog, table.schema,
							"Oracle".equals(bd.getTipo()) ?	// sim, aqui é ao contrário
								table.name :
								table.name.replace("_", "\\_"));
						while (rs2.next())
						{
							stmt2.setString(2, rs2.getString("COLUMN_NAME"));
							stmt2.setString(3, rs2.getString("REMARKS"));
							stmt2.setString(4, rs2.getString("TYPE_NAME"));
							stmt2.setString(5, rs2.getString("COLUMN_SIZE"));
							stmt2.setString(6, rs2.getString("DECIMAL_DIGITS"));
							stmt2.execute();
						}

						rs2.close();

						conn.commit();

						rs2 = extractor.getPrimaryKey(table.catalog, table.schema,
							escapeTable(bd, table.name));
						while (rs2.next())
						{
							stmt3.setString(1, table.name);
							stmt3.setString(2, table.schema);
							stmt3.setInt(3, bd.getId());
							stmt3.setString(4, rs2.getString("COLUMN_NAME"));
							try
							{
								stmt3.execute();
							}
							catch (Exception e)
							{
								System.out.println("--> " + e.toString() +
									table.name + ", " +
									table.schema + ", " +
									rs2.getString("COLUMN_NAME"));
							}
						}

						rs2.close();
					}

					rs.close();

					for (TableName table : tables)
					{
						if (listener != null)
						{
							listener.actionPerformed(new ActionEvent(this, 0,
								"Importando chaves extrangeiras da tabela " + table.name));
						}

						rs = extractor.getForeignKeys(table.catalog, table.schema,
							escapeTable(bd, table.name));
						while (rs.next())
						{
							stmt4.setString(1, rs.getString("PKTABLE_NAME"));
							stmt4.setString(2, rs.getString("PKTABLE_SCHEM"));
							stmt4.setInt(3, bd.getId());
							stmt4.setString(4, rs.getString("PKCOLUMN_NAME"));
							stmt4.setString(5, rs.getString("FKTABLE_NAME"));
							stmt4.setString(6, rs.getString("FKTABLE_SCHEM"));
							stmt4.setInt(7, bd.getId());
							stmt4.setString(8, rs.getString("FKCOLUMN_NAME"));
							try
							{
								stmt4.execute();
							}
							catch (Exception e)
							{
								System.out.println(
									">>> " + e.toString() + ": " +
									rs.getString("PKTABLE_NAME") +
									", " + rs.getString("PKTABLE_SCHEM") +
									", " + rs.getString("PKCOLUMN_NAME") +
									", " + rs.getString("FKTABLE_NAME") +
									", " + rs.getString("FKTABLE_SCHEM") +
									", " + rs.getString("FKCOLUMN_NAME"));
							}
						}

						rs.close();
					}

					stmt.close();

					stmt = conn.prepareStatement(
						"execute procedure sp_cria_relacoes(?)");
					stmt.setInt(1, bd.getId());
					stmt.execute();
				}
				finally
				{
					if (stmt != null) stmt.close();
					if (stmt2 != null) stmt2.close();
					if (stmt3 != null) stmt3.close();
					if (stmt4 != null) stmt4.close();
					extractor.close();
				}

				em.getTransaction().commit();

				reconnect();
			}
			catch (Exception e)
			{
				if (em.getTransaction().isActive())
					em.getTransaction().rollback();
				throw e;
			}
		}
		catch (Exception e)
		{
			throw new DaoException(e);
		}
	}

	private String escapeTable(BancoDados bd, String name)
	{
		if ("Oracle".equals(bd.getTipo()))
			return name.replace("_", "\\_");
		else
			return name;
	}

	@SuppressWarnings("unchecked")
	public List<Modelo> getModelos(Assunto assunto) //Mirela
	{
		Query qry = em.createNamedQuery("modelosPorAssunto");
		qry.setParameter ("assunto", assunto);
		return qry.getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public List<Assunto> getAssuntos() throws DaoException
	{
		Query qry = em.createNamedQuery("assuntosPorDescricao");
		return qry.getResultList();
	}

	public void saveAssunto(Assunto assunto) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.merge(assunto);
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	public void deleteAssunto(Assunto assunto) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.remove(em.merge(assunto));
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	@SuppressWarnings("unchecked")
	public List<BancoDados> getBancosDados() throws DaoException
	{
		Query qry = em.createNamedQuery("bancosDadosPorDescricao");
		return qry.getResultList();
	}

	public BancoDados getBancoDados(int id) throws DaoException
	{
		return em.find(BancoDados.class, id);
	}

	public void saveBancoDados(BancoDados bd) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.merge(bd);
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	public void deleteBancoDados(BancoDados bd) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.remove(em.merge(bd));
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	@SuppressWarnings("unchecked")
	public List<Expressao> getExpressoes() throws DaoException
	{
		Query qry = em.createNamedQuery("expressoesPorDescricao");
		return qry.getResultList();
	}

	public void saveExpressao(Expressao expressao) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.merge(expressao);
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	public void deleteExpressao(Expressao expressao) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.remove(em.merge(expressao));
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	@SuppressWarnings("unchecked")
	public List<FatorTempo> getFatoresTempo() throws DaoException
	{
		Query qry = em.createNamedQuery("fatoresTempoPorDescricao");
		return qry.getResultList();
	}

	public void saveFatorTempo(FatorTempo fatorTempo) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.merge(fatorTempo);
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	public void deleteFatorTempo(FatorTempo fatorTempo) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.remove(em.merge(fatorTempo));
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	@SuppressWarnings("unchecked")
	public List<Projeto> getProjetos() throws DaoException
	{
		Query qry = em.createNamedQuery("projetosPorDescricao");
		return qry.getResultList();
	}

	@SuppressWarnings("unchecked")
	public List<Projeto> getProjetosPorAssunto(Assunto assunto) throws DaoException
	{
		Query qry = em.createNamedQuery("projetosPorAssunto");
		qry.setParameter("assunto", assunto);
		return qry.getResultList();
	}
	
	@SuppressWarnings("unchecked")
	public List<TabelaModelo> getTabelasModelo(Modelo modelo) //Mirela
	{
		Query qry = em.createNamedQuery("tabelasDoModelo");
		qry.setParameter ("modelo", modelo);
		return qry.getResultList();
	}

	public void saveProjeto(Projeto projeto) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.merge(projeto);
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	public void deleteProjeto(Projeto projeto) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.remove(em.merge(projeto));
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}

	public void gerarModelo(Assunto assunto) throws DaoException
	{
		try
		{
			try
			{
				Connection conn = getConnection();
				em.getTransaction().begin();

				PreparedStatement stmt = conn.prepareStatement(
					"execute procedure sp_gera_modelo(?)");
				try
				{
					if (assunto != null)
						stmt.setInt(1, assunto.getId());
					else
						stmt.setObject(1, null);

					stmt.execute();
				}
				finally
				{
					if (stmt != null) stmt.close();
				}
				
				em.getTransaction().commit();
			}
			catch (Exception e)
			{
				if (em.getTransaction().isActive())
					em.getTransaction().rollback();
				throw e;
			}
		}
		catch (Exception e)
		{
			throw new DaoException(e);
		}
	}

	public void deleteModelo(Assunto assunto) throws DaoException
	{
		try
		{
			try
			{
				Connection conn = getConnection();
				em.getTransaction().begin();

				PreparedStatement stmt = conn.prepareStatement(
					"delete from modelos where id_assunto  = ?");
				try
				{
					stmt.setInt(1, assunto.getId());
					stmt.execute();
				}
				finally
				{
					if (stmt != null) stmt.close();
				}

				em.getTransaction().commit();
			}
			catch (Exception e)
			{
				if (em.getTransaction().isActive())
					em.getTransaction().rollback();
				throw e;
			}
		}
		catch (Exception e)
		{
			throw new DaoException(e);
		}
	}

	@SuppressWarnings("unchecked")
	public List<Tabela> getRelacoes(Tabela tabelaOrigem) throws DaoException
	{
		Query qry = em.createNamedQuery("relacoes");
		qry.setParameter("tabelaOrigem", tabelaOrigem);
		return qry.getResultList();
	}

	@SuppressWarnings("unchecked")
	public List<Restricao> getRestricoes() throws DaoException
	{
		Query qry = em.createNamedQuery("restricoes");
		return qry.getResultList();
	}

	private static EntityManagerFactory emf;
	private EntityManager em;
	
	
	public void saveNovoModelo(Modelo modelo) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.merge(modelo);
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}
	
	public void saveNovaTabelaModelo(TabelaModelo tabelaModelo) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.merge(tabelaModelo);
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}
	
	public void saveNovaColunaModelo (ColunaModelo colunaModelo) throws DaoException
	{
		try
		{
			em.getTransaction().begin();
			em.merge(colunaModelo);
			em.getTransaction().commit();
		}
		catch (Exception e)
		{
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new DaoException(e);
		}
	}
}
