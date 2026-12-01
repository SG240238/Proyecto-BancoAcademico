import javax.swing.*;
import java.awt.*;

public class MenuPrincipal extends JFrame {

    private Usuario usuario;

    public MenuPrincipal(Usuario usuario) {
        this.usuario = usuario;

        setTitle("Banco Académico - " + usuario.getRol());
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel bienvenida = new JLabel(
                "Bienvenido, " + usuario.getUsuario(),
                SwingConstants.CENTER);

        bienvenida.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel rol = new JLabel(
                "Rol: " + usuario.getRol(),
                SwingConstants.CENTER);

        rol.setFont(new Font("Arial", Font.PLAIN, 18));

        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.add(bienvenida);
        panel.add(rol);

        add(panel);
    }
}