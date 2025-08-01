package dw.ui;

import java.awt.Font;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Properties;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import dw.dao.Dao;


public class Application
{
	public static final String TITLE = "WAVE - Warehouse And View Engeneering";

	public static void main(String[] args) throws Exception
	{
		setupProperties();
		setupFonts();

		SwingUtilities.invokeLater(new Runnable() {
			public void run()
			{
				Principal principal = new Principal();
				principal.setVisible(true);
			}
		});

		newDao().close();
	}

	public static void showException(Throwable e)
	{
		e.printStackTrace(System.err);
		JOptionPane.showMessageDialog(null, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
	}

	public static void showMessage(String message)
	{
		JOptionPane.showMessageDialog(null, message, TITLE, JOptionPane.INFORMATION_MESSAGE);
	}

	public static boolean confirmMessage(String message)
	{
		return JOptionPane.showConfirmDialog(null, message, TITLE,
			JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE) == JOptionPane.YES_OPTION;
	}

	public static String inputMessage(String message, String value)
	{
		return JOptionPane.showInputDialog(null, message, value);
	}

	public static Dao newDao()
	{
		try
		{
			return new Dao(properties);
		}
		catch (Exception e)
		{
			throw new RuntimeException(e);
		}
	}

	private static void setupFonts()
	{
		Font font = new Font("Tahoma", Font.PLAIN, 11);
		Enumeration<Object> keys = UIManager.getDefaults().keys();

		while (keys.hasMoreElements())
		{
			Object key = keys.nextElement();
			Object value = UIManager.get (key);

			if (value instanceof javax.swing.plaf.FontUIResource)
				UIManager.put (key, font);
		}    
	}

	private static void setupProperties() throws IOException
	{
		String dir;
		if (System.getProperty("os.name").toLowerCase().startsWith("windows"))
			dir = System.getenv("APPDATA") + "/DW";
		else
			dir = System.getProperty("user.home") + "/.dw";

		InputStream propertiesStream = new FileInputStream(dir + "/dw.properties");
		try
		{
			properties = new Properties();
			properties.load(propertiesStream);
		}
		finally
		{
			propertiesStream.close();
		}

		String[] classNames = properties.getProperty("jdbc.classes").split("\\;");
		for (String className : classNames)
		{
			try
			{
				Application.class.getClassLoader().loadClass(className).newInstance();
			}
			catch (Exception e)
			{
				System.err.println("Erro ao carregar classe " + className);
				e.printStackTrace(System.err);
			}
		}
	}

	private static Properties properties;
}
