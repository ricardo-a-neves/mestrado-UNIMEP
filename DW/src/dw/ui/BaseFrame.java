package dw.ui;

import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenuItem;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;


public class BaseFrame extends JFrame
{
	public JInternalFrame createInternalFrame(final TopLevelPanel panel)
	{
		JInternalFrame frame = new JInternalFrame();
		panel.setFrame(frame);
		frame.setClosable(true);
		frame.setResizable(panel.isResizable());
		frame.setBounds(new Rectangle(
			new Point((getSize().width - panel.getSize().width) / 2,
					(getSize().height - panel.getSize().height) / 2),
			panel.getSize()));
		frame.setTitle(panel.getTitle());
		frame.setVisible(true);

		frame.add(panel);

		frame.addInternalFrameListener(new InternalFrameAdapter() {
			 @Override
			public void internalFrameClosed(InternalFrameEvent e)
			{
				panel.onClosed();
				super.internalFrameClosed(e);
			}
		});

		return frame;
	}

	protected JMenuItem newMenuItem(String text, char mnemonic, ActionListener listener)
	{
		JMenuItem item = new JMenuItem(text, mnemonic);
		item.addActionListener(listener);
		return item;
	}
}
