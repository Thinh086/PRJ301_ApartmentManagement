/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.ApartmentDAO;
import dal.ResidentProfileDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Apartment;
import model.Resident;

/**
 * Module "Quản lý cư dân" (CHỈ Admin / Ban quản lý): hồ sơ từng người thực
 * tế sống trong 1 căn hộ — họ tên, ngày sinh, giới tính, CCCD, quan hệ.
 * Đây là NGUỒN DỮ LIỆU GỐC để cấp tài khoản ở "Quản trị tài khoản" (chọn 1
 * cư dân đã có hồ sơ ở đây thay vì gõ tên tự do) — xem AdminServlet +
 * dal.ResidentProfileDAO.provisionAccountForResident.
 */
public class ManageResidentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            ResidentProfileDAO dao = new ResidentProfileDAO();
            List<Resident> residentList = dao.getAllResidents();
            request.setAttribute("residentList", residentList);

            ApartmentDAO aptDao = new ApartmentDAO();
            List<Apartment> apartmentList = aptDao.getAllApartments();
            request.setAttribute("apartmentList", apartmentList);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Không thể tải danh sách cư dân.");
        }
        request.getRequestDispatcher("manage-residents.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        ResidentProfileDAO dao = new ResidentProfileDAO();
        String action = request.getParameter("action");

        try {
            if ("add".equals(action) || "edit".equals(action)) {
                String fullName = request.getParameter("fullName");
                if (fullName == null || fullName.trim().isEmpty()) {
                    request.setAttribute("error", "Họ tên không được để trống.");
                    doGet(request, response);
                    return;
                }

                Resident r = new Resident();
                r.setApartmentId(Integer.parseInt(request.getParameter("apartmentId")));
                r.setFullName(fullName.trim());
                r.setBirthDate(request.getParameter("birthDate"));
                r.setGender(request.getParameter("gender"));
                r.setIdCard(request.getParameter("idCard"));
                r.setRelationship(request.getParameter("relationship"));

                boolean ok;
                String editError = null;
                if ("edit".equals(action)) {
                    r.setResidentId(Integer.parseInt(request.getParameter("residentId")));
                    editError = dao.updateResident(r);
                    ok = (editError == null);
                } else {
                    ok = dao.addResident(r);
                }
                request.setAttribute(ok ? "message" : "error",
                        ok ? "Đã lưu hồ sơ cư dân." : (editError != null ? editError : "Lưu hồ sơ cư dân thất bại."));

            } else if ("delete".equals(action)) {
                int residentId = Integer.parseInt(request.getParameter("residentId"));
                String err = dao.deleteResident(residentId);
                request.setAttribute(err == null ? "message" : "error",
                        err == null ? "Đã xóa hồ sơ cư dân." : err);
            }
        } catch (NumberFormatException nfe) {
            request.setAttribute("error", "Dữ liệu nhập không hợp lệ.");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Có lỗi xảy ra trong quá trình xử lý.");
        }

        doGet(request, response);
    }
}
