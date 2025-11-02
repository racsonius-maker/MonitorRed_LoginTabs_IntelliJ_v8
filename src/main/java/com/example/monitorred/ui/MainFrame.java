
package com.example.monitorred.ui;

import com.example.monitorred.dao.DispositivoDAO;
import com.example.monitorred.dao.UsuarioDAO;
import com.example.monitorred.dao.MonitoreoDAO;
import com.example.monitorred.modelo.Dispositivo;
import com.example.monitorred.modelo.Usuario;
import com.example.monitorred.modelo.MonitoreoRegistro;
import com.example.monitorred.util.PingUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {
    private final Usuario usuario;

    // --- Dispositivos ---
    private final JTextField txtNombre = new JTextField(12);
    private final JTextField txtIP = new JTextField(12);
    private final JTextField txtTipo = new JTextField(10);
    private final JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"Todos","Activos","Inactivos"});
    private final DefaultTableModel modeloDisp = new DefaultTableModel(new Object[]{"ID","Nombre","IP","Tipo","Activo"},0){
        @Override public boolean isCellEditable(int r,int c){ return false; }
    };
    private final JTable tablaDisp = new JTable(modeloDisp);
    private final DispositivoDAO dispDAO = new DispositivoDAO();

    // --- Monitoreo ---
    private final JTextField txtIPMon = new JTextField(14);
    private final JLabel lblResMon = new JLabel("Resultado: -");
    private final MonitoreoDAO monDAO = new MonitoreoDAO();
    private final DefaultTableModel modeloHist = new DefaultTableModel(new Object[]{"ID","DispID","IP","Éxito","Mensaje","Fecha/Hora"},0){
        @Override public boolean isCellEditable(int r,int c){ return false; }
    };
    private final JTable tablaHist = new JTable(modeloHist);
    private final JCheckBox chkSoloFallos = new JCheckBox("Solo fallos", true);

    // --- Usuarios ---
    private final JTextField txtNuevoUser = new JTextField(10);
    private final JPasswordField txtNuevoPass = new JPasswordField(10);
    private final JCheckBox chkUsuariosActivos = new JCheckBox("Solo activos", true);
    private final DefaultTableModel modeloUsers = new DefaultTableModel(new Object[]{"ID","Usuario","Activo"},0){
        @Override public boolean isCellEditable(int r,int c){ return false; }
    };
    private final JTable tablaUsers = new JTable(modeloUsers);
    private final UsuarioDAO userDAO = new UsuarioDAO();

    public MainFrame(Usuario usuario){
        super("MonitorRed - Sesión: " + usuario.getUsername());
        this.usuario = usuario;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Dispositivos", crearTabDispositivos());
        tabs.add("Monitoreo", crearTabMonitoreo());
        tabs.add("Usuarios", crearTabUsuarios());

        setContentPane(tabs);
        cargarDispositivos();
        cargarUsuarios();
        cargarHistorial();
    }

    private JPanel crearTabDispositivos(){
        JPanel root = new JPanel(new BorderLayout());

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(new JLabel("Nombre:")); fila1.add(txtNombre);
        fila1.add(new JLabel("IP:")); fila1.add(txtIP);
        fila1.add(new JLabel("Tipo:")); fila1.add(txtTipo);
        fila1.add(new JLabel("Estado:")); fila1.add(cmbEstado);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAgregar = new JButton("Agregar");
        JButton btnActualizar = new JButton("Actualizar");
        JButton btnDesactivar = new JButton("Borrar lógico");
        JButton btnReactivar = new JButton("Reactivar");
        JButton btnPing = new JButton("Ping");
        JButton btnRefrescar = new JButton("Refrescar");
        fila2.add(btnAgregar); fila2.add(btnActualizar); fila2.add(btnDesactivar); fila2.add(btnReactivar); fila2.add(btnPing); fila2.add(btnRefrescar);

        btnAgregar.addActionListener(this::onAgregarDisp);
        btnActualizar.addActionListener(this::onActualizarDisp);
        btnDesactivar.addActionListener(e -> onToggleDisp(false));
        btnReactivar.addActionListener(e -> onToggleDisp(true));
        btnPing.addActionListener(e -> onPingDisp());
        btnRefrescar.addActionListener(e -> cargarDispositivos());
        cmbEstado.addActionListener(e -> cargarDispositivos());

        JPanel header = new JPanel(new BorderLayout());
        header.add(fila1, BorderLayout.NORTH);
        header.add(fila2, BorderLayout.CENTER);

        tablaDisp.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(tablaDisp), BorderLayout.CENTER);
        return root;
    }

    private JPanel crearTabMonitoreo(){
        JPanel panel = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.gridx=0; c.gridy=0; top.add(new JLabel("IP a verificar:"), c);
        c.gridx=1; top.add(txtIPMon, c);
        JButton btnPing = new JButton("Ping");
        c.gridx=2; top.add(btnPing, c);
        c.gridx=3; top.add(chkSoloFallos, c);
        JButton btnRef = new JButton("Refrescar historial");
        c.gridx=4; top.add(btnRef, c);
        c.gridx=0; c.gridy=1; c.gridwidth=5; top.add(lblResMon, c);

        btnPing.addActionListener(e -> {
            String ip = txtIPMon.getText().trim();
            boolean ok = PingUtil.ping(ip, 1500);
            lblResMon.setText("Resultado: " + (ok ? "ALCANCE OK" : "NO RESPONDE"));
            try {
                monDAO.insertar(null, ip, ok, ok ? "Ping exitoso" : "Sin respuesta");
                cargarHistorial();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error guardando historial: " + ex.getMessage());
            }
        });
        btnRef.addActionListener(e -> cargarHistorial());

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaHist), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearTabUsuarios(){
        JPanel panel = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCrear = new JButton("Crear usuario");
        JButton btnCambiarPass = new JButton("Cambiar contraseña");
        JButton btnDesactivar = new JButton("Desactivar");
        JButton btnReactivar = new JButton("Reactivar");
        JButton btnRefrescar = new JButton("Refrescar");

        tablaUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        form.add(new JLabel("Nuevo usuario:")); form.add(txtNuevoUser);
        form.add(new JLabel("Contraseña:")); form.add(txtNuevoPass);
        form.add(btnCrear); form.add(btnCambiarPass); form.add(btnDesactivar); form.add(btnReactivar); form.add(btnRefrescar);
        form.add(chkUsuariosActivos);

        btnCrear.addActionListener(e -> onCrearUsuario());
        btnCambiarPass.addActionListener(e -> onCambiarPassword());
        btnDesactivar.addActionListener(e -> onToggleUsuario(false));
        btnReactivar.addActionListener(e -> onToggleUsuario(true));
        btnRefrescar.addActionListener(e -> cargarUsuarios());
        chkUsuariosActivos.addActionListener(e -> cargarUsuarios());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaUsers), BorderLayout.CENTER);
        return panel;
    }

    // ----- Dispositivos -----
    private void onAgregarDisp(ActionEvent e){
        String n = txtNombre.getText().trim();
        String ip = txtIP.getText().trim();
        String t = txtTipo.getText().trim();
        if(n.isEmpty() || ip.isEmpty()){ JOptionPane.showMessageDialog(this, "Nombre e IP requeridos."); return; }
        try {
            dispDAO.insertar(new Dispositivo(n, ip, t));
            limpiarDisp(); cargarDispositivos();
        } catch (SQLException ex){ JOptionPane.showMessageDialog(this, "Error al insertar: " + ex.getMessage()); }
    }
    private void onActualizarDisp(ActionEvent e){
        int row = tablaDisp.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this, "Selecciona un dispositivo."); return; }
        Integer id = (Integer) modeloDisp.getValueAt(row, 0);
        String n = txtNombre.getText().trim();
        String ip = txtIP.getText().trim();
        String t = txtTipo.getText().trim();
        if(n.isEmpty() || ip.isEmpty()){ JOptionPane.showMessageDialog(this, "Nombre e IP requeridos."); return; }
        try {
            dispDAO.actualizar(new Dispositivo(id, n, ip, t, true));
            limpiarDisp(); cargarDispositivos();
        } catch (SQLException ex){ JOptionPane.showMessageDialog(this, "Error al actualizar: " + ex.getMessage()); }
    }
    private void onToggleDisp(boolean activar){
        int row = tablaDisp.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this, "Selecciona un dispositivo."); return; }
        Integer id = (Integer) modeloDisp.getValueAt(row, 0);
        try {
            if(activar) dispDAO.reactivar(id); else dispDAO.desactivar(id);
            cargarDispositivos();
        } catch (SQLException ex){ JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }
    private void onPingDisp(){
        int row = tablaDisp.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this, "Selecciona un dispositivo."); return; }
        String ip = (String) modeloDisp.getValueAt(row, 2);
        boolean ok = PingUtil.ping(ip, 1500);
        JOptionPane.showMessageDialog(this, "Ping a " + ip + ": " + (ok ? "ALCANCE OK" : "NO RESPONDE"));
        try {
            Integer id = (Integer) modeloDisp.getValueAt(row, 0);
            monDAO.insertar(id, ip, ok, ok ? "Ping exitoso" : "Sin respuesta");
            cargarHistorial();
        } catch (SQLException ex){
            JOptionPane.showMessageDialog(this, "Error guardando historial: " + ex.getMessage());
        }
    }
    private void cargarDispositivos(){
        try {
            Integer filtro = null;
            String sel = (String) cmbEstado.getSelectedItem();
            if("Activos".equals(sel)) filtro = 1; else if("Inactivos".equals(sel)) filtro = 0;
            List<Dispositivo> lista = dispDAO.listarPorEstado(filtro);
            modeloDisp.setRowCount(0);
            for(Dispositivo d : lista){
                modeloDisp.addRow(new Object[]{d.getId(), d.getNombre(), d.getIp(), d.getTipo(), d.isActivo()});
            }
        } catch (SQLException ex){ JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage()); }
    }
    private void limpiarDisp(){ txtNombre.setText(""); txtIP.setText(""); txtTipo.setText(""); }

    // ----- Usuarios -----
    private void onCrearUsuario(){
        String u = txtNuevoUser.getText().trim();
        String p = new String(txtNuevoPass.getPassword());
        if(u.isEmpty() || p.isEmpty()){ JOptionPane.showMessageDialog(this, "Usuario y contraseña requeridos."); return; }
        try {
            userDAO.crear(u, p);
            txtNuevoUser.setText(""); txtNuevoPass.setText("");
            cargarUsuarios();
        } catch (SQLException ex){ JOptionPane.showMessageDialog(this, "Error al crear: " + ex.getMessage()); }
    }
    private void onCambiarPassword(){
        int row = tablaUsers.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this, "Selecciona un usuario."); return; }
        Integer id = (Integer) modeloUsers.getValueAt(row, 0);
        String newPass = JOptionPane.showInputDialog(this, "Nueva contraseña:");
        if(newPass == null || newPass.isEmpty()) return;
        try { userDAO.cambiarPassword(id, newPass); JOptionPane.showMessageDialog(this, "Contraseña cambiada."); }
        catch (SQLException ex){ JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }
    private void onToggleUsuario(boolean activar){
        int row = tablaUsers.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this, "Selecciona un usuario."); return; }
        Integer id = (Integer) modeloUsers.getValueAt(row, 0);
        try {
            if(activar) userDAO.reactivar(id); else userDAO.desactivar(id);
            cargarUsuarios();
        } catch (SQLException ex){ JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }
    private void cargarUsuarios(){
        try {
            List<Usuario> lista = userDAO.listar(chkUsuariosActivos.isSelected());
            modeloUsers.setRowCount(0);
            for(Usuario u : lista){
                modeloUsers.addRow(new Object[]{u.getId(), u.getUsername(), u.isActivo()});
            }
        } catch (SQLException ex){ JOptionPane.showMessageDialog(this, "Error al cargar: " + ex.getMessage()); }
    }

    // ----- Historial -----
    private void cargarHistorial(){
        try {
            boolean soloFallos = chkSoloFallos.isSelected();
            List<MonitoreoRegistro> lista = monDAO.listar(soloFallos, 200);
            modeloHist.setRowCount(0);
            for(MonitoreoRegistro m : lista){
                modeloHist.addRow(new Object[]{m.getId(), m.getDispositivoId(), m.getIp(), m.isExito(), m.getMensaje(), m.getTs()});
            }
        } catch (SQLException ex){
            JOptionPane.showMessageDialog(this, "Error al cargar historial: " + ex.getMessage());
        }
    }
}
