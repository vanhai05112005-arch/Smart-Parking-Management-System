package controller;

import dal.ParkingDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ParkingSpot;

public class SpotController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        ParkingDAO dao = new ParkingDAO();

        String keyword = request.getParameter("keyword");
        String type = request.getParameter("type");
        String status = request.getParameter("status");
        String zoneIdRaw = request.getParameter("zoneId");
        String sortBy = request.getParameter("sortBy");
        String pageRaw = request.getParameter("page");

        int zoneId = 0;
        int page = 1;
        int pageSize = 5;

        try {
            if (zoneIdRaw != null && !zoneIdRaw.trim().isEmpty()) {
                zoneId = Integer.parseInt(zoneIdRaw);
            }
        } catch (NumberFormatException e) {
            zoneId = 0;
        }

        try {
            if (pageRaw != null && !pageRaw.trim().isEmpty()) {
                page = Integer.parseInt(pageRaw);
            }
            if (page < 1) {
                page = 1;
            }
        } catch (NumberFormatException e) {
            page = 1;
        }

        if (sortBy == null || sortBy.trim().isEmpty()) {
            sortBy = "";
        }

        int totalRecords = dao.countSearchSpots(keyword, type, status, zoneId);
        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);

        if (totalPages == 0) {
            totalPages = 1;
        }

        if (page > totalPages) {
            page = totalPages;
        }

        List<ParkingSpot> spots = dao.searchSpotsPaging(
                keyword, type, status, zoneId, sortBy, page, pageSize
        );

        request.setAttribute("spots", spots);
        request.setAttribute("keyword", keyword);
        request.setAttribute("type", type);
        request.setAttribute("status", status);
        request.setAttribute("zoneId", zoneId);
        request.setAttribute("sortBy", sortBy);

        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("totalRecords", totalRecords);

        request.getRequestDispatcher("spots.jsp").forward(request, response);
    }
}