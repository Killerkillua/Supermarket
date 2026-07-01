package lyons.gui.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import lyons.entity.Goods;
import lyons.gui.MainFrame;
import lyons.gui.util.DialogUtil;
import lyons.gui.util.InputValidator;
import lyons.gui.util.TableBuilder;
import lyons.service.CheckoutResult;
import lyons.service.CheckoutService;
import lyons.service.GoodsService;
import lyons.tools.Arith;

/**
 * 购物结算面板
 */
public final class SettlementPanel extends JPanel
{
	private static final long serialVersionUID = 1L;

	private static final String[] COLUMNS = { "商品编号", "商品名称", "商品价格", "商品数量", "备注" };

	private final MainFrame frame;
	private final GoodsService goodsService = new GoodsService();
	private final CheckoutService checkoutService = new CheckoutService();
	private final DefaultTableModel tableModel = TableBuilder.createModel(COLUMNS, new Object[0][]);
	private final JTable table = new JTable(tableModel);
	private final JTextField keywordField = new JTextField(14);
	private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 1, 1));
	private final JLabel summaryLabel = new JLabel("请搜索并选择商品");
	private final JTextField paidField = new JTextField(10);
	private final JLabel changeLabel = new JLabel("找零：-");

	public SettlementPanel(MainFrame frame)
	{
		this.frame = frame;
		setLayout(new BorderLayout(8, 8));
		JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, buildSearchPanel(), buildCheckoutPanel());
		splitPane.setResizeWeight(0.55);
		add(splitPane, BorderLayout.CENTER);
		add(buildNavPanel(), BorderLayout.SOUTH);
	}

	private JPanel buildSearchPanel()
	{
		JPanel panel = new JPanel(new BorderLayout(8, 8));

		JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		searchBar.add(new JLabel("商品关键字:"));
		searchBar.add(keywordField);
		JButton searchBtn = new JButton("搜索");
		searchBtn.addActionListener(e -> onSearch());
		searchBar.add(searchBtn);
		panel.add(searchBar, BorderLayout.NORTH);

		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.getSelectionModel().addListSelectionListener(new ListSelectionListener()
		{
			@Override
			public void valueChanged(ListSelectionEvent e)
			{
				if (!e.getValueIsAdjusting())
				{
					updateSummary();
				}
			}
		});
		panel.add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel quantityBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		quantityBar.add(new JLabel("购买数量:"));
		quantityBar.add(quantitySpinner);
		quantitySpinner.addChangeListener(e -> updateSummary());
		panel.add(quantityBar, BorderLayout.SOUTH);
		return panel;
	}

	private JPanel buildCheckoutPanel()
	{
		JPanel panel = new JPanel(new BorderLayout(8, 8));
		panel.add(summaryLabel, BorderLayout.NORTH);

		JPanel payPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		payPanel.add(new JLabel("实付金额:"));
		payPanel.add(paidField);
		JButton checkoutBtn = new JButton("确认购买");
		checkoutBtn.addActionListener(e -> onCheckout());
		payPanel.add(checkoutBtn);
		payPanel.add(changeLabel);
		panel.add(payPanel, BorderLayout.CENTER);
		return panel;
	}

	private JPanel buildNavPanel()
	{
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		JButton continueBtn = new JButton("继续购物");
		continueBtn.addActionListener(e -> resetForNewSession());
		panel.add(continueBtn);

		JButton backLoginBtn = new JButton("返回登录");
		backLoginBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_LOGIN));
		panel.add(backLoginBtn);

		JButton backMainBtn = new JButton("返回主菜单");
		backMainBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_MAIN_MENU));
		panel.add(backMainBtn);
		return panel;
	}

	public void resetForNewSession()
	{
		keywordField.setText("");
		paidField.setText("");
		changeLabel.setText("找零：-");
		summaryLabel.setText("请搜索并选择商品");
		tableModel.setDataVector(new Object[0][], COLUMNS);
		quantitySpinner.setModel(new SpinnerNumberModel(1, 1, 1, 1));
	}

	private void onSearch()
	{
		String keyword = keywordField.getText().trim();
		if (!InputValidator.isNotBlank(keyword))
		{
			DialogUtil.showError(this, "请输入商品关键字");
			return;
		}

		int status = goodsService.resolveSettlementSelection(keyword);
		if (status == -3)
		{
			DialogUtil.showError(this, "查无此商品");
			tableModel.setDataVector(new Object[0][], COLUMNS);
			return;
		}
		if (status == -1)
		{
			DialogUtil.showError(this, "该商品已售空");
			tableModel.setDataVector(new Object[0][], COLUMNS);
			return;
		}

		List<Goods> available = goodsService.searchAvailableGoods(keyword);
		loadTable(available);
		if (status > 0 && available.size() == 1)
		{
			table.setRowSelectionInterval(0, 0);
		}
		updateSummary();
	}

	private void loadTable(List<Goods> list)
	{
		tableModel.setDataVector(TableBuilder.fromGoodsList(list), COLUMNS);
	}

	private Goods getSelectedGoods()
	{
		int row = table.getSelectedRow();
		if (row < 0)
		{
			return null;
		}
		int gid = (Integer) tableModel.getValueAt(row, 0);
		String gname = (String) tableModel.getValueAt(row, 1);
		double gprice = Double.parseDouble((String) tableModel.getValueAt(row, 2));
		int gnum = (Integer) tableModel.getValueAt(row, 3);
		return new Goods(gid, gname, gprice, gnum);
	}

	private void updateSummary()
	{
		Goods goods = getSelectedGoods();
		if (goods == null)
		{
			summaryLabel.setText("请搜索并选择商品");
			quantitySpinner.setModel(new SpinnerNumberModel(1, 1, 1, 1));
			return;
		}
		int max = Math.max(goods.getGnum(), 1);
		int current = Math.min((Integer) quantitySpinner.getValue(), max);
		quantitySpinner.setModel(new SpinnerNumberModel(current, 1, max, 1));
		int quantity = (Integer) quantitySpinner.getValue();
		double total = Arith.mul(quantity, goods.getGprice());
		summaryLabel.setText(String.format("商品：%s  单价：%.2f  数量：%d  总价：%.2f",
				goods.getGname(), goods.getGprice(), quantity, total));
	}

	private void onCheckout()
	{
		Goods goods = getSelectedGoods();
		if (goods == null)
		{
			DialogUtil.showError(this, "请先选择商品");
			return;
		}

		int quantity = (Integer) quantitySpinner.getValue();
		if (quantity > goods.getGnum())
		{
			DialogUtil.showError(this, "仓库储备不足！！");
			return;
		}

		Double paid = InputValidator.parsePrice(paidField.getText().trim());
		if (paid == null)
		{
			DialogUtil.showError(this, "实付金额格式有误，请保留小数点后两位");
			return;
		}

		CheckoutResult result = checkoutService.checkout(
				goods.getGid(), frame.getCurrentSalesManId(), quantity, paid);
		if (result.isSuccess())
		{
			changeLabel.setText("找零：" + String.format("%.2f", result.getChange()));
			DialogUtil.showInfo(this, result.getMessage() + "\n找零：" + String.format("%.2f", result.getChange()));
			onSearch();
		} else
		{
			DialogUtil.showError(this, result.getMessage());
		}
	}
}
