package dw.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;


@Entity
@Table(name = "tabelas_origem")
/***
@NamedQuery(
	name = "tabelasDeBancoPorDescricao",
	query = "select t from Tabela t where t.bancoDados = :bancoDados order by t.descricao"
)
***/
public class Tabela
{
	@Id
	@Column(name = "id_tabela_origem")
	@SequenceGenerator(name = "gen_tabelas_origem_id", sequenceName = "gen_tabelas_origem_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_tabelas_origem_id")
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
	}

	public String getOwner()
	{
		return owner;
	}

	public void setOwner(String owner)
	{
		this.owner = owner;
	}

	public String getNome()
	{
		return nome;
	}

	public void setNome(String nome)
	{
		this.nome = nome;
	}

	public String getDescricao()
	{
		return descricao;
	}

	public void setDescricao(String descricao)
	{
		this.descricao = descricao;
	}

	@JoinColumn(name = "id_banco")
	@ManyToOne(targetEntity = BancoDados.class)
	public BancoDados getBancoDados()
	{
		return bancoDados;
	}

	public void setBancoDados(BancoDados bancoDados)
	{
		this.bancoDados = bancoDados;
	}

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "tabela")
	public List<Coluna> getColunas()
	{
		return colunas;
	}

	public void setColunas(List<Coluna> colunas)
	{
		this.colunas = colunas;
	}

	public String toString()
	{
		return (descricao != null && !descricao.isEmpty()) ? descricao : nome;
	}

	private Integer id;
	private String owner;
	private String nome;
	private String descricao;
	private BancoDados bancoDados;
	private List<Coluna> colunas = new ArrayList<Coluna>();
}
