package lyons.gui.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import lyons.dao.GsalesDao;
import lyons.entity.Gsales;
import lyons.gui.MainFrame;
import lyons.gui.util.DialogUtil;
import lyons.gui.util.TableBuilder;

/**
 * 当日销售列表面板
 */
public final class DailySalesPanel extends JPanel
{
	private static final long serialVersionUID = 1L;

	private static final String[] COLUMNS = { "商品名称", "商品价格", "商品数量", "销量", "备注" };

	private final MainFrame frame;
	private final GsalesDao gsalesDao = new GsalesDao();
	private final DefaultTableModel tableModel = TableBuilder.createModel(COLUMNS, new Object[0][]);
	private final JTable table = new JTable(tableModel);

	public DailySalesPanel(MainFrame frame)
	{
		this.frame = frame;
		setLayout(new BorderLayout(8, 8));
		add(new JScrollPane(table), BorderLayout.CENTER);
		add(buildNavPanel(), BorderLayout.SOUTH);
	}

	private JPanel buildNavPanel()
	{
		JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
		JButton refreshBtn = new JButton("刷新");
		refreshBtn.addActionListener(e -> refreshData());
		panel.add(refreshBtn);

		JButton backBtn = new JButton("返回");
		backBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_MANAGEMENT));
		panel.add(backBtn);
		return panel;
	}

	public void refreshData()
	{
		List<Gsales> list = gsalesDao.dailyGsales();
		if (list == null || list.isEmpty())
		{
			tableModel.setDataVector(new Object[0][], COLUMNS);
			DialogUtil.showError(this, "今日无商品售出");
			return;
		}
		tableModel.setDataVector(TableBuilder.fromGsalesList(list), COLUMNS);
	}
}
