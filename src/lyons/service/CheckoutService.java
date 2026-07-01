package lyons.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import lyons.dao.GoodsDao;
import lyons.dao.GsalesDao;
import lyons.db.DbClose;
import lyons.db.DbConn;
import lyons.entity.Goods;
import lyons.entity.Gsales;
import lyons.tools.Arith;

/**
 * 购物结算业务逻辑
 */
public final class CheckoutService
{
	private final GoodsService goodsService = new GoodsService();
	private final GoodsDao goodsDao = new GoodsDao();
	private final GsalesDao gsalesDao = new GsalesDao();

	public CheckoutResult checkout(int gid, int salesManId, int quantity, double paidAmount)
	{
		List<Goods> goodsList = goodsService.findByIdOrName(gid, null);
		if (goodsList == null || goodsList.isEmpty())
		{
			return new CheckoutResult(false, "查无此商品", 0);
		}

		Goods goods = goodsList.get(0);
		int stock = goods.getGnum();
		if (quantity > stock)
		{
			return new CheckoutResult(false, "仓库储备不足！！", 0);
		}

		double allPrice = Arith.mul(quantity, goods.getGprice());
		double balance = Arith.sub(paidAmount, allPrice);
		if (balance < 0)
		{
			return new CheckoutResult(false, "缴纳金额不足！！", 0);
		}

		Gsales gSales = new Gsales(goods.getGid(), salesManId, quantity);
		Connection conn = DbConn.getconn();
		if (conn == null)
		{
			return new CheckoutResult(false, "数据库连接失败", 0);
		}

		try
		{
			conn.setAutoCommit(false);
			boolean insert = gsalesDao.shoppingSettlement(gSales, conn);
			int goodsNewNum = stock - quantity;
			Goods newGoods = new Goods(goods.getGid(), goodsNewNum);
			boolean update = goodsDao.updateGoods(3, newGoods, conn);

			if (insert && update)
			{
				conn.commit();
				return new CheckoutResult(true, "谢谢光临，欢迎下次惠顾", balance);
			}
			conn.rollback();
			return new CheckoutResult(false, "支付失败！", 0);
		} catch (SQLException e)
		{
			try
			{
				conn.rollback();
			} catch (SQLException rollbackException)
			{
				rollbackException.printStackTrace();
			}
			e.printStackTrace();
			return new CheckoutResult(false, "支付失败！", 0);
		} finally
		{
			DbClose.addClose(null, conn);
		}
	}
}
