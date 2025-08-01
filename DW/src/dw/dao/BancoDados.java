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

@Entity
@Table(name = "bancos_de_dados")
@NamedQuery(
	name = "bancosDadosPorDescricao",
	query = "select bd from BancoDados bd order by bd.descricao"
)
public class BancoDados
{
	@Id
	@Column(name = "id_banco")
	@SequenceGenerator(name = "gen_bancos_de_dados_id", sequenceName = "gen_bancos_de_dados_id", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "gen_bancos_de_dados_id")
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

	@Column(name = "nome")
	public String getCaminho()
	{
		return caminho;
	}

	public void setCaminho(String caminho)
	{
		this.caminho = caminho;
	}

	public String getServidor()
	{
		return servidor;
	}

	public void setServidor(String servidor)
	{
		this.servidor = servidor;
	}

	public String getUsuario()
	{
		return usuario;
	}

	public void setUsuario(String usuario)
	{
		this.usuario = usuario;
	}

	public String getSenha()
	{
		return senha;
	}

	public void setSenha(String senha)
	{
		this.senha = senha;
	}

	public String getTipo()
	{
		return tipo;
	}

	public void setTipo(String tipo)
	{
		this.tipo = tipo;
	}

	public String getUri()
	{
		return uri;
	}

	public void setUri(String uri)
	{
		this.uri = uri;
	}

	@OneToMany(cascade = CascadeType.ALL, mappedBy = "bancoDados")
	public List<Tabela> getTabelas()
	{
		return tabelas;
	}

	public void setTabelas(List<Tabela> tabelas)
	{
		this.tabelas = tabelas;
	}

	public String toString()
	{
		return descricao;
	}

	private Integer id;
	private String descricao;
	private String caminho;
	private String servidor;
	private String usuario;
	private String senha;
	private String tipo;
	private String uri;
	private List<Tabela> tabelas = new ArrayList<Tabela>();
}
