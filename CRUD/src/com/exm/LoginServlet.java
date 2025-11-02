package com.exm;

import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class LoginServlet extends HttpServlet {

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

        String username = request.getParameter("name");
        String password = request.getParameter("pass");

        try (Connection conn = DriverManager.getConnection(jdbcURL, dbUser, dbPassword)) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM logins WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                HttpSession session = request.getSession();
                session.setAttribute("name", username);
                response.sendRedirect("dashboard.html");
            } else {
                out.println("<h3>Invalid credentials. <a href='index.html'>Try again</a></h3>");
            }

        } catch (SQLException e) {
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }
}
