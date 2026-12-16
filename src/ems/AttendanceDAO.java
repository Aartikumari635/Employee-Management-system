
package ems;

import java.sql.*;

public class AttendanceDAO {

    // MARK ATTENDANCE
    public boolean addAttendance(int employeeId, String date, String status) {

        String sql = "INSERT INTO attendance "
                + "(employee_id, attendance_date, status) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            ps.setDate(2, Date.valueOf(date));
            ps.setString(3, status);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Attendance Error: " + e.getMessage());
            return false;
        }
    }

    // GET ALL ATTENDANCE
    public String getAllAttendance() {

        StringBuilder json = new StringBuilder("[");
        
        String sql = "SELECT attendance_id, employee_id, "
                + "attendance_date, status FROM attendance "
                + "ORDER BY attendance_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean first = true;

            while (rs.next()) {

                if (!first) json.append(",");
                first = false;

                json.append("{")
                    .append("\"id\":").append(rs.getInt("attendance_id")).append(",")
                    .append("\"employeeId\":").append(rs.getInt("employee_id")).append(",")
                    .append("\"date\":\"").append(rs.getDate("attendance_date")).append("\",")
                    .append("\"status\":\"").append(escape(rs.getString("status"))).append("\"")
                    .append("}");
            }

        } catch (SQLException e) {
            System.out.println("Get Attendance Error: " + e.getMessage());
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
