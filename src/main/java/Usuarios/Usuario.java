package Usuarios;

import Excepciones.BibliotecaException;

import java.util.regex.Pattern;

/**
 * Clase abstracta base que representa a cualquier persona registrada en el sistema bibliotecario.
 */
public abstract class Usuario {
    private static final Pattern CORREO_VALIDO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    protected String idUsuario;
    protected String nombre;
    protected String correo;
    protected boolean activo;

    /**
     * Constructor base para inicializar los datos generales de un usuario.
     * Todo usuario inicia con estado activo (true) para gestionar la baja lógica.
     *
     * @param idUsuario Identificador único del usuario.
     * @param nombre    Nombre completo del usuario.
     * @param correo    Correo electrónico institucional o personal.
     */
    public Usuario(String idUsuario, String nombre, String correo)
            throws BibliotecaException {
        setIdUsuario(idUsuario);
        setNombre(nombre);
        setCorreo(correo);
        this.activo = true;
    }

    /**
     * Método polimórfico que devuelve el rol específico del usuario dentro de la biblioteca.
     *
     * @return Nombre del rol (Bibliotecario, Estudiante o Docente).
     */
    // método abstracto que obliga a cada subclase a definir su propio comportamiento.
    public abstract String getRol();

    public String getIdUsuario(){
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) throws BibliotecaException {
        if (idUsuario == null || idUsuario.isBlank()) {
            throw new IllegalArgumentException("El identificador del usuario es obligatorio.");
        }
        this.idUsuario = idUsuario;
    }

    public String getNombre(){
        return nombre;
    }

    //validaciones de campos obligatorios
    public void setNombre(String nombre) throws BibliotecaException{
        if (nombre == null || nombre.isBlank()) {
            throw new BibliotecaException("El nombre no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo(){
        return correo;
    }

    //validaciones de campos obligatorios
    public void setCorreo(String correo) throws BibliotecaException{
        if (correo == null || !CORREO_VALIDO.matcher(correo.trim()).matches()) {
            throw new BibliotecaException("El correo electrónico no tiene un formato válido.");
        }
        this.correo = correo.trim();
    }

    public boolean isActivo(){
        return activo;
    }

    //métodos de comportamiento de estados (útil en préstamos)
    public void activar(){
        this.activo = true;
    }

    public void desactivar(){
        this.activo = false;
    }

    @Override
    public String toString() {
        String estado = activo ? "Activo" : "Inactivo";
        return String.format("[%s] ID: %s | Nombre: %s | Correo: %s | Estado: %s",
                getRol(), idUsuario, nombre, correo, estado);
    }
}
