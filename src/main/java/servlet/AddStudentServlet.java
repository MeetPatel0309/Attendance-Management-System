package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.DBConnection;

@WebServlet("/addStudent")
public class AddStudentServlet extends HttpServlet {

    // ✅ Show Form (GET)
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
HttpSession session = request.getSession(false);

if (session == null || !"admin".equals(session.getAttribute("role"))) {
    response.sendRedirect("login.html");
    return;
}
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        out.println("<html><head>");
//        out.println("<title>Add Student</title>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css'>");
        out.println("<link rel='stylesheet' href='style.css'>"); // ✅ CSS linked
        out.println("</head><body>");
        
        out.println("<div class='navbar'>");
        out.println("<h2>Add Student</h2>");
        out.println("</div>");

        out.println("<div class='auth-container'>");

        out.println("<h2>Add Student</h2>");

        out.println("<form method='post' action='addStudent'>");
        out.println("<input type='text' name='username' placeholder='Enter Name' required>");
        out.println("<input type='email' name='email' placeholder='Enter Email' required>");
        out.println("<input type='password' name='password' placeholder='Enter Password' required>");
//        out.println("<button type='submit'>Add Student</button>");
        out.println("<button type='submit'><i class='fa-solid fa-user-plus'></i> Add Student</button>");
        out.println("</form>");

//        out.println("<p><a href='dashboard'>Back to Dashboard</a></p>");

//        out.println("<button type='button' onclick=\"window.location.href='dashboard'\" class='back-btn'>Back to Dashboard</button>");
        out.println("<button type='button' onclick=\"window.location.href='dashboard'\" class='back-btn'><i class='fa-solid fa-arrow-left'></i> Back to Dashboard</button>");
        out.println("</div>");

        out.println("</body></html>");
    }

    // ✅ Handle Form Submit (POST)
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {
            Connection con = DBConnection.getConnection();

            if (con == null) {
                response.getWriter().println("Database connection failed!");
                return;
            }

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                response.getWriter().println("All fields are required!");
                return;
            }

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users(username, email, password, role) VALUES (?, ?, ?, 'student')"
            );

            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, password);

            int i = ps.executeUpdate();

            ps.close();
            con.close();

            if (i > 0) {
                response.sendRedirect("dashboard");
            } else {
                response.getWriter().println("<h3 style='color:red;'>Failed to Add Student</h3>");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}