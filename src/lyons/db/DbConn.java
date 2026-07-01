package lyons.db;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;

/**
 * 连接 oracle 数据库
 * @author lyons(zhanglei)
 */
public final class DbConn
{
	public static Connection getconn()
	{
		Connection conn = null;

		String user   = "scott";
		String passwd = "123456";
		// Oracle 11g：用户名/密码写在 URL 中，避免 ORA-01005（null password）
		String url = "jdbc:oracle:thin:" + user + "/" + passwd + "@localhost:1521/orcl";

		try
		{
			try
			{
				Class.forName("oracle.jdbc.OracleDriver");
			}
			catch (ClassNotFoundException primaryDriverMissing)
			{
				Class.forName("oracle.jdbc.driver.OracleDriver");
			}
			conn = DriverManager.getConnection(url);
		}
		catch (SQLException e)
		{
			e.printStackTrace();
		}
		catch (ClassNotFoundException e)
		{
			e.printStackTrace();
		}
		return conn;
	}

}
