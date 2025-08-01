package dw.dao;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;


@Entity
@Table(name = "colunas_origem")
public class Coluna
{
	@Id
	@Column(name = "id_coluna_origem")
	@SequenceGenerator(name = "gen_colunas_origem_id", sequenceName = "gen_colunas_origem_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_colunas_origem_id")
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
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

	public String getTipo()
	{
		return tipo;
	}

	public void setTipo(String tipo)
	{
		this.tipo = tipo;
	}

	public Integer getTamanho()
	{
		return tamanho;
	}

	public void setTamanho(Integer tamanho)
	{
		this.tamanho = tamanho;
	}

	public Integer getDecimais()
	{
		return decimais;
	}

	public void setDecimais(Integer decimais)
	{
		this.decimais = decimais;
	}

	@JoinColumn(name = "id_tabela_origem")
	@ManyToOne(targetEntity = Tabela.class)
	public Tabela getTabela()
	{
		return tabela;
	}

	public void setTabela(Tabela tabela)
	{
		this.tabela = tabela;
	}

	public String toString()
	{
		return (descricao != null && !descricao.isEmpty()) ? descricao : nome;
	}

	private Integer id;
	private String nome;
	private String descricao;
	private String tipo;
	private Integer tamanho;
	private Integer decimais;
	private Tabela tabela;
}
