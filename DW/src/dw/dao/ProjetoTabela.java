package dw.dao;

import javax.persistence.CascadeType;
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
@Table(name = "assistente_tabelas")
public class ProjetoTabela
{
	@Id
	@Column(name = "id_ass_tabelas")
	@SequenceGenerator(name = "gen_assistente_tabelas_id", sequenceName = "gen_assistente_tabelas_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_assistente_tabelas_id")
	public Integer getId()
	{
		return id;
	}

	public void setId(Integer id)
	{
		this.id = id;
	}

	@JoinColumn(name = "id_assistente")
	@ManyToOne(targetEntity = Projeto.class)
	public Projeto getProjeto()
	{
		return projeto;
	}

	public void setProjeto(Projeto projeto)
	{
		this.projeto = projeto;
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

	@JoinColumn(name = "id_tabela_origem")
	@ManyToOne(targetEntity = Tabela.class)
	public Tabela getTabela()
	{
		return tabela;
	}

	public void setTabela(Tabela tabela)
	{
		this.tabela = tabela;
	}

	@JoinColumn(name = "id_coluna_origem")
	@ManyToOne(targetEntity = Coluna.class)
	public Coluna getColuna()
	{
		return coluna;
	}

	public void setColuna(Coluna coluna)
	{
		this.coluna = coluna;
	}

	@JoinColumn(name = "id_hierarquia")
	@ManyToOne(cascade = CascadeType.ALL, targetEntity = AssuntoHierarquia.class)
	public AssuntoHierarquia getHierarquia()
	{
		return hierarquia;
	}

	public void setHierarquia(AssuntoHierarquia hierarquia)
	{
		this.hierarquia = hierarquia;
	}

	@Override
	public String toString()
	{
		return coluna.getTabela() + "." + coluna;
	}

	private Integer id;
	private Projeto projeto;
	private Assunto assunto;
	private Tabela tabela;
	private Coluna coluna;
	private AssuntoHierarquia hierarquia;
}
