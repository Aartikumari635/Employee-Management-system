
package ems;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection() {

        try {
            String url = "jdbc:mysql://localhost:3306/employee_management";
            String user = "root";
            String password = "2005";

            Connection con = DriverManager.getConnection(
                url, user, password
            );

            System.out.println("Database Connected Successfully!");

            return con;

        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
            return null;
        }
    }
}
