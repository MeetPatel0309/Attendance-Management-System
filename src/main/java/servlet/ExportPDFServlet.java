package servlet;

import java.io.IOException;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import util.DBConnection;

// iText imports
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

@WebServlet("/exportPDF")
public class ExportPDFServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=AttendanceReport.pdf");

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, response.getOutputStream());

            document.open();

            // Title
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph("Attendance Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" ")); // space

            // Table (5 columns)
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);

            table.addCell("ID");
            table.addCell("Name");
            table.addCell("Total Days");
            table.addCell("Present");
            table.addCell("Percentage");

            Connection con = DBConnection.getConnection();

            Statement st = con.createStatement();
            ResultSet students = st.executeQuery("SELECT * FROM users WHERE role='student'");
            
            int count = 1;

            while (students.next()) {

                int id = students.getInt("id");
                String name = students.getString("username");

                // total days
                PreparedStatement total = con.prepareStatement(
                        "SELECT COUNT(*) FROM attendance WHERE student_id=?"
                );
                total.setInt(1, id);
                ResultSet rsTotal = total.executeQuery();
                rsTotal.next();
                int totalDays = rsTotal.getInt(1);

                // present days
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

//                table.addCell(String.valueOf(id));
                table.addCell(String.valueOf(count));
                table.addCell(name);
                table.addCell(String.valueOf(totalDays));
                table.addCell(String.valueOf(presentDays));
                table.addCell(String.format("%.2f %%", percentage));

                rsTotal.close();
                rsPresent.close();
                total.close();
                present.close();
                
                count++;
            }

            document.add(table);

            document.close();

            students.close();
            st.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}