package lyons.service;

import java.util.ArrayList;
import java.util.List;

import lyons.dao.GoodsDao;
import lyons.entity.Goods;

/**
 * 商品业务逻辑
 */
public final class GoodsService
{
	private final GoodsDao goodsDao = new GoodsDao();

	public boolean addGoods(String name, double price, int quantity)
	{
		Goods goods = new Goods(name, price, quantity);
		return goodsDao.addGoods(goods);
	}

	public boolean updateGoods(int gid, int fieldKey, String newName, Double newPrice, Integer newQuantity)
	{
		Goods goods;
		switch (fieldKey)
		{
		case 1:
			goods = new Goods(gid, newName);
			break;
		case 2:
			goods = new Goods(gid, newPrice);
			break;
		case 3:
			goods = new Goods(gid, newQuantity);
			break;
		default:
			return false;
		}
		return goodsDao.updateGoods(fieldKey, goods);
	}

	public boolean deleteGoods(int gid)
	{
		return goodsDao.deleteGoods(gid);
	}

	public List<Goods> queryGoodsSorted(int sortKey)
	{
		return goodsDao.queryGoods(sortKey);
	}

	public List<Goods> searchByKeyword(String keyword)
	{
		return goodsDao.queryGoodsByKeyword(keyword);
	}

	public List<Goods> listAll()
	{
		return goodsDao.displayGoods();
	}

	public List<Goods> findByIdOrName(int gid, String name)
	{
		return goodsDao.findByIdOrName(gid, name);
	}

	public List<Goods> searchAvailableGoods(String keyword)
	{
		List<Goods> all = searchByKeyword(keyword);
		List<Goods> available = new ArrayList<Goods>();
		for (Goods goods : all)
		{
			if (goods.getGnum() > 0)
			{
				available.add(goods);
			}
		}
		return available;
	}

	/**
	 * 收银选品状态码：正数=唯一商品gid，-1=售空，-2=多条匹配，-3=查无此商品
	 */
	public int resolveSettlementSelection(String keyword)
	{
		List<Goods> matched = searchByKeyword(keyword);
		if (matched == null || matched.isEmpty())
		{
			return -3;
		}

		List<Goods> available = new ArrayList<Goods>();
		for (Goods goods : matched)
		{
			if (goods.getGnum() > 0)
			{
				available.add(goods);
			}
		}

		if (available.isEmpty())
		{
			return -1;
		}
		if (available.size() == 1)
		{
			return available.get(0).getGid();
		}
		return -2;
	}

	public static String stockRemark(int gnum)
	{
		if (gnum == 0)
		{
			return "该商品已售空！";
		}
		if (gnum < 10)
		{
			return "该商品已不足10件";
		}
		return "-";
	}
}
