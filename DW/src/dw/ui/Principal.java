package dw.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;


public class Principal extends BaseFrame
{
	public Principal()
	{
		setTitle(Application.TITLE);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setContentPane(new JDesktopPane());

		JMenuBar menuBar = new JMenuBar();

		JMenu cadastro = new JMenu("Cadastro");
		cadastro.setMnemonic('c');
		menuBar.add(cadastro);

		cadastro.add(newMenuItem("Banco de Dados", 'b', new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				add(createInternalFrame(new CadBancoDados()));
			}
		}));
		
		cadastro.add(newMenuItem("Expressão", 'e', new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				add(createInternalFrame(new CadExpressao()));
			}
		}));

		cadastro.add(newMenuItem("Fatores Tempo", 't', new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				add(createInternalFrame(new CadFatorTempo()));
			}
		}));

		cadastro.addSeparator();

		cadastro.add(newMenuItem("Assunto", 'a', new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				add(createInternalFrame(new CadAssunto()));
			}
		}));

		cadastro.addSeparator();
		cadastro.add(newMenuItem("Importar Metadados", 'i', new ImportadorMetaDados()));
		cadastro.addSeparator();

		cadastro.add(newMenuItem("Sair", 'r', new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				System.exit(0);
			}
		}));

		JMenu modeloDimensional = new JMenu("Modelo Dimensional");
		cadastro.setMnemonic('m');
		menuBar.add(modeloDimensional);
        
		modeloDimensional.add(newMenuItem("Hierarquia", 'H', new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				try
				{
					add(createInternalFrame(new CadHierarquia()));
				}
				catch (CancelOpenException ex)
				{
				}
			}
		}));
        		
		
		modeloDimensional.addSeparator();

		modeloDimensional.add(newMenuItem("Assistente", 'a', new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				add(createInternalFrame(new Assistente()));
			}
			
		}));
		modeloDimensional.add(newMenuItem("Excluir Parâmetros Assistente", 'x', new ExcluirAssistente()));
		modeloDimensional.addSeparator();
		
		modeloDimensional.add(newMenuItem("Gerar Modelo", 'g', new GeradorModelo()));
		modeloDimensional.add(newMenuItem("Visualizar Modelo", 'i', new VisualizadorModelo()));
		
		// código adicionado em 10/06/2011 por Mirela T. Cazzolato.
		modeloDimensional.add(newMenuItem("Ajustar Modelo", 'j', new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent arg0)
				{
					add(createInternalFrame(new AjustarModelo()));
				}
			}));
		// fim do código.

		/***
		modeloDimensional.addSeparator();

		modeloDimensional.add(newMenuItem("Gerar Visões", 'v', new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				add(createInternalFrame(new GeradorVisoes()));
			}
		}));
		***/

		modeloDimensional.addSeparator();
		modeloDimensional.add(newMenuItem("Excluir Modelo", 'e', new ExcluirModelo()));

		JMenu visoes = new JMenu("Visões");
		cadastro.setMnemonic('V');
		menuBar.add(visoes);

		visoes.add(newMenuItem("Selecionar Visões", 'v', new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e)
			{
				try
				{
					add(createInternalFrame(new SelecionarVisoes()));
				}
				catch (CancelOpenException ex)
				{
				}
			}
		}));

		visoes.add(newMenuItem("Relatório de Configurações", 'r', new RelatorioConfiguracoes()));
        
		
		setJMenuBar(menuBar);

		pack();
		setSize(700, 590);
		setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);
	}
}
