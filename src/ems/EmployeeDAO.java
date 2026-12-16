
package ems;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.PreparedStatement;

public class EmployeeDAO {

    public boolean addEmployee(
            int id,
            String name,
            String email,
            String phone,
            String department,
            double salary,
            String date) {

        String sql = "INSERT INTO employees "
                + "(id, name, email, phone, department, salary, joining_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setString(5, department);
            ps.setDouble(6, salary);
            ps.setDate(7, java.sql.Date.valueOf(date));

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
public String getAllEmployees() {

    StringBuilder json = new StringBuilder("[");
    
    String sql = "SELECT id, name, department, status FROM employees";

    try (java.sql.Connection con = DBConnection.getConnection();
         java.sql.PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        boolean first = true;

        while (rs.next()) {

            if (!first) {
                json.append(",");
            }

            json.append("{")
                .append("\"id\":").append(rs.getInt("id")).append(",")
                .append("\"name\":\"").append(rs.getString("name")).append("\",")
                .append("\"department\":\"").append(rs.getString("department")).append("\",")
                .append("\"status\":\"").append(rs.getString("status")).append("\"")
                .append("}");

            first = false;
        }

    } catch (Exception e) {
        e.printStackTrace();
        return "[]";
    }

    json.append("]");
    return json.toString();
}

public boolean updateEmployee(int id, String name, String department) {

    String sql = "UPDATE employees SET name = ?, department = ? WHERE id = ?";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, name);
        ps.setString(2, department);
        ps.setInt(3, id);

        return ps.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

public boolean deleteEmployee(int id) {

    String sql = "DELETE FROM employees WHERE id = ?";

    try (java.sql.Connection con = DBConnection.getConnection();
         java.sql.PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, id);

        return ps.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

}
