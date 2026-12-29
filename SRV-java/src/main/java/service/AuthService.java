/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import DAO.NguoiDungDAO;
import model.NguoiDung;
import util.PasswordUtil;
/**
 *
 * @author Lenovo
 */
public class AuthService {
    private final NguoiDungDAO dao = new NguoiDungDAO();

    // Lưu phiên đăng nhập hiện tại
    public static NguoiDung currentUser = null;

    // Đăng ký tài khoản
    public String register(String hoTen, String email, String soDienThoai, String matKhau, String vaiTro) {
        if (hoTen.isEmpty() || email.isEmpty() || soDienThoai.isEmpty() || matKhau.isEmpty()) {
            return "Vui lòng nhập đầy đủ thông tin!";
        }
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return "Email không đúng định dạng!";
        }
        if (!soDienThoai.matches("^0\\d{9}$")) {
            return "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0!";
        }
        if (matKhau.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự!";
        }
        if (dao.existsByEmailOrPhone(email, soDienThoai)) {
            return "Email hoặc số điện thoại đã được sử dụng!";
        }

        String hashed = PasswordUtil.hashPassword(matKhau);
        NguoiDung nd = new NguoiDung(0, hoTen, email, hashed, soDienThoai, vaiTro);
        return dao.insert(nd) ? null : "Đăng ký thất bại, vui lòng thử lại!";
    }

    // Đăng nhập
    public NguoiDung login(String account, String matKhau) {
        if (account.isEmpty() || matKhau.isEmpty()) {
            return null;
        }
        NguoiDung nd = dao.findByEmailOrPhone(account);
        if (nd != null && PasswordUtil.checkPassword(matKhau, nd.getMatKhau())) {
            currentUser = nd;
            return nd;
        }
        return null;
    }

    public static void logout() {
        currentUser = null;
    }
    
   public String resetPassword(String account, String newPass) {
        if (account.isEmpty() || newPass.isEmpty()) {
            return "Vui lòng nhập Email/số điện thoại và mật khẩu mới!";
        }
        if (newPass.length() < 6) {
            return "Mật khẩu mới phải có ít nhất 6 ký tự!";
        }

        NguoiDung nd = dao.findByEmailOrPhone(account);
        if (nd == null) {
            return "Không tìm thấy tài khoản với Email hoặc số điện thoại này!";
        }

        String newHashed = PasswordUtil.hashPassword(newPass);
        return dao.updatePassword(nd.getMaNguoiDung(), newHashed)
                ? null
                : "Đổi mật khẩu thất bại, vui lòng thử lại!";
    }
}
