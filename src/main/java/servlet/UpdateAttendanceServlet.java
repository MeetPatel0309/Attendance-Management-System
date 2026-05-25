package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.DBConnection;

@WebServlet("/updateAttendance")
public class UpdateAttendanceServlet extends HttpServlet {

    // ✅ Show Form (Same as mark attendance)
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
        out.println("<title>Update Attendance</title>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css'>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head><body>");
        
        out.println("<div class='navbar'>");
        out.println("<h2>Update Attendance</h2>");
        out.println("</div>");

        out.println("<div class='attendance-box'>");
        out.println("<h2>Update Attendance</h2>");

        out.println("<form method='post' action='updateAttendance'>");

        // Date picker
//        out.println("<label>Select Date:</label><br>");
//        out.println("<input type='date' name='attDate' required><br><br>");

        out.println("<div class='form-group'>");
        out.println("<label>Select Date:</label>");
        out.println("<input type='date' name='attDate' required>");
        out.println("</div>");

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
//                out.println("<td>" + id + "</td>");
                out.println("<td>" + count + "</td>");
                out.println("<td>" + name + "</td>");

                out.println("<td><input type='radio' name='status_" + id + "' value='Present' required></td>");
                out.println("<td><input type='radio' name='status_" + id + "' value='Absent'></td>");

                out.println("</tr>");
                
                count++;
            }

            rs.close();
            st.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        out.println("</table>");

//        out.println("<button type='submit' class='submit-btn'>Update Attendance</button>");
        out.println("<button type='submit' class='submit-btn'><i class='fa-solid fa-pen'></i> Update Attendance</button>");
        out.println("</form>");

//        out.println("<br><a href='dashboard' class='back-btn'>Back to Dashboard</a>");
        out.println("<br><a href='dashboard' class='back-btn'><i class='fa-solid fa-arrow-left'></i> Back to Dashboard</a>");
        out.println("</div>");

        out.println("</body></html>");
    }

    // ✅ Handle Update Logic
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

                    // 🔍 Check if already exists
                    PreparedStatement check = con.prepareStatement(
                        "SELECT * FROM attendance WHERE student_id=? AND date=?"
                    );
                    check.setInt(1, id);
                    check.setDate(2, selectedDate);

                    ResultSet rsCheck = check.executeQuery();

                    if (rsCheck.next()) {
                        // ✅ UPDATE
                        PreparedStatement ps = con.prepareStatement(
                            "UPDATE attendance SET status=? WHERE student_id=? AND date=?"
                        );
                        ps.setString(1, status);
                        ps.setInt(2, id);
                        ps.setDate(3, selectedDate);
                        ps.executeUpdate();
                        ps.close();
                    } else {
                        // ✅ INSERT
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

                    rsCheck.close();
                    check.close();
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