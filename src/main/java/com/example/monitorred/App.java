
package com.example.monitorred;

import com.example.monitorred.modelo.Usuario;
import com.example.monitorred.ui.LoginDialog;
import com.example.monitorred.ui.MainFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args){
        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception ignored){}
        SwingUtilities.invokeLater(() -> {
            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);
            Usuario u = login.getUsuarioAutenticado();
            if(u == null){
                System.exit(0);
            } else {
                new MainFrame(u).setVisible(true);
            }
        });
    }
}
