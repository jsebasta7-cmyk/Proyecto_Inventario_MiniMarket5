package interfaz;

import modelo.Producto;
import modelo.ProductoNoPerecedero;
import modelo.ProductoPerecedero;
import negocio.Inventario;
import negocio.Validaciones;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Interfaz de consola para operar el inventario del minimarket. */
public class Main {
    private static final Scanner SC = new Scanner(System.in);
    private static final Inventario INVENTARIO = new Inventario();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   SISTEMA DE INVENTARIO - MINIMARKET   ");
        System.out.println("========================================");
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            String opcion = SC.nextLine().trim();
            try {
                switch (opcion) {
                    case "1" -> registrarProducto();
                    case "2" -> listarProductos();
                    case "3" -> registrarVenta();
                    case "4" -> listarVencidos();
                    case "5" -> mostrarResumen();
                    case "0" -> continuar = false;
                    default -> System.out.println("Opcion no valida. Seleccione una opcion del menu.");
                }
            } catch (IllegalArgumentException | DateTimeParseException ex) {
                System.out.println("ERROR: " + ex.getMessage());
            }
            System.out.println();
        }
        System.out.println("Programa finalizado. Gracias por utilizar el sistema.");
    }

    private static void mostrarMenu() {
        System.out.println("\n1. Registrar producto");
        System.out.println("2. Listar inventario");
        System.out.println("3. Registrar venta");
        System.out.println("4. Consultar productos vencidos");
        System.out.println("5. Ver resumen del inventario");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opcion: ");
    }

    private static void registrarProducto() {
        System.out.println("\n--- REGISTRO DE PRODUCTO ---");
        System.out.print("Codigo: ");
        String codigo = SC.nextLine();
        System.out.print("Nombre: ");
        String nombre = SC.nextLine();
        System.out.print("Cantidad: ");
        int cantidad = Validaciones.parsearCantidad(SC.nextLine());
        System.out.print("Precio unitario: ");
        BigDecimal precio = Validaciones.parsearPrecio(SC.nextLine());
        System.out.print("Tipo (1 = perecedero, 2 = no perecedero): ");
        String tipo = SC.nextLine().trim();

        Producto producto;
        if ("1".equals(tipo)) {
            System.out.print("Fecha de vencimiento (AAAA-MM-DD): ");
            LocalDate fecha = LocalDate.parse(SC.nextLine().trim());
            producto = new ProductoPerecedero(codigo, nombre, cantidad, precio, fecha);
        } else if ("2".equals(tipo)) {
            System.out.print("Ubicacion de almacenamiento: ");
            String ubicacion = SC.nextLine();
            producto = new ProductoNoPerecedero(codigo, nombre, cantidad, precio, ubicacion);
        } else {
            throw new IllegalArgumentException("Tipo de producto no valido.");
        }
        INVENTARIO.registrarProducto(producto);
        System.out.println("Producto registrado correctamente: " + producto.getDescripcion());
    }

    private static void listarProductos() {
        System.out.println("\n--- INVENTARIO ACTUAL ---");
        if (INVENTARIO.listarProductos().isEmpty()) {
            System.out.println("No existen productos registrados.");
            return;
        }
        for (Producto producto : INVENTARIO.listarProductos()) {
            // Llamada polimorfica: el detalle cambia segun el subtipo del producto.
            System.out.println(producto.getDescripcion());
        }
    }

    private static void registrarVenta() {
        System.out.println("\n--- REGISTRO DE VENTA ---");
        System.out.print("Codigo del producto: ");
        String codigo = SC.nextLine();
        System.out.print("Unidades vendidas: ");
        int cantidad = Validaciones.parsearCantidad(SC.nextLine());
        INVENTARIO.vender(codigo, cantidad);
        System.out.println("Venta registrada. Stock restante: " +
                INVENTARIO.buscarProducto(codigo).orElseThrow().getCantidad());
    }

    private static void listarVencidos() {
        System.out.println("\n--- PRODUCTOS VENCIDOS ---");
        var vencidos = INVENTARIO.listarProductosVencidos(LocalDate.now());
        if (vencidos.isEmpty()) {
            System.out.println("No se encontraron productos vencidos a la fecha " + LocalDate.now() + ".");
            return;
        }
        vencidos.forEach(p -> System.out.println(p.getDescripcion()));
    }

    private static void mostrarResumen() {
        System.out.println("\n--- RESUMEN DEL INVENTARIO ---");
        System.out.println("Productos registrados: " + INVENTARIO.listarProductos().size());
        System.out.println("Unidades en stock: " + INVENTARIO.getUnidadesTotales() +
                " / " + INVENTARIO.getCapacidadMaximaUnidades());
        System.out.println("Valor del inventario: $" + INVENTARIO.getValorTotal().toPlainString());
        System.out.println("Presupuesto disponible: $" + INVENTARIO.getPresupuestoDisponible().toPlainString());
        System.out.println("Espacio disponible: " + INVENTARIO.getUnidadesDisponibles() + " unidades");
    }
}
