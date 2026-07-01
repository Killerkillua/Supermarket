package lyons.gui.panel;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JPanel;

import lyons.gui.MainFrame;

/**
 * 商品管理子菜单
 */
public final class ManagementMenuPanel extends JPanel
{
	private static final long serialVersionUID = 1L;

	public ManagementMenuPanel(MainFrame frame)
	{
		setLayout(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1;

		JButton salesManBtn = new JButton("售货员管理");
		salesManBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_SALESMAN));
		gbc.gridy = 0;
		add(salesManBtn, gbc);

		JButton dailySalesBtn = new JButton("列出当日卖出列表");
		dailySalesBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_DAILY_SALES));
		gbc.gridy = 1;
		add(dailySalesBtn, gbc);

		JButton backBtn = new JButton("返回主菜单");
		backBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_MAIN_MENU));
		gbc.gridy = 2;
		add(backBtn, gbc);
	}
}
