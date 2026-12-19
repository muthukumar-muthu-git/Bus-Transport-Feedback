
package transport;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/FeedbackServlet")
public class FeedbackServlet extends HttpServlet {

    private String safe(String s) {
        return s == null ? "" : s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String step = request.getParameter("step");

        if ("1".equals(step)) {

            HttpSession session = request.getSession();

            session.setAttribute("name",
                    request.getParameter("name"));

            session.setAttribute("route",
                    request.getParameter("route"));

            session.setAttribute("busno",
                    request.getParameter("busno"));

            RequestDispatcher rd =
                    request.getRequestDispatcher("/rate.html");

            rd.forward(request, response);
            return;
        }

        if ("2".equals(step)) {

            HttpSession session = request.getSession(false);

            if (session == null ||
                    session.getAttribute("name") == null) {

                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().println(
                    "<h2>Session Expired. Please start again.</h2>"
                    + "<a href='step1.html'>Start Feedback</a>");
                return;
            }

            String name = (String) session.getAttribute("name");
            String route = (String) session.getAttribute("route");
            String busno = (String) session.getAttribute("busno");

            String rating = request.getParameter("rating");
            String feedback = request.getParameter("feedback");

            session.invalidate();

            response.setContentType("text/html;charset=UTF-8");

            PrintWriter out = response.getWriter();

            out.println("<html><head><title>Feedback Result</title>");

            out.println("<style>");
            out.println("body{font-family:Arial;background:#dbeafe;}");
            out.println(".box{max-width:450px;margin:50px auto;"
                    + "background:white;padding:30px;border-radius:15px;}");
            out.println("h2{color:green;text-align:center;}");
            out.println("p{padding:10px;background:#f1f5f9;"
                    + "border-radius:5px;}");
            out.println("footer{background:#243b55;color:white;"
                    + "padding:15px;text-align:center;border-radius:5px;}");
            out.println("</style></head><body>");

            out.println("<div class='box'>");

            out.println("<h2>Feedback Submitted Successfully!</h2>");

            out.println("<p><b>Passenger Name:</b> "
                    + safe(name) + "</p>");

            out.println("<p><b>Bus Route:</b> "
                    + safe(route) + "</p>");

            out.println("<p><b>Bus Number:</b> "
                    + safe(busno) + "</p>");

            out.println("<p><b>Rating:</b> "
                    + safe(rating) + "</p>");

            out.println("<p><b>Feedback:</b> "
                    + safe(feedback) + "</p>");

            out.println("<footer>");
            out.println("Register Number: XXXXX33");
            out.println("<br>Server Time: "
                    + new java.util.Date());
            out.println("</footer>");

            out.println("</div></body></html>");

            out.close();
            return;
        }

        response.sendError(400, "Invalid feedback step");
    }
}
