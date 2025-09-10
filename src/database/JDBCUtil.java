package database;

import java.sql.Connection;
import java.sql.DriverManager;

public class JDBCUtil {

	public static Connection getConnection() {
		Connection c = null;
		try {
			DriverManager.deregisterDriver(new com.mysql.jdbc.Driver());
			String url = "jdbc:mySQL://localhost:3306/studentlist";
			String username = "root";
			String password = "tp785";
			
			c = DriverManager.getConnection(url, username, password);
		} catch (Exception e ) {
			e.printStackTrace();
		}
		return c;
	}
	public static void closeConnection(Connection c) {}
}
