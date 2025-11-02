package com.exm;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class SignupServlet extends HttpServlet {

    private String jdbcURL;
    private String dbUser;
    private String dbPassword;

    @Override
    public void init() throws ServletException {
        ServletContext context = getServletContext();
        jdbcURL = context.getInitParameter("jdbcURL");
        dbUser = context.getInitParameter("dbUser");
        dbPassword = context.getInitParameter("dbPassword");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try (Connection conn = DriverManager.getConnection(jdbcURL, dbUser, dbPassword)) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO logins(username, password) VALUES(?, ?)");
            ps.setString(1, username);
            ps.setString(2, password);

            int row = ps.executeUpdate();
            if (row > 0) {
                out.println("<h3>Signup successful. <a href='index.html'>Login here</a></h3>");
            } else {
                out.println("<h3>Error signing up</h3>");
            }

        } catch (SQLException e) {
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }
}
