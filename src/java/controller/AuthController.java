package controller;

import dal.UserDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

@WebServlet(name = "AuthController", urlPatterns = {
    "/login", "/logout", "/register", "/change-password", "/forgot-password", "/reset-password"
})
public class AuthController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        switch (path) {
            case "/logout":
                HttpSession session = request.getSession();
                session.invalidate();
                response.sendRedirect("login");
                break;

            case "/register":
                request.getRequestDispatcher("register.jsp").forward(request, response);
                break;

            case "/change-password":
                HttpSession changeSession = request.getSession();
                User account = (User) changeSession.getAttribute("account");
                if (account == null) {
                    response.sendRedirect("login");
                    return;
                }
                request.getRequestDispatcher("change_password.jsp").forward(request, response);
                break;

            case "/forgot-password":
                request.getRequestDispatcher("forgot_password.jsp").forward(request, response);
                break;

            case "/reset-password":
                String token = request.getParameter("token");
                if (token == null || token.trim().isEmpty()) {
                    request.setAttribute("error", "Liên kết đặt lại mật khẩu không hợp lệ!");
                } else {
                    request.setAttribute("token", token);
                }
                request.getRequestDispatcher("reset_password.jsp").forward(request, response);
                break;

            case "/login":
            default:
                request.getRequestDispatcher("login.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();
        UserDAO uDao = new UserDAO();

        switch (path) {
            case "/login":
                handleLogin(request, response, uDao);
                break;

            case "/register":
                handleRegister(request, response, uDao);
                break;

            case "/change-password":
                handleChangePassword(request, response, uDao);
                break;

            case "/forgot-password":
                handleForgotPassword(request, response, uDao);
                break;

            case "/reset-password":
                handleResetPassword(request, response, uDao);
                break;

            default:
                response.sendRedirect("login");
                break;
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response, UserDAO uDao)
            throws ServletException, IOException {

        String user = request.getParameter("username");
        String pass = request.getParameter("password");

        User account = uDao.login(user, pass);

        if (account != null) {
            HttpSession session = request.getSession();
            session.setAttribute("account", account);
            response.sendRedirect("dashboard");
        } else {
            request.setAttribute("error", "Sai tên đăng nhập hoặc mật khẩu!");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response, UserDAO uDao)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        String email = request.getParameter("email");

        if (phone == null || !phone.trim().matches("0\\d{9}")) {
            request.setAttribute("error", "Số điện thoại phải đúng 10 chữ số và bắt đầu bằng số 0!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || fullName == null || fullName.trim().isEmpty()
                || email == null || email.trim().isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập đầy đủ thông tin bắt buộc!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (uDao.existsByUsername(username.trim())) {
            request.setAttribute("error", "Tên đăng nhập đã tồn tại!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (uDao.existsByEmail(email.trim())) {
            request.setAttribute("error", "Email đã được sử dụng!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }
        if (uDao.existsByPhone(phone.trim())) {
            request.setAttribute("error", "Số điện thoại đã được sử dụng!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        boolean success = uDao.register(
                username.trim(),
                password.trim(),
                fullName.trim(),
                phone != null ? phone.trim() : null,
                email.trim()
        );

        if (success) {
            request.setAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        } else {
            request.setAttribute("error", "Đăng ký thất bại!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }

    private void handleChangePassword(HttpServletRequest request, HttpServletResponse response, UserDAO uDao)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");

        if (account == null) {
            response.sendRedirect("login");
            return;
        }

        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (oldPassword == null || newPassword == null || confirmPassword == null
                || oldPassword.trim().isEmpty() || newPassword.trim().isEmpty() || confirmPassword.trim().isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập đầy đủ thông tin!");
            request.getRequestDispatcher("change_password.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu mới xác nhận không khớp!");
            request.getRequestDispatcher("change_password.jsp").forward(request, response);
            return;
        }

        boolean oldPasswordCorrect = uDao.checkOldPassword(account.getUserID(), oldPassword.trim());
        if (!oldPasswordCorrect) {
            request.setAttribute("error", "Mật khẩu cũ không đúng!");
            request.getRequestDispatcher("change_password.jsp").forward(request, response);
            return;
        }

        boolean success = uDao.changePassword(account.getUserID(), newPassword.trim());
        if (success) {
            request.setAttribute("success", "Đổi mật khẩu thành công!");
        } else {
            request.setAttribute("error", "Đổi mật khẩu thất bại!");
        }

        request.getRequestDispatcher("change_password.jsp").forward(request, response);
    }

    private void handleForgotPassword(HttpServletRequest request, HttpServletResponse response, UserDAO uDao)
            throws ServletException, IOException {

        String email = request.getParameter("email");

        if (email == null || email.trim().isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập email!");
            request.getRequestDispatcher("forgot_password.jsp").forward(request, response);
            return;
        }

        String token = uDao.createResetTokenByEmail(email.trim());

        if (token != null) {
            request.setAttribute("success", "Tạo yêu cầu đặt lại mật khẩu thành công!");
            request.setAttribute("resetLink", request.getContextPath() + "/reset-password?token=" + token);
        } else {
            request.setAttribute("error", "Email không tồn tại trong hệ thống!");
        }

        request.getRequestDispatcher("forgot_password.jsp").forward(request, response);
    }

    private void handleResetPassword(HttpServletRequest request, HttpServletResponse response, UserDAO uDao)
            throws ServletException, IOException {

        String token = request.getParameter("token");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        request.setAttribute("token", token);

        if (token == null || token.trim().isEmpty()) {
            request.setAttribute("error", "Token không hợp lệ!");
            request.getRequestDispatcher("reset_password.jsp").forward(request, response);
            return;
        }

        if (newPassword == null || confirmPassword == null
                || newPassword.trim().isEmpty() || confirmPassword.trim().isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập đầy đủ mật khẩu mới!");
            request.getRequestDispatcher("reset_password.jsp").forward(request, response);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp!");
            request.getRequestDispatcher("reset_password.jsp").forward(request, response);
            return;
        }

        boolean success = uDao.resetPasswordByToken(token.trim(), newPassword.trim());

        if (success) {
            request.setAttribute("success", "Đặt lại mật khẩu thành công! Vui lòng đăng nhập.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        } else {
            request.setAttribute("error", "Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn!");
            request.getRequestDispatcher("reset_password.jsp").forward(request, response);
        }
    }
}
