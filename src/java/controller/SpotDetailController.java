package controller;

import dal.ParkingDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ParkingSpot;

public class SpotDetailController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idRaw = request.getParameter("id");

        if (idRaw == null || idRaw.trim().isEmpty()) {
            response.sendRedirect("spots");
            return;
        }

        try {
            int id = Integer.parseInt(idRaw);
            ParkingDAO dao = new ParkingDAO();
            ParkingSpot spot = dao.getSpotDetail(id);

            if (spot == null) {
                response.sendRedirect("spots");
                return;
            }

            request.setAttribute("spot", spot);
            request.getRequestDispatcher("spot_detail.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect("spots");
        }
    }
}