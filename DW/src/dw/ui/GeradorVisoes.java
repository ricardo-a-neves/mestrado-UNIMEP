package dw.ui;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.GroupLayout.Alignment;
import javax.swing.table.DefaultTableModel;

import org.hibernate.Hibernate;

import dw.dao.Assunto;
import dw.dao.Dao;
import dw.dao.Projeto;
import dw.dao.ProjetoColuna;
import dw.dao.ProjetoTabela;
import dw.dao.Restricao;


public class GeradorVisoes extends Wizard
{
	private JComboBox assunto;
	private DefaultTableModel model;
	private JTable table;
	private JScrollPane tablePane;
	JTextField txtNecessario;
	JTextField txtDisponivel;
	private List<Projeto> projetos;
	private List<Restricao> restricoes;

	public GeradorVisoes()
	{
		super("Geração das Visões", false, "Geração das Visões");

		setSize(600, 500);

		JLabel lblAssunto = new JLabel("Assunto:");
		assunto = new JComboBox();
		assunto.setMaximumSize(new Dimension(Integer.MAX_VALUE, assunto.getPreferredSize().height));

		table = new JTable();
		table.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

		tablePane = new JScrollPane(table);

		try
		{
			Dao dao = Application.newDao();
			try
			{
				List<Assunto> assuntos = dao.getAssuntos();
				for (Assunto ass : assuntos)
					assunto.addItem(ass);
			}
			finally
			{
				dao.close();
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}

		assunto.setSelectedItem(null);

		JLabel lblNecessario = new JLabel("Espaço (em MB) necessário para todas as visões:");
		txtNecessario = new JTextField();
		txtNecessario.setEditable(false);
		txtNecessario.setFocusable(false);
		txtNecessario.setMaximumSize(new Dimension(50, txtNecessario.getPreferredSize().height));

		JLabel lblDisponivel = new JLabel("Entre com o espaço (em MB) disponível para o projeto:");
		txtDisponivel = new JTextField();
		txtDisponivel.setMaximumSize(new Dimension(50, txtDisponivel.getPreferredSize().height));

		JButton preencher = new JButton("Preencher");
		preencher.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				preencherClick();
			}
		});

		JButton materializar = new JButton("Materializar");
		materializar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				materializarClick();
			}
		});

		JPanel conteudo = new JPanel();
		GroupLayout layout = new GroupLayout(conteudo);
		conteudo.setLayout(layout);

		layout.setAutoCreateContainerGaps(true);

		layout.setHorizontalGroup(layout.createParallelGroup()
			.addComponent(tablePane)
			.addComponent(lblAssunto)
			.addComponent(assunto)
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblNecessario)
				.addGap(2)
				.addComponent(txtNecessario))
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblDisponivel)
				.addGap(2)
				.addComponent(txtDisponivel))
			.addGroup(layout.createSequentialGroup()
				.addComponent(preencher)
				.addGap(4)
				.addComponent(materializar))
		);

		layout.setVerticalGroup(layout.createSequentialGroup()
			.addComponent(tablePane)
			.addGap(4)
			.addComponent(lblAssunto)
			.addComponent(assunto)
			.addGap(4)
			.addGroup(layout.createParallelGroup(Alignment.CENTER)
				.addComponent(lblNecessario)
				.addComponent(txtNecessario))
			.addGap(4)
			.addGroup(layout.createParallelGroup(Alignment.CENTER)
				.addComponent(lblDisponivel)
				.addComponent(txtDisponivel))
			.addGap(4)
			.addGroup(layout.createParallelGroup()
				.addComponent(preencher)
				.addComponent(materializar))
		);

		add(conteudo);

		assunto.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				assuntoChanged();
			}
		});
	}

	public void assuntoChanged()
	{
		Assunto ass = (Assunto) assunto.getSelectedItem();
		if (ass == null)
			return;

		try
		{
			Dao dao = Application.newDao();
			try
			{
				restricoes = dao.getRestricoes();
				projetos = dao.getProjetosPorAssunto(ass);
	
				model = new DefaultTableModel(projetos.size(), 5) {
					@Override
					public boolean isCellEditable(int row, int column)
					{
						return column == 4;
					}

					@SuppressWarnings("unchecked")
					public Class getColumnClass(int columnIndex)
					{
						if (columnIndex == 3 || columnIndex == 4)
							return Boolean.class;
						else
							return super.getColumnClass(columnIndex);
					}
				};

				model.setColumnIdentifiers(new String[] {
					"Descrição", "Tamanho (MB)", "Custo p/ Unid. Disco",
					"Sugestão \"Greedy\"", "Seleção"});

				for (int i = 0; i < projetos.size(); ++i)
				{
					Projeto projeto = projetos.get(i);
					Hibernate.initialize(projeto.getColunas());
					Hibernate.initialize(projeto.getTabelas());

					model.setValueAt(projeto.getNomeVisao(), i, 0);
					model.setValueAt(new Boolean(false), i, 3);
					model.setValueAt(new Boolean(false), i, 4);
				}

				table.setModel(model);
			}
			finally
			{
				dao.close();
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private class ProjetoTamanho
	{
		public int pos;
		public int size;
	}

	private void preencherClick()
	{
		try
		{
			if (projetos == null)
				return;

			ProjetoTamanho[] projetoTamanho = new ProjetoTamanho[projetos.size()];
			int espacoDisponivel = getEspacoDisponivel();
			int totalSize = 0;

			for (int i = 0; i < projetos.size(); ++i)
			{
				Projeto projeto = projetos.get(i);

				String sql = genSql(projeto);

				Connection conn = DriverManager.getConnection(projeto.getBancoDados().getUri(),
					projeto.getBancoDados().getUsuario(), projeto.getBancoDados().getSenha());
				try
				{
					Statement stmt = conn.createStatement();
					ResultSet rs = stmt.executeQuery(sql);
					ResultSetMetaData rsm = rs.getMetaData();
					int size = 0;

					// calcula o tamanho (máximo) de um registro
					for (int j = 1; j <= rsm.getColumnCount(); ++j)
						size += rsm.getPrecision(j);

					rs.close();
					rs = stmt.executeQuery("select count(*) from (" + sql + ")");
					rs.next();

					size *= rs.getInt(1);	// e multiplica pelo número de registros
					size = (int) Math.round(size / (1024.0 * 1024));

					totalSize += size;

					projetoTamanho[i] = new ProjetoTamanho();
					projetoTamanho[i].pos = i;
					projetoTamanho[i].size = size;

					model.setValueAt(size, i, 1);
					model.setValueAt(new Boolean(false), i, 3);

					rs.close();
					stmt.close();
				}
				finally
				{
					conn.close();
				}
			}

			for (int i = 0; i < projetos.size(); ++i)
			{
				model.setValueAt(NumberFormat.getNumberInstance().format(
					(((double)(Integer) model.getValueAt(i, 1)) /
						espacoDisponivel) * 100) + "%",
					i, 2);
			}

			txtNecessario.setText(String.valueOf(totalSize));

			Arrays.sort(projetoTamanho, new Comparator<ProjetoTamanho>() {
				@Override
				public int compare(ProjetoTamanho o1, ProjetoTamanho o2)
				{
					return o1.size < o2.size ? -1 : (o1.size == o2.size ? 0 : 1);
				}
			});

			int totalSize2 = totalSize - getEspacoDisponivel();
			totalSize = 0;

			for (int i = 1; i < projetoTamanho.length; ++i)
			{
				if (totalSize + projetoTamanho[i].size <= totalSize2)
				{
					totalSize += projetoTamanho[i].size;
					model.setValueAt(new Boolean(true), projetoTamanho[i].pos, 3);
				}
				else
					break;
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private void materializarClick()
	{
		try
		{
			if (projetos == null)
				return;

			JFileChooser fc = new JFileChooser();
			if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
				return;

			StringBuilder sb = new StringBuilder();

			for (int i = 0; i < projetos.size(); ++i)
			{
				Projeto projeto = projetos.get(i);

				if (i != 0)
					sb.append("\r\n");
				sb.append("CREATE OR REPLACE " + ((Boolean) model.getValueAt(i, 4) ? "MATERIALIZED " : "") +
					"VIEW " + projeto.getNomeVisao() + " AS\r\n" + genSql(projeto) + ";\r\n");
			}

			System.out.println(sb.toString());

			PrintWriter writer = new PrintWriter(fc.getSelectedFile());
			try
			{
				writer.print(sb.toString());
			}
			finally
			{
				writer.close();
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private String genSql(Projeto projeto)
	{
		ArrayList<String> colunas = new ArrayList<String>();

		for (int j = 0; j < projeto.getColunas().size(); ++j)
		{
			ProjetoColuna projCol = projeto.getColunas().get(j);
			String coluna = projCol.getColuna().getNome();
			int n = colunas.indexOf(coluna);

			if (n != -1)
			{
				coluna = projCol.getColuna().getTabela().getNome() + "_" + coluna;
				colunas.set(n, projeto.getColunas().get(n).getColuna().getTabela().getNome() + "_" +
					projeto.getColunas().get(n).getColuna().getNome());
			}

			colunas.add(coluna);
		}

		StringBuilder sb = new StringBuilder();
		sb.append("SELECT");

		for (int j = 0; j < projeto.getColunas().size(); ++j)
		{
			ProjetoColuna projCol = projeto.getColunas().get(j);
			String coluna = projCol.getColuna().getNome();

			if (j != 0)
				sb.append(",");
			sb.append("\r\n    " + projCol.getColuna().getTabela().getNome() + "." + coluna +
				" " + colunas.get(j));
		}

		sb.append("\r\n  FROM ");

		boolean first = true;
		StringBuilder where = new StringBuilder();

		for (ProjetoTabela tabela : projeto.getTabelas().values())
		{
			if (!first)
				sb.append(",\r\n       ");
			sb.append(tabela.getTabela().getNome());

			first = false;
		}

		for (ProjetoTabela projTab : projeto.getTabelas().values())
		{
			if (projTab.getColuna() != null)
			{
				Restricao pk = null;

				for (Restricao restr : restricoes)
				{
					if (restr.getTipo().equals("PK") &&
						restr.getColuna1().getTabela() == projTab.getTabela())
					{
						pk = restr;
						break;
					}
				}

				if (where.length() > 0)
					where.append(" AND\r\n        ");

				where.append(pk.getColuna1().getTabela().getNome() + "." +
					pk.getColuna1().getNome() + " = " +
					projTab.getColuna().getTabela().getNome() + "." +
					projTab.getColuna().getNome());
			}
		}

		if (where.length() > 0)
			sb.append("\r\n  WHERE " + where.toString());
		sb.append("\r\n");

		return sb.toString();
	}

	private int getEspacoDisponivel()
	{
		try
		{
			return Integer.parseInt(txtDisponivel.getText());
		}
		catch (NumberFormatException e)
		{
			throw new RuntimeException("Digite o espaço disponível.");
		}
	}
}
