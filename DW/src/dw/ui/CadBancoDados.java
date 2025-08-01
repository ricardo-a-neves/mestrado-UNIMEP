package dw.ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import dw.dao.BancoDados;
import dw.dao.Dao;


public class CadBancoDados extends Wizard
{
	private enum State
	{
		NONE, INSERTING, UPDATING; 
	}

	private BancoDados registro;
	private JTextField codigo;
	private JTextField descricao;
	private JComboBox tipo;
	private JTextField servidor;
	private JTextField caminho;
	private JButton procurar;
	private JTextField usuario;
	private JPasswordField senha;
	private JTextField uri;
	private JButton incluir;
	private JButton localizar;
	private JButton salvar;
	private JButton excluir;
	private JButton cancelar;

	public CadBancoDados()
	{
		super("Cadastro de Bancos de Dados", false,
			"Informe os parâmetros para conexão com o banco de dados operacional.");

		incluir = new JButton("Incluir");
		incluir.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				incluirClick();
			}
		});

		localizar = new JButton("Localizar");
		localizar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				localizarClick();
			}
		});

		salvar = new JButton("Salvar");
		salvar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				salvarClick();
			}
		});

		excluir = new JButton("Excluir");
		excluir.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				excluirClick();
			}
		});

		cancelar = new JButton("Cancelar");
		cancelar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				cancelarClick();
			}
		});

		codigo = new JTextField();
		codigo.setEditable(false);
		codigo.setPreferredSize(new Dimension(40, codigo.getPreferredSize().height));

		descricao = new JTextField();
		descricao.setPreferredSize(new Dimension(250, descricao.getPreferredSize().height));

		tipo = new JComboBox();
		tipo.setEditable(true);
		tipo.addItem("Firebird");
		tipo.addItem("MySQL");
		tipo.addItem("Oracle");
		tipo.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				if (e.getStateChange() == ItemEvent.SELECTED)
					changeURI();
			}
		});

		DocumentListener changeURIListener = new DocumentListener() {
			@Override
			public void changedUpdate(DocumentEvent e)
			{
			}
			
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				changeURI();
			}
			
			@Override
			public void removeUpdate(DocumentEvent e)
			{
				changeURI();
			}
		};

		servidor = new JTextField();
		servidor.getDocument().addDocumentListener(changeURIListener);

		caminho = new JTextField();
		caminho.getDocument().addDocumentListener(changeURIListener);
		caminho.setPreferredSize(descricao.getPreferredSize());

		procurar = new JButton("Procurar");
		procurar.setPreferredSize(new Dimension(80, descricao.getPreferredSize().height));
		procurar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				JFileChooser fc = new JFileChooser();
				if (fc.showOpenDialog(CadBancoDados.this) == JFileChooser.APPROVE_OPTION)
					caminho.setText(fc.getSelectedFile().toString());
			}
		});

		usuario = new JTextField();
		senha = new JPasswordField();

		uri = new JTextField();

		JPanel conteudo = new JPanel();
		conteudo.setLayout(new GridBagLayout());

		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.BOTH;
		c.insets.right = 4;

		c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Código:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 1;
		c.insets.bottom = 4;
		conteudo.add(codigo, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Descrição:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		conteudo.add(descricao, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Tipo:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		conteudo.add(tipo, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Servidor:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		conteudo.add(servidor, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Caminho:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 3;
		c.insets.bottom = 4;
		conteudo.add(caminho, c);

		c.gridx = 3; c.gridwidth = 1;
		c.insets.bottom = 4;
		conteudo.add(procurar, c);
		
		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Usuário:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		conteudo.add(usuario, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Senha:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		conteudo.add(senha, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("URI:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		conteudo.add(uri, c);

		setSize(400, 400);

		getFooter().setLayout(new FlowLayout());
		getFooter().add(incluir);
		getFooter().add(localizar);
		getFooter().add(salvar);
		getFooter().add(excluir);
		getFooter().add(cancelar);
		getContent().add(conteudo);

		setState(State.NONE);
		limpaCampos();
	}

	public static BancoDados selecionar(Dao dao)
	{
		try
		{
			List<BancoDados> bancosDados = dao.getBancosDados();
			if (bancosDados.size() == 0)
			{
				Application.showMessage("Nenhum registro cadastrado.");
				return null;
			}

			String[] itens = new String[bancosDados.size()];

			for (int i = 0; i < itens.length; ++i)
				itens[i] = bancosDados.get(i).getDescricao();

			JList list = new JList(itens);

			if (JOptionPane.showConfirmDialog(null, list, "Localizar", JOptionPane.OK_CANCEL_OPTION) == 0 &&
				list.getSelectedIndex() != -1)
			{
				return bancosDados.get(list.getSelectedIndex());
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}

		return null;
	}

	public void setState(State state)
	{
		codigo.setEnabled(false);
		descricao.setEnabled(state != State.NONE);
		tipo.setEnabled(state != State.NONE);
		servidor.setEnabled(state != State.NONE);
		caminho.setEnabled(state != State.NONE);
		procurar.setEnabled(state != State.NONE);
		usuario.setEnabled(state != State.NONE);
		senha.setEnabled(state != State.NONE);
		uri.setEnabled(state != State.NONE);

		incluir.setEnabled(state == State.NONE);
		localizar.setEnabled(state == State.NONE);
		salvar.setEnabled(state != State.NONE);
		excluir.setEnabled(state == State.UPDATING);
		cancelar.setEnabled(state != State.NONE);
	}

	private void incluirClick()
	{
		setState(State.INSERTING);
		limpaCampos();
		registro = new BancoDados();
		descricao.requestFocus();
	}

	private void localizarClick()
	{
		try
		{
			Dao dao = Application.newDao();
			try
			{
				registro = selecionar(dao);
				if (registro != null)
				{
					codigo.setText(String.valueOf(registro.getId()));
					descricao.setText(registro.getDescricao());
					tipo.setSelectedItem(registro.getTipo());
					servidor.setText(registro.getServidor());
					caminho.setText(registro.getCaminho());
					usuario.setText(registro.getUsuario());
					senha.setText(registro.getSenha());
					uri.setText(registro.getUri());
	
					setState(State.UPDATING);
					descricao.requestFocus();
				}
			}
			finally
			{
				dao.close();
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private void salvarClick()
	{
		try
		{
			registro.setDescricao(descricao.getText());
			registro.setTipo(tipo.getSelectedItem() == null ? "" : tipo.getSelectedItem().toString());
			registro.setServidor(servidor.getText());
			registro.setCaminho(caminho.getText());
			registro.setUsuario(usuario.getText());
			registro.setSenha(String.valueOf(senha.getPassword()));
			registro.setUri(uri.getText());

			Dao dao = Application.newDao();
			try
			{
				dao.saveBancoDados(registro);
			}
			finally
			{
				dao.close();
			}
			
			setState(State.NONE);
			limpaCampos();
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private void excluirClick()
	{
		try
		{
			if (Application.confirmMessage("Confirma exclusão do registro atual?"))
			{
				Dao dao = Application.newDao();
				try
				{
					dao.deleteBancoDados(registro);
				}
				finally
				{
					dao.close();
				}

				setState(State.NONE);
				limpaCampos();
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private void cancelarClick()
	{
		setState(State.NONE);
		limpaCampos();
	}

	private void changeURI()
	{
		String tipoBanco = tipo.getSelectedItem() == null ?
			null : tipo.getSelectedItem().toString().toLowerCase();

		if ("firebird".equals(tipoBanco))
			uri.setText("jdbc:firebirdsql:" + servidor.getText() + ":" + caminho.getText());
		else if ("mysql".equals(tipoBanco))
			uri.setText("jdbc:mysql://" + servidor.getText() + "/" + caminho.getText());
		else if ("oracle".equals(tipoBanco))
			uri.setText("jdbc:oracle:thin:@" + servidor.getText() + ":" + caminho.getText());
	}

	private void limpaCampos()
	{
		codigo.setText("");
		descricao.setText("");
		tipo.setSelectedItem(null);
		servidor.setText("");
		caminho.setText("");
		usuario.setText("");
		senha.setText("");
		uri.setText("");
	}
}
