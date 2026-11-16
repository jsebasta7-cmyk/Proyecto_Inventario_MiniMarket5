package pruebas;

import modelo.ProductoNoPerecedero;
import modelo.ProductoPerecedero;
import negocio.Inventario;
import negocio.Validaciones;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Pruebas automaticas sin dependencias externas (ejecutable con Java). */
public class PruebasInventario {
    private static int aprobadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {
        String filtro = args.length > 0 ? args[0].toUpperCase() : "TODAS";
        ejecutar("CP1", filtro, PruebasInventario::cp1CantidadVacia);
        ejecutar("CP2", filtro, PruebasInventario::cp2RegistroValido);
        ejecutar("CP3", filtro, PruebasInventario::cp3LimitePresupuesto);
        ejecutar("CP4", filtro, PruebasInventario::cp4RegistrarVenta);
        ejecutar("CP5", filtro, PruebasInventario::cp5StockInsuficiente);
        ejecutar("CP6", filtro, PruebasInventario::cp6DetectarVencidos);
        ejecutar("CP7", filtro, PruebasInventario::cp7LimiteCapacidad);
        System.out.println("RESULTADO: " + aprobadas + " aprobadas, " + fallidas + " fallidas.");
        if (fallidas > 0) System.exit(1);
    }

    private static void ejecutar(String id, String filtro, Runnable prueba) {
        if (!"TODAS".equals(filtro) && !id.equals(filtro)) return;
        try {
            prueba.run();
            aprobadas++;
            System.out.println(id + " | APROBADA | " + descripcion(id));
        } catch (Throwable ex) {
            fallidas++;
            System.out.println(id + " | FALLIDA | " + descripcion(id) + " | " + ex.getMessage());
        }
    }

    private static String descripcion(String id) {
        return switch (id) {
            case "CP1" -> "rechaza cantidad vacia";
            case "CP2" -> "registra producto valido";
            case "CP3" -> "rechaza registro que supera presupuesto";
            case "CP4" -> "registra venta y actualiza stock";
            case "CP5" -> "rechaza venta con stock insuficiente";
            case "CP6" -> "identifica productos vencidos";
            case "CP7" -> "rechaza registro que supera capacidad";
            default -> "prueba";
        };
    }

    private static void cp1CantidadVacia() {
        boolean rechazado = false;
        try {
            // Caso de la consigna: producto Tornillo con cantidad sin ingresar.
            Validaciones.parsearCantidad("");
        } catch (IllegalArgumentException ex) {
            rechazado = ex.getMessage().contains("cantidad es obligatoria");
        }
        comprobar(rechazado, "Debio rechazarse la cantidad vacia con un mensaje claro.");
    }

    private static void cp2RegistroValido() {
        Inventario inventario = new Inventario();
        inventario.registrarProducto(new ProductoNoPerecedero(
                "A2", "Arroz", 10, new BigDecimal("1.20"), "Estante A"));
        comprobar(inventario.listarProductos().size() == 1, "No se registro el producto.");
        comprobar(inventario.getUnidadesTotales() == 10, "La cantidad registrada no coincide.");
    }

    private static void cp3LimitePresupuesto() {
        Inventario inventario = new Inventario();
        boolean rechazado = false;
        try {
            inventario.registrarProducto(new ProductoNoPerecedero(
                    "A3", "Producto costoso", 10, new BigDecimal("60.00"), "Estante B"));
        } catch (IllegalArgumentException ex) {
            rechazado = ex.getMessage().contains("Presupuesto excedido");
        }
        comprobar(rechazado, "Debio rechazarse el registro por presupuesto.");
    }

    private static void cp4RegistrarVenta() {
        Inventario inventario = new Inventario();
        inventario.registrarProducto(new ProductoNoPerecedero(
                "A4", "Agua", 10, new BigDecimal("0.75"), "Refrigerador"));
        inventario.vender("A4", 3);
        comprobar(inventario.buscarProducto("A4").orElseThrow().getCantidad() == 7,
                "El stock no se actualizo correctamente.");
    }

    private static void cp5StockInsuficiente() {
        Inventario inventario = new Inventario();
        inventario.registrarProducto(new ProductoNoPerecedero(
                "A5", "Galletas", 4, new BigDecimal("0.50"), "Estante C"));
        boolean rechazado = false;
        try {
            inventario.vender("A5", 8);
        } catch (IllegalArgumentException ex) {
            rechazado = ex.getMessage().contains("Stock insuficiente");
        }
        comprobar(rechazado, "Debio rechazarse la venta por falta de stock.");
        comprobar(inventario.buscarProducto("A5").orElseThrow().getCantidad() == 4,
                "El stock cambio pese a que la venta fue rechazada.");
    }

    private static void cp6DetectarVencidos() {
        Inventario inventario = new Inventario();
        inventario.registrarProducto(new ProductoPerecedero(
                "A6", "Leche", 5, new BigDecimal("1.00"), LocalDate.of(2026, 10, 30)));
        inventario.registrarProducto(new ProductoNoPerecedero(
                "A6B", "Arroz", 5, new BigDecimal("1.00"), "Estante A"));
        List<?> vencidos = inventario.listarProductosVencidos(LocalDate.of(2026, 11, 15));
        comprobar(vencidos.size() == 1, "La consulta debio identificar un producto vencido.");
    }

    private static void cp7LimiteCapacidad() {
        Inventario inventario = new Inventario(100, new BigDecimal("500.00"));
        boolean rechazado = false;
        try {
            inventario.registrarProducto(new ProductoNoPerecedero(
                    "A7", "Servilletas", 101, new BigDecimal("1.00"), "Estante D"));
        } catch (IllegalArgumentException ex) {
            rechazado = ex.getMessage().contains("Capacidad excedida");
        }
        comprobar(rechazado, "Debio rechazarse el registro por capacidad.");
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
}
