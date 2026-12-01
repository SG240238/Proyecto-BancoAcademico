import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class FormularioLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIngresar;

    public FormularioLogin() {

        setTitle("Banco Académico - Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblUsuario = new JLabel("Usuario:");
        JLabel lblPassword = new JLabel("Contraseña:");

        txtUsuario = new JTextField(15);
        txtPassword = new JPasswordField(15);

        btnIngresar = new JButton("Ingresar");

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(lblUsuario, gbc);

        gbc.gridx = 1;
        panel.add(txtUsuario, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(lblPassword, gbc);

        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(btnIngresar, gbc);

        add(panel);

        btnIngresar.addActionListener((ActionEvent e) -> iniciarSesion());
    }

    private void iniciarSesion() {

        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (usuario.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese usuario y contraseña.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        UsuarioDAO dao = new UsuarioDAO();
        Usuario usuarioEncontrado = dao.autenticar(usuario, password);

        if (usuarioEncontrado != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Bienvenido " + usuarioEncontrado.getUsuario()
                            + "\nRol: " + usuarioEncontrado.getRol(),
                    "Login exitoso",
                    JOptionPane.INFORMATION_MESSAGE);

            abrirMenu(usuarioEncontrado);

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Usuario o contraseña incorrectos.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirMenu(Usuario usuario) {

        MenuPrincipal menu = new MenuPrincipal(usuario);
        menu.setVisible(true);

        this.dispose();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new FormularioLogin().setVisible(true);
        });
    }
}