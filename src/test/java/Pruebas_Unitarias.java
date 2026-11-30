import Excepciones.BibliotecaException;
import Excepciones.RegistroDuplicadoException;
import Materiales.Libro;
import Servicios.Biblioteca;
import Servicios.DetallePrestamo;
import Usuarios.Estudiante;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;

public class Pruebas_Unitarias{
    @Test
    void calcularMulta_aplicaTarifaPorDiaSoloSiHayRetraso() throws Exception {
        Libro libro = new Libro("L-01", "Java", "Autor", 2020, 2, "978-1", 300);
        assertEquals(30.0, libro.calcularMulta(3));   // 3 días * $10 = 30
        assertEquals(0.0, libro.calcularMulta(0));
        assertEquals(0.0, libro.calcularMulta(-2));
    }

    @Test
    void calcularMultaItem_multiplicaTarifaPorCantidad() throws Exception {
        Libro libro = new Libro("L-01", "Java", "Autor", 2020, 5, "978-1", 300);
        DetallePrestamo d = new DetallePrestamo(libro, 2, LocalDate.of(2026, 1, 8));
        assertEquals(40.0, d.calcularMultaItem(2));   // 2 días * $10 * 2 ejemplares = 40
        assertEquals(0.0, d.calcularMultaItem(0));
    }

    @Test
    void registrarMaterial_rechazaIdDuplicadoIgnorandoMayusculas() throws Exception {
        Biblioteca b = new Biblioteca("Central");
        b.registrarMaterial(new Libro("L-01", "Java", "Autor", 2020, 1, "978-1", 300));
        assertEquals(1, b.getCatalogo().size()); //1 libro registrado

        Libro repetido = new Libro("l-01", "Otro", "Otro", 2021, 1, "978-2", 100);
        assertThrows(RegistroDuplicadoException.class, () -> b.registrarMaterial(repetido));
        assertEquals(1, b.getCatalogo().size());
    }

    @Test
    void adeudoMultas_acumulaValidaYSeLiquida() throws Exception {
        Estudiante e = new Estudiante("U-01", "Ana", "ana@mail.com", "A001", "Sistemas");
        assertFalse(e.tieneAdeudos());

        e.agregarAdeudoMultas(25.5);
        assertTrue(e.tieneAdeudos());
        assertEquals(25.5, e.getAdeudoMultas());
        assertThrows(BibliotecaException.class, () -> e.agregarAdeudoMultas(-1));

        e.liquidarAdeudo();
        assertFalse(e.tieneAdeudos());
    }
}
