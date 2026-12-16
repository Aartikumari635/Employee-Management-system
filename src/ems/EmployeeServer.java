
package ems;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class EmployeeServer {

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress("localhost", 8080), 0);

        // EMPLOYEE APIs
        server.createContext("/api/addEmployee", EmployeeServer::addEmployee);
        server.createContext("/api/employees", EmployeeServer::getEmployees);
        server.createContext("/api/updateEmployee", EmployeeServer::updateEmployee);
        server.createContext("/api/deleteEmployee", EmployeeServer::deleteEmployee);

        // DEPARTMENT APIs
        server.createContext("/api/addDepartment", EmployeeServer::addDepartment);
        server.createContext("/api/departments", EmployeeServer::getDepartments);
        server.createContext("/api/deleteDepartment", EmployeeServer::deleteDepartment);

        // ATTENDANCE APIs
        server.createContext("/api/addAttendance", EmployeeServer::addAttendance);
        server.createContext("/api/attendance", EmployeeServer::getAttendance);

        // LEAVE APIs
        server.createContext("/api/applyLeave", EmployeeServer::applyLeave);
        server.createContext("/api/leaves", EmployeeServer::getLeaves);

        // PAYROLL APIs
        server.createContext("/api/addPayroll", EmployeeServer::addPayroll);
        server.createContext("/api/payroll", EmployeeServer::getPayroll);

        server.start();

        System.out.println("Employee Server Started!");
        System.out.println("Server URL: http://localhost:8080");
    }

    // ADD EMPLOYEE
    private static void addEmployee(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "POST")) return;

        try {
            Map<String, String> data = readForm(exchange);

            boolean success = new EmployeeDAO().addEmployee(
                    Integer.parseInt(data.get("id")),
                    data.get("name"),
                    data.get("email"),
                    data.get("phone"),
                    data.get("department"),
                    Double.parseDouble(data.get("salary")),
                    data.get("date")
            );

            sendResponse(exchange, success ? 200 : 500,
                    success ? "Employee added successfully!" : "Could not add employee");

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 400, "Invalid employee data");
        }
    }

    // GET EMPLOYEES
    private static void getEmployees(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "GET")) return;

        sendJson(exchange, 200, new EmployeeDAO().getAllEmployees());
    }

    // UPDATE EMPLOYEE
    private static void updateEmployee(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "POST")) return;

        try {
            Map<String, String> data = readForm(exchange);

            boolean success = new EmployeeDAO().updateEmployee(
                    Integer.parseInt(data.get("id")),
                    data.get("name"),
                    data.get("department")
            );

            sendResponse(exchange, success ? 200 : 404,
                    success ? "Employee updated successfully!" : "Employee not found!");

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 400, "Invalid employee data");
        }
    }

    // DELETE EMPLOYEE
    private static void deleteEmployee(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "POST")) return;

        try {
            Map<String, String> data = readForm(exchange);

            boolean success = new EmployeeDAO().deleteEmployee(
                    Integer.parseInt(data.get("id")));

            sendResponse(exchange, success ? 200 : 404,
                    success ? "Employee deleted successfully!" : "Employee not found!");

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 400, "Invalid employee ID");
        }
    }

    // ADD DEPARTMENT
    private static void addDepartment(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "POST")) return;

        try {
            Map<String, String> data = readForm(exchange);

            boolean success = new DepartmentDAO().addDepartment(
                    Integer.parseInt(data.get("id")),
                    data.get("name"),
                    data.get("description")
            );

            sendResponse(exchange, success ? 200 : 400,
                    success ? "Department added successfully!" : "Could not add department");

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 400, "Invalid department data");
        }
    }

    // GET DEPARTMENTS
    private static void getDepartments(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "GET")) return;

        sendJson(exchange, 200, new DepartmentDAO().getAllDepartments());
    }

    // DELETE DEPARTMENT
    private static void deleteDepartment(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "POST")) return;

        try {
            Map<String, String> data = readForm(exchange);

            boolean success = new DepartmentDAO().deleteDepartment(
                    Integer.parseInt(data.get("id")));

            sendResponse(exchange, success ? 200 : 400,
                    success ? "Department deleted successfully!" : "Department not found!");

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 400, "Invalid department ID");
        }
    }

    // ADD ATTENDANCE
    private static void addAttendance(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "POST")) return;

        try {
            Map<String, String> data = readForm(exchange);

            boolean success = new AttendanceDAO().addAttendance(
                    Integer.parseInt(data.get("employeeId")),
                    data.get("date"),
                    data.get("status")
            );

            sendResponse(exchange, success ? 200 : 400,
                    success ? "Attendance marked successfully!" : "Could not mark attendance");

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 400, "Invalid attendance data");
        }
    }

    // GET ATTENDANCE
    private static void getAttendance(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "GET")) return;

        sendJson(exchange, 200, new AttendanceDAO().getAllAttendance());
    }

    // APPLY FOR LEAVE
    private static void applyLeave(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "POST")) return;

        try {
            Map<String, String> data = readForm(exchange);

            boolean success = new LeaveDAO().addLeave(
                    Integer.parseInt(data.get("employeeId")),
                    data.get("type"),
                    data.get("from"),
                    data.get("to"),
                    data.get("reason")
            );

            sendResponse(exchange, success ? 200 : 400,
                    success ? "Leave applied successfully!" : "Could not apply leave");

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 400, "Invalid leave data");
        }
    }

    // GET ALL LEAVES
    private static void getLeaves(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "GET")) return;

        sendJson(exchange, 200, new LeaveDAO().getAllLeaves());
    }

    // ADD PAYROLL
    private static void addPayroll(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "POST")) return;

        try {
            Map<String, String> data = readForm(exchange);

            boolean success = new PayrollDAO().addPayroll(
                    Integer.parseInt(data.get("employeeId")),
                    data.get("month"),
                    Double.parseDouble(data.get("salary")),
                    Double.parseDouble(data.get("deductions")),
                    data.get("status")
            );

            sendResponse(exchange, success ? 200 : 400,
                    success ? "Payroll added successfully!" : "Could not add payroll");

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 400, "Invalid payroll data");
        }
    }

    // GET ALL PAYROLL
    private static void getPayroll(HttpExchange exchange) throws IOException {
        if (!prepare(exchange, "GET")) return;

        sendJson(exchange, 200, new PayrollDAO().getAllPayroll());
    }

    // CHECK METHOD AND CORS
    private static boolean prepare(HttpExchange exchange, String method)
            throws IOException {

        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type");

        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return false;
        }

        if (!exchange.getRequestMethod().equalsIgnoreCase(method)) {
            sendResponse(exchange, 405, "Method not allowed");
            return false;
        }

        return true;
    }

    // READ FORM DATA
    private static Map<String, String> readForm(HttpExchange exchange)
            throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);

            String value = parts.length > 1
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                    : "";

            data.put(key, value);
        }

        return data;
    }

    // SEND JSON
    private static void sendJson(HttpExchange exchange, int status, String json)
            throws IOException {

        byte[] response = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, response.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }

    // SEND TEXT
    private static void sendResponse(HttpExchange exchange, int status, String message)
            throws IOException {

        byte[] response = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8");

        exchange.sendResponseHeaders(status, response.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }
}
