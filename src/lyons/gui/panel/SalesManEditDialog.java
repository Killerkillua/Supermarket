package lyons.gui.panel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import lyons.entity.SalesMan;
import lyons.gui.util.DialogUtil;
import lyons.gui.util.InputValidator;
import lyons.service.SalesManService;

/**
 * 修改售货员对话框
 */
public final class SalesManEditDialog extends JDialog
{
	private static final long serialVersionUID = 1L;

	private final SalesManService salesManService;
	private final SalesMan salesMan;
	private final JComboBox<String> fieldCombo = new JComboBox<String>(
			new String[] { "更改售货员-姓名", "更改售货员-密码" });
	private final CardLayout cardLayout = new CardLayout();
	private final JPanel valuePanel = new JPanel(cardLayout);
	private final JTextField nameField;
	private final JPasswordField passwordField;
	private boolean saved;

	public SalesManEditDialog(java.awt.Frame owner, SalesManService salesManService, SalesMan salesMan)
	{
		super(owner, "更改售货员", true);
		this.salesManService = salesManService;
		this.salesMan = salesMan;
		nameField = new JTextField(salesMan.getSName(), 16);
		passwordField = new JPasswordField(16);
		setSize(380, 220);
		setLocationRelativeTo(owner);
		setLayout(new BorderLayout(8, 8));

		JPanel form = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		gbc.gridx = 0;
		gbc.gridy = 0;
		form.add(new JLabel("修改项:"), gbc);
		gbc.gridx = 1;
		fieldCombo.addActionListener(e -> showFieldPanel());
		form.add(fieldCombo, gbc);

		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.gridwidth = 2;
		valuePanel.add(nameField, "NAME");
		valuePanel.add(passwordField, "PASSWORD");
		form.add(valuePanel, gbc);

		add(form, BorderLayout.CENTER);
		add(buildButtonPanel(), BorderLayout.SOUTH);
		showFieldPanel();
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

	private void showFieldPanel()
	{
		if (fieldCombo.getSelectedIndex() == 0)
		{
			cardLayout.show(valuePanel, "NAME");
		} else
		{
			cardLayout.show(valuePanel, "PASSWORD");
		}
	}

	private void onOk()
	{
		boolean ok;
		if (fieldCombo.getSelectedIndex() == 0)
		{
			String name = nameField.getText().trim();
			if (!InputValidator.isNotBlank(name))
			{
				DialogUtil.showError(this, "售货员姓名不能为空");
				return;
			}
			ok = salesManService.updateName(salesMan.getSId(), name);
		} else
		{
			String password = new String(passwordField.getPassword());
			if (!InputValidator.isNotBlank(password))
			{
				DialogUtil.showError(this, "售货员密码不能为空");
				return;
			}
			ok = salesManService.updatePassword(salesMan.getSId(), password);
		}

		if (ok)
		{
			DialogUtil.showInfo(this, "成功更新售货员信息至数据库");
			saved = true;
			dispose();
		} else
		{
			DialogUtil.showError(this, "更新售货员信息失败");
		}
	}

	public boolean isSaved()
	{
		return saved;
	}
}
