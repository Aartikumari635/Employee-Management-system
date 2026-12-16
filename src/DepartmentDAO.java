
package ems;

import java.sql.*;
import java.util.*;

public class DepartmentDAO {

    public boolean addDepartment(int id, String name, String description) {
        String sql = "INSERT INTO departments "
                   + "(department_id, department_name, description) "
                   + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, description);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Add Department Error: " + e.getMessage());
            return false;
        }
    }

    public String getAllDepartments() {
        StringBuilder json = new StringBuilder("[");
        String sql = "SELECT * FROM departments ORDER BY department_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");
                first = false;

                json.append("{")
                    .append("\"id\":").append(rs.getInt("department_id")).append(",")
                    .append("\"name\":\"").append(escape(rs.getString("department_name"))).append("\",")
                    .append("\"description\":\"").append(escape(rs.getString("description"))).append("\"")
                    .append("}");
            }

        } catch (SQLException e) {
            System.out.println("Get Departments Error: " + e.getMessage());
        }

        return json.append("]").toString();
    }

    public boolean deleteDepartment(int id) {
        String sql = "DELETE FROM departments WHERE department_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Delete Department Error: " + e.getMessage());
            return false;
        }
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}
