package negocio;

import modelo.Producto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Administra las reglas del inventario: presupuesto, capacidad y movimientos. */
public class Inventario {
    private final List<Producto> productos = new ArrayList<>();
    private final int capacidadMaximaUnidades;
    private final BigDecimal presupuestoMaximo;

    public Inventario() {
        this(100, new BigDecimal("500.00"));
    }

    public Inventario(int capacidadMaximaUnidades, BigDecimal presupuestoMaximo) {
        if (capacidadMaximaUnidades <= 0) {
            throw new IllegalArgumentException("La capacidad maxima debe ser mayor que cero.");
        }
        if (presupuestoMaximo == null || presupuestoMaximo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El presupuesto debe ser mayor que cero.");
        }
        this.capacidadMaximaUnidades = capacidadMaximaUnidades;
        this.presupuestoMaximo = presupuestoMaximo;
    }

    public void registrarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        if (buscarProducto(producto.getCodigo()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un producto con ese codigo.");
        }
        if (getUnidadesTotales() + producto.getCantidad() > capacidadMaximaUnidades) {
            throw new IllegalArgumentException("Capacidad excedida. Maximo permitido: " + capacidadMaximaUnidades + " unidades.");
        }
        BigDecimal nuevoValor = getValorTotal().add(producto.getValorTotal());
        if (nuevoValor.compareTo(presupuestoMaximo) > 0) {
            throw new IllegalArgumentException("Presupuesto excedido. Limite: $" + presupuestoMaximo.toPlainString() + ".");
        }
        productos.add(producto);
    }

    public Optional<Producto> buscarProducto(String codigo) {
        if (codigo == null) return Optional.empty();
        return productos.stream()
                .filter(p -> p.getCodigo().equalsIgnoreCase(codigo.trim()))
                .findFirst();
    }

    public void vender(String codigo, int unidades) {
        Producto producto = buscarProducto(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No existe un producto con ese codigo."));
        producto.reducirStock(unidades);
    }

    public List<Producto> listarProductos() {
        return Collections.unmodifiableList(productos);
    }

    public List<Producto> listarProductosVencidos(LocalDate fechaReferencia) {
        if (fechaReferencia == null) {
            throw new IllegalArgumentException("La fecha de referencia no puede ser nula.");
        }
        return productos.stream()
                .filter(p -> p.estaVencido(fechaReferencia))
                .collect(Collectors.toList());
    }

    public int getUnidadesTotales() {
        return productos.stream().mapToInt(Producto::getCantidad).sum();
    }

    public BigDecimal getValorTotal() {
        return productos.stream()
                .map(Producto::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getCapacidadMaximaUnidades() { return capacidadMaximaUnidades; }
    public BigDecimal getPresupuestoMaximo() { return presupuestoMaximo; }
    public int getUnidadesDisponibles() { return capacidadMaximaUnidades - getUnidadesTotales(); }
    public BigDecimal getPresupuestoDisponible() { return presupuestoMaximo.subtract(getValorTotal()); }
}
