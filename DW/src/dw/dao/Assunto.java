package dw.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Cascade;


@Entity
@Table(name = "assuntos")
@NamedQuery(
	name = "assuntosPorDescricao",
	query = "select a from Assunto a order by a.descricao"
)
public class Assunto
{
	@Id
	@Column(name = "id_assunto")
	@SequenceGenerator(name = "gen_assuntos_id", sequenceName = "gen_assuntos_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_assuntos_id")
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

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "assunto")
	@Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
	public List<AssuntoHierarquia> getHierarquias()
	{
		return hierarquias;
	}

	public void setHierarquias(List<AssuntoHierarquia> hierarquias)
	{
		this.hierarquias = hierarquias;
	}

	public String toString()
	{
		return descricao;
	}

	private Integer id;
	private String descricao;
	private List<AssuntoHierarquia> hierarquias = new ArrayList<AssuntoHierarquia>();
}
