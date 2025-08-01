package dw.dao;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;


@Entity
@Table(name = "modelos")
@NamedQuery(
	name = "modelosPorAssunto",
	query = "select m from Modelo m where m.assunto = :assunto order by m.assunto.descricao"
		
//	query = "select t from TabelaModelo t where t.modelo.id = :idModelo order by t.descricao"
)

public class Modelo
{
	@Id
	@Column(name = "id_modelo")
	@SequenceGenerator(name = "gen_modelos_id", sequenceName = "gen_modelos_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_modelos_id")
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
	}

	public Date getData()
	{
		return data;
	}

	public void setData(Date data)
	{
		this.data = data;
	}

	public Date getHora()
	{
		return hora;
	}

	public void setHora(Date hora)
	{
		this.hora = hora;
	}

	@JoinColumn(name = "id_assunto")
	@OneToOne(targetEntity = Assunto.class)
	public Assunto getAssunto()
	{
		return assunto;
	}

	public void setAssunto(Assunto assunto)
	{
		this.assunto = assunto;
	}

	public String getEsquema()
	{
		return esquema;
	}

	public void setEsquema(String esquema)
	{
		this.esquema = esquema;
	}

	public String toString()
	{
		return id.toString();
	}
	
	private Integer id;
	private Date data;
	private Date hora;
	private Assunto assunto;
	private String esquema;
}
