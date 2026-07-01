package lyons.gui.panel;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JPanel;

import lyons.gui.MainFrame;

/**
 * 主菜单面板
 */
public final class MainMenuPanel extends JPanel
{
	private static final long serialVersionUID = 1L;

	public MainMenuPanel(MainFrame frame)
	{
		setLayout(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1;

		JButton goodsBtn = new JButton("商品维护");
		goodsBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_GOODS));
		gbc.gridy = 0;
		add(goodsBtn, gbc);

		JButton checkoutBtn = new JButton("前台收银");
		checkoutBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_LOGIN));
		gbc.gridy = 1;
		add(checkoutBtn, gbc);

		JButton managementBtn = new JButton("商品管理");
		managementBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_MANAGEMENT));
		gbc.gridy = 2;
		add(managementBtn, gbc);

		JButton exitBtn = new JButton("退出系统");
		exitBtn.addActionListener(e -> System.exit(0));
		gbc.gridy = 3;
		add(exitBtn, gbc);
	}
}
