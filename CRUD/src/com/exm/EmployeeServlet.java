package com.exm;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class EmployeeServlet extends HttpServlet {

    private String jdbcURL;
    private String dbUser;
    private String dbPassword;

    @Override
    public void init() throws ServletException {
        ServletContext context = getServletContext();
        jdbcURL = context.getInitParameter("jdbcURL");
        dbUser = context.getInitParameter("dbUser");
        dbPassword = context.getInitParameter("dbPassword");

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ServletException("PostgreSQL JDBC Driver not found.", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcURL, dbUser, dbPassword);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String path = request.getPathInfo(); // e.g. /get
        String id = request.getParameter("id");

        try (Connection conn = getConnection()) {
            if ("/get".equals(path)) {
                if (id != null && !id.isEmpty()) {
                    // get one employee
                    PreparedStatement ps = conn.prepareStatement(
                            "SELECT * FROM employees WHERE id=?");
                    ps.setInt(1, Integer.parseInt(id));
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        out.println("{\"id\":" + rs.getInt("id") +
                                ",\"name\":\"" + rs.getString("name") +
                                "\",\"email\":\"" + rs.getString("email") +
                                "\",\"phone\":\"" + rs.getString("phone") +
                                "\",\"department\":\"" + rs.getString("department") +
                                "\",\"salary\":" + rs.getDouble("salary") + "}");
                    } else {
                        out.println("{\"error\":\"Employee not found\"}");
                    }
                } else {
                    // get all employees
                    Statement st = conn.createStatement();
                    ResultSet rs = st.executeQuery("SELECT * FROM employees");
                    out.println("[");
                    boolean first = true;
                    while (rs.next()) {
                        if (!first) out.println(",");
                        out.print("{\"id\":" + rs.getInt("id") +
                                ",\"name\":\"" + rs.getString("name") +
                                "\",\"email\":\"" + rs.getString("email") +
                                "\",\"phone\":\"" + rs.getString("phone") +
                                "\",\"department\":\"" + rs.getString("department") +
                                "\",\"salary\":" + rs.getDouble("salary") + "}");
                        first = false;
                    }
                    out.println("]");
                }
            } else {
                out.println("{\"error\":\"Invalid API path\"}");
            }
        } catch (SQLException e) {
            out.println("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String path = request.getPathInfo(); // e.g. /create

        try (Connection conn = getConnection()) {
            if ("/create".equals(path)) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO employees(name,email,phone,department,salary) VALUES(?,?,?,?,?)");
                ps.setString(1, request.getParameter("name"));
                ps.setString(2, request.getParameter("email"));
                ps.setString(3, request.getParameter("phone"));
                ps.setString(4, request.getParameter("department"));
                ps.setBigDecimal(5, new java.math.BigDecimal(request.getParameter("salary")));
                int row = ps.executeUpdate();
                out.println("{\"status\":\"" + row + " employee created\"}");

            } else if ("/update".equals(path)) {
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE employees SET phone=?, department=? WHERE id=?");
                ps.setString(1, request.getParameter("phone"));
                ps.setString(2, request.getParameter("department"));
                ps.setInt(3, Integer.parseInt(request.getParameter("id")));
                int row = ps.executeUpdate();
                out.println("{\"status\":\"" + row + " employee updated\"}");

            } else if ("/delete".equals(path)) {
                PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM employees WHERE id=?");
                ps.setInt(1, Integer.parseInt(request.getParameter("id")));
                int row = ps.executeUpdate();
                out.println("{\"status\":\"" + row + " employee deleted\"}");

            } else {
                out.println("{\"error\":\"Invalid API path\"}");
            }
        } catch (SQLException e) {
            out.println("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
