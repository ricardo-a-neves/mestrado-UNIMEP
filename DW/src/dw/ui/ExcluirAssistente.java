package dw.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import dw.dao.Dao;
import dw.dao.Projeto;


public class ExcluirAssistente implements ActionListener
{
	@Override
	public void actionPerformed(ActionEvent e)
	{
		try
		{
			Dao dao = Application.newDao();
			try
			{
				Projeto projeto = Assistente.selecionar(dao);
				if (projeto == null)
					return;

				dao.deleteProjeto(projeto);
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
