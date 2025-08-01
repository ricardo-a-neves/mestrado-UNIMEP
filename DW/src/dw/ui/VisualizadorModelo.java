package dw.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;

import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

import dw.dao.Assunto;
import dw.dao.Dao;
import dw.dao.Modelo;


public class VisualizadorModelo implements ActionListener
{
	@Override
	public void actionPerformed(ActionEvent e)
	{
		Dao dao = Application.newDao();
		try
		{
			Assunto assunto = Assistente.selecionarAssunto(dao, true);
			if (assunto == null)
				return;

			visualizar(dao, assunto.getId() == null ? null : assunto);
		}
		finally
		{
			dao.close();
		}
	}

	public static void visualizar(Dao dao, Assunto assunto)
	{
		try
		{
			HashMap<Object, Object> params = new HashMap<Object, Object>();
			if (assunto != null)
				params.put("ASSUNTO_ID", assunto.getId());
			else
				params.put("ASSUNTO_ID", null);

			JasperPrint jasperPrint = JasperFillManager.fillReport(
				(JasperReport) JRLoader.loadObject(VisualizadorModelo.class.getClassLoader().getResource("reports/Modelo.jasper")),
				params, dao.getConnection());

			JasperViewer.viewReport(jasperPrint, false);
		}
		catch (Exception ex)
		{
			Application.showException(ex);
		}
	}
}
