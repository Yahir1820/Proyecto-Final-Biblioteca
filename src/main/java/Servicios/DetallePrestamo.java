package Servicios;

import Excepciones.BibliotecaException;
import Materiales.MaterialBibliografico;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Representa una línea de detalle dentro de un préstamo bibliotecario.
 * Forma parte de una relación de composición con la clase "Prestamo".
 */
public class DetallePrestamo {
    protected MaterialBibliografico material;
    protected int cantidad;
    protected final LocalDate fechaDevolucionEsperada;
    protected double subtotalMulta;

    /**
     * Construye un detalle de préstamo asociando un material y la cantidad de ejemplares.
     *
     * @param material Material bibliográfico solicitado.
     * @param cantidad Cantidad de ejemplares de este material.
     */
    public DetallePrestamo(MaterialBibliografico material, int cantidad, LocalDate fechaDevolucionEsperada)
            throws BibliotecaException {
        if (fechaDevolucionEsperada == null) {
            throw new BibliotecaException("La fecha límite del detalle es obligatoria.");
        }
        setMaterial(material);
        setCantidad(cantidad);
        this.fechaDevolucionEsperada = fechaDevolucionEsperada;
        this.subtotalMulta = 0.0;
    }

    /**
     * Aumenta la cantidad de esta misma línea después de validar inventario y límite.
     *
     * @param cantidadAdicional Cantidad adicional de ejemplares.
     */
    public void agregarCantidad(int cantidadAdicional) {
        if (cantidadAdicional <= 0) {
            throw new IllegalArgumentException("La cantidad adicional debe ser mayor a cero.");
        }
        this.cantidad = Math.addExact(this.cantidad, cantidadAdicional);
    }

    /**
     * Calcula la multa de este material usando su fecha límite individual.
     *
     * @param fechaEntrega Fecha en la que fue entregado el material.
     * @return Subtotal de la multa.
     */
    public double calcularMultaHasta(LocalDate fechaEntrega) {
        if (fechaEntrega == null || !fechaEntrega.isAfter(fechaDevolucionEsperada)) {
            subtotalMulta = 0.0;
            return subtotalMulta;
        }
        long diasRetraso = ChronoUnit.DAYS.between(fechaDevolucionEsperada, fechaEntrega);
        subtotalMulta = material.calcularMulta(Math.toIntExact(diasRetraso)) * cantidad;
        return subtotalMulta;
    }

    /**
     * Calcula la multa correspondiente a este ítem invocando polimórficamente
     * la tarifa diaria definida por cada subclase de MaterialBibliografico (RN-05).
     *
     * @param diasRetraso Días naturales de atraso en la devolución.
     * @return Monto total de multa para este detalle.
     */
    // POLIMORFISMO: Se llama a calcularMulta() sobre la referencia base "MaterialBibliografico",
    // ejecutando la tarifa específica de Libro ($10), Tesis ($15) o Revista ($5) en tiempo de ejecución.
    public double calcularMultaItem(int diasRetraso) {
        if (diasRetraso <= 0) {
            this.subtotalMulta = 0.0;
        } else {
            this.subtotalMulta = material.calcularMulta(diasRetraso) * cantidad;
        }
        return this.subtotalMulta;
    }

    public MaterialBibliografico getMaterial() {
        return material;
    }

    public void setMaterial(MaterialBibliografico material) throws BibliotecaException {
        if (material == null) {
            throw new BibliotecaException("El material del detalle no puede ser nulo.");
        }
        this.material = material;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) throws BibliotecaException {
        if (cantidad <= 0) {
            throw new BibliotecaException("La cantidad del detalle debe ser mayor a cero.");
        }
        this.cantidad = cantidad;
    }

    public LocalDate getFechaDevolucionEsperada() {
        return fechaDevolucionEsperada;
    }

    public double getSubtotalMulta() {
        return subtotalMulta;
    }

    @Override
    public String toString() {
        return String.format("  - [%s] %s | Cant: %d | Fecha límite: %s | Multa ítem: $%.2f MXN",
                material.getIdMaterial(), material.getTitulo(), cantidad, fechaDevolucionEsperada, subtotalMulta);
    }
}