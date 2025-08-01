package dw.ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import dw.dao.Dao;
import dw.dao.FatorTempo;


public class CadFatorTempo extends Wizard
{
	private enum State
	{
		NONE, INSERTING, UPDATING; 
	}

	private FatorTempo registro;
	private JTextField codigo;
	private JTextField descricao;
	private JButton incluir;
	private JButton localizar;
	private JButton salvar;
	private JButton excluir;
	private JButton cancelar;

	public CadFatorTempo()
	{
		super("Cadastro de Fatores de Tempo", false,
			"Define fatores de tempo que poderão ser associados ao modelo a ser gerado.");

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

		c.gridx = 0; ++c.gridy; c.gridwidth = 3;
		c.insets.bottom = 4;
		conteudo.add(descricao, c);

		setSize(400, 300);

		getFooter().setLayout(new FlowLayout());
		getFooter().add(incluir);
		getFooter().add(localizar);
		getFooter().add(salvar);
		getFooter().add(excluir);
		getFooter().add(cancelar);
		getContent().add(conteudo);

		setSize(410, 180);

		setState(State.NONE);
		limpaCampos();
	}

	public static FatorTempo selecionar(Dao dao)
	{
		try
		{
			List<FatorTempo> fatoresTempo = dao.getFatoresTempo();
			if (fatoresTempo.size() == 0)
			{
				Application.showMessage("Nenhum registro cadastrado.");
				return null;
			}

			String[] itens = new String[fatoresTempo.size()];

			for (int i = 0; i < itens.length; ++i)
				itens[i] = fatoresTempo.get(i).getDescricao();
			
			JList list = new JList(itens);

			if (JOptionPane.showConfirmDialog(null, list, "Localizar", JOptionPane.OK_CANCEL_OPTION) == 0 &&
				list.getSelectedIndex() != -1)
			{
				return fatoresTempo.get(list.getSelectedIndex());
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
		registro = new FatorTempo();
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

			Dao dao = Application.newDao();
			try
			{
				dao.saveFatorTempo(registro);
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
					dao.deleteFatorTempo(registro);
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

	private void limpaCampos()
	{
		codigo.setText("");
		descricao.setText("");
	}
}
