
package ems;

import java.sql.*;

public class PayrollDAO {

    public boolean addPayroll(
            int employeeId,
            String month,
            double basicSalary,
            double deductions,
            String paymentStatus) {

        String sql = "INSERT INTO payroll "
                + "(employee_id, salary_month, basic_salary, deductions, net_salary, payment_status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        double netSalary = basicSalary - deductions;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            ps.setString(2, month);
            ps.setDouble(3, basicSalary);
            ps.setDouble(4, deductions);
            ps.setDouble(5, netSalary);
            ps.setString(6, paymentStatus);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Payroll Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public String getAllPayroll() {

        StringBuilder json = new StringBuilder("[");
        String sql = "SELECT * FROM payroll ORDER BY payroll_id DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean first = true;

            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }

                first = false;

                json.append("{")
                    .append("\"id\":").append(rs.getInt("payroll_id")).append(",")
                    .append("\"employeeId\":").append(rs.getInt("employee_id")).append(",")
                    .append("\"month\":\"").append(rs.getString("salary_month")).append("\",")
                    .append("\"salary\":").append(rs.getDouble("basic_salary")).append(",")
                    .append("\"deductions\":").append(rs.getDouble("deductions")).append(",")
                    .append("\"netSalary\":").append(rs.getDouble("net_salary")).append(",")
                    .append("\"status\":\"").append(rs.getString("payment_status")).append("\"")
                    .append("}");
            }

        } catch (Exception e) {
            System.out.println("Payroll Error: " + e.getMessage());
            e.printStackTrace();
        }

        return json.append("]").toString();
    }
}
