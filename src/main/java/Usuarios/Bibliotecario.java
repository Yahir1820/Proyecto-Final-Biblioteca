package Usuarios;

import Excepciones.BibliotecaException;

/**
 * Representa al personal administrativo encargado de operar el sistema y autorizar préstamos.
 */
public class Bibliotecario extends Usuario{
    private String numeroEmpleado;
    private String turno;

    /**
     * Constructor para registrar un bibliotecario.
     *
     * @param idUsuario      Identificador único en el sistema.
     * @param nombre         Nombre completo del bibliotecario.
     * @param correo         Correo electrónico laboral.
     * @param numeroEmpleado Número de empleado institucional.
     * @param turno          Turno asignado (Matutino, Vespertino, Mixto).
     */
    public Bibliotecario(String idUsuario, String nombre, String correo, String numeroEmpleado, String turno)
            throws BibliotecaException {
        super(idUsuario, nombre, correo);
        setNumeroEmpleado(numeroEmpleado);
        setTurno(turno);
    }

    // implementación específica del método polimórfico
    @Override
    public String getRol() {
        return "Bibliotecario";
    }

    public String getNumeroEmpleado(){
        return numeroEmpleado;
    }

    public void setNumeroEmpleado(String numeroEmpleado) throws BibliotecaException{
        if (numeroEmpleado == null || numeroEmpleado.isBlank() || turno == null || turno.isBlank()) {
            throw new BibliotecaException("Número de empleado y turno son obligatorios.");
        }
        this.numeroEmpleado = numeroEmpleado;
    }

    public String getTurno(){
        return turno;
    }

    public void setTurno(String turno) throws BibliotecaException {
        if (turno == null || turno.isBlank()) {
            throw new BibliotecaException("El turno es obligatorio.");
        }
        this.turno = turno.trim();
    }

    //muestra de información utilizando herencia
    @Override
    public String toString() {
        return super.toString() + String.format(" | No. Empleado: %s | Turno: %s", numeroEmpleado, turno);
    }
}
