
package ems;

import java.sql.*;

public class LeaveDAO {

    // APPLY FOR LEAVE
    public boolean addLeave(
            int employeeId,
            String leaveType,
            String fromDate,
            String toDate,
            String reason) {

        String sql = "INSERT INTO leaves "
                + "(employee_id, leave_type, from_date, to_date, reason) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            ps.setString(2, leaveType);
            ps.setDate(3, Date.valueOf(fromDate));
            ps.setDate(4, Date.valueOf(toDate));
            ps.setString(5, reason);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Leave Error: " + e.getMessage());
            return false;
        }
    }

    // GET ALL LEAVES
    public String getAllLeaves() {

        StringBuilder json = new StringBuilder("[");
        
        String sql = "SELECT * FROM leaves ORDER BY leave_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean first = true;

            while (rs.next()) {

                if (!first) json.append(",");
                first = false;

                json.append("{")
                    .append("\"id\":").append(rs.getInt("leave_id")).append(",")
                    .append("\"employeeId\":").append(rs.getInt("employee_id")).append(",")
                    .append("\"type\":\"").append(escape(rs.getString("leave_type"))).append("\",")
                    .append("\"from\":\"").append(rs.getDate("from_date")).append("\",")
                    .append("\"to\":\"").append(rs.getDate("to_date")).append("\",")
                    .append("\"reason\":\"").append(escape(rs.getString("reason"))).append("\",")
                    .append("\"status\":\"").append(escape(rs.getString("status"))).append("\"")
                    .append("}");
            }

        } catch (SQLException e) {
            System.out.println("Get Leaves Error: " + e.getMessage());
        }

        return json.append("]").toString();
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}
