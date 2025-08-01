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
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

//Mirela Teixeira Cazzolato.

@Entity
@Table(name = "modelos_tabelas")
@NamedQuery(
	name = "tabelasDoModelo",
	query = "select t from TabelaModelo t where t.modelo = :modelo order by t.descricao"
)

public class TabelaModelo
{
	@Id
	@Column(name = "id_modelo_tabela")
	@SequenceGenerator(name = "gen_modelos_tabelas_id", sequenceName = "gen_modelos_tabelas_id", allocationSize = 1)
	//@SequenceGenerator(name = "gen_tabelas_modelo_id", sequenceName = "gen_tabelas_modelo_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_modelos_tabelas_id")
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_tabelas_modelo_id")
	
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
	}

	@JoinColumn(name = "id_modelo")
	@OneToOne(targetEntity = Modelo.class)
	public Modelo getModelo() //ver se está ok!
	{
		return modelo; 
	}
	
	public void setModelo(Modelo modelo) //ver se está ok!
	{
		this.modelo = modelo;
	}
	
	public String getTipo()
	{
		return tipo;
	}

	public void setTipo(String tipo)
	{
		this.tipo = tipo;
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

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "tabela") //tabela?
	public List<ColunaModelo> getColunas()
	{
		return colunas;
	}

	public void setColunas(List<ColunaModelo> colunas)
	{
		this.colunas = colunas;
	}
	
	@JoinColumn(name = "id_tabela_origem")
	@ManyToOne(targetEntity = Tabela.class)
	public Tabela getTabelaOrigem()
	{
		return tabelaOrigem;
	}

	public void setTabelaOrigem(Tabela tabelaOrigem)
	{
		this.tabelaOrigem = tabelaOrigem;
	}

	public String toString()
	{
		return (nome);
	}

	private Integer id;
	private String nome;
	private String descricao;
	//private int idModelo; //ver se isso basta, somente o id ou se tenho q criar um objeto Modelo.
	private Modelo modelo; //ver se está ok!
	private String tipo;
	private Tabela tabelaOrigem;
	private List<ColunaModelo> colunas = new ArrayList<ColunaModelo>();// cuidado aqui
}
