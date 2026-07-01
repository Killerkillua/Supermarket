package lyons.gui.panel;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import lyons.gui.util.DialogUtil;
import lyons.gui.util.InputValidator;
import lyons.service.SalesManService;

/**
 * 添加售货员对话框
 */
public final class SalesManFormDialog extends JDialog
{
	private static final long serialVersionUID = 1L;

	private final SalesManService salesManService;
	private final JTextField nameField = new JTextField(16);
	private final JPasswordField passwordField = new JPasswordField(16);
	private boolean saved;

	public SalesManFormDialog(java.awt.Frame owner, SalesManService salesManService)
	{
		super(owner, "添加售货员", true);
		this.salesManService = salesManService;
		setSize(360, 200);
		setLocationRelativeTo(owner);
		setLayout(new BorderLayout(8, 8));

		JPanel form = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		form.add(new JLabel("售货员姓名:"), gbc);
		gbc.gridx = 1;
		form.add(nameField, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		form.add(new JLabel("售货员密码:"), gbc);
		gbc.gridx = 1;
		form.add(passwordField, gbc);

		add(form, BorderLayout.CENTER);
		add(buildButtonPanel(), BorderLayout.SOUTH);
	}

	private JPanel buildButtonPanel()
	{
		JPanel buttons = new JPanel();
		JButton okBtn = new JButton("确定");
		okBtn.addActionListener(e -> onOk());
		JButton cancelBtn = new JButton("取消");
		cancelBtn.addActionListener(e -> dispose());
		buttons.add(okBtn);
		buttons.add(cancelBtn);
		return buttons;
	}

	private void onOk()
	{
		String name = nameField.getText().trim();
		String password = new String(passwordField.getPassword());
		if (!InputValidator.isNotBlank(name) || !InputValidator.isNotBlank(password))
		{
			DialogUtil.showError(this, "姓名和密码不能为空");
			return;
		}
		if (salesManService.addSalesMan(name, password))
		{
			DialogUtil.showInfo(this, "您已成功添加售货员到数据库");
			saved = true;
			dispose();
		} else
		{
			DialogUtil.showError(this, "添加售货员失败");
		}
	}

	public boolean isSaved()
	{
		return saved;
	}
}
