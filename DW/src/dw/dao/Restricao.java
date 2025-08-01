package dw.dao;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.NamedQuery;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;


@Entity
@NamedQuery(
	name = "restricoes",
	query = "select r from Restricao r"
)
@Table(name = "restricoes_origem")
public class Restricao
{
	@Id
	@Column(name = "id_restricao_origem")
	@SequenceGenerator(name = "gen_restricoes_origem_id", sequenceName = "gen_restricoes_origem_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_restricoes_origem_id")
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
	}

	@JoinColumn(name = "id_coluna1")
	@ManyToOne(targetEntity = Coluna.class)
	public Coluna getColuna1()
	{
		return coluna1;
	}

	public void setColuna1(Coluna coluna1)
	{
		this.coluna1 = coluna1;
	}

	@JoinColumn(name = "id_coluna2")
	@ManyToOne(targetEntity = Coluna.class)
	public Coluna getColuna2()
	{
		return coluna2;
	}

	public void setColuna2(Coluna coluna2)
	{
		this.coluna2 = coluna2;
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
	private Coluna coluna1;
	private Coluna coluna2;
	private String tipo;
}
