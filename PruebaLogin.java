public class PruebaLogin {

    public static void main(String[] args) {

        UsuarioDAO dao = new UsuarioDAO();

        Usuario usuario = dao.autenticar("admin", "1234");

        if (usuario != null) {
            System.out.println("LOGIN CORRECTO");
            System.out.println("Usuario: " + usuario.getUsuario());
            System.out.println("Rol: " + usuario.getRol());
            System.out.println("Estado: " + usuario.getEstado());
        } else {
            System.out.println("LOGIN INCORRECTO");
        }
    }
}