package servlet;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//
//        HttpSession session = request.getSession(false);
//
//        // Check if session exists
//        if (session != null && session.getAttribute("username") != null) {
//
//            // User logged in → go to dashboard page
//            response.sendRedirect("dashboard.html");
//
//        } else {
//
//            // Not logged in → back to login
//            response.sendRedirect("login.html");
//        }
//    }
    
//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//        throws ServletException, IOException {
//
//    HttpSession session = request.getSession(false);
//
//    if (session != null && session.getAttribute("role") != null) {
//
//        String role = (String) session.getAttribute("role");
//
//        if (role.equals("admin")) {
//            response.sendRedirect("dashboard.html");   // full dashboard
//        } else if (role.equals("student")) {
//            response.sendRedirect("viewAttendance");   // only view page
//        }
//
//    } else {
//        response.sendRedirect("login.html");
//    }
//}
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

    HttpSession session = request.getSession(false);

    if (session != null && session.getAttribute("role") != null) {

        String role = (String) session.getAttribute("role");

        if ("admin".equals(role)) {
            // 👨‍💼 Admin → full dashboard
            response.sendRedirect("dashboard.html");

        } else if ("student".equals(role)) {
            // 👨‍🎓 Student → skip dashboard
            response.sendRedirect("viewAttendance");
        }

    } else {
        response.sendRedirect("login.html");
    }
}
}