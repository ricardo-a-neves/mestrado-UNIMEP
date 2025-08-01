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
@Table(name = "fatores_tempo")
@NamedQuery(
	name = "fatoresTempoPorDescricao",
	query = "select f from FatorTempo f order by f.descricao"
)
public class FatorTempo
{
	@Id
	@Column(name = "id_fator_tempo")
	@SequenceGenerator(name = "gen_fatores_tempo_id", sequenceName = "gen_fatores_tempo_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_fatores_tempo_id")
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

	public String toString()
	{
		return descricao;
	}

	private Integer id;
	private String descricao;
}
