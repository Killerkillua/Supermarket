package lyons.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import lyons.gui.panel.DailySalesPanel;
import lyons.gui.panel.GoodsPanel;
import lyons.gui.panel.LoginPanel;
import lyons.gui.panel.MainMenuPanel;
import lyons.gui.panel.ManagementMenuPanel;
import lyons.gui.panel.SalesManPanel;
import lyons.gui.panel.SettlementPanel;

/**
 * 主窗口
 */
public final class MainFrame extends JFrame
{
	private static final long serialVersionUID = 1L;

	public static final String CARD_MAIN_MENU = "MAIN_MENU";
	public static final String CARD_GOODS = "GOODS";
	public static final String CARD_LOGIN = "LOGIN";
	public static final String CARD_SETTLEMENT = "SETTLEMENT";
	public static final String CARD_MANAGEMENT = "MANAGEMENT";
	public static final String CARD_SALESMAN = "SALESMAN";
	public static final String CARD_DAILY_SALES = "DAILY_SALES";

	private final CardLayout cardLayout = new CardLayout();
	private final JPanel contentPanel = new JPanel(cardLayout);
	private final JLabel statusLabel = new JLabel("就绪", SwingConstants.LEFT);

	private int currentSalesManId = -1;
	private SettlementPanel settlementPanel;

	public MainFrame()
	{
		setTitle("商超购物管理系统");
		setSize(900, 600);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLayout(new BorderLayout());

		contentPanel.add(new MainMenuPanel(this), CARD_MAIN_MENU);
		contentPanel.add(new GoodsPanel(this), CARD_GOODS);
		contentPanel.add(new LoginPanel(this), CARD_LOGIN);
		settlementPanel = new SettlementPanel(this);
		contentPanel.add(settlementPanel, CARD_SETTLEMENT);
		contentPanel.add(new ManagementMenuPanel(this), CARD_MANAGEMENT);
		contentPanel.add(new SalesManPanel(this), CARD_SALESMAN);
		contentPanel.add(new DailySalesPanel(this), CARD_DAILY_SALES);

		statusLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
		add(contentPanel, BorderLayout.CENTER);
		add(statusLabel, BorderLayout.SOUTH);
	}

	public void showCard(String cardName)
	{
		cardLayout.show(contentPanel, cardName);
		updateStatusForCard(cardName);
		if (CARD_DAILY_SALES.equals(cardName))
		{
			DailySalesPanel panel = findDailySalesPanel();
			if (panel != null)
			{
				panel.refreshData();
			}
		}
		if (CARD_SETTLEMENT.equals(cardName))
		{
			settlementPanel.resetForNewSession();
		}
		if (CARD_LOGIN.equals(cardName))
		{
			LoginPanel loginPanel = findLoginPanel();
			if (loginPanel != null)
			{
				loginPanel.resetAttempts();
			}
		}
	}

	public void setStatus(String text)
	{
		statusLabel.setText(text);
	}

	public int getCurrentSalesManId()
	{
		return currentSalesManId;
	}

	public void setCurrentSalesManId(int salesManId)
	{
		this.currentSalesManId = salesManId;
	}

	private void updateStatusForCard(String cardName)
	{
		if (CARD_MAIN_MENU.equals(cardName))
		{
			setStatus("主菜单");
		} else if (CARD_GOODS.equals(cardName))
		{
			setStatus("商品维护");
		} else if (CARD_LOGIN.equals(cardName))
		{
			setStatus("前台收银 - 登录");
		} else if (CARD_SETTLEMENT.equals(cardName))
		{
			setStatus("前台收银 - 购物结算");
		} else if (CARD_MANAGEMENT.equals(cardName))
		{
			setStatus("商品管理");
		} else if (CARD_SALESMAN.equals(cardName))
		{
			setStatus("售货员管理");
		} else if (CARD_DAILY_SALES.equals(cardName))
		{
			setStatus("当日销售列表");
		}
	}

	private DailySalesPanel findDailySalesPanel()
	{
		for (int i = 0; i < contentPanel.getComponentCount(); i++)
		{
			if (contentPanel.getComponent(i) instanceof DailySalesPanel)
			{
				return (DailySalesPanel) contentPanel.getComponent(i);
			}
		}
		return null;
	}

	private LoginPanel findLoginPanel()
	{
		for (int i = 0; i < contentPanel.getComponentCount(); i++)
		{
			if (contentPanel.getComponent(i) instanceof LoginPanel)
			{
				return (LoginPanel) contentPanel.getComponent(i);
			}
		}
		return null;
	}
}
