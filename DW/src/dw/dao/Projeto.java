package dw.dao;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToOne;
import javax.persistence.MapKey;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Cascade;


@Entity
@Table(name = "assistente")
@NamedQueries({
	@NamedQuery(
		name = "projetosPorDescricao",
		query = "select p from Projeto p join p.assunto order by p.assunto.descricao"
	),
	@NamedQuery(
			name = "projetosPorAssunto",
			query = "select p from Projeto p join p.assunto where p.assunto = :assunto order by p.requisito"
		),
	@NamedQuery(
		name = "relacoes",
		query = "select r.tabelaRel" +
				"	from Relacao r" +
				"	where r.tabelaOrigem = :tabelaOrigem"
	)
})
public class Projeto
{
	@Id
	@Column(name = "id_assistente")
	@SequenceGenerator(name = "gen_assistente_id", sequenceName = "gen_assistente_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_assistente_id")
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

	public String getRequisito()
	{
		return requisito;
	}

	public void setRequisito(String requisito)
	{
		this.requisito = requisito;
	}

	@Column(name = "nome_visao")
	public String getNomeVisao()
	{
		return nomeVisao;
	}

	public void setNomeVisao(String nomeVisao)
	{
		this.nomeVisao = nomeVisao;
	}

	@JoinColumn(name = "id_banco")
	@ManyToOne(targetEntity = BancoDados.class)
	public BancoDados getBancoDados()
	{
		return bancoDados;
	}

	public void setBancoDados(BancoDados bancoDados)
	{
		this.bancoDados = bancoDados;
	}

	@JoinColumn(name = "id_hierarquia")
	@OneToOne(targetEntity = AssuntoHierarquia.class)
	public AssuntoHierarquia getHierarquia()
	{
		return hierarquia;
	}

	public void setHierarquia(AssuntoHierarquia hierarquia)
	{
		this.hierarquia = hierarquia;
	}

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "projeto")
	@Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
	@MapKey(name = "tabela")
	public Map<Tabela, ProjetoTabela> getTabelas()
	{
		return tabelas;
	}

	public void setTabelas(Map<Tabela, ProjetoTabela> tabelas)
	{
		this.tabelas = tabelas;
	}

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "projeto")
	@Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
	public List<ProjetoColuna> getColunas()
	{
		return colunas;
	}

	public void setColunas(List<ProjetoColuna> colunas)
	{
		this.colunas = colunas;
	}

	@OneToMany(cascade = CascadeType.ALL)
	@JoinTable(
		name = "assistente_fatores_tempo",
		joinColumns = {@JoinColumn(name = "id_assistente")},
		inverseJoinColumns = {@JoinColumn( name="id_fator_tempo")})
	public List<FatorTempo> getFatoresTempo()
	{
		return fatoresTempo;
	}

	public void setFatoresTempo(List<FatorTempo> fatoresTempo)
	{
		this.fatoresTempo = fatoresTempo;
	}

	public String toString()
	{
		return assunto.getDescricao();
	}

	private Integer id;
	private Date data;
	private Date hora;
	private Assunto assunto = new Assunto();
	private String nomeVisao;
	private String requisito;
	private BancoDados bancoDados;
	private AssuntoHierarquia hierarquia;
	private Map<Tabela, ProjetoTabela> tabelas = new HashMap<Tabela, ProjetoTabela>();
	private List<ProjetoColuna> colunas = new ArrayList<ProjetoColuna>();
	private List<FatorTempo> fatoresTempo = new ArrayList<FatorTempo>();
}
