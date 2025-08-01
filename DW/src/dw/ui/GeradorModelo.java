package dw.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import dw.dao.Assunto;
import dw.dao.Dao;


public class GeradorModelo implements ActionListener
{
	@Override
	public void actionPerformed(ActionEvent e)
	{
		try
		{
			Dao dao = Application.newDao();
			try
			{
				Assunto assunto = Assistente.selecionarAssunto(dao, true);
				if (assunto == null)
					return;
		
				assunto = assunto.getId() == null ? null : assunto;
	
				dao.gerarModelo(assunto);

				if (Application.confirmMessage("Modelo gerado com sucesso. Deseja visualizá-lo?"))
					VisualizadorModelo.visualizar(dao, assunto);
			}
			finally
			{
				dao.close();
			}
		}
		catch (Exception ex)
		{
			Application.showException(ex);
		}
	}
}
