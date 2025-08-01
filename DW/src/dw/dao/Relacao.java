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
@Table(name = "relacoes")
public class Relacao
{
	@Id
	@Column(name = "id_relacoes")
	@SequenceGenerator(name = "gen_relacoes_id", sequenceName = "gen_relacoes_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_relacoes_id")
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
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

	@JoinColumn(name = "id_tabela_rel")
	@ManyToOne(targetEntity = Tabela.class)
	public Tabela getTabelaRel()
	{
		return tabelaRel;
	}

	public void setTabelaRel(Tabela tabelaRel)
	{
		this.tabelaRel = tabelaRel;
	}

	private Integer id;
	private Tabela tabelaOrigem;
	private Tabela tabelaRel;
}
