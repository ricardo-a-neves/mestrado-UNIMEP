package dw.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingUtilities;

import dw.dao.BancoDados;
import dw.dao.Dao;


public class ImportadorMetaDados implements ActionListener
{
	private class Importador extends Thread
	{
		@Override
		public void run()
		{
			try
			{
				try
				{
					Dao dao = Application.newDao();
					try
					{
						dao.importMetaDados(bd, new ActionListener() {
							@Override
							public void actionPerformed(final ActionEvent e)
							{
								if (frame.isCancelled())
									throw new RuntimeException("Ação cancelada pelo usuário.");
		
								try
								{
									SwingUtilities.invokeAndWait(new Runnable() {
										@Override
										public void run() {
											frame.setMessage(e.getActionCommand());
										}
									});
								}
								catch (InvocationTargetException ex)
								{
									Application.showException(ex);
								}
								catch (InterruptedException  ex)
								{
									Application.showException(ex);
								}
							}
						});
					}
					finally
					{
						dao.close();
					}
				}
				finally
				{
					SwingUtilities.invokeAndWait(new Runnable() {
						@Override
						public void run() {
							synchronized (ImportadorMetaDados.this)
							{
								fim = true;
								frame.dispose();
							}
						}
					});
				}

				SwingUtilities.invokeAndWait(new Runnable() {
					@Override
					public void run() {
						Application.showMessage("Metadados importado com sucesso.");							
					}
				});
			}
			catch (Exception ex)
			{
				Application.showException(ex);
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		Dao dao = Application.newDao();
		try
		{
			bd = CadBancoDados.selecionar(dao);
			if (bd == null)
				return;
		}
		finally
		{
			dao.close();
		}

		frame = new ProgressFrame("Importando metadados");
		frame.setMessage("Iniciando processo");

		fim = false;

		new Importador().start();

		synchronized (this)
		{
			if (!fim)
				frame.setVisible(true);
		}
	}

	private boolean fim;
	private ProgressFrame frame;
	private BancoDados bd;
}
