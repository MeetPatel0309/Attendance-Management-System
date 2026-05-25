package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.DBConnection;

@WebServlet("/reportAttendance")
public class ReportAttendanceServlet extends HttpServlet {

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
        out.println("<title>Attendance Report</title>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css'>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head><body>");
        
        out.println("<div class='navbar'>");
        out.println("<h2>Attendance Report</h2>");
        out.println("</div>");

        out.println("<div class='attendance-box'>");
        out.println("<h2>Attendance Report</h2>");

        out.println("<table>");
        out.println("<tr><th>ID</th><th>Name</th><th>Total Days</th><th>Present</th><th>%</th></tr>");

        try {
            Connection con = DBConnection.getConnection();

            Statement st = con.createStatement();
            ResultSet students = st.executeQuery("SELECT * FROM users WHERE role='student'");
            
            int count = 1;

            while (students.next()) {

                int id = students.getInt("id");
                String name = students.getString("username");

                // total attendance
                PreparedStatement total = con.prepareStatement(
                        "SELECT COUNT(*) FROM attendance WHERE student_id=?"
                );
                total.setInt(1, id);
                ResultSet rsTotal = total.executeQuery();
                rsTotal.next();
                int totalDays = rsTotal.getInt(1);

                // present count
                PreparedStatement present = con.prepareStatement(
                        "SELECT COUNT(*) FROM attendance WHERE student_id=? AND status='Present'"
                );
                present.setInt(1, id);
                ResultSet rsPresent = present.executeQuery();
                rsPresent.next();
                int presentDays = rsPresent.getInt(1);

                double percentage = 0;
                if (totalDays > 0) {
                    percentage = (presentDays * 100.0) / totalDays;
                }

                out.println("<tr>");
//                out.println("<td>" + id + "</td>");
                out.println("<td>" + count + "</td>");
                out.println("<td>" + name + "</td>");
                out.println("<td>" + totalDays + "</td>");
                out.println("<td>" + presentDays + "</td>");
//                out.println("<td>" + String.format("%.2f", percentage) + "%</td>");
                String colorClass = (percentage >= 75) ? "green" : "red";

                out.println("<td class='" + colorClass + "'>" 
                + String.format("%.2f", percentage) + "%</td>");
                out.println("</tr>");
                
                count++;

                rsTotal.close();
                rsPresent.close();
                total.close();
                present.close();
            }

            students.close();
            st.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

//        out.println("</table>");
//        out.println("<br><a href='dashboard' class='back-btn'>Back to Dashboard</a>");
//        out.println("</div>");
//
//        out.println("</body></html>");

        out.println("</table>");

// ✅ BUTTONS HERE (INSIDE SAME BOX)
        out.println("<div class='btn-group'>");

//        out.println("<a href='exportPDF' class='pdf-btn' style='margin-right:30px;'>Download PDF</a>");
        out.println("<a href='exportPDF' class='pdf-btn' style='margin-right:30px;'><i class='fa-solid fa-file-pdf'></i> Download PDF</a>");
//        out.println("<a href='dashboard' class='back-btn'>Back to Dashboard</a>");
        out.println("<a href='dashboard' class='back-btn'><i class='fa-solid fa-arrow-left'></i> Back to Dashboard</a>");
        out.println("</div>");
        out.println("</div>");

//out.println("</div>");
    }
}