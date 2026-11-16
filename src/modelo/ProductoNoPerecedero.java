package modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Producto que no requiere control de fecha de vencimiento. */
public class ProductoNoPerecedero extends Producto {
    private final String ubicacionAlmacenamiento;

    public ProductoNoPerecedero(String codigo, String nombre, int cantidad,
                                BigDecimal precioUnitario, String ubicacionAlmacenamiento) {
        super(codigo, nombre, cantidad, precioUnitario);
        if (ubicacionAlmacenamiento == null || ubicacionAlmacenamiento.isBlank()) {
            throw new IllegalArgumentException("La ubicacion de almacenamiento es obligatoria.");
        }
        this.ubicacionAlmacenamiento = ubicacionAlmacenamiento.trim();
    }

    public String getUbicacionAlmacenamiento() { return ubicacionAlmacenamiento; }

    @Override
    public boolean estaVencido(LocalDate fechaReferencia) {
        if (fechaReferencia == null) {
            throw new IllegalArgumentException("La fecha de referencia no puede ser nula.");
        }
        return false;
    }

    @Override
    public String getTipo() { return "No perecedero"; }

    @Override
    public String getDetalleAdicional() { return "ubicacion: " + ubicacionAlmacenamiento; }
}
