package lyons.gui.util;

import java.awt.Component;

import javax.swing.JOptionPane;

/**
 * 对话框工具
 */
public final class DialogUtil
{
	private DialogUtil()
	{
	}

	public static void showInfo(Component parent, String message)
	{
		JOptionPane.showMessageDialog(parent, message, "提示", JOptionPane.INFORMATION_MESSAGE);
	}

	public static void showError(Component parent, String message)
	{
		JOptionPane.showMessageDialog(parent, message, "错误", JOptionPane.ERROR_MESSAGE);
	}

	public static boolean confirm(Component parent, String message)
	{
		int result = JOptionPane.showConfirmDialog(parent, message, "确认",
				JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
		return result == JOptionPane.YES_OPTION;
	}
}
