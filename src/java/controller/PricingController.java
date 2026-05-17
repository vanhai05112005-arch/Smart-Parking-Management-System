package controller;

import dal.PricingDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Pricing;
import model.User;

public class PricingController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");

        if (account == null) {
            response.sendRedirect("login");
            return;
        }

        if (account.getRole().getRoleID() != 1) {
            response.sendRedirect("dashboard");
            return;
        }

        PricingDAO dao = new PricingDAO();
        String action = request.getParameter("action");
        String idRaw = request.getParameter("id");

        if ("delete".equals(action) && idRaw != null && !idRaw.trim().isEmpty()) {
            try {
                int id = Integer.parseInt(idRaw);
                dao.deletePricing(id);
                response.sendRedirect("manage-pricing?success=deleted");
                return;
            } catch (Exception e) {
                response.sendRedirect("manage-pricing?error=invalid_id");
                return;
            }
        }

        if ("edit".equals(action) && idRaw != null && !idRaw.trim().isEmpty()) {
            try {
                int id = Integer.parseInt(idRaw);
                Pricing editPricing = dao.getPricingById(id);
                request.setAttribute("editPricing", editPricing);
            } catch (Exception e) {
                response.sendRedirect("manage-pricing?error=invalid_id");
                return;
            }
        }

        List<Pricing> pricingList = dao.getAllPricing();
        request.setAttribute("pricingList", pricingList);
        request.getRequestDispatcher("pricing.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");

        if (account == null) {
            response.sendRedirect("login");
            return;
        }

        if (account.getRole().getRoleID() != 1) {
            response.sendRedirect("dashboard");
            return;
        }

        PricingDAO dao = new PricingDAO();

        String idRaw = request.getParameter("id");
        String vehicleType = request.getParameter("vehicleType");
        String priceRaw = request.getParameter("price");

        if (vehicleType == null || vehicleType.trim().isEmpty()
                || priceRaw == null || priceRaw.trim().isEmpty()) {
            response.sendRedirect("manage-pricing?error=empty");
            return;
        }

        try {
            double price = Double.parseDouble(priceRaw);

            if (price <= 0) {
                response.sendRedirect("manage-pricing?error=invalid_price");
                return;
            }

            if (idRaw == null || idRaw.trim().isEmpty()) {
                dao.addPricing(vehicleType.trim(), price);
                response.sendRedirect("manage-pricing?success=added");
            } else {
                int id = Integer.parseInt(idRaw);
                dao.updatePricing(id, vehicleType.trim(), price);
                response.sendRedirect("manage-pricing?success=updated");
            }

        } catch (Exception e) {
            response.sendRedirect("manage-pricing?error=invalid_input");
        }
    }
}