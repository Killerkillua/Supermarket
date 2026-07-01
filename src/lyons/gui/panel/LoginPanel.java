package lyons.gui.panel;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import lyons.entity.SalesMan;
import lyons.gui.MainFrame;
import lyons.gui.util.DialogUtil;
import lyons.gui.util.InputValidator;
import lyons.service.SalesManService;

/**
 * 收银登录面板
 */
public final class LoginPanel extends JPanel
{
	private static final long serialVersionUID = 1L;

	private final MainFrame frame;
	private final SalesManService salesManService = new SalesManService();
	private final JTextField usernameField = new JTextField(16);
	private final JPasswordField passwordField = new JPasswordField(16);
	private final JLabel attemptsLabel = new JLabel("剩余登录次数：3");
	private int loginAttempts = 3;

	public LoginPanel(MainFrame frame)
	{
		this.frame = frame;
		setLayout(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(8, 8, 8, 8);
		gbc.anchor = GridBagConstraints.WEST;

		gbc.gridx = 0;
		gbc.gridy = 0;
		add(new JLabel("用户名:"), gbc);
		gbc.gridx = 1;
		add(usernameField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		add(new JLabel("密码:"), gbc);
		gbc.gridx = 1;
		add(passwordField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.gridwidth = 2;
		add(attemptsLabel, gbc);

		JButton loginBtn = new JButton("登录");
		loginBtn.addActionListener(e -> onLogin());
		gbc.gridy = 3;
		add(loginBtn, gbc);

		JButton backBtn = new JButton("返回主菜单");
		backBtn.addActionListener(e -> {
			resetAttempts();
			frame.showCard(MainFrame.CARD_MAIN_MENU);
		});
		gbc.gridy = 4;
		add(backBtn, gbc);
	}

	private void onLogin()
	{
		String username = usernameField.getText().trim();
		String password = new String(passwordField.getPassword());
		if (!InputValidator.isNotBlank(username) || !InputValidator.isNotBlank(password))
		{
			DialogUtil.showError(this, "请输入用户名和密码");
			return;
		}

		SalesMan salesMan = salesManService.login(username, password);
		if (salesMan != null)
		{
			frame.setCurrentSalesManId(salesMan.getSId());
			usernameField.setText("");
			passwordField.setText("");
			resetAttempts();
			frame.showCard(MainFrame.CARD_SETTLEMENT);
			return;
		}

		loginAttempts--;
		attemptsLabel.setText("剩余登录次数：" + loginAttempts);
		if (loginAttempts <= 0)
		{
			DialogUtil.showError(this, "您已被强制退出系统！！");
			System.exit(0);
		} else
		{
			DialogUtil.showError(this, "用户名或密码错误");
		}
	}

	public void resetAttempts()
	{
		loginAttempts = 3;
		attemptsLabel.setText("剩余登录次数：3");
	}
}
