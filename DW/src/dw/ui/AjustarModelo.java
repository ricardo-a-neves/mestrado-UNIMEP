package dw.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import org.hibernate.Hibernate;

import antlr.collections.impl.Vector;

import com.sun.org.apache.xalan.internal.xsltc.runtime.Hashtable;

import dw.dao.Assunto;
import dw.dao.BancoDados;
import dw.dao.ColunaModelo;
import dw.dao.Dao;
import dw.dao.DaoException;
import dw.dao.Modelo;
import dw.dao.Projeto;
import dw.dao.AssuntoHierarquia;
import dw.dao.Restricao;
import dw.dao.Tabela;
import dw.dao.TabelaModelo;


public class AjustarModelo extends Wizard
{
	
	private Projeto registro;
	private JComboBox assunto;
	private JPanel cardPanel;
	private JComboBox bancoDados;
	private int controle; //controle se está ou nao modificando, para carregar as tabelas pelo array ou pelo banco
	private JComboBox modelo;
	private JComboBox tabela;
	
	private DefaultListModel colunasModel;
	private JList colunas;
	private List<Restricao> restricoes;
	private JButton incluir;
	private JButton cancelar;
	private JButton salvar;
	private JButton fechar;
	private JButton mover;

	public AjustarModelo()
	{
		super("Ajustes na Modelagem", false,
			"Assistente para Efetuar Ajustes na Modelagem Final.");
		
		incluir = new JButton("Incluir Modificações");
		incluir.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				incluirModificacaoClick();
			}
		});

		cancelar = new JButton("Cancelar");
		cancelar.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent arg0)
				{
					cancelarClick();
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

		fechar = new JButton("Fechar");
		fechar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				fecharClick();
			}
		});
		
		controle = 1;

		cardPanel = new JPanel();
		cardPanel.setLayout(new CardLayout());

		bancoDados = new JComboBox();
		bancoDados.setPreferredSize(new Dimension(340, bancoDados.getPreferredSize().height));
		
		assunto = new JComboBox();
		assunto.setPreferredSize(bancoDados.getPreferredSize());

		modelo = new JComboBox();
		modelo.setPreferredSize(assunto.getPreferredSize());
		
		tabela = new JComboBox();
		tabela.setPreferredSize(modelo.getPreferredSize());

		colunas = new JList(colunasModel = new DefaultListModel());
		//setupCheckList(colunas);

		JScrollPane colunasPane = new JScrollPane(colunas);
		colunasPane.setPreferredSize(new Dimension(340, 155));

		JPanel moverPanel = new JPanel();
		
		mover = new JButton("Mover Coluna");
		mover.addActionListener(new ActionListener()
			{				
				@Override
				public void actionPerformed(ActionEvent arg0)
				{
					moverClick();
				}
			});
		
		moverPanel.add(mover);
		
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
		card1.add(new JLabel("Assunto:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		card1.add(assunto, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		card1.add(new JLabel("Modelo:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		card1.add(modelo, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 2;
		c.insets.bottom = 0;
		card1.add(new JLabel("Tabela:"), c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		card1.add(tabela, c);

		c.gridx = 0; ++c.gridy; c.gridwidth = 4;
		c.insets.bottom = 4;
		card1.add(colunasPane, c);
		
		cardPanel = new JPanel();
		cardPanel.setLayout(new CardLayout());
		cardPanel.add(card1, "1");
		//cardPanel.add(card2, "2"); //?

		getFooter().setLayout(new FlowLayout());
		getFooter().add(incluir);
		getFooter().add(cancelar);
		getFooter().add(salvar);
		getFooter().add(fechar);
		getContent().add(cardPanel);
		getContent().add(moverPanel);

		setSize(450, 480);

		Dao dao = Application.newDao();
		try
		{
			carregaBancosDados(dao);
			carregaAssuntos(dao);
			//carregarModelos(dao);//mirela
			//carregarTabelas(dao);//mirela
			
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
		
		assunto.setEnabled(false);
		bancoDados.setEnabled(false);
		modelo.setEnabled(false);
		tabela.setEnabled(false);
		colunas.setEnabled(false);
		incluir.setEnabled(true);
		cancelar.setEnabled(false);
		mover.setEnabled(false);
		salvar.setEnabled(false);
		
		
		bancoDados.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				//if (e.getStateChange() == ItemEvent.SELECTED)
					//bancoDadosChange();
			}
		});


		assunto.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				Assunto ass = (Assunto) assunto.getSelectedItem();
				registro.setAssunto(ass);
				
				carregarModelos(ass);
				controle = 1;
			}
		});
		
		
		modelo.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				Modelo mod = (Modelo) modelo.getSelectedItem();
				
				if (controle != 0)
					carregarTabelas(mod);
				
				getTabelaColuna(); //carrega as tabelas e colunas do modelo salvo no banco de dados para um arrayList				
			}
		});
		
		
		tabela.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				TabelaModelo tMod = (TabelaModelo) tabela.getSelectedItem();
				
				if (controle != 0)
					carregarColunas(tMod); //carregar colunas do banco
				else
					colunasModificadas(); //carregar colunas do array (com as modificações)
			}
		});
	}
	
	private void incluirModificacaoClick()
	{
		registro = new Projeto();
		registro.setData(new Date());
		registro.setHora(registro.getData());

		assunto.setSelectedItem(null);
		bancoDados.setSelectedItem(null);
		tabela.setSelectedItem(null);

		colunasModel.clear();
		
		assunto.setEnabled(true);
		bancoDados.setEnabled(true);
		modelo.setEnabled(true);
		tabela.setEnabled(true);
		colunas.setEnabled(true);
		incluir.setEnabled(false);
		cancelar.setEnabled(true);
		mover.setEnabled(true);
		salvar.setEnabled(true);
	}
	
	private void moverClick()
	{
		controle = 0;
		
		try
		{
			if (tabela.getSelectedIndex() == -1) // Nenhuma tabela selecionada
				return;
			if (colunas.getSelectedIndex() == -1) // Nenhuma coluna selecionada
				return;
			
			ColunaModelo col = (ColunaModelo) colunas.getSelectedValue();
			if (col.getDescricao().compareTo("CHAVE PRIMÁRIA") == 0)
			{
				Application.showMessage("Não é possível mover o atributo, pois se trata de uma chave");
				return;
			}
			
			TabelaModelo tab = selecionar();
			if (tab == null)
				return;
			
			moverColuna(tab, col);
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}
	
	ArrayList<ArrayList<ColunaModelo>> array;
	
	private ArrayList<ArrayList<ColunaModelo>> getTabelaColuna() //carregar tabelas e colunas do modelo
	{
		array = new ArrayList<ArrayList<ColunaModelo>>();
		
		for (int i = 0; i < tabela.getModel().getSize(); i++) //para cada uma das tabelas do modelo
		{	
			TabelaModelo tm = (TabelaModelo) tabela.getModel().getElementAt(i); //pega o objeto TabelaModelo da posição i
			
			List<ColunaModelo> cT = tm.getColunas(); //array das colunas da tabela em tm em questão
			ArrayList<ColunaModelo> colunaTabela = new ArrayList<ColunaModelo>();
			
			for (int j = 0; j < cT.size(); j++) //para cada uma das colunas do modelo
			{
				ColunaModelo cm = (ColunaModelo) cT.get(j); //pega o objeto ColunaModelo da posição j
				
				if (cm.getTabela().getNome().equals(tm.getNome())) //compara a tabela da coluna com a tabela tm
				{
					colunaTabela.add((ColunaModelo) cT.get(j)); //se for a mesma adiciona a coluna ao array
				}
			}
			
			array.add(colunaTabela); // adiciona as colunas daquela tabela
		}
		
		return array; //retorna um array de colunas
	}
	
	private int getIndexTabela(TabelaModelo t) //retorna o index da tabela, de modo a verificar cada tabela no array
	{
		ArrayList<TabelaModelo> tm = new ArrayList<TabelaModelo>();
		
		for (int i = 0; i< tabela.getModel().getSize(); i++)
			tm.add((TabelaModelo) (tabela.getModel().getElementAt(i)));
		
		return tm.indexOf(t);
	}
	
	private void moverColuna(TabelaModelo tabelaNova, ColunaModelo coluna) //tabelaNova -> tabela que receberá a coluna
	{	
		for (int i = 0; i < array.size(); i++) //para cada uma das tabelas do modelo
		{	
			for (int j = 0; j < array.get(i).size(); j++) //para cada uma das colunas do modelo
			{
				ColunaModelo c = (ColunaModelo) array.get(i).get(j);
				
				if (coluna.equals(c))
				{
					array.get(i).remove(coluna); // coluna ou c
				}				
			}
		}
		
		int index = getIndexTabela(tabelaNova);
		
		array.get(index).add(coluna);
		colunasModificadas();
	}
	
	private void colunasModificadas() //carrega as colunas para a list do array, que esta com as modificações
	{
		int index = tabela.getSelectedIndex();
		colunasModel.removeAllElements();
		
		for (int i = 0; i < array.get(index).size(); i++)
		{
			colunasModel.add(i, array.get(index).get(i));
		}
	}
	
	private TabelaModelo selecionar() //selecionar tabela a receber a coluna
	{
		try
		{
			TabelaModelo [] itens = new TabelaModelo [tabela.getModel().getSize()];
			
			for (int i =0; i<tabela.getModel().getSize();i++)
			{
				itens[i] = (TabelaModelo) tabela.getModel().getElementAt(i);
			}
			
			JList list = new JList(itens);
			
			if (JOptionPane.showConfirmDialog(null, list, "Escolha a Tabela", JOptionPane.OK_CANCEL_OPTION) == 0 &&
				list.getSelectedIndex() != -1)
			{
				return ((TabelaModelo)tabela.getModel().getElementAt(list.getSelectedIndex()));
			}
			
		}
		catch (Exception e)
		{
			Application.showException(e);			
		}
		
		return null;
	}
	
	@Override
	public void onClosed()
	{
		super.onClosed();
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
		
	@SuppressWarnings("unchecked")
	private void carregarModelos(Assunto assunto)
	{
		try
		{
			Dao dao = Application.newDao();
			modelo.removeAllItems();
			
			List<Modelo> md = dao.getModelos(assunto);
			
			for (Modelo m : md)
			{
				Hibernate.initialize(m.getAssunto().getDescricao());
				
				modelo.addItem(m);
			}
			
			modelo.setSelectedItem(null);
			
			//dao.close();
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}
	
	private void carregarTabelas(Modelo mod)
	{
		try
		{
			Dao dao = Application.newDao();
			
			tabela.removeAllItems();
			
			List<TabelaModelo> tm = (dao.getTabelasModelo(mod));
			
			for (TabelaModelo tModelo: tm)
			{
				Hibernate.initialize(tModelo.getNome());
				
				tabela.addItem(tModelo);
			}
			tabela.setSelectedItem(null);
			//dao.close();
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}
	
	private void carregarColunas(TabelaModelo tabMod)
	{		
		if (tabMod == null) return;
		
		try
		{
			colunasModel.clear();
			List <ColunaModelo> colModelo = tabMod.getColunas();
			
			for (ColunaModelo cm : colModelo)
			{
				colunasModel.addElement(cm);
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}
	
	private void salvarClick()
	{
		Modelo modelo = new Modelo();
		
		try //CRIAR NOVO MODELO
		{
			Assunto novoAssunto = new Assunto();
			novoAssunto.setDescricao((assunto.getSelectedItem()).toString() + "_MODIFICADO");
			
			Dao dao = Application.newDao();
			try
			{
				dao.saveAssunto(novoAssunto);
			}
			finally
			{
				//dao.close();
			}
			
			List<Assunto> assuntosBanco = dao.getAssuntos();
			for (Assunto a : assuntosBanco)
			{
				if (a.getDescricao().compareTo(novoAssunto.getDescricao()) == 0)
					novoAssunto = a;
			}
			
			modelo.setAssunto(novoAssunto);
			Date data = new Date();
			modelo.setData(data);//ver
			modelo.setEsquema("ESTRELA");
			modelo.setHora(data);//ver
			
			
			try
			{
				dao.saveNovoModelo(modelo);
			}
			finally
			{
				//dao.close();
			}

		
		//SALVAR TABELAS DO MODELO CRIADO
				
		List<Modelo> modelosDao = dao.getModelos(modelo.getAssunto());
		
		
		//dentre os modelos do banco, descobrir o que foi gravado agora
		for (Modelo m : modelosDao)
		{
			if ((m.getData().compareTo(modelo.getData())) == 0 && (m.getHora().compareTo(modelo.getHora())) == 0)
			{
				modelo.setId(m.getId()); //último Id inserido na tabela modelo [id do modelo criado]
			}
		}
		
		//carregando as tabelas do modelo:
		ArrayList<TabelaModelo> tabelasModelo = new ArrayList<TabelaModelo>();
		
		for (int i = 0; i < tabela.getModel().getSize(); i++)
		{
			tabelasModelo.add((TabelaModelo)tabela.getModel().getElementAt(i));
			tabelasModelo.get(i).setModelo(modelo); //set o Id do modelo criado nas tabelas
		}
		
		//salvar tabelas no banco
		
		for (TabelaModelo tm : tabelasModelo)
		{
			tm.setId(null);
			tm.setColunas(null);
			
			try
			{				
				dao.saveNovaTabelaModelo(tm);
			}
			finally
			{
				//dao.close();
			}
		}
				
		//recuperar as tabelas inseridas no banco para o modelo criado
		
		List<TabelaModelo> tm = dao.getTabelasModelo(modelo);
		
		for (TabelaModelo tModelo: tm)
		{
			Hibernate.initialize(tModelo.getNome());	
		}
		
		for (int index = 0; index < array.size(); index++)
		{
			//comparo tm com tabelasModelo, que contém as TabelaModelo do combobox
			for (int i = 0; i < array.get(index).size(); i++)
			{
				array.get(index).get(i).setTabela(tm.get(index));
			}
		}
		
		//salvar colunas no banco

		for (int index = 0; index < array.size(); index++)
		{
			for (ColunaModelo cm : array.get(index))
			{
				cm.setId(null);
				
				try
				{
					dao.saveNovaColunaModelo(cm);
				}
				finally
				{
					//dao.close();
				}
			}
		}
		
		if(Application.confirmMessage("Foi gerado um novo modelo com os dados modificados. Deseja visualizá-lo?"))
			VisualizadorModelo.visualizar(dao, novoAssunto);
		
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
		
		controle = 1; //indica que acabaram as alterações
		
		desabilitaOpcoes();
	}

	private void desabilitaOpcoes()
	{
		assunto.setEnabled(false);
		bancoDados.setEnabled(false);
		modelo.setEnabled(false);
		tabela.setEnabled(false);
		colunas.setEnabled(false);
		incluir.setEnabled(true);
		cancelar.setEnabled(false);
		mover.setEnabled(false);
		salvar.setEnabled(false);
		
		assunto.setSelectedItem(null);
		bancoDados.setSelectedItem(null);
		modelo.setSelectedItem(null);
		tabela.setSelectedItem(null);
	}
	
	private void cancelarClick()
	{
		desabilitaOpcoes();
	}
	
	private void fecharClick()
	{
		close();
	}
}
