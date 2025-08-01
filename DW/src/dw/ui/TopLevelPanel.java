package dw.ui;

import javax.swing.JInternalFrame;
import javax.swing.JPanel;


public class TopLevelPanel extends JPanel
{
	public TopLevelPanel(String title, boolean resizable)
	{
		this.title = title;
		this.resizable = resizable;
	}

	public void close()
	{
		frame.dispose();
	}

	public String getTitle()
	{
		return title;
	}

	public boolean isResizable()
	{
		return resizable;
	}

	public JInternalFrame getFrame()
	{
		return frame;
	}

	public void setFrame(JInternalFrame frame)
	{
		this.frame = frame;
	}

	public void onClosed()
	{
	}

	private String title;
	private boolean resizable;
	private JInternalFrame frame;
}
