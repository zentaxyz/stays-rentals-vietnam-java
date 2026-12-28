package service;

import DAO.PhongDAO;
import java.math.BigDecimal;
import java.util.List;
import model.Phong;

public class PhongService {
    private final PhongDAO phongDAO = new PhongDAO();

    public List<Phong> getApprovedRooms() {
        return phongDAO.findApprovedRooms(null, null, null, null, null);
    }

    public List<Phong> searchRooms(String keyword, String city, Integer minGuests,
                                   BigDecimal minPrice, BigDecimal maxPrice) {
        return phongDAO.findApprovedRooms(keyword, city, minGuests, minPrice, maxPrice);
    }

    public Phong getRoomById(int maPhong) {
        return phongDAO.findById(maPhong);
    }
}
