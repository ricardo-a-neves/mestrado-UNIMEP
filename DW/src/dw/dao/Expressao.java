package dw.dao;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;


@Entity
@Table(name = "expressoes")
@NamedQuery(
	name = "expressoesPorDescricao",
	query = "select e from Expressao e order by e.descricao"
)
public class Expressao
{
	@Id
	@Column(name = "id_expressao")
	@SequenceGenerator(name = "gen_expressoes_id", sequenceName = "gen_expressoes_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_expressoes_id")
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
	}

	public String getDescricao()
	{
		return descricao;
	}

	public void setDescricao(String descricao)
	{
		this.descricao = descricao;
	}

	public String getAbreviacao()
	{
		return abreviacao;
	}

	public void setAbreviacao(String abreviacao)
	{
		this.abreviacao = abreviacao;
	}

	public String getTipo()
	{
		return tipo;
	}

	public void setTipo(String tipo)
	{
		this.tipo = tipo;
	}

	private Integer id;
	private String descricao;
	private String abreviacao;
	private String tipo;
}
