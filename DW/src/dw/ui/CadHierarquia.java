package dw.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;

import org.hibernate.Hibernate;

import dw.dao.Assunto;
import dw.dao.BancoDados;
import dw.dao.Coluna;
import dw.dao.Dao;
import dw.dao.DaoException;
import dw.dao.ProjetoColuna;
import dw.dao.AssuntoHierarquia;
import dw.dao.Tabela;


public class CadHierarquia extends Wizard
{
	private enum State
	{
		NONE, INSERTING, UPDATING; 
	}

	private static class CheckItem<T>
	{
		public CheckItem(boolean checked, T value)
		{
			this.checked = checked;
			this.enabled = true;
			this.value = value;
		}

		public boolean isChecked()
		{
			return checked;
		}

		public void setChecked(boolean checked)
		{
			this.checked = checked;
		}

		public boolean isEnabled()
		{
			return enabled;
		}

		public void setEnabled(boolean enabled)
		{
			this.enabled = enabled;
		}

		public T getValue()
		{
			return value;
		}

		public void setValue(T value)
		{
			this.value = value;
		}

		public String toString()
		{
			return value.toString();
		}

		private boolean checked;
		private boolean enabled;
		private T value;
	}

	private static class CheckListRenderer extends JCheckBox implements ListCellRenderer
	{
		public CheckListRenderer()
		{
			setBackground(UIManager.getColor("List.textBackground"));
			setForeground(UIManager.getColor("List.textForeground"));
		}

		@SuppressWarnings("unchecked")
		public Component getListCellRendererComponent(JList list, Object value,
			int index, boolean isSelected, boolean hasFocus)
		{
			setEnabled(list.isEnabled() && ((CheckItem) value).isEnabled());
			setSelected(((CheckItem) value).isChecked());
			setVisible(((CheckItem) value).isEnabled());
			setFont(list.getFont());
			setText(value.toString());
			return this;
		}
	}

	private class ProjetoColunaCheck extends CheckItem<ProjetoColuna>
	{
		public ProjetoColunaCheck(boolean checked, ProjetoColuna value)
		{
			super(checked, value);
		}

		@Override
		public void setChecked(boolean checked)
		{
			if (checked)
			{
				getValue().setAssunto(assunto);
				getValue().setHierarquia(registro);
				registro.getColunas().add(getValue());
			}
			else
				registro.getColunas().remove(getValue());

			super.setChecked(checked);
		}

		@Override
		public String toString()
		{
			return super.getValue() +
				(getValue().getTabela() == null ? "" : " (" + getValue().getTabela() + ")");
		}
	}

	private Assunto assunto;
	private AssuntoHierarquia registro;
	private JTextField codigo;
	private JTextField nome;
	private JList colunas;
	private DefaultListModel colunasModel;
	private JButton incluir;
	private JButton localizar;
	private JButton salvar;
	private JButton excluir;
	private JButton cancelar;

	public CadHierarquia()
	{
		super("Cadastro de Hierarquias", false,
			"Define as hierarquias referentes a um assunto.");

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

		nome = new JTextField();
		nome.setPreferredSize(new Dimension(250, nome.getPreferredSize().height));

		colunas = new JList(colunasModel = new DefaultListModel());
		setupCheckList(colunas);

		JScrollPane colunasPane = new JScrollPane(colunas);
		colunasPane.setPreferredSize(new Dimension(240, 165));

		JPanel conteudo = new JPanel();
		conteudo.setLayout(new GridBagLayout());

		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.BOTH;
		c.insets.right = 4;

		/***	//// Estava mostrando NULL ao editar uma Hierarquia que havia acabado de ser inserida
		c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Código:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 1;
		c.insets.bottom = 4;
		conteudo.add(codigo, c);
		***/

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Nome:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 3;
		c.insets.bottom = 4;
		conteudo.add(nome, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Selecione os itens que fazem parte da hierarquia:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 3;
		c.insets.bottom = 4;
		conteudo.add(colunasPane, c);

		setSize(400, 300);

		getFooter().setLayout(new FlowLayout());
		getFooter().add(incluir);
		getFooter().add(localizar);
		getFooter().add(salvar);
		getFooter().add(excluir);
		getFooter().add(cancelar);
		getContent().add(conteudo);

		setSize(410, 380);

		setState(State.NONE);
		limpaCampos();

		Dao dao = Application.newDao();
		try
		{
			/***
			try
			{
				carregaColunas(dao);
				if (colunasModel.size() == 0)
				{
					throw new RuntimeException("Não há colunas disponíveis. ")
				}
			}
			catch (DaoException e1)
			{
			}
			colunasModel.clear();
			***/

			assunto = CadAssunto.selecionar(dao);
			if (assunto == null)
				throw new CancelOpenException();
			Hibernate.initialize(assunto.getHierarquias());

			for (AssuntoHierarquia hierarquia : assunto.getHierarquias())
				Hibernate.initialize(hierarquia.getColunas());
		}
		finally
		{
			dao.close();
		}
	}

	private void setupCheckList(final JList list)
	{
		list.setCellRenderer(new CheckListRenderer());
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.addMouseListener(new MouseAdapter() {
			@SuppressWarnings("unchecked")
			public void mouseClicked(MouseEvent e) {
				int index = list.locationToIndex(e.getPoint());
				if (index != -1)
				{
					CheckItem item = (CheckItem) list.getModel().getElementAt(index);
					if (item.isEnabled())
					{
						item.setChecked(!item.isChecked());
						Rectangle rect = list.getCellBounds(index, index);
						if (rect != null)
							list.repaint(rect);
					}
				}
			}
		});
	}

	public AssuntoHierarquia selecionar(Dao dao)
	{
		try
		{
			List<AssuntoHierarquia> hierarquias = assunto.getHierarquias();
			if (hierarquias.size() == 0)
			{
				Application.showMessage("Nenhum registro cadastrado.");
				return null;
			}

			String[] itens = new String[hierarquias.size()];

			for (int i = 0; i < itens.length; ++i)
				itens[i] = hierarquias.get(i).getNome();
			
			JList list = new JList(itens);

			if (JOptionPane.showConfirmDialog(null, list, "Localizar", JOptionPane.OK_CANCEL_OPTION) == 0 &&
				list.getSelectedIndex() != -1)
			{
				AssuntoHierarquia hierarquia = hierarquias.get(list.getSelectedIndex());
				return hierarquia;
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
		nome.setEnabled(state != State.NONE);
		colunas.setEnabled(state != State.NONE);

		incluir.setEnabled(state == State.NONE);
		localizar.setEnabled(state == State.NONE);
		salvar.setEnabled(state != State.NONE);
		excluir.setEnabled(state == State.UPDATING);
		cancelar.setEnabled(state != State.NONE);
	}

	private void carregaColunas(Dao dao) throws DaoException
	{
		colunasModel.clear();

		for (BancoDados bd : dao.getBancosDados())
		{
			for (Tabela tab : bd.getTabelas())
			{
				for (Coluna coluna : tab.getColunas())
				{
					ProjetoColuna projCol = new ProjetoColuna();
					projCol.setColuna(coluna);

					boolean checked = false;
					for (ProjetoColuna projCol2 : registro.getColunas())
					{
						if (projCol2.getColuna().getId().equals(projCol.getColuna().getId()))
						{
							projCol = projCol2;
							checked = true;
							break;
						}
					}

					boolean enabled = true;

					h: for (AssuntoHierarquia h : assunto.getHierarquias())
					{
						if (h == registro)
							continue;

						for (ProjetoColuna c : h.getColunas())
						{
							if (c.getColuna().getId().equals(projCol.getColuna().getId()))
							{
								enabled = false;
								break h;
							}
						}
					}

					ProjetoColunaCheck checkCol = new ProjetoColunaCheck(checked, projCol);
					checkCol.setEnabled(enabled);
					colunasModel.addElement(checkCol);
				}
			}
		}
	}

	private void incluirClick()
	{
		setState(State.INSERTING);
		limpaCampos();
		registro = new AssuntoHierarquia();
		nome.requestFocus();

		Dao dao = Application.newDao();
		try
		{
			carregaColunas(dao);
		}
		catch (DaoException e)
		{
			Application.showException(e);
		}
		finally
		{
			dao.close();
		}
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
					nome.setText(registro.getNome());

					carregaColunas(dao);

					setState(State.UPDATING);
					nome.requestFocus();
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
		if (!excluir.isEnabled())	// registro novo
		{
			for (AssuntoHierarquia ah : assunto.getHierarquias())
			{
				if (ah.getNome().equals(nome.getText()))
				{
					Application.showMessage("Uma hierarquia com este nome já existe.");
					return;
				}
			}
		}

		if (registro.getColunas().isEmpty())
		{
			Application.showMessage("É necessário a seleção de pelo menos uma coluna.");
			return;
		}

		try
		{
			registro.setNome(nome.getText());

			Dao dao = Application.newDao();
			try
			{
				if (registro.getId() == null)
				{
					registro.setAssunto(assunto);
					assunto.getHierarquias().add(registro);
				}
				dao.saveAssunto(assunto);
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
					assunto.getHierarquias().remove(registro);
					dao.saveAssunto(assunto);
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
		nome.setText("");
		colunasModel.clear();
	}
}
