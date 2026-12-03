package View;

import Model.Cita;
import Model.Cliente;
import Model.Tatuador;

import java.util.List;
import java.util.Scanner;

/**
 * VISTA: la ÚNICA clase que usa System.out y Scanner.
 * Muestra menús, pide datos al usuario y presenta resultados.
 * No contiene lógica de negocio ni habla con la API.
 */
public class ConsolaView {

    private final Scanner scanner = new Scanner(System.in);

    // ------------------------------ MENÚS ------------------------------

    /** @return opción elegida en el menú principal */
    public int mostrarMenuPrincipal() {
        System.out.println("\n===== ESTUDIO DE TATUAJES =====");
        System.out.println("1. Gestionar tatuadores");
        System.out.println("2. Gestionar clientes");
        System.out.println("3. Gestionar citas");
        System.out.println("4. Ver citas de un tatuador");
        System.out.println("5. Ver tatuadores por disponibilidad");
        System.out.println("0. Salir");
        return leerEntero("Elige una opción: ");
    }

    /**
     * @param entidad nombre de la entidad que se está gestionando
     * @return opción elegida en el submenú CRUD
     */
    public int mostrarMenuCrud(String entidad) {
        System.out.println("\n--- Gestión de " + entidad + " ---");
        System.out.println("1. Listar");
        System.out.println("2. Buscar por id");
        System.out.println("3. Crear");
        System.out.println("4. Actualizar");
        System.out.println("5. Eliminar");
        System.out.println("0. Volver");
        return leerEntero("Elige una opción: ");
    }

    // --------------------------- FORMULARIOS ---------------------------

    /** @return un Tatuador con los datos escritos por el usuario (sin id) */
    public Tatuador pedirDatosTatuador() {
        String nombre = leerTexto("Nombre: ");
        String especialidad = leerTexto("Especialidad: ");
        double tarifa = leerDecimal("Tarifa por hora: ");
        boolean disponible = leerSiNo("¿Está disponible?");
        return new Tatuador(nombre, especialidad, tarifa, disponible);
    }

    /** @return un Cliente con los datos escritos por el usuario (sin id) */
    public Cliente pedirDatosCliente() {
        String nombre = leerTexto("Nombre: ");
        String telefono = leerTexto("Teléfono: ");
        String correo = leerTexto("Correo: ");
        boolean mayorEdad = leerSiNo("¿Es mayor de edad?");
        return new Cliente(nombre, telefono, correo, mayorEdad);
    }

    /** @return una Cita con los datos escritos por el usuario (sin id) */
    public Cita pedirDatosCita() {
        String fecha = leerTexto("Fecha (ej. 2026-12-05): ");
        String zona = leerTexto("Zona del cuerpo: ");
        int tamano = leerEntero("Tamaño en cm: ");
        String estado = leerTexto("Estado (reservada/completada/cancelada): ");
        int tatuadorId = leerEntero("Id del tatuador: ");
        int clienteId = leerEntero("Id del cliente: ");
        return new Cita(fecha, zona, tamano, estado, tatuadorId, clienteId);
    }

    // --------------------------- LECTURAS ---------------------------

    /**
     * Lee un texto; el usuario puede escribir cualquier cosa (la API valida).
     *
     * @param mensaje texto que se muestra al usuario
     * @return texto ingresado sin espacios en los extremos
     */
    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    /**
     * Lee un entero; repite la pregunta hasta que el usuario escriba un número válido.
     *
     * @param mensaje texto que se muestra al usuario
     * @return número entero ingresado
     */
    public int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                mostrarError("Debes escribir un número entero.");
            }
        }
    }

    /**
     * Lee un decimal; acepta coma o punto. Repite hasta recibir un número válido.
     *
     * @param mensaje texto que se muestra al usuario
     * @return número decimal ingresado
     */
    public double leerDecimal(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje).replace(',', '.'));
            } catch (NumberFormatException e) {
                mostrarError("Debes escribir un número (ej. 85000 o 85.5).");
            }
        }
    }

    /**
     * Hace una pregunta de sí/no.
     *
     * @param pregunta pregunta a mostrar
     * @return true si responde s/si, false si responde n/no
     */
    public boolean leerSiNo(String pregunta) {
        while (true) {
            String r = leerTexto(pregunta + " (s/n): ").toLowerCase();
            if (r.equals("s") || r.equals("si") || r.equals("sí")) return true;
            if (r.equals("n") || r.equals("no")) return false;
            mostrarError("Responde con 's' o 'n'.");
        }
    }

    // --------------------------- SALIDAS ---------------------------

    /** @param mensaje texto informativo a mostrar */
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    /** @param mensaje texto de error a mostrar (sin stack trace) */
    public void mostrarError(String mensaje) {
        System.out.println("⚠ Error: " + mensaje);
    }

    /** @param elemento objeto a imprimir usando su toString() */
    public void mostrarElemento(Object elemento) {
        System.out.println(elemento);
    }

    /** @param elementos lista a imprimir; si está vacía avisa al usuario */
    public void mostrarLista(List<?> elementos) {
        if (elementos == null || elementos.isEmpty()) {
            System.out.println("(No hay registros)");
            return;
        }
        elementos.forEach(System.out::println);
    }
}
