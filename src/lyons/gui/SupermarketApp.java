package lyons.gui;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import lyons.db.DbClose;
import lyons.db.DbConn;

/**
 * GUI 程序入口
 */
public final class SupermarketApp
{
	private SupermarketApp()
	{
	}

	public static void main(String[] args)
	{
		java.sql.Connection conn = DbConn.getconn();
		if (conn == null)
		{
			JOptionPane.showMessageDialog(null,
					"无法连接 Oracle 数据库，请检查服务与 scott 账号配置。",
					"连接失败", JOptionPane.ERROR_MESSAGE);
			System.exit(1);
		}
		DbClose.addClose(null, conn);

		SwingUtilities.invokeLater(() -> {
			try
			{
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			} catch (Exception ignored)
			{
			}
			new MainFrame().setVisible(true);
		});
	}
}
