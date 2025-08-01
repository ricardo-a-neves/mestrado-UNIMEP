package dw.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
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
import dw.dao.Expressao;
import dw.dao.FatorTempo;
import dw.dao.Projeto;
import dw.dao.ProjetoColuna;
import dw.dao.ProjetoColunaExpr;
import dw.dao.AssuntoHierarquia;
import dw.dao.ProjetoTabela;
import dw.dao.Restricao;
import dw.dao.Tabela;


public class Assistente extends Wizard
{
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
			if (!checked)
				getValue().setColunaExpr(null);

			super.setChecked(checked);
			computeNomeVisao();
		}

		@Override
		public String toString()
		{
			return super.getValue() +
				(getValue().getTabela() == null ? "" : " (" + getValue().getTabela() + ")");
		}
	}

	private int pagina = 0;
	private Projeto registro;
	private JComboBox assunto;
	private JTextField nomeVisao;
	private JTextArea consulta;
	private JPanel cardPanel;
	private JComboBox hierarquia;
	private DefaultListModel fatoresTempoModel;
	private JList fatoresTempo;
	private JComboBox bancoDados;
	private DefaultListModel tabelasModel;
	private JList tabelas;
	private DefaultListModel colunasModel;
	private JList colunas;
	private List<Restricao> restricoes;
	private JButton incluir;
	private JButton localizar;
	private JButton voltar;
	private JButton avancar;
	private JButton concluir;
	private JButton fechar;

	public Assistente()
	{
		super("Assistente para Geração do Modelo Dimensional", false,
			"Assistente para Geração do Modelo Dimensional.");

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

		voltar = new JButton("< Voltar");
		voltar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				voltarClick();
			}
		});

		avancar = new JButton("Avancar >");
		avancar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				avancarClick();
			}
		});

		concluir = new JButton("Concluir");
		concluir.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				avancarClick();
			}
		});

		fechar = new JButton("Fechar");
		fechar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				fecharClick();
			}
		});

		assunto = new JComboBox();
		assunto.setPreferredSize(new Dimension(340, assunto.getPreferredSize().height));

		nomeVisao = new JTextField();
		nomeVisao.setPreferredSize(new Dimension(300, nomeVisao.getPreferredSize().height));
		nomeVisao.setEditable(false);

		consulta = new JTextArea();
		consulta.setLineWrap(true);

		JScrollPane consultaPane = new JScrollPane(consulta);
		consultaPane.setPreferredSize(new Dimension(300, 60));

		cardPanel = new JPanel();
		cardPanel.setLayout(new CardLayout());

		hierarquia = new JComboBox();
		hierarquia.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				computeNomeVisao();
			}
		});

		fatoresTempo = new JList(fatoresTempoModel = new DefaultListModel());
		setupCheckList(fatoresTempo);

		JScrollPane fatoresTempoPane = new JScrollPane(fatoresTempo);

		bancoDados = new JComboBox();
		bancoDados.setPreferredSize(assunto.getPreferredSize());

		tabelas = new JList(tabelasModel = new DefaultListModel());
		setupCheckList(tabelas);

		JScrollPane tabelasPane = new JScrollPane(tabelas);
		tabelasPane.setPreferredSize(new Dimension(340, 155));

		colunas = new JList(colunasModel = new DefaultListModel());
		setupCheckList(colunas);

		JScrollPane colunasPane = new JScrollPane(colunas);

		JPanel exprFuncPanel = new JPanel();

		JButton funcoes = new JButton("Funções");
		funcoes.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				funcoesClick();
			}
		});

		JButton expressoes = new JButton("Expressões");
		expressoes.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				expressoesClick();
			}
		});

		exprFuncPanel.add(funcoes);
		///exprFuncPanel.add(expressoes);

		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.BOTH;
		c.insets.right = 4;

		JPanel card1 = new JPanel();
		card1.setLayout(new GridBagLayout());

		c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
		c.insets.bottom = 0;
		card1.add(new JLabel("Banco de Dados:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		card1.add(bancoDados, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		card1.add(new JLabel("Tabelas:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		card1.add(tabelasPane, c);

		JButton incluirFatoresTempo = new JButton("Incluir");

		JPanel card2a = new JPanel();
		card2a.setLayout(new BorderLayout());
		card2a.add(new JLabel("Hierarquia:"), BorderLayout.NORTH);
		card2a.add(hierarquia, BorderLayout.CENTER);

		JPanel card2b = new JPanel();
		card2b.setLayout(new BorderLayout());
		card2b.add(new JLabel("Fatores Tempo:"), BorderLayout.NORTH);
		card2b.add(fatoresTempoPane, BorderLayout.CENTER);
		card2b.add(incluirFatoresTempo, BorderLayout.SOUTH);
		card2b.setPreferredSize(new Dimension(100, 175));

		JPanel card2 = new JPanel(new BorderLayout());
		card2.add(card2a, BorderLayout.NORTH);
		card2.add(card2b, BorderLayout.CENTER);

		JPanel card3 = new JPanel();
		card3.setLayout(new BorderLayout());
		card3.add(colunasPane, BorderLayout.CENTER);
		card3.add(exprFuncPanel, BorderLayout.SOUTH);

		cardPanel = new JPanel();
		cardPanel.setLayout(new CardLayout());
		cardPanel.add(card1, "1");
		cardPanel.add(card2, "2");
		cardPanel.add(card3, "3");

		JPanel conteudo = new JPanel();
		conteudo.setLayout(new GridBagLayout());

		c.gridx = 0; c.gridy = 0; c.gridwidth = 4;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Assunto:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 3;
		c.insets.bottom = 4;
		conteudo.add(assunto, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Nome Visão:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 3;
		c.insets.bottom = 4;
		conteudo.add(nomeVisao, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		conteudo.add(new JLabel("Consulta:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		conteudo.add(consultaPane, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		conteudo.add(cardPanel, c);

		getFooter().setLayout(new FlowLayout());
		getFooter().add(incluir);
		getFooter().add(localizar);
		getFooter().add(voltar);
		getFooter().add(avancar);
		getFooter().add(concluir);
		getFooter().add(fechar);
		getContent().add(conteudo);

		setSize(450, 480);

		Dao dao = Application.newDao();
		try
		{
			carregaBancosDados(dao);
			carregaFatoresTempo(dao);
			carregaAssuntos(dao);

			try
			{
				restricoes = dao.getRestricoes();
				Hibernate.initialize(restricoes);
			}
			catch (DaoException e)
			{
				Application.showException(e);
			}
		}
		finally
		{
			dao.close();
		}

		exibePagina(0);

		bancoDados.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				if (e.getStateChange() == ItemEvent.SELECTED)
					bancoDadosChange();
			}
		});

		incluirFatoresTempo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				incluirFatoresTempoClick();
			}
		});

		assunto.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				Assunto ass = (Assunto) assunto.getSelectedItem();
				registro.setAssunto(ass);

				hierarquia.removeAllItems();
				hierarquia.addItem(null);

				if (ass != null)
				{
					for (AssuntoHierarquia h : ass.getHierarquias())
						hierarquia.addItem(h);
				}

				hierarquia.setSelectedItem(null);
			}
		});
	}

	@Override
	public void onClosed()
	{
		///dao.close();
		super.onClosed();
	}

	public static Projeto selecionar(Dao dao)
	{
		try
		{
			Assunto assunto = selecionarAssunto(dao, false);
			if (assunto == null)
				return null;

			List<Projeto> projetos = dao.getProjetosPorAssunto(assunto);
			if (projetos.size() == 0)
			{
				Application.showMessage("Nenhum registro cadastrado.");
				return null;
			}

			String[] itens = new String[projetos.size()];

			for (int i = 0; i < itens.length; ++i)
			{
				itens[i] = projetos.get(i).getRequisito().replaceAll("\n", "... ");
				itens[i] = itens[i].substring(0, Math.min(100, itens[i].length()));
			}

			JList list = new JList(itens);

			if (JOptionPane.showConfirmDialog(null, list, "Localizar", JOptionPane.OK_CANCEL_OPTION) == 0 &&
				list.getSelectedIndex() != -1)
			{
				Projeto projeto = projetos.get(list.getSelectedIndex());
				return projeto;
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}

		return null;
	}

	public static Assunto selecionarAssunto(Dao dao, boolean geral)
	{
		try
		{
			List<Assunto> assuntos = dao.getAssuntos();
			if (!geral && assuntos.size() == 0)
			{
				Application.showMessage("Nenhum registro cadastrado.");
				return null;
			}

			String[] itens = new String[assuntos.size() + (geral ? 1 : 0)];
			int i = 0;

			if (geral)
				itens[i++] = "Geral";

			for (; i < itens.length; ++i)
				itens[i] = assuntos.get(i - (geral ? 1 : 0)).getDescricao();
			
			JList list = new JList(itens);

			if (JOptionPane.showConfirmDialog(null, list, "Localizar", JOptionPane.OK_CANCEL_OPTION) == 0 &&
				list.getSelectedIndex() != -1)
			{
				i = list.getSelectedIndex();

				if (geral && i == 0)
					return new Assunto();
				else if (geral)
					--i;

				return assuntos.get(i);
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}

		return null;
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

	private void carregaAssuntos(Dao dao)
	{
		try
		{
			ItemListener listeners[] = assunto.getItemListeners();
			for (ItemListener listener : listeners)
				assunto.removeItemListener(listener);
			assunto.removeAllItems();

			List<Assunto> assuntos = dao.getAssuntos();
			for (Assunto ass : assuntos)
			{
				for (AssuntoHierarquia h : ass.getHierarquias())
					Hibernate.initialize(h.getColunas());

				assunto.addItem(ass);
			}

			assunto.setSelectedItem(null);

			for (ItemListener listener : listeners)
				assunto.addItemListener(listener);
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private void carregaBancosDados(Dao dao)
	{
		try
		{
			bancoDados.removeAllItems();

			List<BancoDados> bds = dao.getBancosDados();
			for (BancoDados bd : bds)
			{
				Hibernate.initialize(bd.getTabelas());
				for (Tabela t : bd.getTabelas())
					Hibernate.initialize(t.getColunas());

				bancoDados.addItem(bd);
			}

			bancoDados.setSelectedItem(null);
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private void carregaFatoresTempo(Dao dao)
	{
		try
		{
			fatoresTempoModel.clear();

			List<FatorTempo> fatoresTempo = dao.getFatoresTempo();
			for (FatorTempo ft : fatoresTempo)
			{
				fatoresTempoModel.addElement(new CheckItem<FatorTempo>(false, ft) {
					@Override
					public void setChecked(boolean checked)
					{
						if (checked)
						{
							for (int i = 0; i < fatoresTempoModel.getSize(); ++i)
							{
								@SuppressWarnings("unchecked")
								CheckItem<FatorTempo> ft2 = (CheckItem<FatorTempo>)
									fatoresTempoModel.get(i);
								if (ft2.isChecked())
									ft2.setChecked(false);
							}
						}

						super.setChecked(checked);
						computeNomeVisao();
						Assistente.this.fatoresTempo.repaint();
					}
				});
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	@SuppressWarnings("unchecked")
	private void exibePagina(int pagina)
	{
		switch (pagina)
		{
			case 0:
				assunto.setEnabled(false);
				nomeVisao.setEnabled(false);
				consulta.setEnabled(false);
				bancoDados.setEnabled(false);
				tabelas.setEnabled(false);
				incluir.setEnabled(true);
				localizar.setEnabled(true);
				voltar.setEnabled(false);
				avancar.setEnabled(false);
				concluir.setEnabled(false);
				break;

			case 1:
				assunto.setEnabled(true);
				nomeVisao.setEnabled(true);
				consulta.setEnabled(true);
				bancoDados.setEnabled(true);
				tabelas.setEnabled(true);
				incluir.setEnabled(false);
				localizar.setEnabled(false);
				voltar.setEnabled(false);
				avancar.setEnabled(true);
				concluir.setEnabled(false);
				break;

			case 2:
				try
				{
					if (this.pagina == 1)
					{
						if (!verificaRelacoes())
							return;

						registro.setAssunto((Assunto) assunto.getSelectedItem());
					}
					assunto.setEnabled(false);
					voltar.setEnabled(true);
					avancar.setEnabled(true);
					concluir.setEnabled(false);
				}
				catch (Exception e)
				{
					Application.showException(e);
					return;
				}
				break;

			case 3:
				avancar.setEnabled(false);
				concluir.setEnabled(true);
				break;

			case 4:
				try
				{
					registro.setNomeVisao(nomeVisao.getText());
					registro.setRequisito(consulta.getText());
					registro.setHierarquia((AssuntoHierarquia) hierarquia.getSelectedItem());
					registro.setBancoDados((BancoDados) bancoDados.getSelectedItem());
					registro.getFatoresTempo().clear();
					registro.getColunas().clear();

					Enumeration<CheckItem<FatorTempo>> ftEnum =
						(Enumeration<CheckItem<FatorTempo>>) fatoresTempoModel.elements();

					while (ftEnum.hasMoreElements())
					{
						CheckItem<FatorTempo> ft = ftEnum.nextElement();

						if (ft.isChecked())
							registro.getFatoresTempo().add(ft.getValue());
					}

					Enumeration<CheckItem<ProjetoColuna>> colEnum =
						(Enumeration<CheckItem<ProjetoColuna>>) colunasModel.elements();

					while (colEnum.hasMoreElements())
					{
						CheckItem<ProjetoColuna> coluna = colEnum.nextElement();
						if (coluna.isChecked())
						{
							ProjetoColuna projetoColuna = coluna.getValue();	// new ProjetoColuna();
							//projetoColuna.setColuna(coluna.getValue());

							projetoColuna.setProjeto(registro);
							projetoColuna.setAssunto(null);

							registro.getColunas().add(projetoColuna);
						}
					}

					Dao dao = Application.newDao();
					try
					{
						dao.saveProjeto(registro);
						dao.saveAssunto(registro.getAssunto());
					}
					finally
					{
						dao.close();
					}

					exibePagina(0);
				}
				catch (Exception e)
				{
					Application.showException(e);
				}
				return;
		}

		this.pagina = pagina;
		((CardLayout) cardPanel.getLayout()).show(cardPanel, String.valueOf(Math.max(1, pagina)));
	}

	private boolean verificaRelacoes() throws DaoException
	{
		return true;
	}

	private void bancoDadosChange()
	{
		BancoDados bd = (BancoDados) bancoDados.getSelectedItem();

		tabelasModel.clear();
		colunasModel.clear();

		for (Tabela tabela : bd.getTabelas())
		{
			boolean selected = false;

			tabelasModel.addElement(new CheckItem<Tabela>(selected, tabela) {
				public void setChecked(boolean checked)
				{
					super.setChecked(checked);
					tabelaCheck(this);
				}

				public String toString()
				{
					String s = super.toString();

					ProjetoTabela projTab = registro.getTabelas().get(getValue());

					if (projTab != null && projTab.getColuna() != null)
					{
						s += " (" + projTab.getColuna().getTabela() + "." +
							projTab.getColuna() + ")";
					}

					return s;
				}
			});
		}

		avancar.setEnabled(true);
	}

	private void tabelaCheck(CheckItem<Tabela> tabela)
	{
		if (tabela.isChecked())
		{
			try
			{
				addProjetoTabela(tabela.getValue());
			}
			catch (RuntimeException e)
			{
				tabela.setChecked(false);

				if (e.getMessage() != null)
				{
					JOptionPane.showMessageDialog(null, e.getMessage(), "Erro",
						JOptionPane.ERROR_MESSAGE);
				}
			}

			for (Coluna coluna : tabela.getValue().getColunas())
			{
				ProjetoColuna projCol = new ProjetoColuna();
				projCol.setColuna(coluna);

				boolean enabled = true;

				h: for (AssuntoHierarquia h : registro.getAssunto().getHierarquias())
				{
					for (ProjetoColuna c : h.getColunas())
					{
						if (c.getColuna().getId().equals(projCol.getColuna().getId()))
						{
							enabled = false;
							break h;
						}
					}
				}

				ProjetoColunaCheck colunaCheck = new ProjetoColunaCheck(false, projCol);
				colunaCheck.setEnabled(enabled);
				colunasModel.addElement(colunaCheck);
			}
		}
		else
			removeProjetoTabela(tabela.getValue());

		computeNomeVisao();

		tabelas.repaint();
	}

	private void collectRestricoes(Tabela tabela, HashSet<Tabela> tabelas)
	{
		for (Restricao restr : restricoes)
		{
			if (restr.getTipo().equals("FK") &&
				restr.getColuna2().getTabela() == tabela)
			{
				if (!tabelas.contains(restr.getColuna1().getTabela()))
				{
					tabelas.add(restr.getColuna1().getTabela());
					collectRestricoes(restr.getColuna1().getTabela(), tabelas);
				}
			}
		}
	}

	private void addProjetoTabela(Tabela tabela)
	{
		if (registro.getTabelas().containsKey(tabela))
			return;

		ProjetoTabela projTab = new ProjetoTabela();
		projTab.setProjeto(registro);
		projTab.setTabela(tabela);

		if (!registro.getTabelas().isEmpty())
		{
			HashSet<Tabela> tabelas = new HashSet<Tabela>();
			collectRestricoes(tabela, tabelas);

			boolean found = false;

			for (Tabela tab : tabelas)
			{
				if ((found = registro.getTabelas().containsKey(tab)))
					break;
			}

			if (!found)
			{
				throw new RuntimeException("Tabela " + tabela +
					" não possui relacionamento com as tabelas atualmente selecionadas.");	
			}

			ArrayList<Restricao> selRestr = new ArrayList<Restricao>();

			for (Restricao restr : restricoes)
			{
				if (restr.getTipo().equals("FK") &&
					restr.getColuna2().getTabela() == tabela)
				{
					if (tabelas.contains(restr.getColuna1().getTabela()))
						selRestr.add(restr);
				}
			}

			if (selRestr.size() == 1)
				projTab.setColuna(selRestr.get(0).getColuna1());
			else if (selRestr.size() > 1)
			{
				String[] itens = new String[selRestr.size()];

				for (int i = 0; i < itens.length; ++i)
				{
					itens[i] = selRestr.get(i).getColuna1().getTabela() +
						"." + selRestr.get(i).getColuna1();
				}

				JList list = new JList(itens);

				if (JOptionPane.showConfirmDialog(null, list,
						"Relação para a tabela " + tabela,
						JOptionPane.OK_CANCEL_OPTION) == 0 &&
					 list.getSelectedIndex() != -1)
				{
					projTab.setColuna(selRestr.get(list.getSelectedIndex()).getColuna1());
				}
				else
					throw new RuntimeException();
			}
		}

		if (projTab.getColuna() != null)
			addProjetoTabela(projTab.getColuna().getTabela());

		registro.getTabelas().put(projTab.getTabela(), projTab);
	}

	@SuppressWarnings("unchecked")
	private void removeProjetoTabela(Tabela tabela)
	{
		if (registro.getTabelas().get(tabela) == null)
			return;

		registro.getTabelas().remove(tabela);

		for (int i = 0; i < tabelasModel.size(); ++i)
		{
			CheckItem<Tabela> tab = ((CheckItem<Tabela>) tabelasModel.get(i));

			if (tab.getValue() == tabela)
			{
				tab.setChecked(false);
				break;
			}
		}

		for (int i = colunasModel.getSize() - 1; i >= 0; --i)
		{
			if (((CheckItem<ProjetoColuna>) colunasModel.get(i)).
					getValue().getColuna().getTabela() == tabela)
			{
				colunasModel.remove(i);
			}
		}

		Iterator<ProjetoTabela> projTabIter = registro.getTabelas().values().iterator();

		while (projTabIter.hasNext())
		{
			ProjetoTabela projTab = projTabIter.next();

			if (projTab.getColuna() != null && projTab.getColuna().getTabela() == tabela)
			{
				removeProjetoTabela(projTab.getTabela());
				projTabIter = registro.getTabelas().values().iterator();
			}
		}
	}

	@SuppressWarnings("unchecked")
	private void funcoesClick()
	{
		Vector<CheckItem<ProjetoColuna>> colunas = new Vector<CheckItem<ProjetoColuna>>();

		Enumeration<CheckItem<ProjetoColuna>> colEnum =
			(Enumeration<CheckItem<ProjetoColuna>>) colunasModel.elements();

		while (colEnum.hasMoreElements())
		{
			CheckItem<ProjetoColuna> coluna = colEnum.nextElement();
			if (!coluna.isChecked())
			{
				CheckItem<ProjetoColuna> projetoColuna = coluna;
				colunas.add(projetoColuna);
			}
		}

		String descricao = JOptionPane.showInputDialog(null, "Descrição:");
		if (descricao == null || descricao.length() == 0)
			return;

		JList list = new JList(colunas);
		JScrollPane listPane = new JScrollPane(list);
		listPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 600));

		if (JOptionPane.showConfirmDialog(null, listPane, "Selecione a coluna", JOptionPane.OK_CANCEL_OPTION) != 0 ||
			list.getSelectedIndex() == -1)
		{
			return;
		}

		Dao dao = Application.newDao();
		try
		{
			Expressao expr = CadExpressao.selecionar(dao, "Selecione a função");
			if (expr == null)
				return;

			CheckItem<ProjetoColuna> coluna = colunas.get(list.getSelectedIndex());

			coluna.setChecked(true);
			coluna.getValue().setColunaExpr(new ProjetoColunaExpr());
			coluna.getValue().getColunaExpr().setDescricao(descricao);
			coluna.getValue().getColunaExpr().setExpressao(expr);

			this.colunas.repaint();
		}
		finally
		{
			dao.close();
		}
	}

	private void expressoesClick()
	{
	}

	private void incluirFatoresTempoClick()
	{
		JDialog dialog = new JDialog();
		dialog.add(new CadFatorTempo());
		dialog.setModal(true);
		dialog.setResizable(false);
		dialog.setSize(410, 180);
		dialog.setVisible(true);

		Dao dao = Application.newDao();
		try
		{
			carregaFatoresTempo(dao);
		}
		finally
		{
			dao.close();
		}
	}

	private void incluirClick()
	{
		registro = new Projeto();
		registro.setData(new Date());
		registro.setHora(registro.getData());

		exibePagina(1);

		assunto.setSelectedItem(null);
		nomeVisao.setText("");
		consulta.setText("");
		bancoDados.setSelectedItem(null);

		tabelasModel.clear();
		colunasModel.clear();

		Dao dao = Application.newDao();
		try
		{
			carregaFatoresTempo(dao);
		}
		finally
		{
			dao.close();
		}
	}

	@SuppressWarnings("unchecked")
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
					carregaAssuntos(dao);
					carregaBancosDados(dao);
					carregaFatoresTempo(dao);

					assunto.setSelectedItem(registro.getAssunto());
					nomeVisao.setText(registro.getNomeVisao());
					consulta.setText(registro.getRequisito());
					bancoDados.setSelectedItem(registro.getBancoDados());

					tabelasModel.clear();
					colunasModel.clear();

					if (registro.getBancoDados() == null)
						return;

					Enumeration<CheckItem<FatorTempo>> ftEnum =
						(Enumeration<CheckItem<FatorTempo>>) fatoresTempoModel.elements();

					while (ftEnum.hasMoreElements())
						ftEnum.nextElement().setChecked(false);

					for (FatorTempo ft : registro.getFatoresTempo())
					{
						ftEnum = (Enumeration<CheckItem<FatorTempo>>) fatoresTempoModel.elements();

						while (ftEnum.hasMoreElements())
						{
							CheckItem<FatorTempo> ft2 = ftEnum.nextElement();

							if (ft2.getValue() == ft)
								ft2.setChecked(true);
						}
					}

					for (Tabela tabela : registro.getBancoDados().getTabelas())
					{
						boolean selected = false;

						for (ProjetoColuna projCol : registro.getColunas())
						{
							if (projCol.getColuna().getTabela() == tabela)
							{
								selected = true;
								break;
							}
						}

						tabelasModel.addElement(new CheckItem<Tabela>(selected, tabela) {
							public void setChecked(boolean checked)
							{
								super.setChecked(checked);
								tabelaCheck(this);
							}

							public String toString()
							{
								String s = super.toString();

								ProjetoTabela projTab = registro.getTabelas().get(getValue());

								if (projTab != null && projTab.getColuna() != null)
								{
									s += " (" + projTab.getColuna().getTabela() + "." +
										projTab.getColuna() + ")";
								}

								return s;
							}
						});

						if (selected)
						{
							for (Coluna coluna : tabela.getColunas())
							{
								selected = false;
								Tabela tab = null;
								ProjetoColunaExpr expr = null;

								for (ProjetoColuna projCol : registro.getColunas())
								{
									if (projCol.getColuna() == coluna)
									{
										selected = true;
										tab = projCol.getTabela();
										expr = projCol.getColunaExpr();
										break;
									}
								}

								ProjetoColuna projCol2 = new ProjetoColuna();
								projCol2.setColuna(coluna);
								projCol2.setTabela(tab);

								if (expr != null)
								{
									projCol2.setColunaExpr(new ProjetoColunaExpr());
									projCol2.getColunaExpr().setDescricao(expr.getDescricao());
									projCol2.getColunaExpr().setExpressao(expr.getExpressao());
								}

								boolean enabled = true;

								h: for (AssuntoHierarquia h : registro.getAssunto().getHierarquias())
								{
									for (ProjetoColuna c : h.getColunas())
									{
										if (c.getColuna().getId().equals(projCol2.getColuna().getId()))
										{
											enabled = false;
											break h;
										}
									}
								}

								ProjetoColunaCheck colunaCheck =
									new ProjetoColunaCheck(selected, projCol2);
								colunaCheck.setEnabled(enabled);
								colunasModel.addElement(colunaCheck);
							}
						}
					}

					Hibernate.initialize(registro.getTabelas());

					if (registro.getAssunto() != null)
					{
						for (AssuntoHierarquia h : registro.getAssunto().getHierarquias())
							Hibernate.initialize(h.getColunas());
					}

					restricoes = dao.getRestricoes();
					Hibernate.initialize(restricoes);

					nomeVisao.setText(registro.getNomeVisao());

					hierarquia.setSelectedItem(registro.getHierarquia());

					exibePagina(1);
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

	private void voltarClick()
	{
		exibePagina(pagina - 1);
	}

	private void avancarClick()
	{
		exibePagina(pagina + 1);
	}

	private void fecharClick()
	{
		close();
	}

	private void computeNomeVisao()
	{
		String s = "";

		@SuppressWarnings("unchecked") Enumeration<CheckItem<FatorTempo>> ftEnum =
			(Enumeration<CheckItem<FatorTempo>>) fatoresTempoModel.elements();

		while (ftEnum.hasMoreElements())
		{
			CheckItem<FatorTempo> ft = ftEnum.nextElement();

			if (ft.isChecked())
			{
				if (s.isEmpty())
					s += "Tempo(";
				else
					s += ", ";

				s += ft.getValue().getDescricao();
			}
		}

		if (!s.isEmpty())
			s += ")";

		for (int i = 0; i < tabelasModel.getSize(); ++i)
		{
			@SuppressWarnings("unchecked") CheckItem<Tabela> tabela =
				(CheckItem<Tabela>) tabelasModel.get(i);
			if (!tabela.isChecked())
				continue;

			@SuppressWarnings("unchecked") Enumeration<CheckItem<ProjetoColuna>> colEnum =
				(Enumeration<CheckItem<ProjetoColuna>>) colunasModel.elements();
			boolean first = true;

			while (colEnum.hasMoreElements())
			{
				CheckItem<ProjetoColuna> coluna = colEnum.nextElement();
				ProjetoColuna projetoColuna = coluna.getValue();

				if (coluna.isChecked() &&
					projetoColuna.getColuna().getTabela().getId().equals(
						tabela.getValue().getId()))
				{
					if (first)
					{
						first = false;

						if (!s.isEmpty())
							s += " ";

						s += tabela.getValue().getNome() + "(";
					}
					else
						s += ",";

					s += projetoColuna.getColuna().getNome();
				}
			}

			if (!first)
				s += ")";
		}

		if (hierarquia.getSelectedItem() != null)
			s += " " + hierarquia.getSelectedItem();

		nomeVisao.setText(s);
	}
}
