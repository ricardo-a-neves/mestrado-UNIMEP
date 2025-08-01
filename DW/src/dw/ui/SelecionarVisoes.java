package dw.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import javax.swing.DefaultCellEditor;
import javax.swing.GroupLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.GroupLayout.Alignment;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;

import org.hibernate.Hibernate;

import dw.dao.Assunto;
import dw.dao.BancoDados;
import dw.dao.Dao;
import dw.dao.DaoException;
import dw.dao.Projeto;
import dw.dao.ProjetoColuna;
import dw.dao.ProjetoTabela;
import dw.dao.Restricao;
import dw.dao.Tabela;


public class SelecionarVisoes extends Wizard
{
	private static class Periodicidade
	{
		int dias;
		String descricao;

		Periodicidade(int dias, String descricao)
		{
			this.dias = dias;
			this.descricao = descricao;
		}

		@Override
		public String toString()
		{
			return descricao;
		}
	}

	private static class Dimensao
	{
		String nome;
		int tuplas;
		int largura;
		double tamanho;
		String tipo;
		BancoDados bancoDados;
	}

	private static final int COL_TABELA_NOME = 0;
	private static final int COL_TABELA_TUPLAS = 1;
	private static final int COL_TABELA_TAMANHO = 2;
	private static final int COL_TABELA_COUNT = 3;
	private static final int COL_VISAO_NOME = 0;
	private static final int COL_VISAO_TAMANHO = 1;
	private static final int COL_VISAO_FREQ = 2;
	private static final int COL_VISAO_PERIODICIDADE = 3;
	private static final int COL_VISAO_BENEFICIO_TAMANHO = 4;
	private static final int COL_VISAO_BENEFICIO_FREQ = 5;
	private static final int COL_VISAO_BENEFICIO_TROCA = 6;
	private static final int COL_VISAO_CUSTO = 7;
	private static final int COL_VISAO_COUNT = 8;
	private static final int COL_VISAO_SEL_NOME = 0;
	private static final int COL_VISAO_SEL_TAMANHO = 1;
	private static final int COL_VISAO_SEL_BENEFICIO_TROCA = 2;
	private static final int COL_VISAO_SEL_BENEFICIO_FREQ = 3;
	private static final int COL_VISAO_SEL_BENEFICIO_TAMANHO = 4;
	private static final int COL_VISAO_SEL_CHECK = 5;
	private static final int COL_VISAO_SEL_COUNT = 6;
	private static final Periodicidade[] PERIODICIDADES = {
		new Periodicidade(1, "Diário"),
		new Periodicidade(7, "Semanal"),
		new Periodicidade(30, "Mensal"),
		new Periodicidade(30 * 3, "Trimestral"),
		new Periodicidade(30 * 6, "Semestral"),
		new Periodicidade(30 * 365, "Anual")
	};
	private int pagina = 0;
	private JButton voltar;
	private JButton avancar;
	private JPanel cardPanel;
	private JComboBox assunto;
	private DefaultTableModel tabelasModel;
	private JTable tabelas;
	private JScrollPane tabelasPane;
	private JTextField txtTuplasFato;
	private JTextField percentagemCrescimento;
	private JButton recalcPercentagemCrescimento;
	private JTextField txtDisponivel;
	private JTextField txtBytesPorPagina;
	private JTextField txtBytesPorTuplaTempo;
	private JCheckBox chkEliminarVisoesFilhas;
	private JTextField txtBeneficioFrequencia;
	private JTextField txtBeneficioCusto;
	private Object[][] visoesModel;
	private JTable visoes;
	private JScrollPane visoesPane;
	private JButton visoesCalcular;
	private JTable visoesSel;
	private JScrollPane visoesSelPane;
	private DefaultTableModel visoesSelModel;
	private JLabel lblDisponivel2;
	private JLabel lblEspacoUsado;
	private List<Projeto> projetos;
	private List<Restricao> restricoes;
	private ArrayList<Dimensao> dimensoes;
	private Dimensao fato;
	private int espacoFatoDimensoes;
	private int espacoVisoes = 0;
	private ArrayList<Integer> vsInicial = new ArrayList<Integer>();
	private ArrayList<Integer> vsFinal = new ArrayList<Integer>();
	private ArrayList<Integer> vcInicial = new ArrayList<Integer>();
	private ArrayList<Integer> vt = new ArrayList<Integer>();
	private ArrayList<Integer> vc = new ArrayList<Integer>();
	private ArrayList<Integer> vElimIgual = new ArrayList<Integer>();
	private ArrayList<Integer> vElimFilha = new ArrayList<Integer>();
	private String nomeProjeto;
	private ArrayList<Object[]> previewVisoes;
	private double percRecalculed = 1.0;

	public SelecionarVisoes()
	{
		super("Seleção das Visões", false, "Estimativa da Seleção das Visões");

		setSize(600, 500);

		voltar = new JButton("< Voltar");
		voltar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				exibePagina(pagina - 1);
			}
		});

		avancar = new JButton("Avancar >");
		avancar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				exibePagina(pagina + 1);
			}
		});

		cardPanel = new JPanel();
		cardPanel.setLayout(new CardLayout());

		JLabel lblAssunto = new JLabel("Assunto:");
		assunto = new JComboBox();
		assunto.setMaximumSize(new Dimension(Integer.MAX_VALUE, assunto.getPreferredSize().height));

		tabelas = new JTable() {
			@Override
			public TableCellRenderer getCellRenderer(final int row, int column)
			{
				if (column == COL_TABELA_TAMANHO)
				{
					return new DefaultTableCellRenderer() {
						@Override
						public String getText()
						{
							NumberFormat formatter = NumberFormat.getInstance();
							formatter.setMaximumFractionDigits(2);
							return formatter.format(
								(Double) tabelasModel.getValueAt(row, COL_TABELA_TAMANHO));
						}
					};
				}

				DefaultTableCellRenderer cell =
					((DefaultTableCellRenderer) super.getCellRenderer(row, column));
				return cell;
			}
		};
		tabelas.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

		tabelasPane = new JScrollPane(tabelas);

		try
		{
			Dao dao = Application.newDao();
			try
			{
				List<Assunto> assuntos = dao.getAssuntos();
				for (Assunto ass : assuntos)
					assunto.addItem(ass);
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

		assunto.setSelectedItem(null);

		JLabel lblTuplasFato = new JLabel("Entre com o número de tuplas para a primeira carga da tabela fato:");
		txtTuplasFato = new JTextField();
		txtTuplasFato.setMaximumSize(new Dimension(50, txtTuplasFato.getPreferredSize().height));

		JLabel lblPercentagemCrescimento = new JLabel("Percentagem de crescimento:");
		percentagemCrescimento = new JTextField();
		percentagemCrescimento.setMaximumSize(new Dimension(50, percentagemCrescimento.getPreferredSize().height));

		recalcPercentagemCrescimento = new JButton("Recalcular");

		JLabel lblDisponivel = new JLabel("Entre com o espaço (em MB) disponível para o projeto:");
		txtDisponivel = new JTextField();
		txtDisponivel.setMaximumSize(new Dimension(50, txtDisponivel.getPreferredSize().height));

		JLabel lblBytesPorPagina = new JLabel("Entre com o número de bytes por página (bloco):");
		txtBytesPorPagina = new JTextField("4096");
		txtBytesPorPagina.setMaximumSize(new Dimension(50, txtBytesPorPagina.getPreferredSize().height));

		JLabel lblBytesPorTuplaTempo = new JLabel("Tamanho em bytes de 1 tupla da dimensão tempo:");
		txtBytesPorTuplaTempo = new JTextField("100");
		txtBytesPorTuplaTempo.setMaximumSize(new Dimension(50, txtBytesPorTuplaTempo.getPreferredSize().height));

		chkEliminarVisoesFilhas = new JCheckBox("Eliminar Visões Filhas?");

		JLabel lblBeneficioFrequencia = new JLabel("Benefício por Frequência de Uso:");
		txtBeneficioFrequencia = new JTextField("0.5");
		txtBeneficioFrequencia.setMaximumSize(new Dimension(50, txtBeneficioFrequencia.getPreferredSize().height));

		JLabel lblBeneficioCusto = new JLabel("Benefício por Custo de Materialização:");
		txtBeneficioCusto = new JTextField("0.5");
		txtBeneficioCusto.setMaximumSize(new Dimension(50, txtBeneficioCusto.getPreferredSize().height));

		visoes = new JTable() {
			public TableCellEditor getCellEditor(int row, int column)
			{
				row = convertRowIndexToModel(row);
				column = convertColumnIndexToModel(column);

				if (column == COL_VISAO_PERIODICIDADE)
				{
					Object o = visoesModel[row][column];
					return new DefaultCellEditor((JComboBox) o);
				}
				else
					return super.getCellEditor(row, column);
			}
		};
		visoes.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

		visoesPane = new JScrollPane(visoes);

		visoesCalcular = new JButton("Calcular Estimativa de Tamanho");
		visoesCalcular.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				///updateVisoes((Assunto) assunto.getSelectedItem(), true);
				recalcVisoes((Assunto) assunto.getSelectedItem(), false);
			}
		});

		visoesSel = new JTable() /*{
			public TableCellEditor getCellEditor(int row, int column)
			{
				row = convertRowIndexToModel(row);
				column = convertColumnIndexToModel(column);

				if (column == COL_VISAO_PERIODICIDADE)
				{
					Object o = visoesModel[row][column];
					return new DefaultCellEditor((JComboBox) o);
				}
				else
					return super.getCellEditor(row, column);
			}
		}*/;
		visoesSel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

		visoesSelPane = new JScrollPane(visoesSel);

		lblDisponivel2 = new JLabel();
		lblEspacoUsado = new JLabel();

		txtDisponivel = new JTextField();
		txtDisponivel.setMaximumSize(new Dimension(50, txtDisponivel.getPreferredSize().height));

		JPanel card0 = new JPanel();
		GroupLayout layout = new GroupLayout(card0);
		card0.setLayout(layout);

		layout.setAutoCreateContainerGaps(true);

		layout.setHorizontalGroup(layout.createParallelGroup()
			.addComponent(lblAssunto)
			.addComponent(assunto)
			.addComponent(tabelasPane)
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblTuplasFato)
				.addGap(2)
				.addComponent(txtTuplasFato)
			)
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblPercentagemCrescimento)
				.addGap(2)
				.addComponent(percentagemCrescimento)
				.addGap(2)
				.addComponent(recalcPercentagemCrescimento)
			)
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblDisponivel)
				.addGap(2)
				.addComponent(txtDisponivel)
			)
		);

		layout.setVerticalGroup(layout.createSequentialGroup()
			.addComponent(lblAssunto)
			.addComponent(assunto)
			.addGap(4)
			.addComponent(tabelasPane)
			.addGap(4)
			.addGroup(layout.createParallelGroup(Alignment.CENTER)
				.addComponent(lblTuplasFato)
				.addComponent(txtTuplasFato)
			)
			.addGap(4)
			.addGroup(layout.createParallelGroup(Alignment.CENTER)
				.addComponent(lblPercentagemCrescimento)
				.addComponent(percentagemCrescimento)
				.addComponent(recalcPercentagemCrescimento)
			)
			.addGap(4)
			.addGroup(layout.createParallelGroup(Alignment.CENTER)
				.addComponent(lblDisponivel)
				.addComponent(txtDisponivel)
			)
		);

		JPanel card1 = new JPanel();
		layout = new GroupLayout(card1);
		card1.setLayout(layout);

		layout.setAutoCreateContainerGaps(true);

		/***
		layout.setHorizontalGroup(layout.createParallelGroup()
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblTuplasFato)
				.addGap(2)
				.addComponent(tuplasFato))
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblDisponivel)
				.addGap(2)
				.addComponent(txtDisponivel))
		);

		layout.setVerticalGroup(layout.createSequentialGroup()
			.addGap(4)
			.addGroup(layout.createParallelGroup(Alignment.CENTER)
				.addComponent(lblTuplasFato)
				.addComponent(tuplasFato))
			.addGap(4)
			.addGroup(layout.createParallelGroup(Alignment.CENTER)
				.addComponent(lblDisponivel)
				.addComponent(txtDisponivel))
		);
		***/

		JPanel card2 = new JPanel();
		layout = new GroupLayout(card2);
		card2.setLayout(layout);

		layout.setAutoCreateContainerGaps(true);

		layout.setHorizontalGroup(layout.createParallelGroup()
			.addComponent(visoesPane)
			.addComponent(visoesCalcular)
		);

		layout.setVerticalGroup(layout.createSequentialGroup()
			.addComponent(visoesPane)
			.addComponent(visoesCalcular)
		);

		JPanel card3 = new JPanel();
		layout = new GroupLayout(card3);
		card3.setLayout(layout);

		layout.setAutoCreateContainerGaps(true);

		layout.setHorizontalGroup(layout.createParallelGroup()
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblBeneficioFrequencia)
				.addGap(2)
				.addComponent(txtBeneficioFrequencia)
			)
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblBeneficioCusto)
				.addGap(2)
				.addComponent(txtBeneficioCusto)
			)
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblBytesPorPagina)
				.addGap(2)
				.addComponent(txtBytesPorPagina)
			)
			.addGroup(layout.createSequentialGroup()
				.addComponent(lblBytesPorTuplaTempo)
				.addGap(2)
				.addComponent(txtBytesPorTuplaTempo)
			)
			.addComponent(chkEliminarVisoesFilhas)
		);

		layout.setVerticalGroup(layout.createSequentialGroup()
			.addGap(4)
			.addGroup(layout.createParallelGroup(Alignment.CENTER)
				.addComponent(lblBeneficioFrequencia)
				.addComponent(txtBeneficioFrequencia))
			.addGap(4)
			.addGroup(layout.createParallelGroup(Alignment.CENTER)
				.addComponent(lblBeneficioCusto)
				.addComponent(txtBeneficioCusto)
			)
			.addGap(4)
			.addGroup(layout.createParallelGroup()
				.addComponent(lblBytesPorPagina)
				.addComponent(txtBytesPorPagina)
			)
			.addGap(4)
			.addGroup(layout.createParallelGroup()
				.addComponent(lblBytesPorTuplaTempo)
				.addComponent(txtBytesPorTuplaTempo)
			)
			.addGap(4)
			.addComponent(chkEliminarVisoesFilhas)
		);

		JPanel card4 = new JPanel();
		layout = new GroupLayout(card4);
		card4.setLayout(layout);

		layout.setAutoCreateContainerGaps(true);

		layout.setHorizontalGroup(layout.createParallelGroup()
			.addComponent(visoesSelPane)
			.addComponent(lblDisponivel2)
			.addComponent(lblEspacoUsado)
		);

		layout.setVerticalGroup(layout.createSequentialGroup()
			.addComponent(visoesSelPane)
			.addGap(4)
			.addComponent(lblDisponivel2)
			.addGap(4)
			.addComponent(lblEspacoUsado)
		);

		cardPanel.add(card0, "0");
		cardPanel.add(card1, "1");
		cardPanel.add(card2, "2");
		cardPanel.add(card3, "3");
		cardPanel.add(card4, "4");

		getContent().setLayout(new BorderLayout());
		getContent().add(cardPanel);

		getFooter().add(voltar);
		getFooter().add(avancar);

		assunto.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e)
			{
				assuntoChanged();
			}
		});

		recalcPercentagemCrescimento.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				if (!percentagemCrescimento.getText().trim().isEmpty())
				{
					percRecalculed = 1 +
						Double.parseDouble(percentagemCrescimento.getText()) / 100;

					if (!txtTuplasFato.getText().isEmpty())
					{
						txtTuplasFato.setText(String.valueOf((int)
							(Integer.parseInt(txtTuplasFato.getText()) *
							percRecalculed)));
					}

					Assunto ass = (Assunto) assunto.getSelectedItem();
					if (ass != null)
					{
						updateDimensoes(ass, percRecalculed);
					}
				}
			}
		});

		exibePagina(0);

		Dao dao = Application.newDao();
		try
		{
			nomeProjeto = selecionarProjeto(dao, true);
			if (nomeProjeto == null)
				throw new CancelOpenException();

			try
			{
				restricoes = dao.getRestricoes();
			}
			catch (DaoException e)
			{
			}
		}
		finally
		{
			dao.close();
		}
	}

	public void assuntoChanged()
	{
		Assunto ass = (Assunto) assunto.getSelectedItem();
		if (ass == null)
			return;

		updateDimensoes(ass, 1);
		criaVisoes(ass);
	}

	private void criaVisoes(Assunto ass)
	{
		try
		{
			Dao dao = Application.newDao();
			try
			{
				projetos = dao.getProjetosPorAssunto(ass);
				visoesModel = new Object[projetos.size()][COL_VISAO_COUNT];

				for (int i = 0; i < projetos.size(); ++i)
				{
					Projeto projeto = projetos.get(i);
					Hibernate.initialize(projeto.getFatoresTempo());
					Hibernate.initialize(projeto.getColunas());
					Hibernate.initialize(projeto.getTabelas());

					if (projeto.getHierarquia() != null)
						Hibernate.initialize(projeto.getHierarquia().getColunas());

					visoesModel[i][COL_VISAO_NOME] = projeto.getNomeVisao();
					visoesModel[i][COL_VISAO_PERIODICIDADE] = new JComboBox(PERIODICIDADES);
				}

				DefaultTableModel visoesDefaultModel = new DefaultTableModel(visoesModel,
						new String[] {"Descrição", "Estimativa de Tamanho (MB)", "Frequência de Uso", "Periodicidade"}) {
					@Override
					public boolean isCellEditable(int row, int column)
					{
						return column != COL_VISAO_NOME;
					}

					@Override
					public Object getValueAt(int row, int column)
					{
						if (column == COL_VISAO_PERIODICIDADE)
							return ((JComboBox) visoesModel[row][column]).getSelectedItem();
						else
							return super.getValueAt(row, column);
					}

					@Override
					public void setValueAt(Object value, int row, int column)
					{
						if (column == COL_VISAO_PERIODICIDADE)
							((JComboBox) visoesModel[row][column]).setSelectedItem(value);
						else
						{
							if (column == COL_VISAO_TAMANHO || column == COL_VISAO_FREQ)
								value = Integer.parseInt((String) value);

							super.setValueAt(value, row, column);
							visoesModel[row][column] = value;
						}
					}
				};
				visoes.setModel(visoesDefaultModel);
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

	private void recalcVisoes(Assunto ass, boolean calculoCusto)
	{
		try
		{
			Dao dao = Application.newDao();
			try
			{
				projetos = dao.getProjetosPorAssunto(ass);

				for (int i = 0; i < projetos.size(); ++i)
				{
					Projeto projeto = projetos.get(i);
					Hibernate.initialize(projeto.getFatoresTempo());
					Hibernate.initialize(projeto.getColunas());
					Hibernate.initialize(projeto.getTabelas());

					if (projeto.getHierarquia() != null)
						Hibernate.initialize(projeto.getHierarquia().getColunas());

					if (calculoCusto)
					{
						// Início cálculo do custo.
						int tamanhoPagina = Integer.parseInt(txtBytesPorPagina.getText());

						int fbFato = (int) Math.round((double) tamanhoPagina / fato.largura);
						int nbFato = getTuplasFato() / fbFato;
						int tamanhoProximo = fato.largura + getBytesPorTuplaTempo();
						int fbTemp = (int) Math.round((double) tamanhoPagina / tamanhoProximo);
						int nbTemp = getTuplasFato() / fbTemp;
						int nbProximo = nbTemp;
						int custo = nbFato + getTuplasFato() + nbTemp;

						for (ProjetoTabela tab : projeto.getTabelas().values())
						{
							if (tab.getColuna() == null)	// fato já processada
								continue;

							Connection conn2 = DriverManager.getConnection(
								tab.getTabela().getBancoDados().getUri(),
								tab.getTabela().getBancoDados().getUsuario(),
								tab.getTabela().getBancoDados().getSenha());
							try
							{
								tamanhoProximo += getLarguraTabela(conn2, tab.getTabela().getNome());
								int fb2 = (int) Math.round((double) tamanhoPagina / tamanhoProximo);
								int nb2 = getTuplasFato() / fb2;

								custo += nbProximo + getTuplasFato() + nb2;
								nbProximo = nb2;
							}
							finally
							{
								conn2.close();
							}
						}
						// Fim cálculo do custo.

						visoesModel[i][COL_VISAO_CUSTO] = custo;
					}
					else
					{
						int tuplasFato = getTuplasFato();
						int tamanho = 0;

						for (ProjetoTabela tab : projeto.getTabelas().values())
						{
							Connection conn2 = DriverManager.getConnection(
								tab.getTabela().getBancoDados().getUri(),
								tab.getTabela().getBancoDados().getUsuario(),
								tab.getTabela().getBancoDados().getSenha());
							try
							{
								tamanho += getLarguraTabela(
									conn2, tab.getTabela().getNome());
							}
							finally
							{
								conn2.close();
							}
						}

						tamanho *= tuplasFato;
						visoesModel[i][COL_VISAO_TAMANHO] =
							(int) Math.round(tamanho / (1024 * 1024));
					}
				}
			}
			finally
			{
				dao.close();
			}

			recreateVisoesModel();
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private void reloadVisoes(Assunto ass)
	{
		try
		{
			Dao dao = Application.newDao();
			try
			{
				projetos = dao.getProjetosPorAssunto(ass);

				for (int i = 0; i < projetos.size(); ++i)
				{
					Projeto projeto = projetos.get(i);
					Hibernate.initialize(projeto.getFatoresTempo());
					Hibernate.initialize(projeto.getColunas());
					Hibernate.initialize(projeto.getTabelas());

					if (projeto.getHierarquia() != null)
						Hibernate.initialize(projeto.getHierarquia().getColunas());

					boolean found = false;
					if (previewVisoes != null)
					{
						for (int j = 0; !found && j < previewVisoes.size(); ++j)
						{
							Object[] x = previewVisoes.get(j);
							if (x[COL_VISAO_NOME].equals(projeto.getNomeVisao()))
							{
								found = true;
								if (visoesModel[i][COL_VISAO_TAMANHO] == null)
								{
									visoesModel[i][COL_VISAO_TAMANHO] = x[COL_VISAO_TAMANHO];
									visoesModel[i][COL_VISAO_FREQ] = x[COL_VISAO_FREQ];

									for (Periodicidade p : PERIODICIDADES)
									{
										if (x[COL_VISAO_PERIODICIDADE].equals(p.descricao))
										{
											((JComboBox) visoesModel[i][COL_VISAO_PERIODICIDADE])
												.setSelectedItem(p);
											break;
										}
									}
								}
							}
						}
					}
				}

				recreateVisoesModel();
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

	private void recreateVisoesModel()
	{
		DefaultTableModel visoesDefaultModel = new DefaultTableModel(visoesModel,
				new String[] {"Descrição", "Estimativa de Tamanho (MB)", "Frequência de Uso", "Periodicidade"}) {
			@Override
			public boolean isCellEditable(int row, int column)
			{
				return column != COL_VISAO_NOME;
			}

			@Override
			public Object getValueAt(int row, int column)
			{
				if (column == COL_VISAO_PERIODICIDADE)
					return ((JComboBox) visoesModel[row][column]).getSelectedItem();
				else
					return super.getValueAt(row, column);
			}

			@Override
			public void setValueAt(Object value, int row, int column)
			{
				if (column == COL_VISAO_PERIODICIDADE)
					((JComboBox) visoesModel[row][column]).setSelectedItem(value);
				else
				{
					if (column == COL_VISAO_TAMANHO || column == COL_VISAO_FREQ)
						value = Integer.parseInt((String) value);

					super.setValueAt(value, row, column);
					visoesModel[row][column] = value;
				}
			}
		};
		visoes.setModel(visoesDefaultModel);
	}

	public void updateDimensoes(Assunto ass, double percentCrescimento)
	{
		try
		{
			Dao dao = Application.newDao();
			try
			{
				dimensoes = new ArrayList<Dimensao>();
				espacoFatoDimensoes = 0;

				Dao dao2 = Application.newDao();
				Connection conn = null;
				try
				{
					conn = dao2.getConnection();
					PreparedStatement stmt = conn.prepareStatement(
						"execute block (id_assunto integer = ?) " +
						"  returns (nome_tabela varchar(50), id_banco integer, tipo char(1)) " +
						"as " +
						"begin " +
						"  execute procedure sp_gera_modelo(:id_assunto); " +
						"" +
						"  for select distinct modtab.nome, tab.id_banco, modtab.tipo " +
						"      from modelos mod " +
						"      join modelos_tabelas modtab " +
						"        on modtab.id_modelo = mod.id_modelo " +
						"      join tabelas_origem tab " +
						"        on tab.id_tabela_origem = modtab.id_tabela_origem " +
						"      where mod.id_assunto = :id_assunto and " +
						"            modtab.tipo in ('D', 'F') " +
						"      into nome_tabela, id_banco, tipo " +
						"  do " +
						"    suspend; " +
						"end");
					stmt.setInt(1, ass.getId());
					ResultSet rs = stmt.executeQuery();

					while (rs.next())
					{
						Dimensao dimensao = new Dimensao();
						dimensao.nome = rs.getString(1);
						dimensao.bancoDados = dao.getBancoDados(rs.getInt(2));

						Connection conn2 = DriverManager.getConnection(
							dimensao.bancoDados.getUri(),
							dimensao.bancoDados.getUsuario(),
							dimensao.bancoDados.getSenha());
						try
						{
							int[] tuplas = new int[1];
							int[] largura = new int[1];
							dimensao.tamanho = getTamanhoTabela(
								conn2, dimensao.nome, tuplas, largura, percentCrescimento);
							dimensao.tuplas = (int) (tuplas[0] * percentCrescimento);
							dimensao.largura = largura[0];
							espacoFatoDimensoes += dimensao.tamanho;
						}
						finally
						{
							conn2.close();
						}

						String tipo = rs.getString(3);

						if ("D".equals(tipo))
							dimensoes.add(dimensao);
						else if ("F".equals(tipo))
						{
							fato = dimensao;

							if (txtTuplasFato.getText().isEmpty())
								txtTuplasFato.setText(String.valueOf(fato.tuplas));

							double novoTamanho = (fato.tamanho / fato.tuplas) *
								Integer.parseInt(txtTuplasFato.getText());
							
							espacoFatoDimensoes =
								(int) (espacoFatoDimensoes - fato.tamanho + novoTamanho);
							fato.tamanho = novoTamanho;
						}
					}

					rs.close();
					stmt.close();

					tabelasModel = new DefaultTableModel(dimensoes.size(), COL_TABELA_COUNT) {
						@Override
						public boolean isCellEditable(int row, int column)
						{
							return false;
							///return column == COL_TABELA_TAMANHO;
						}
					};

					int n = 0;
					for (Dimensao dimensao : dimensoes)
					{
						tabelasModel.setValueAt(dimensao.nome, n, COL_TABELA_NOME);
						tabelasModel.setValueAt(dimensao.tamanho, n, COL_TABELA_TAMANHO);
						tabelasModel.setValueAt(dimensao.tuplas, n, COL_TABELA_TUPLAS);
						++n;
					}
				}
				finally
				{
					if (conn != null)
						conn.rollback();
					dao2.close();
				}

				tabelasModel.setColumnIdentifiers(new String[] {
					"Descrição", "Quantidade de Tuplas", "Tamanho (MB)"});
				tabelas.setModel(tabelasModel);

				avancar.setEnabled(true);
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

	private int getLarguraTabela(Connection conn, String table) throws SQLException
	{
		PreparedStatement stmt = conn.prepareStatement("select * from " + table);
		try
		{
			ResultSetMetaData rsm = stmt.getMetaData();
			int size = 0;

			// calcula o tamanho (máximo) de um registro
			for (int j = 1; j <= rsm.getColumnCount(); ++j)
				size += rsm.getPrecision(j);

			return size;
		}
		finally
		{
			stmt.close();
		}
	}

	private double getTamanhoTabela(Connection conn, String table, int[] tuplas,
		int[] largura, double percentCrescimento) throws SQLException
	{
		Statement stmt = conn.createStatement();
		try
		{
			largura[0] = getLarguraTabela(conn, table);
			double size = largura[0];
			ResultSet rs = stmt.executeQuery("select * from " + table);

			rs = stmt.executeQuery("select count(*) from " + table);
			rs.next();

			size *= (tuplas[0] = rs.getInt(1));	// e multiplica pelo número de registros
			size = size * percentCrescimento / (1024.0 * 1024);

			rs.close();

			return size;
		}
		finally
		{
			stmt.close();
		}
	}

	private String genSql(Projeto projeto)
	{
		ArrayList<String> colunas = new ArrayList<String>();

		for (int j = 0; j < projeto.getColunas().size(); ++j)
		{
			ProjetoColuna projCol = projeto.getColunas().get(j);
			String coluna;
			/***if (projCol.getColunaExpr() != null)
				coluna = projCol.getColunaExpr().getDescricao();
			else***/
				coluna = projCol.getColuna().getNome();
			int n = colunas.indexOf(coluna);

			if (n != -1)
			{
				coluna = projCol.getColuna().getTabela().getNome() + "_" + coluna;
				colunas.set(n, projeto.getColunas().get(n).getColuna().getTabela().getNome() + "_" +
					projeto.getColunas().get(n).getColuna().getNome());
			}

			colunas.add(coluna);
		}

		StringBuilder sb = new StringBuilder();
		sb.append("SELECT");

		StringBuilder groupBy = new StringBuilder();

		if (!projeto.getFatoresTempo().isEmpty())
		{
			sb.append(" tempo." + projeto.getFatoresTempo().get(0).getDescricao() + ", ");
			groupBy.append("tempo." + projeto.getFatoresTempo().get(0).getDescricao());
		}

		for (int j = 0; j < projeto.getColunas().size(); ++j)
		{
			ProjetoColuna projCol = projeto.getColunas().get(j);
			String coluna = projCol.getColuna().getNome();

			if (j != 0)
				sb.append(",");
			sb.append("\r\n    ");

			if (projCol.getColunaExpr() != null)
			{
				sb.append(projCol.getColunaExpr().getExpressao().getAbreviacao() + "(" +
					projCol.getColuna().getTabela().getNome() + "." +
					projCol.getColuna().getNome() + ")");
			}
			else
			{
				sb.append(projCol.getColuna().getTabela().getNome() + "." + coluna);

				if (groupBy.length() != 0)
					groupBy.append(", ");
				groupBy.append(projCol.getColuna().getTabela().getNome() + "." + coluna);
			}

			sb.append(" " + colunas.get(j));
		}

		if (projeto.getHierarquia() != null)
		{
			for (ProjetoColuna hCol : projeto.getHierarquia().getColunas())
			{
				String s = projeto.getHierarquia().getNome() + "." +
					hCol.getColuna().getNome();
				sb.append(",\r\n    " + s);
				groupBy.append(", " + s);
			}
		}

		sb.append("\r\n  FROM ");

		if (!projeto.getFatoresTempo().isEmpty())
			sb.append(" tempo, ");

		boolean first = true;
		StringBuilder where = new StringBuilder();

		for (ProjetoTabela tabela : projeto.getTabelas().values())
		{
			if (!first)
				sb.append(",\r\n       ");
			sb.append(tabela.getTabela().getNome());

			first = false;
		}

		if (projeto.getHierarquia() != null)
			sb.append(",\r\n       " + projeto.getHierarquia().getNome());

		ProjetoTabela fato = null;

		for (ProjetoTabela projTab : projeto.getTabelas().values())
		{
			if (projTab.getColuna() == null)
			{
				fato = projTab;

				if (!projeto.getFatoresTempo().isEmpty())
				{
					if (where.length() > 0)
						where.append(" AND\r\n        ");

					where.append(projTab.getTabela().getNome() +
						".pk_tempo = tempo.pk_tempo");
				}
			}
			else
			{
				Restricao pk = null;

				for (Restricao restr : restricoes)
				{
					if (restr.getTipo().equals("PK") &&
						restr.getColuna1().getTabela().getId().equals(projTab.getTabela().getId()))
					{
						pk = restr;
						break;
					}
				}

				if (where.length() > 0)
					where.append(" AND\r\n        ");

				where.append(pk.getColuna1().getTabela().getNome() + "." +
					pk.getColuna1().getNome() + " = " +
					projTab.getColuna().getTabela().getNome() + "." +
					projTab.getColuna().getNome());
			}
		}

		if (projeto.getHierarquia() != null && fato != null)
		{
			if (where.length() > 0)
				where.append(" AND\r\n        ");

			where.append(projeto.getHierarquia().getNome() +
				".PK_" + projeto.getHierarquia().getNome() + " = " +
				fato.getTabela().getNome() + ".PK_" + projeto.getHierarquia().getNome());
		}

		if (where.length() > 0)
			sb.append("\r\n  WHERE " + where.toString());

		if (groupBy.length() > 0)
			sb.append("\r\n  GROUP BY " + groupBy.toString());

		sb.append("\r\n");

		return sb.toString();
	}

	private int getTuplasFato()
	{
		try
		{
			return Integer.parseInt(txtTuplasFato.getText());
		}
		catch (NumberFormatException e)
		{
			throw new RuntimeException("Digite o número de tuplas da tabela fato.");
		}
	}

	private int getBytesPorTuplaTempo()
	{
		try
		{
			return Integer.parseInt(txtBytesPorTuplaTempo.getText());
		}
		catch (NumberFormatException e)
		{
			throw new RuntimeException("Digite o número de bytes de uma tupla da dimensão tempo.");
		}
	}
	
	private int getEspacoDisponivel()
	{
		try
		{
			return Integer.parseInt(txtDisponivel.getText());
		}
		catch (NumberFormatException e)
		{
			throw new RuntimeException("Digite o espaço disponível.");
		}
	}

	private double getBeneficioFrequencia()
	{
		try
		{
			return Double.parseDouble(txtBeneficioFrequencia.getText());
		}
		catch (NumberFormatException e)
		{
			throw new RuntimeException("Digite o Benefício por Frequência de Uso.");
		}
	}

	private double getBeneficioCusto()
	{
		try
		{
			return Double.parseDouble(txtBeneficioCusto.getText());
		}
		catch (NumberFormatException e)
		{
			throw new RuntimeException("Digite o Benefício por Espaço Ocupado.");
		}
	}

	@SuppressWarnings("unchecked")
	private void exibePagina(int pagina)
	{
		try
		{
			switch (pagina)
			{
				case 1:
					if (this.pagina == 0)
					{
						getTuplasFato();
						getEspacoDisponivel();
						///updateVisoes((Assunto) assunto.getSelectedItem(), false);
					}
					// página obsoleta
					int newPagina = pagina + (pagina - this.pagina);
					this.pagina = pagina;
					exibePagina(newPagina);
					return;

				case 3:
					if (this.pagina == 2)
					{
						for (int i = 0; i < visoesModel.length; ++i)
						{
							if (visoesModel[i][COL_VISAO_TAMANHO] == null ||
								(Integer) visoesModel[i][COL_VISAO_TAMANHO] <= 0)
							{
								Application.showMessage("O campo Tamanho da visão '" +
									visoesModel[i][COL_VISAO_NOME] + "' deve ser maior " +
									"que zero.");
								return;
							}

							if (visoesModel[i][COL_VISAO_FREQ] == null ||
								(Integer) visoesModel[i][COL_VISAO_FREQ] <= 0)
							{
								Application.showMessage("O campo Frequência de Uso da visão '" +
									visoesModel[i][COL_VISAO_NOME] + "' deve ser maior " +
									"que zero.");
								return;
							}
						}

						///espacoVisoes = 0;

						for (int i = 0; i < visoesModel.length; ++i)
							espacoVisoes += (Integer) visoesModel[i][COL_VISAO_TAMANHO];
					}
					else if (this.pagina == 4)
						avancar.setText("Avançar >");
					break;

				case 4:
					if (this.pagina == 3)
					{
						getBeneficioFrequencia();
						getBeneficioCusto();
						getBytesPorTuplaTempo();
						algoritmo();
					}
					avancar.setText("Finalizar");
					break;

				case 5:
					if (this.pagina == 4)
						salvarScript();
					close();
					break;
			}

			this.pagina = pagina;
			((CardLayout) cardPanel.getLayout()).show(cardPanel, String.valueOf(pagina));

			voltar.setEnabled(pagina > 0);
			avancar.setEnabled(pagina < 5);

			if (pagina == 0)
			{
				avancar.setEnabled(assunto.getSelectedIndex() != -1);
				setHeaderText("Estimativa da Seleção das Visões");
			}
			else if (pagina == 4)
				setHeaderText("Resultados: Visões Selecionadas");
			else
				setHeaderText("Módulo de Seleção de Visões");
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private void algoritmo()
	{
		recalcVisoes((Assunto) assunto.getSelectedItem(), true);

		Integer[] v = new Integer[visoesModel.length];
		for (int i = 0; i < v.length; ++i)
		{
			v[i] = i;
			visoesModel[i][COL_VISAO_BENEFICIO_TAMANHO] = null;
			visoesModel[i][COL_VISAO_BENEFICIO_FREQ] = null;
			visoesModel[i][COL_VISAO_BENEFICIO_TROCA] = null;
		}

		Arrays.sort(v, new Comparator<Integer>() {
			@Override
			public int compare(Integer o1, Integer o2)
			{
				int n1 = (int)(Integer) visoesModel[o1][COL_VISAO_FREQ];
				int n2 = (int)(Integer) visoesModel[o2][COL_VISAO_FREQ];

				n1 *= ((Periodicidade) ((JComboBox) visoesModel
					[o1][COL_VISAO_PERIODICIDADE]).getSelectedItem()).dias;
				n2 *= ((Periodicidade) ((JComboBox) visoesModel
					[o2][COL_VISAO_PERIODICIDADE]).getSelectedItem()).dias;

				if (n1 == n2)
				{
					n1 = (int)(Integer) visoesModel[o1][COL_VISAO_CUSTO];
					n2 = (int)(Integer) visoesModel[o2][COL_VISAO_CUSTO];
				}

				return (n1 == n2 ? 0 : (n1 < n2 ? -1 : 1));
			}
		});

		int espaco = getEspacoDisponivel() - espacoFatoDimensoes;

		vsInicial = new ArrayList<Integer>();
		vsFinal = new ArrayList<Integer>();
		vcInicial = new ArrayList<Integer>();
		vt = new ArrayList<Integer>();
		vElimIgual = new ArrayList<Integer>();
		vElimFilha = new ArrayList<Integer>();

		v: for (int i = v.length - 1; i >= 0; --i)
		{
			// Remove visões iguais
			for (int j = i + 1; j < v.length; ++j)
			{
				if (visoesModel[v[i]][COL_VISAO_NOME].equals(
						visoesModel[v[j]][COL_VISAO_NOME]))
				{
					vElimIgual.add(v[i]);
					continue v;
				}
			}

			int tamanho = (Integer) visoesModel[v[i]][COL_VISAO_TAMANHO];
			if (tamanho <= espaco)
			{
				vsInicial.add(0, v[i]);
				espaco -= tamanho;
			}
			else
				vcInicial.add(0, v[i]);
		}

		ArrayList<Integer> vs = new ArrayList<Integer>(vsInicial);
		vc = new ArrayList<Integer>(vcInicial);

		if (chkEliminarVisoesFilhas.isSelected())
		{
			// Percorre vc em busca de "visões filhas"
			vc: for (Iterator<Integer> i = vc.iterator(); i.hasNext(); )
			{
				int in = i.next();
				String inome = (String) visoesModel[in][COL_VISAO_NOME];

				for (Iterator<Integer> j = vs.iterator(); j.hasNext(); )
				{
					int jn = j.next();
					if (jn == in)
						continue vc;

					String jnome = (String) visoesModel[jn][COL_VISAO_NOME];

					projeto: for (Projeto projeto : projetos)
					{
						if (!projeto.getNomeVisao().equals(inome))
							continue;

						projeto2: for (Projeto projeto2 : projetos)
						{
							if (!projeto2.getNomeVisao().equals(jnome))
								continue;

							for (Tabela tabela : projeto.getTabelas().keySet())
							{
								if (!projeto2.getTabelas().containsKey(tabela))
									continue projeto2;
							}

							for (ProjetoColuna coluna : projeto.getColunas())
							{
								boolean found = false;

								for (ProjetoColuna coluna2 : projeto2.getColunas())
								{
									if (coluna2.getId().equals(coluna.getId()))
									{
										found = true;
										break;
									}
								}

								if (!found)
									continue projeto2;
							}

							vElimFilha.add(in);
							vsFinal.add(jn);
							i.remove();
							j.remove();
							break projeto;
						}
					}
				}
			}
		}

		for (int i = 0; i < vs.size(); ++i)
		{
			Object[] visao = visoesModel[vs.get(i)];

			if (visao[COL_VISAO_BENEFICIO_FREQ] != null)
				continue;

			int buffer = -1;	// nenhuma troca é possível
			double bfBuffer = 0, beBuffer = 0;
			int espacoBuffer = 0;

			for (Integer j : vc)
			{
				double bf = ((double)(Integer) visoesModel[j][COL_VISAO_FREQ]) /
					(double)(Integer) visao[COL_VISAO_FREQ];
				double be = ((double)(Integer) visoesModel[j][COL_VISAO_CUSTO]) /
					(double)(Integer) visao[COL_VISAO_CUSTO];

				if (bf >= getBeneficioFrequencia() && be <= getBeneficioCusto() &&
					espaco - (Integer) visao[COL_VISAO_TAMANHO] +
						(Integer) visoesModel[j][COL_VISAO_TAMANHO] + espacoBuffer >= 0)
				{
					if (buffer == -1)
					{
						buffer = j;
						bfBuffer = bf;
						beBuffer = be;
						espacoBuffer += (Integer) visoesModel[j][COL_VISAO_TAMANHO];
					}
					else
					{
						if (buffer != -2)
						{
							// realiza troca buferizada
							vt.add(vs.get(i));
							vsFinal.add(buffer);
							visoesModel[buffer][COL_VISAO_BENEFICIO_FREQ] = bfBuffer;
							visoesModel[buffer][COL_VISAO_BENEFICIO_TAMANHO] = beBuffer;
						}

						buffer = -2;	// trocando
						vsFinal.add(j);
						visoesModel[j][COL_VISAO_BENEFICIO_FREQ] = bf;
						visoesModel[j][COL_VISAO_BENEFICIO_TAMANHO] = be;
						espacoBuffer += (Integer) visoesModel[j][COL_VISAO_TAMANHO];
					}
				}
			}

			if (buffer != -2)	// não houve trocas
				vsFinal.add(vs.get(i));
		}

		Collections.sort(vsFinal, new Comparator<Integer>() {
			@Override
			public int compare(Integer o1, Integer o2)
			{
				int n1 = (int)(Integer) visoesModel[o1][COL_VISAO_FREQ];
				int n2 = (int)(Integer) visoesModel[o2][COL_VISAO_FREQ];

				n1 *= ((Periodicidade) ((JComboBox) visoesModel
					[o1][COL_VISAO_PERIODICIDADE]).getSelectedItem()).dias;
				n2 *= ((Periodicidade) ((JComboBox) visoesModel
					[o2][COL_VISAO_PERIODICIDADE]).getSelectedItem()).dias;

				return (n1 == n2 ? 0 : (n1 < n2 ? 1 : -1));	// ordem decrescente
			}
		});

		visoesSelModel = new DefaultTableModel(vsFinal.size(), COL_VISAO_SEL_COUNT) {
			@Override
			public boolean isCellEditable(int row, int column)
			{
				return column == COL_VISAO_SEL_CHECK;
			}

			@SuppressWarnings("unchecked")
			public Class getColumnClass(int columnIndex)
			{
				if (columnIndex == COL_VISAO_SEL_CHECK)
					return Boolean.class;
				else
					return super.getColumnClass(columnIndex);
			}
		};

		espacoVisoes = 0;

		int n = 0;
		for (Integer i : vsFinal)
		{
			Object[] visao = visoesModel[i];
			visoesSelModel.setValueAt(visao[COL_VISAO_NOME], n, COL_VISAO_SEL_NOME);
			visoesSelModel.setValueAt(visao[COL_VISAO_BENEFICIO_TROCA], n, COL_VISAO_SEL_BENEFICIO_TROCA);
			visoesSelModel.setValueAt(visao[COL_VISAO_BENEFICIO_FREQ], n, COL_VISAO_SEL_BENEFICIO_FREQ);
			visoesSelModel.setValueAt(visao[COL_VISAO_BENEFICIO_TAMANHO], n, COL_VISAO_SEL_BENEFICIO_TAMANHO);
			visoesSelModel.setValueAt(visao[COL_VISAO_TAMANHO], n, COL_VISAO_SEL_TAMANHO);
			visoesSelModel.setValueAt(true, n, COL_VISAO_SEL_CHECK);

			espacoVisoes += (Integer) visao[COL_VISAO_TAMANHO];

			++n;
		}

		visoesSelModel.setColumnIdentifiers(new String[] {
			"Visão Selecionada", "Espaço Ocupado", "Visão Candidata",
			"Custo p/ Freq. Uso", "Custo p/ Espaço Ocupado", "Materializar"});
		visoesSel.setModel(visoesSelModel);
		visoesSel.removeColumn(visoesSel.getColumn("Visão Candidata"));
		visoesSel.removeColumn(visoesSel.getColumn("Custo p/ Freq. Uso"));
		visoesSel.removeColumn(visoesSel.getColumn("Custo p/ Espaço Ocupado"));
		visoesSel.removeColumn(visoesSel.getColumn("Materializar"));

		refreshEspacos();

		visoesSelModel.addTableModelListener(new TableModelListener() {
			@Override
			public void tableChanged(TableModelEvent e)
			{
				refreshEspacos();
			}
		});
	}

	private void refreshEspacos()
	{
		int espaco = 0;

		for (int i = 0, count = visoesSel.getModel().getRowCount(); i < count; ++i)
		{
			if ((Boolean) visoesSel.getModel().getValueAt(i, COL_VISAO_SEL_CHECK))
			{
				espaco += (Integer) visoesSel.getModel().getValueAt(
					i, COL_VISAO_SEL_TAMANHO);
			}
		}

		lblDisponivel2.setText("Espaço (em MB) disponível para o projeto:" +
			getEspacoDisponivel());
		lblEspacoUsado.setText("Espaço em (MB) das Visões Selecionadas:" + espaco);
	}

	private void salvarScript()
	{
		try
		{
			JFileChooser fc = new JFileChooser();
			if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
				return;

			StringBuilder sb = new StringBuilder();

			for (int i = 0; i < projetos.size(); ++i)
			{
				Projeto projeto = projetos.get(i);
				boolean materialized = false;

				for (int j = 0; !materialized && j < visoesSelModel.getRowCount(); ++j)
				{
					if (visoesSelModel.getValueAt(j, COL_VISAO_SEL_NOME).equals(
							projeto.getNomeVisao()) &&
						(Boolean) visoesSelModel.getValueAt(j, COL_VISAO_SEL_CHECK))
					{
						materialized = true;
					}
				}

				if (i != 0)
					sb.append("\r\n");
				sb.append("CREATE OR REPLACE " + (materialized ? "MATERIALIZED " : "") +
					"VIEW \"" + projeto.getAssunto().getDescricao() + "_VISAO" + (i + 1) +
					"\" AS\r\n" + genSql(projeto) + ";\r\n");
			}

			///System.out.println(sb.toString());

			PrintWriter writer = new PrintWriter(fc.getSelectedFile());
			try
			{
				writer.print(sb.toString());
			}
			finally
			{
				writer.close();
			}

			salvarProjeto();
		}
		catch (Exception e)
		{
			Application.showException(e);
		}
	}

	private void salvarProjeto()
	{
		try
		{
			Assunto ass = (Assunto) assunto.getSelectedItem();

			Dao dao = Application.newDao();
			try
			{
				Connection conn = dao.getConnection();
				PreparedStatement stmt = conn.prepareStatement(
					"delete from projeto where assunto = ? and nome = ?");
				stmt.setInt(1, ass.getId());
				stmt.setString(2, nomeProjeto);
				stmt.execute();
				stmt.close();

				stmt = conn.prepareStatement(
					"execute block (\n" +
					"	assunto integer = ?,\n" + 
					"	nome varchar(50) = ?,\n" + 
					"	beneficio_uso numeric(6,2) = ?,\n" + 
					"	beneficio_espaco numeric(6,2) = ?,\n" + 
					"	espaco_disponivel numeric(9) = ?,\n" + 
					"	espaco_ocupado numeric(9) = ?,\n" +
					"	tamanho_dw numeric(9) = ?,\n" +
					"	tuplas_fato integer = ?,\n" +
					"	tamanho_tempo integer = ?,\n" +
					"	perc_crescimento numeric(5,2) = ?,\n" +
					"	bytes_pagina integer = ?,\n" +
					"	eliminar_filhas char(1) = ?\n" +
					")\n" + 
					"returns (\n" +
					"	id integer\n" +
					")\n" +
					"as\n" +
					"begin\n" +
					"	insert into projeto (id, assunto, nome, beneficio_uso, beneficio_espaco,\n" +
					"			espaco_disponivel, espaco_ocupado, tamanho_dw, \n" +
					"			tuplas_fato, tamanho_tempo, perc_crescimento,\n" +
					"			bytes_pagina, eliminar_filhas)\n" +
					"		values (gen_id(gen_projeto, 1), :assunto, :nome,\n" +
					"				:beneficio_uso, :beneficio_espaco,\n" +
					"				:espaco_disponivel, :espaco_ocupado, :tamanho_dw,\n" +
					"				:tuplas_fato, :tamanho_tempo, :perc_crescimento,\n" +
					"				:bytes_pagina, :eliminar_filhas)\n" +
					"		returning id into :id;\n" +
					"	suspend;\n" +
					"end");
				stmt.setInt(1, ass.getId());
				stmt.setString(2, nomeProjeto);
				stmt.setBigDecimal(3, new BigDecimal(txtBeneficioFrequencia.getText()));
				stmt.setBigDecimal(4, new BigDecimal(txtBeneficioCusto.getText()));
				stmt.setBigDecimal(5, new BigDecimal(txtDisponivel.getText()));
				stmt.setInt(6, espacoFatoDimensoes + espacoVisoes);
				stmt.setInt(7, espacoFatoDimensoes);
				stmt.setInt(8, getTuplasFato());
				stmt.setInt(9, getBytesPorTuplaTempo());
				if (percentagemCrescimento.getText().isEmpty())
					stmt.setDouble(10, 0);
				else
					stmt.setDouble(10, Double.parseDouble(percentagemCrescimento.getText()));
				stmt.setInt(11, Integer.parseInt(txtBytesPorPagina.getText()));
				stmt.setString(12, chkEliminarVisoesFilhas.isSelected() ? "S" : "N");
				ResultSet rs = stmt.executeQuery();
				rs.next();
				int id = rs.getInt(1);
				rs.close();
				stmt.close();

				stmt = conn.prepareStatement(
					"insert into projeto_visao (projeto, nome, tamanho, frequencia_uso,\n" +
					"		periodicidade, acessos, vs_inicial, vc_inicial, vs, vc, vt,\n" +
					"		eliminada)\n" +
					"	values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
				stmt.setInt(1, id);

				for (int i = 0; i < visoesModel.length; ++i)
				{
					stmt.setString(2, (String) visoesModel[i][COL_VISAO_NOME]);
					stmt.setInt(3, (Integer) visoesModel[i][COL_VISAO_TAMANHO]);
					stmt.setInt(4, (Integer) visoesModel[i][COL_VISAO_FREQ]);
					stmt.setString(5, ((JComboBox) visoesModel
						[i][COL_VISAO_PERIODICIDADE]).getSelectedItem().toString());
					stmt.setInt(6, (Integer) visoesModel[i][COL_VISAO_CUSTO]);
					Integer vsInicialPos = null;
					Integer vcInicialPos = null;
					Integer vsPos = null;
					Integer vcPos = null;
					Integer vtPos = null;

					int pos = 0;
					for (Integer j : vsInicial)
					{
						++pos;
						if (j == i)
						{
							vsInicialPos = pos;
							break;
						}
					}

					pos = 0;
					for (Integer j : vcInicial)
					{
						++pos;
						if (j == i)
						{
							vcInicialPos = pos;
							break;
						}
					}

					pos = 0;
					for (Integer j : vsFinal)
					{
						++pos;
						if (j == i)
						{
							vsPos = pos;
							break;
						}
					}

					pos = 0;
					for (Integer j : vc)
					{
						++pos;
						if (j == i)
						{
							vcPos = pos;
							break;
						}
					}

					pos = 0;
					for (Integer j : vt)
					{
						++pos;
						if (j == i)
						{
							vtPos = pos;
							break;
						}
					}

					String eliminada = null;
					for (Integer j : vElimIgual)
					{
						if (j == i)
						{
							eliminada = "Igual";
							break;
						}
					}

					if (eliminada == null)
					{
						for (Integer j : vElimFilha)
						{
							if (j == i)
							{
								eliminada = "Filha";
								break;
							}
						}
					}

					stmt.setObject(7, vsInicialPos);
					stmt.setObject(8, vcInicialPos);
					stmt.setObject(9, vsPos);
					stmt.setObject(10, vcPos);
					stmt.setObject(11, vtPos);
					stmt.setString(12, eliminada);
					stmt.execute();
				}

				stmt.close();

				stmt = conn.prepareStatement(
					"insert into projeto_dimensao (projeto, nome, tuplas, tamanho, tipo)\n" +
					"	values (?, ?, ?, ?, ?)");
				stmt.setInt(1, id);

				for (int i = 0; i < tabelasModel.getRowCount(); ++i)
				{
					stmt.setString(2, (String) tabelasModel.getValueAt(i, COL_TABELA_NOME));
					stmt.setInt(3, (Integer) tabelasModel.getValueAt(i, COL_TABELA_TUPLAS));
					stmt.setDouble(4, (Double) tabelasModel.getValueAt(i, COL_TABELA_TAMANHO));
					stmt.setString(5, "D");
					stmt.execute();
				}

				if (fato != null)
				{
					stmt.setString(2, fato.nome);
					stmt.setInt(3, fato.tuplas);
					stmt.setDouble(4, fato.tamanho);
					stmt.setString(5, "F");
					stmt.execute();
				}

				stmt.close();

				conn.commit();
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

	private String selecionarProjeto(Dao dao, boolean novo)
	{
		try
		{
			ArrayList<String> nomes = new ArrayList<String>();

			if (novo)
				nomes.add("<Novo>");

			Connection conn = dao.getConnection();
			PreparedStatement stmt = conn.prepareStatement(
				"select nome from projeto order by nome");
			ResultSet rs = stmt.executeQuery();
			while (rs.next())
				nomes.add(rs.getString(1));
			rs.close();
			stmt.close();

			if (nomes.size() == 0)
			{
				Application.showMessage("Nenhum registro cadastrado.");
				return null;
			}

			String[] itens = new String[nomes.size()];
			itens = nomes.toArray(itens);

			JList list = new JList(itens);

			if (JOptionPane.showConfirmDialog(null, list, "Localizar", JOptionPane.OK_CANCEL_OPTION) == 0 &&
				list.getSelectedIndex() != -1)
			{
				int n = list.getSelectedIndex();

				if (novo && n == 0)
					return Application.inputMessage("Digite o nome para o projeto: ", "");
				else
				{
					stmt = conn.prepareStatement(
						"select\n" +
						"    id, beneficio_uso, beneficio_espaco,\n" +
						"    espaco_disponivel, assunto, tuplas_fato, tamanho_tempo,\n" +
						"    perc_crescimento, bytes_pagina, eliminar_filhas\n" +
						"  from projeto where nome = ?");
					stmt.setString(1, itens[n]);
					rs = stmt.executeQuery();
					rs.next();
					int id = rs.getInt(1);
					txtBeneficioFrequencia.setText(rs.getString(2));
					txtBeneficioCusto.setText(rs.getString(3));
					txtDisponivel.setText(rs.getString(4));
					int assuntoId = rs.getInt(5);
					txtTuplasFato.setText(rs.getString(6));
					txtBytesPorTuplaTempo.setText(rs.getString(7));
					percentagemCrescimento.setText(rs.getString(8));
					txtBytesPorPagina.setText(rs.getString(9));
					chkEliminarVisoesFilhas.setSelected("S".equals(rs.getString(10)));
					rs.close();
					stmt.close();

					stmt = conn.prepareStatement(
						"select\n" +
						"    nome, tamanho, frequencia_uso, periodicidade\n" +
						"  from projeto_visao\n" +
						"  where projeto = ?");
					stmt.setInt(1, id);
					rs = stmt.executeQuery();

					previewVisoes = new ArrayList<Object[]>();

					while (rs.next())
					{
						Object[] prev = new Object[COL_VISAO_COUNT];
						prev[COL_VISAO_NOME] = rs.getString(1);
						prev[COL_VISAO_TAMANHO] = rs.getInt(2);
						prev[COL_VISAO_FREQ] = rs.getInt(3);
						prev[COL_VISAO_PERIODICIDADE] = rs.getString(4);
						previewVisoes.add(prev);
					}

					rs.close();
					stmt.close();

					for (int i = 0; i < assunto.getItemCount(); ++i)
					{
						Assunto ass = (Assunto) assunto.getItemAt(i);
						if (ass.getId() == assuntoId)
						{
							assunto.setSelectedIndex(i);
							criaVisoes(ass);
							reloadVisoes(ass);
							break;
						}
					}

					return itens[n];
				}
			}
		}
		catch (Exception e)
		{
			Application.showException(e);
		}

		return null;
	}
}
