/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.srv.java;

import java.awt.Color;
import javax.swing.UIManager;
import com.formdev.flatlaf.FlatLightLaf;
import views.UI.LoginForm;
/**
 *
 * @author Lenovo
 */
public class SRVJava {

    public static void main(String[] args) {
      FlatLightLaf.setup();
        // Bo góc và màu focus chung cho toàn bộ ứng dụng
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusColor", new Color(255, 56, 92));
        // Dùng font Segoe UI (có sẵn trên Windows, hiển thị tiếng Việt sắc nét)
        UIManager.put("defaultFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        java.awt.EventQueue.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
