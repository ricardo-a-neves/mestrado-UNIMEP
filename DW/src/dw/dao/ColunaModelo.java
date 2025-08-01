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

//Mirela Teixeira Cazzolato. 20/06/2011.

@Entity
@Table(name = "modelos_colunas")
public class ColunaModelo
{
	@Id
	@Column(name = "id_modelo_coluna")
	@SequenceGenerator(name = "gen_modelos_colunas_id", sequenceName = "gen_modelos_colunas_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_modelos_colunas_id")
	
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

	@JoinColumn(name = "id_modelo_tabela")
	@ManyToOne(targetEntity = TabelaModelo.class)
	public TabelaModelo getTabela()
	{
		return tabelaModelo;
	}

	public void setTabela(TabelaModelo tabelaModelo)
	{
		this.tabelaModelo = tabelaModelo;
	}
	
	@JoinColumn(name = "id_coluna_origem")
	@ManyToOne(targetEntity = Coluna.class)
	public Coluna getColunaOrigem()
	{
		return colunaOrigem;
	}

	public void setColunaOrigem(Coluna colunaOrigem)
	{
		this.colunaOrigem = colunaOrigem;
	}

	public String toString()
	{
		return (descricao != null && !descricao.isEmpty()) ? descricao : nome;
	}

	private TabelaModelo tabelaModelo;
	private Integer id;
	private String nome;
	private String descricao;
	private Coluna colunaOrigem;
	
}
