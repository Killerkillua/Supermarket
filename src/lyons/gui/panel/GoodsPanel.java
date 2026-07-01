package lyons.gui.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import lyons.entity.Goods;
import lyons.gui.MainFrame;
import lyons.gui.util.DialogUtil;
import lyons.gui.util.TableBuilder;
import lyons.service.GoodsService;

/**
 * 商品维护面板
 */
public final class GoodsPanel extends JPanel
{
	private static final long serialVersionUID = 1L;

	private static final String[] COLUMNS = { "商品编号", "商品名称", "商品价格", "商品数量", "备注" };
	private static final String[] QUERY_OPTIONS = { "全部", "数量升序", "价格升序", "关键字查询" };

	private final MainFrame frame;
	private final GoodsService goodsService = new GoodsService();
	private final DefaultTableModel tableModel = TableBuilder.createModel(COLUMNS, new Object[0][]);
	private final JTable table = new JTable(tableModel);
	private final JComboBox<String> queryCombo = new JComboBox<String>(QUERY_OPTIONS);
	private final JTextField keywordField = new JTextField(12);

	public GoodsPanel(MainFrame frame)
	{
		this.frame = frame;
		setLayout(new BorderLayout(8, 8));
		add(buildToolbar(), BorderLayout.NORTH);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		add(new JScrollPane(table), BorderLayout.CENTER);
		updateKeywordFieldState();
		refreshAll();
	}

	private JPanel buildToolbar()
	{
		JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));

		JButton addBtn = new JButton("添加");
		addBtn.addActionListener(e -> onAdd());
		toolbar.add(addBtn);

		JButton editBtn = new JButton("修改");
		editBtn.addActionListener(e -> onEdit());
		toolbar.add(editBtn);

		JButton deleteBtn = new JButton("删除");
		deleteBtn.addActionListener(e -> onDelete());
		toolbar.add(deleteBtn);

		toolbar.add(new JLabel("查询方式:"));
		queryCombo.addActionListener(e -> updateKeywordFieldState());
		toolbar.add(queryCombo);

		toolbar.add(new JLabel("关键字:"));
		keywordField.setEnabled(false);
		toolbar.add(keywordField);

		JButton queryBtn = new JButton("查询");
		queryBtn.addActionListener(e -> onQuery());
		toolbar.add(queryBtn);

		JButton refreshBtn = new JButton("刷新");
		refreshBtn.addActionListener(e -> refreshAll());
		toolbar.add(refreshBtn);

		JButton backBtn = new JButton("返回主菜单");
		backBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_MAIN_MENU));
		toolbar.add(backBtn);

		return toolbar;
	}

	private void updateKeywordFieldState()
	{
		boolean keywordMode = queryCombo.getSelectedIndex() == 3;
		keywordField.setEnabled(keywordMode);
	}

	private void onAdd()
	{
		GoodsFormDialog dialog = new GoodsFormDialog(frame, goodsService);
		dialog.setVisible(true);
		if (dialog.isSaved())
		{
			refreshAll();
		}
	}

	private void onEdit()
	{
		Goods goods = getSelectedGoods();
		if (goods == null)
		{
			DialogUtil.showError(this, "请先选择要修改的商品");
			return;
		}
		GoodsEditDialog dialog = new GoodsEditDialog(frame, goodsService, goods);
		dialog.setVisible(true);
		if (dialog.isSaved())
		{
			refreshAll();
		}
	}

	private void onDelete()
	{
		Goods goods = getSelectedGoods();
		if (goods == null)
		{
			DialogUtil.showError(this, "请先选择要删除的商品");
			return;
		}
		if (!DialogUtil.confirm(this, "确认删除商品：" + goods.getGname() + "？"))
		{
			return;
		}
		if (goodsService.deleteGoods(goods.getGid()))
		{
			DialogUtil.showInfo(this, "已成功删除该商品");
			refreshAll();
		} else
		{
			DialogUtil.showError(this, "删除该商品失败");
		}
	}

	private void onQuery()
	{
		int index = queryCombo.getSelectedIndex();
		List<Goods> list;
		switch (index)
		{
		case 0:
			list = goodsService.listAll();
			break;
		case 1:
			list = goodsService.queryGoodsSorted(1);
			break;
		case 2:
			list = goodsService.queryGoodsSorted(2);
			break;
		case 3:
			String keyword = keywordField.getText().trim();
			if (keyword.isEmpty())
			{
				DialogUtil.showError(this, "请输入商品关键字");
				return;
			}
			list = goodsService.searchByKeyword(keyword);
			break;
		default:
			return;
		}
		if (list == null || list.isEmpty())
		{
			DialogUtil.showError(this, "您查询的商品不存在");
		}
		loadTable(list);
	}

	private void refreshAll()
	{
		loadTable(goodsService.listAll());
	}

	private void loadTable(List<Goods> list)
	{
		Object[][] data = TableBuilder.fromGoodsList(list);
		tableModel.setDataVector(data, COLUMNS);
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
}
