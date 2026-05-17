package controller;

import dal.ParkingDAO;
import dal.PaymentDAO;
import dal.SessionDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.ParkingSession;
import model.ParkingSpot;
import model.User;

@WebServlet(name = "DashboardController", urlPatterns = {"/dashboard"})
public class DashboardController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");

        if (account == null) {
            response.sendRedirect("login");
            return;
        }

        ParkingDAO pDao = new ParkingDAO();
        SessionDAO sDao = new SessionDAO();
        PaymentDAO payDao = new PaymentDAO();

        // 1. Thống kê tổng quan
        int totalSpots = pDao.countAllSpots();
        int emptySpots = pDao.countSpotsByStatus("Empty");
        int occupiedSpots = pDao.countSpotsByStatus("Occupied");
        int bookedSpots = pDao.countSpotsByStatus("Booked");
        int unavailableSpots = pDao.countUnavailableSpots(); // Occupied + Booked

        // 2. Danh sách xe đang trong bãi
        List<ParkingSession> parkedVehicles = sDao.getCurrentlyParked();
        int currentlyParkedCount = parkedVehicles.size();

        // 3. Doanh thu hôm nay
        double todayRevenue = payDao.getTodayRevenue();

        // 4. Chỗ đỗ mới thêm (nếu DB đã có cột CreatedAt)
        List<ParkingSpot> newestSpots = pDao.getNewestSpots(5);

        // Set dữ liệu cho JSP
        request.setAttribute("totalSpots", totalSpots);
        request.setAttribute("emptySpots", emptySpots);
        request.setAttribute("occupiedSpots", occupiedSpots);
        request.setAttribute("bookedSpots", bookedSpots);
        request.setAttribute("unavailableSpots", unavailableSpots);

        request.setAttribute("parkedCount", currentlyParkedCount);
        request.setAttribute("todayRevenue", todayRevenue);
        request.setAttribute("parkedVehicles", parkedVehicles);
        request.setAttribute("newestSpots", newestSpots);

        request.getRequestDispatcher("dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}