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
@Table(name = "assistente_colunas_expr")
public class ProjetoColunaExpr
{
	@Id
	@Column(name = "id_ass_col_expr")
	@SequenceGenerator(name = "gen_assistente_colunas_expr_id", sequenceName = "gen_assistente_colunas_expr_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_assistente_colunas_expr_id")
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
	}

	@JoinColumn(name = "id_expressao")
	@ManyToOne(targetEntity = Expressao.class)
	public Expressao getExpressao()
	{
		return expressao;
	}

	public void setExpressao(Expressao expressao)
	{
		this.expressao = expressao;
	}

	public String getDescricao()
	{
		return descricao;
	}

	public void setDescricao(String descricao)
	{
		this.descricao = descricao;
	}

	@JoinColumn(name = "id_coluna")
	@ManyToOne(targetEntity = Coluna.class)
	public Coluna getColuna()
	{
		return coluna;
	}

	public void setColuna(Coluna coluna)
	{
		this.coluna = coluna;
	}

	private Integer id;
	private Expressao expressao;
	private String descricao;
	private Coluna coluna;
}
