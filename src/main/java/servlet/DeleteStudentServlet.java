package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.DBConnection;

@WebServlet("/deleteStudent")
public class DeleteStudentServlet extends HttpServlet {

    // Show student list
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
        out.println("<title>Delete Student</title>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css'>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head><body>");
        
        out.println("<div class='navbar'>");
        out.println("<h2>Delete Student Data</h2>");
        out.println("</div>");

        out.println("<div class='attendance-box'>");
        out.println("<h2>Delete Student</h2>");

        out.println("<table>");
        out.println("<tr><th>ID</th><th>Name</th><th>Action</th></tr>");

        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery("SELECT * FROM users WHERE role='student'");
            
            int count = 1;

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("username");

                out.println("<tr>");
                out.println("<td>" + count++ + "</td>");
                out.println("<td>" + name + "</td>");

                out.println("<td>");
                out.println("<form method='post' action='deleteStudent'>");
                out.println("<input type='hidden' name='id' value='" + id + "'>");
//                out.println("<button type='submit' style='background:red;'>Delete</button>");
                out.println("<button type='submit' style='background:red;'><i class='fa-solid fa-trash'></i> Delete</button>");
                out.println("</form>");
                out.println("</td>");

                out.println("</tr>");
            }

            rs.close();
            st.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        out.println("</table>");

//        out.println("<br><a href='dashboard' class='back-btn'>Back to Dashboard</a>");
        out.println("<br><a href='dashboard' class='back-btn'><i class='fa-solid fa-arrow-left'></i> Back to Dashboard</a>");
        out.println("</div>");

        out.println("</body></html>");
    }

    // Handle delete
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = Integer.parseInt(request.getParameter("id"));

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM users WHERE id=?"
            );

            ps.setInt(1, id);
            ps.executeUpdate();

            ps.close();
            con.close();

            response.sendRedirect("deleteStudent");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}