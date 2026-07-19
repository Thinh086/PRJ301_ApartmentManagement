/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.DBContext;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Request;
import model.User;

public class TrackProgressServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        int roleId = (user != null) ? user.getRoleId() : 0;

        // Cư dân (role 4 = Chủ căn hộ, role 5 = Đại diện thuê) chỉ được xem tiến độ
        // của CHÍNH căn hộ mình. Admin (1) và Ban quản lý (2) xem toàn bộ căn hộ.
        boolean isResident = (roleId == 4 || roleId == 5);
        int apartmentIdFilter = 0;
        if (isResident) {
            dal.ResidentDAO residentDao = new dal.ResidentDAO();
            int apartmentId = residentDao.getApartmentIdByAccount(user.getAccountId());
            // Nếu tài khoản chưa gắn với căn hộ nào thì lọc theo -1 để trả về
            // danh sách rỗng, không lộ dữ liệu của bất kỳ căn hộ nào khác.
            apartmentIdFilter = apartmentId > 0 ? apartmentId : -1;
        }

        List<Request> progressList = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = db.getConnection();

            // Lấy TOÀN BỘ yêu cầu kèm tiến độ mới nhất — không lọc theo trạng thái nữa,
            // để trang này thể hiện đủ cả vòng đời: Chờ duyệt, Đã duyệt (chưa gán),
            // Đang xử lý (đã gán), Từ chối, và Hoàn thành.
            // Khi là cư dân, thêm điều kiện r.apartment_id = ? để chỉ trả về
            // đúng yêu cầu của căn hộ họ, không gộp của căn hộ khác.
            String sql = "SELECT r.request_id, r.request_type, r.title, r.description, "
                    + "       r.status, r.created_at, "
                    + "       a.apartment_code, "
                    + "       ac.full_name AS requester_name, "
                    + "       emp.full_name AS employee_name, "
                    + "       (SELECT TOP 1 p.description "
                    + "        FROM RequestProgress p "
                    + "        WHERE p.request_id = r.request_id "
                    + "        ORDER BY p.updated_at DESC) AS latest_progress "
                    + "FROM ServiceRequest r "
                    + "JOIN Apartment a  ON a.apartment_id  = r.apartment_id "
                    + "JOIN Account ac   ON ac.account_id   = r.account_id "
                    + "LEFT JOIN RequestAssignment ra ON ra.request_id = r.request_id "
                    + "LEFT JOIN Account emp ON emp.account_id = ra.assigned_to "
                    + (isResident ? "WHERE r.apartment_id = ? " : "")
                    + "ORDER BY r.created_at DESC";

            ps = conn.prepareStatement(sql);
            if (isResident) {
                ps.setInt(1, apartmentIdFilter);
            }
            rs = ps.executeQuery();

            while (rs.next()) {
                Request req = new Request();
                req.setRequestId(rs.getInt("request_id"));
                req.setRequestType(rs.getString("request_type"));
                req.setTitle(rs.getString("title"));
                req.setDescription(rs.getString("description"));
                req.setStatus(rs.getString("status"));
                req.setCreatedAt(rs.getString("created_at"));
                req.setApartmentCode(rs.getString("apartment_code"));
                req.setRequesterName(rs.getString("requester_name"));

                String empName = rs.getString("employee_name");
                req.setAssignedEmployeeName(empName != null ? empName : "Chưa gán");

                req.setLatestProgress(rs.getString("latest_progress"));
                progressList.add(req);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception e) {
            }
        }

        request.setAttribute("progressList", progressList);
        request.setAttribute("isResident", isResident);
        request.getRequestDispatcher("track-progress.jsp").forward(request, response);
    }
}
