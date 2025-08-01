package dw.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;
import java.util.HashMap;

import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

import dw.dao.Assunto;
import dw.dao.Dao;


public class RelatorioConfiguracoes implements ActionListener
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

			URL urlConfiguracoes = RelatorioConfiguracoes.class.getClassLoader().getResource(
				"reports/Configuracoes.jasper");
			URL urlConfiguracoesDim = RelatorioConfiguracoes.class.getClassLoader().getResource(
				"reports/ConfiguracoesDim.jasper");
			URL urlConfiguracoesVis = RelatorioConfiguracoes.class.getClassLoader().getResource(
				"reports/ConfiguracoesVis.jasper");

			params.put("SUBREPORT_DIM", urlConfiguracoesDim);
			params.put("SUBREPORT_VIS", urlConfiguracoesVis);

			JasperPrint jasperPrint = JasperFillManager.fillReport(
				(JasperReport) JRLoader.loadObject(urlConfiguracoes), params,
				dao.getConnection());

			JasperViewer.viewReport(jasperPrint, false);
		}
		catch (Exception ex)
		{
			Application.showException(ex);
		}
	}
}
