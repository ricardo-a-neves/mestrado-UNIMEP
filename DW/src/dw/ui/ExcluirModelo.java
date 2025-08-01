package dw.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import dw.dao.Assunto;
import dw.dao.Dao;


public class ExcluirModelo implements ActionListener
{
	@Override
	public void actionPerformed(ActionEvent e)
	{
		try
		{
			Dao dao = Application.newDao();
			try
			{
				Assunto assunto = Assistente.selecionarAssunto(dao, false);
				if (assunto == null)
					return;
	
				dao.deleteModelo(assunto);
			}
			finally
			{
				dao.close();
			}

			Application.showMessage("Exclusão efetuada com sucesso.");
		}
		catch (Exception ex)
		{
			Application.showException(ex);
		}
	}

}
