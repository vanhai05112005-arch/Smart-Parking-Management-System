package controller;

import dal.PaymentDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

@WebServlet(name = "PaymentController", urlPatterns = {"/payment"})
public class PaymentController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");
        
        // Filter: Admin and Staff can access Revenue report
        if (account == null || account.getRole().getRoleID() == 3) {
            response.sendRedirect("dashboard");
            return;
        }

        PaymentDAO payDao = new PaymentDAO();
        double todayRevenue = payDao.getTodayRevenue();
        java.util.LinkedHashMap<String, Double> chartData = payDao.getRevenueLast7Days();
        
        request.setAttribute("todayRevenue", todayRevenue);
        request.setAttribute("chartData", chartData);

        request.getRequestDispatcher("payment.jsp").forward(request, response);
    }
}
