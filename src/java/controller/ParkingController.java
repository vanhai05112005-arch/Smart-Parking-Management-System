package controller;

import dal.ParkingDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.ParkingSpot;
import model.ParkingZone;
import model.User;

@WebServlet(name = "ParkingController", urlPatterns = {"/map"})
public class ParkingController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");

        if (account == null || account.getRole().getRoleID() == 3) {
            response.sendRedirect("dashboard");
            return;
        }

        ParkingDAO pDao = new ParkingDAO();
        List<ParkingZone> zones = pDao.getAllZones();

        for (ParkingZone zone : zones) {
            List<ParkingSpot> spots = pDao.getSpotsByZoneId(zone.getZoneID());
            zone.setSpots(spots);
        }

        request.setAttribute("zones", zones);
        request.getRequestDispatcher("map.jsp").forward(request, response);
    }
}