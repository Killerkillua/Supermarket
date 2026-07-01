package lyons.gui.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import lyons.entity.SalesMan;
import lyons.gui.MainFrame;
import lyons.gui.util.DialogUtil;
import lyons.gui.util.TableBuilder;
import lyons.service.SalesManService;

/**
 * 售货员管理面板
 */
public final class SalesManPanel extends JPanel
{
	private static final long serialVersionUID = 1L;

	private static final String[] COLUMNS = { "售货员编号", "售货员姓名", "售货员密码" };

	private final MainFrame frame;
	private final SalesManService salesManService = new SalesManService();
	private final DefaultTableModel tableModel = TableBuilder.createModel(COLUMNS, new Object[0][]);
	private final JTable table = new JTable(tableModel);
	private final JTextField keywordField = new JTextField(12);

	public SalesManPanel(MainFrame frame)
	{
		this.frame = frame;
		setLayout(new BorderLayout(8, 8));
		add(buildToolbar(), BorderLayout.NORTH);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		add(new JScrollPane(table), BorderLayout.CENTER);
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

		toolbar.add(new JLabel("关键字:"));
		toolbar.add(keywordField);

		JButton queryBtn = new JButton("查询");
		queryBtn.addActionListener(e -> onQuery());
		toolbar.add(queryBtn);

		JButton refreshBtn = new JButton("刷新");
		refreshBtn.addActionListener(e -> refreshAll());
		toolbar.add(refreshBtn);

		JButton backBtn = new JButton("返回");
		backBtn.addActionListener(e -> frame.showCard(MainFrame.CARD_MANAGEMENT));
		toolbar.add(backBtn);

		return toolbar;
	}

	private void onAdd()
	{
		SalesManFormDialog dialog = new SalesManFormDialog(frame, salesManService);
		dialog.setVisible(true);
		if (dialog.isSaved())
		{
			refreshAll();
		}
	}

	private void onEdit()
	{
		SalesMan salesMan = getSelectedSalesMan();
		if (salesMan == null)
		{
			DialogUtil.showError(this, "请先选择要修改的售货员");
			return;
		}
		SalesManEditDialog dialog = new SalesManEditDialog(frame, salesManService, salesMan);
		dialog.setVisible(true);
		if (dialog.isSaved())
		{
			refreshAll();
		}
	}

	private void onDelete()
	{
		SalesMan salesMan = getSelectedSalesMan();
		if (salesMan == null)
		{
			DialogUtil.showError(this, "请先选择要删除的售货员");
			return;
		}
		if (!DialogUtil.confirm(this, "确认删除售货员：" + salesMan.getSName() + "？"))
		{
			return;
		}
		if (salesManService.deleteSalesMan(salesMan.getSName()))
		{
			DialogUtil.showInfo(this, "已成功删除该售货员");
			refreshAll();
		} else
		{
			DialogUtil.showError(this, "删除该售货员失败");
		}
	}

	private void onQuery()
	{
		String keyword = keywordField.getText().trim();
		List<SalesMan> list = salesManService.searchByKeyword(keyword);
		if (list == null || list.isEmpty())
		{
			DialogUtil.showError(this, "没有人员符合查询条件");
		}
		loadTable(list);
	}

	private void refreshAll()
	{
		loadTable(salesManService.listAll());
	}

	private void loadTable(List<SalesMan> list)
	{
		tableModel.setDataVector(TableBuilder.fromSalesManList(list), COLUMNS);
	}

	private SalesMan getSelectedSalesMan()
	{
		int row = table.getSelectedRow();
		if (row < 0)
		{
			return null;
		}
		int sid = (Integer) tableModel.getValueAt(row, 0);
		String sname = (String) tableModel.getValueAt(row, 1);
		String password = (String) tableModel.getValueAt(row, 2);
		return new SalesMan(sid, sname, password);
	}
}
