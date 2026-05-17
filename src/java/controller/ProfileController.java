package controller;

import dal.UserDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

public class ProfileController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");

        if (account == null) {
            response.sendRedirect("login");
            return;
        }

        String path = request.getServletPath();
        UserDAO uDao = new UserDAO();

        if ("/profile".equals(path)) {
            User freshUser = uDao.getUserById(account.getUserID());
            request.setAttribute("userProfile", freshUser);
            request.getRequestDispatcher("profile.jsp").forward(request, response);
            return;
        }

        if ("/manage-users".equals(path)) {
            if (account.getRole().getRoleID() != 1) {
                response.sendRedirect("dashboard");
                return;
            }

            String action = request.getParameter("action");
            String userIdRaw = request.getParameter("id");

            if (action != null && userIdRaw != null) {
                try {
                    int userId = Integer.parseInt(userIdRaw);

                    // Không tự khóa chính mình
                    if (userId == account.getUserID()) {
                        response.sendRedirect("manage-users?error=self_lock");
                        return;
                    }

                    if ("lock".equals(action)) {
                        uDao.updateUserActiveStatus(userId, false);
                    } else if ("unlock".equals(action)) {
                        uDao.updateUserActiveStatus(userId, true);
                    }

                    response.sendRedirect("manage-users");
                    return;
                } catch (NumberFormatException e) {
                    response.sendRedirect("manage-users?error=invalid_id");
                    return;
                }
            }

            List<User> users = uDao.getAllUsers();
            request.setAttribute("users", users);
            request.getRequestDispatcher("manage_users.jsp").forward(request, response);
            return;
        }

        // fallback tránh trắng trang
        response.sendRedirect("dashboard");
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

        String path = request.getServletPath();
        UserDAO uDao = new UserDAO();

        if ("/profile".equals(path)) {
            String fullName = request.getParameter("fullName");
            String phone = request.getParameter("phone");
            String email = request.getParameter("email");

            if (fullName == null || fullName.trim().isEmpty()
                    || phone == null || phone.trim().isEmpty()
                    || email == null || email.trim().isEmpty()) {
                request.setAttribute("error", "Vui lòng nhập đầy đủ thông tin!");
                request.setAttribute("userProfile", uDao.getUserById(account.getUserID()));
                request.getRequestDispatcher("profile.jsp").forward(request, response);
                return;
            }

            phone = phone.trim();
            email = email.trim();
            fullName = fullName.trim();

            if (!phone.matches("0\\d{9}")) {
                request.setAttribute("error", "Số điện thoại phải đúng 10 chữ số và bắt đầu bằng số 0!");
                request.setAttribute("userProfile", uDao.getUserById(account.getUserID()));
                request.getRequestDispatcher("profile.jsp").forward(request, response);
                return;
            }

            if (uDao.existsByEmailExceptUser(email, account.getUserID())) {
                request.setAttribute("error", "Email đã được sử dụng!");
                request.setAttribute("userProfile", uDao.getUserById(account.getUserID()));
                request.getRequestDispatcher("profile.jsp").forward(request, response);
                return;
            }

            if (uDao.existsByPhoneExceptUser(phone, account.getUserID())) {
                request.setAttribute("error", "Số điện thoại đã được sử dụng!");
                request.setAttribute("userProfile", uDao.getUserById(account.getUserID()));
                request.getRequestDispatcher("profile.jsp").forward(request, response);
                return;
            }

            boolean success = uDao.updateProfile(account.getUserID(), fullName, phone, email);

            if (success) {
                User updatedUser = uDao.getUserById(account.getUserID());
                session.setAttribute("account", updatedUser);
                request.setAttribute("success", "Cập nhật thông tin cá nhân thành công!");
                request.setAttribute("userProfile", updatedUser);
            } else {
                request.setAttribute("error", "Cập nhật thất bại!");
                request.setAttribute("userProfile", uDao.getUserById(account.getUserID()));
            }

            request.getRequestDispatcher("profile.jsp").forward(request, response);
            return;
        }

        // fallback tránh trắng trang
        response.sendRedirect("dashboard");
    }
}