/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.RegistrationDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.MoveRegistration;
import model.User;
import model.VehicleRegistration;

/**
 * Ban quản lý xem và duyệt/từ chối các đăng ký trông xe (VehicleRegistration)
 * và đăng ký chuyển đồ vào/ra (MoveRegistration) do cư dân gửi từ Dashboard.
 * Trước đây 2 bảng này tồn tại trong schema nhưng không có servlet/JSP nào dùng
 * tới — Ban quản lý không có chỗ nào để duyệt các đăng ký này.
 */
public class ManageRegistrationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        RegistrationDAO dao = new RegistrationDAO();
        List<VehicleRegistration> vehicleList = dao.getAllVehicleRegistrations();
        List<MoveRegistration> moveList = dao.getAllMoveRegistrations();

        request.setAttribute("vehicleList", vehicleList);
        request.setAttribute("moveList", moveList);
        request.getRequestDispatcher("manage-registrations.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        String type = request.getParameter("type");       // "vehicle" hoặc "move"
        String idStr = request.getParameter("id");
        String status = request.getParameter("status");    // "Đã duyệt" hoặc "Từ chối"

        RegistrationDAO dao = new RegistrationDAO();
        boolean success = false;

        if (idStr != null && status != null) {
            int id = Integer.parseInt(idStr);
            if ("vehicle".equals(type)) {
                success = dao.updateVehicleStatus(id, status, user.getAccountId());
            } else if ("move".equals(type)) {
                success = dao.updateMoveStatus(id, status, user.getAccountId());
            }
        }

        session.setAttribute(success ? "flashMessage" : "flashError",
                success ? "Cập nhật trạng thái đăng ký thành công!" : "Có lỗi xảy ra, vui lòng thử lại.");

        response.sendRedirect("ManageRegistrationServlet");
    }
}
