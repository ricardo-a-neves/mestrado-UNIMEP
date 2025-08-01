package dw.ui;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;


public class Wizard extends TopLevelPanel
{
	public Wizard(String titulo, boolean resizable, String texto)
	{
		super(titulo, resizable);

		header = new JPanel();
		header.setBackground(Color.WHITE);
		header.setBorder(new EmptyBorder(10, 10, 10, 10));
		header.setLayout(new BorderLayout());

		headerLabel = new JLabel(texto);
		header.add(headerLabel, BorderLayout.WEST);

		footer = new JPanel();
		content = new JPanel();

		setLayout(new BorderLayout());

		add(header, BorderLayout.NORTH);
		add(footer, BorderLayout.SOUTH);
		add(content, BorderLayout.CENTER);
	}

	public JPanel getFooter()
	{
		return footer;
	}

	public JPanel getContent()
	{
		return content;
	}

	public void setHeaderText(String text)
	{
		headerLabel.setText(text);
	}

	private JPanel header;
	private JLabel headerLabel;
	private JPanel footer;
	private JPanel content;
}
