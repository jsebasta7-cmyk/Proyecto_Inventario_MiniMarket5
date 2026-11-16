package modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Clase base abstracta para todos los productos del inventario. */
public abstract class Producto {
    private final String codigo;
    private final String nombre;
    private int cantidad;
    private final BigDecimal precioUnitario;

    protected Producto(String codigo, String nombre, int cantidad, BigDecimal precioUnitario) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El codigo es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario.setScale(2, RoundingMode.HALF_UP);
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }

    public BigDecimal getValorTotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }

    public void reducirStock(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("La cantidad a vender debe ser mayor que cero.");
        }
        if (unidades > cantidad) {
            throw new IllegalArgumentException("Stock insuficiente. Disponible: " + cantidad + ".");
        }
        cantidad -= unidades;
    }

    public void aumentarStock(int unidades) {
        if (unidades <= 0) {
            throw new IllegalArgumentException("La cantidad a ingresar debe ser mayor que cero.");
        }
        cantidad += unidades;
    }

    /** Cada subclase determina su propio comportamiento frente a la caducidad. */
    public abstract boolean estaVencido(LocalDate fechaReferencia);

    public abstract String getTipo();

    /** Metodo polimorfico: cada subtipo agrega sus datos particulares. */
    public abstract String getDetalleAdicional();

    public String getDescripcion() {
        return String.format("[%s] %s | tipo: %s | stock: %d | precio: $%s | valor: $%s | %s",
                codigo, nombre, getTipo(), cantidad,
                precioUnitario.toPlainString(), getValorTotal().toPlainString(), getDetalleAdicional());
    }
}
