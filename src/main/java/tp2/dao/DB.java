package tp2.dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DB {
	public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/sakila",
                "root",
                "root"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
        return conn;
    }
}
