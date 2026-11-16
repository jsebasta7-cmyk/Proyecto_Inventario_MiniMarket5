package negocio;

import java.math.BigDecimal;

/** Valida entradas numericas capturadas desde la interfaz de consola. */
public final class Validaciones {
    private Validaciones() { }

    public static int parsearCantidad(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("La cantidad es obligatoria.");
        }
        final int cantidad;
        try {
            cantidad = Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("La cantidad debe ser un numero entero.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        return cantidad;
    }

    public static BigDecimal parsearPrecio(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El precio unitario es obligatorio.");
        }
        final BigDecimal precio;
        try {
            precio = new BigDecimal(valor.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El precio unitario debe ser un numero valido.");
        }
        if (precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        return precio;
    }
}
