package servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.DBConnection;

@WebServlet("/viewAttendance")
public class ViewAttendanceServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
            String selectedDate = request.getParameter("attDate");
            response.setContentType("text/html");
            PrintWriter out = response.getWriter();

        out.println("<html><head>");
        out.println("<title>View Attendance</title>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css'>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head><body>");
        
        out.println("<div class='navbar'>");
        out.println("<h2>View Attendance</h2>");
        out.println("</div>");

        out.println("<div class='attendance-box'>");
        out.println("<h2>Attendance Records</h2>");

//        out.println("<form method='get' action='viewAttendance'>");
//        out.println("<label>Select Date:</label>");
//        out.println("<input type='date' name='attDate' required>");
//        out.println("<button type='submit'>Filter</button>");
//        out.println("</form><br>");
        
        out.println("<form method='get' action='viewAttendance'>");

        out.println("<div class='form-group'>");
        out.println("<label>Select Date:</label>");
        out.println("<input type='date' name='attDate' required>");
        out.println("</div>");
        out.println("<div class='btn-center'>");
        out.println("<button type='submit' class='filter-btn'>Filter</button>");
        out.println("</div>");
        out.println("</form>");
        out.println("<table>");
        out.println("<tr><th>ID</th><th>Name</th><th>Date</th><th>Status</th></tr>");

        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

//            ResultSet rs = st.executeQuery("SELECT * FROM attendance");
            PreparedStatement ps;

                if (selectedDate != null && !selectedDate.isEmpty()) {
                ps = con.prepareStatement("SELECT * FROM attendance WHERE date=?");
                ps.setDate(1, java.sql.Date.valueOf(selectedDate));
                } else {
                ps = con.prepareStatement("SELECT * FROM attendance");
                }

            ResultSet rs = ps.executeQuery();
            
            int count = 1;

            while (rs.next()) {
                out.println("<tr>");
//                out.println("<td>" + rs.getInt("student_id") + "</td>");
                out.println("<td>" + count + "</td>");
                out.println("<td>" + rs.getString("name") + "</td>");
//                out.println("<td>" + rs.getDate("date") + "</td>");
            java.sql.Date dbDate = rs.getDate("date");

            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd-MM-yyyy");
            String formattedDate = sdf.format(dbDate);

                out.println("<td>" + formattedDate + "</td>");
                out.println("<td>" + rs.getString("status") + "</td>");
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

//        out.println("<br><a href='dashboard' class='back-btn'>Back to Dashboard</a>");
        HttpSession session = request.getSession(false);
        String role = (String) session.getAttribute("role");
        // ✅ START WRAPPER
        out.println("<div class='btn-center'>");
//        if ("student".equals(role)) {
//        out.println("<a href='dashboard.html?role=student' class='back-btn'>Back to Dashboard</a>");
//        } else {
//        out.println("<a href='dashboard.html' class='back-btn'>Back to Dashboard</a>");
//}
        if ("student".equals(role)) {
        out.println("<a href='dashboard.html?role=student' class='back-btn'><i class='fa-solid fa-arrow-left'></i> Back to Dashboard</a>");
        } else {
        out.println("<a href='dashboard.html' class='back-btn'><i class='fa-solid fa-arrow-left'></i> Back to Dashboard</a>");
}
        out.println("</div>");
        out.println("</div>");   // attendance-box close
        out.println("</body></html>");
    }
}