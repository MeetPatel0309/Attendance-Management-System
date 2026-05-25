package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.DBConnection;

@WebServlet("/markAttendance")
public class MarkAttendanceServlet extends HttpServlet {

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
        out.println("<title>Mark Attendance</title>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css'>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head><body>");
        
        out.println("<div class='navbar'>");
        out.println("<h2>Mark Attendance</h2>");
        out.println("</div>");

        out.println("<div class='attendance-box'>");
        out.println("<h2>Mark Attendance</h2>");

        out.println("<form method='post' action='markAttendance'>");

        // ✅ Date Picker
//        out.println("<label>Select Date:</label><br>");
//        out.println("<input type='date' name='attDate' required><br><br>");

        out.println("<div class='form-group'>");
        out.println("<label>Select Date:</label>");
        out.println("<input type='date' name='attDate' required>");
        out.println("</div>");

        // ✅ Table Start
        out.println("<table>");
        out.println("<tr><th>ID</th><th>Name</th><th>Present</th><th>Absent</th></tr>");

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

                out.println("<td><input type='radio' name='status_" + id + "' value='Present' required></td>");
                out.println("<td><input type='radio' name='status_" + id + "' value='Absent'></td>");

                out.println("</tr>");
            }

            rs.close();
            st.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        out.println("</table>");

        // ✅ Buttons
//        out.println("<br><button type='submit' class='submit-btn'>Submit Attendance</button>");
        out.println("<br><button type='submit' class='submit-btn'><i class='fa-solid fa-check'></i> Submit Attendance</button>");
        out.println("</form>");

//        out.println("<br><a href='dashboard' class='back-btn'>Back to Dashboard</a>");
        out.println("<br><a href='dashboard' class='back-btn'><i class='fa-solid fa-arrow-left'></i> Back to Dashboard</a>");
        out.println("</div>");

        out.println("</body></html>");
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            Connection con = DBConnection.getConnection();

            String dateStr = request.getParameter("attDate");
            Date selectedDate = Date.valueOf(dateStr);

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM users WHERE role='student'");

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("username");

                String status = request.getParameter("status_" + id);

                if (status != null) {

                    PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO attendance(student_id, name, date, status) VALUES (?, ?, ?, ?)"
                    );

                    ps.setInt(1, id);
                    ps.setString(2, name);
                    ps.setDate(3, selectedDate);
                    ps.setString(4, status);

                    ps.executeUpdate();
                    ps.close();
                }
            }

            rs.close();
            st.close();
            con.close();

            response.sendRedirect("dashboard");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}