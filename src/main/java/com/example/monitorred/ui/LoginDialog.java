
package com.example.monitorred.ui;

import com.example.monitorred.dao.UsuarioDAO;
import com.example.monitorred.modelo.Usuario;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginDialog extends JDialog {
    private final JTextField txtUser = new JTextField(14);
    private final JPasswordField txtPass = new JPasswordField(14);
    private Usuario usuarioAutenticado = null;

    public LoginDialog(Frame owner) {
        super(owner, "Ingreso a MonitorRed", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(360, 180);
        setLocationRelativeTo(owner);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.gridx=0; c.gridy=0; c.anchor = GridBagConstraints.LINE_END; p.add(new JLabel("Usuario:"), c);
        c.gridy=1; p.add(new JLabel("Contraseña:"), c);
        c.gridx=1; c.gridy=0; c.anchor = GridBagConstraints.LINE_START; p.add(txtUser, c);
        c.gridy=1; p.add(txtPass, c);
        JButton btnLogin = new JButton("Entrar");
        JButton btnCancelar = new JButton("Cancelar");
        JPanel btns = new JPanel(); btns.add(btnLogin); btns.add(btnCancelar);
        c.gridx=0; c.gridy=2; c.gridwidth=2; c.anchor = GridBagConstraints.CENTER; p.add(btns, c);
        setContentPane(p);

        btnLogin.addActionListener(e -> autenticar());
        btnCancelar.addActionListener(e -> { usuarioAutenticado = null; dispose(); });

        getRootPane().setDefaultButton(btnLogin);
    }

    private void autenticar(){
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword());
        if(u.isEmpty() || p.isEmpty()){
            JOptionPane.showMessageDialog(this, "Ingresa usuario y contraseña.");
            return;
        }
        try {
            UsuarioDAO dao = new UsuarioDAO();
            Usuario user = dao.autenticar(u, p);
            if(user != null){
                usuarioAutenticado = user;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Credenciales inválidas o usuario inactivo.");
            }
        } catch (SQLException ex){
            JOptionPane.showMessageDialog(this, "Error de BD: " + ex.getMessage());
        }
    }

    public Usuario getUsuarioAutenticado(){
        return usuarioAutenticado;
    }
}
