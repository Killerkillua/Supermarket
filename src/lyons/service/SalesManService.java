package lyons.service;

import java.util.ArrayList;
import java.util.List;

import lyons.dao.SalesManDao;
import lyons.entity.SalesMan;

/**
 * 售货员业务逻辑
 */
public final class SalesManService
{
	private final SalesManDao salesManDao = new SalesManDao();

	public SalesMan login(String username, String password)
	{
		ArrayList<SalesMan> salesManInfo = salesManDao.checkstandLog(username);
		if (salesManInfo == null || salesManInfo.isEmpty())
		{
			return null;
		}
		SalesMan salesMan = salesManInfo.get(0);
		if (password.equals(salesMan.getSPassWord()))
		{
			salesMan.setSName(username);
			return salesMan;
		}
		return null;
	}

	public boolean addSalesMan(String name, String password)
	{
		SalesMan salesMan = new SalesMan(name, password);
		return salesManDao.addSalesMan(salesMan);
	}

	public boolean updateName(int sid, String newName)
	{
		SalesMan salesMan = new SalesMan(sid, newName, null);
		return salesManDao.updateSalesMan(1, salesMan);
	}

	public boolean updatePassword(int sid, String newPassword)
	{
		SalesMan salesMan = new SalesMan(sid, null, newPassword);
		return salesManDao.updateSalesMan(2, salesMan);
	}

	public boolean deleteSalesMan(String name)
	{
		return salesManDao.deleteSalesMan(name);
	}

	public List<SalesMan> searchByKeyword(String keyword)
	{
		return salesManDao.querySalesMan(keyword);
	}

	public List<SalesMan> listAll()
	{
		return salesManDao.displaySalesMan();
	}

	public List<SalesMan> findByExactName(String name)
	{
		return salesManDao.findByExactName(name);
	}
}
