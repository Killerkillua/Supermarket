package lyons.gui.util;

import java.util.List;

import javax.swing.table.DefaultTableModel;

import lyons.entity.Goods;
import lyons.entity.Gsales;
import lyons.entity.SalesMan;
import lyons.service.GoodsService;

/**
 * JTable 数据构建工具
 */
public final class TableBuilder
{
	private TableBuilder()
	{
	}

	public static DefaultTableModel createModel(String[] columnNames, Object[][] data)
	{
		return new DefaultTableModel(data, columnNames)
		{
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column)
			{
				return false;
			}
		};
	}

	public static Object[][] fromGoodsList(List<Goods> list)
	{
		Object[][] data = new Object[list.size()][5];
		for (int i = 0; i < list.size(); i++)
		{
			Goods goods = list.get(i);
			data[i][0] = goods.getGid();
			data[i][1] = goods.getGname();
			data[i][2] = String.format("%.2f", goods.getGprice());
			data[i][3] = goods.getGnum();
			data[i][4] = GoodsService.stockRemark(goods.getGnum());
		}
		return data;
	}

	public static Object[][] fromSalesManList(List<SalesMan> list)
	{
		Object[][] data = new Object[list.size()][3];
		for (int i = 0; i < list.size(); i++)
		{
			SalesMan salesMan = list.get(i);
			data[i][0] = salesMan.getSId();
			data[i][1] = salesMan.getSName();
			data[i][2] = salesMan.getSPassWord();
		}
		return data;
	}

	public static Object[][] fromGsalesList(List<Gsales> list)
	{
		Object[][] data = new Object[list.size()][5];
		for (int i = 0; i < list.size(); i++)
		{
			Gsales gsales = list.get(i);
			data[i][0] = gsales.getGName();
			data[i][1] = String.format("%.2f", gsales.getGPrice());
			data[i][2] = gsales.getGNum();
			data[i][3] = gsales.getAllSnum();
			data[i][4] = GoodsService.stockRemark(gsales.getGNum());
		}
		return data;
	}
}
