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

import org.hibernate.annotations.Cascade;


@Entity
@Table(name = "assuntos_hierarquias")
public class AssuntoHierarquia 
{
	@Id
	@Column(name = "id_ass_hierarquias")
	@SequenceGenerator(name = "gen_assuntos_hierarquias_id", sequenceName = "gen_assuntos_hierarquias_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_assuntos_hierarquias_id")
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
	}

	@JoinColumn(name = "id_assunto")
	@ManyToOne(targetEntity = Assunto.class)
	public Assunto getAssunto()
	{
		return assunto;
	}

	public void setAssunto(Assunto assunto)
	{
		this.assunto = assunto;
	}

	public String getNome()
	{
		return nome;
	}

	public void setNome(String nome)
	{
		this.nome = nome;
	}

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "hierarquia")
	@Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
	public List<ProjetoColuna> getColunas()
	{
		return colunas;
	}

	public void setColunas(List<ProjetoColuna> colunas)
	{
		this.colunas = colunas;
	}

	@Override
	public String toString()
	{
		return nome;
	}

	private Integer id;
	private Assunto assunto;
	private String nome;
	private List<ProjetoColuna> colunas = new ArrayList<ProjetoColuna>();
}
