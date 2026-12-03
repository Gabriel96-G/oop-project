package bl.entities;

import utils.SeguridadContrasenia;

public abstract class Cuenta {
    private int id;
    // ATRIBUTOS
    private String correoElectronico;
    private String nombreUsuario;
    private String contrasenia;

    // CONSTRUCTOR
    protected Cuenta(String correo, String usuario, String clave) {
        setCorreoElectronico(correo);
        setNombreUsuario(usuario);
        setContrasenia(clave);
    }

    // MÉTODOS
    protected static String requerido(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty())
            throw new IllegalArgumentException("Debe indicar " + campo);
        return valor.trim();
    }

    public static void validarContrasenia(String clave, String confirmacion) {
        if (clave == null || clave.length() < 8 || clave.length() > 12)
            throw new IllegalArgumentException("La contraseña debe tener entre 8 y 12 caracteres");
        boolean may = false, min = false, num = false, especial = false;
        for (char c : clave.toCharArray()) {
            if (Character.isWhitespace(c))
                throw new IllegalArgumentException("La contraseña no admite espacios");
            may |= Character.isUpperCase(c);
            min |= Character.isLowerCase(c);
            num |= Character.isDigit(c);
            especial |= !Character.isLetterOrDigit(c);
        }
        if (!may || !min || !num || !especial)
            throw new IllegalArgumentException("Incluya mayúscula, minúscula, número y carácter especial");
        if (!clave.equals(confirmacion))
            throw new IllegalArgumentException("Las contraseñas no coinciden");
    }

    public boolean autenticar(String usuario, String clave) {
        return nombreUsuario.equalsIgnoreCase(usuario == null ? "" : usuario)
                && SeguridadContrasenia.verificar(clave, contrasenia);
    }

    public abstract String getRol();

    // GETTERS Y SETTERS
    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        String correo = requerido(correoElectronico, "correo");
        if (!correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Correo inválido");
        this.correoElectronico = correo;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = requerido(nombreUsuario, "usuario");
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public void setContrasenia(String contrasenia) {
        validarContrasenia(contrasenia, contrasenia);
        this.contrasenia = SeguridadContrasenia.generarHash(contrasenia);
    }

    // MÉTODOS
    public String prepararCambioContrasenia(String actual, String nueva, String confirmacion) {
        if (!SeguridadContrasenia.verificar(actual, contrasenia)) {
            throw new IllegalArgumentException("La contrasena actual es incorrecta");
        }
        validarContrasenia(nueva, confirmacion);
        if (SeguridadContrasenia.verificar(nueva, contrasenia)) {
            throw new IllegalArgumentException("La nueva contrasena debe ser diferente");
        }
        return SeguridadContrasenia.generarHash(nueva);
    }

    public String cambiarContrasenia(String actual, String nueva, String confirmacion) {
        contrasenia = prepararCambioContrasenia(actual, nueva, confirmacion);
        return "La contrasena se cambio correctamente";
    }

    protected Cuenta(int id, String correo, String usuario, String hash) {
        if (id <= 0 || hash == null || !hash.startsWith("pbkdf2$")) {
            throw new IllegalArgumentException("Cuenta persistida invalida");
        }
        this.id = id;
        this.correoElectronico = correo;
        this.nombreUsuario = usuario;
        this.contrasenia = hash;
    }

    public int getId() { return id; }

    public void asignarId(int id) {
        if (this.id != 0 || id <= 0) throw new IllegalStateException("ID de cuenta invalido");
        this.id = id;
    }

    public void actualizarHash(String hash) {
        if (hash == null || !hash.startsWith("pbkdf2$")) throw new IllegalArgumentException("Hash invalido");
        contrasenia = hash;
    }
}
