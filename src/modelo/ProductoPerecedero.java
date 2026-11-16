package modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Producto que tiene una fecha de vencimiento obligatoria. */
public class ProductoPerecedero extends Producto {
    private final LocalDate fechaVencimiento;

    public ProductoPerecedero(String codigo, String nombre, int cantidad,
                              BigDecimal precioUnitario, LocalDate fechaVencimiento) {
        super(codigo, nombre, cantidad, precioUnitario);
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria para productos perecederos.");
        }
        this.fechaVencimiento = fechaVencimiento;
    }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }

    @Override
    public boolean estaVencido(LocalDate fechaReferencia) {
        if (fechaReferencia == null) {
            throw new IllegalArgumentException("La fecha de referencia no puede ser nula.");
        }
        return fechaReferencia.isAfter(fechaVencimiento);
    }

    @Override
    public String getTipo() { return "Perecedero"; }

    @Override
    public String getDetalleAdicional() { return "vence: " + fechaVencimiento; }
}
