package dw.ui;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JDialog;
import javax.swing.JLabel;


public class ProgressFrame extends JDialog
{
	public ProgressFrame(String title)
	{
		setTitle(title);
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		setSize(380, 100);
		setLocationRelativeTo(null);
		setModal(true);

		label = new JLabel();
		label.setHorizontalAlignment(JLabel.CENTER);
		add(label);

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e)
			{
				cancelled = true;
			}
		});
	}

	public void setMessage(String message)
	{
		label.setText(message);
	}

	public boolean isCancelled()
	{
		return cancelled;
	}

	private boolean cancelled = false;
	private JLabel label;
}
