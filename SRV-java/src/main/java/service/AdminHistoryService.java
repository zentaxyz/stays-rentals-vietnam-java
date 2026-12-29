/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 *
 * @author HP
 */
import DAO.AdminHistoryDAO;
import model.AdminHistoryModel;
import java.sql.SQLException;
import java.util.List;

public class AdminHistoryService {
    private final AdminHistoryDAO dao = new AdminHistoryDAO();

    public List<AdminHistoryModel> getDanhSach() throws SQLException {
        return dao.findAll();
    }
}
