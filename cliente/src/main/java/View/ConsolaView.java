package View;

import Model.Cita;
import Model.Cliente;
import Model.Tatuador;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Muestra menús, pide datos al usuario y presenta resultados.
 * Valida el FORMATO de lo que se escribe (nombre, teléfono, correo, fecha, hora) y vuelve a
 * pedir el dato si no cumple. No contiene lógica de negocio ni habla con la API (que valida de nuevo).
 */
public class ConsolaView {

    // Mismas expresiones regulares que usa la API. UNICODE_CHARACTER_CLASS hace que \s y \w
    // se comporten igual que en Python (ej. aceptar la ñ en un correo).
    private static final Pattern NOMBRE =
            Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern TELEFONO = Pattern.compile("^[0-9]{7,15}$");
    private static final Pattern CORREO =
            Pattern.compile("^[\\w\\.-]+@[\\w\\.-]+\\.\\w+$", Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern HORA = Pattern.compile("^([01][0-9]|2[0-3]):[0-5][0-9]$");

    private final Scanner scanner = new Scanner(System.in);

    /** @return opción elegida en el menú principal */
    public int mostrarMenuPrincipal() {
        System.out.println("\n===== ESTUDIO DE TATUAJES =====");
        System.out.println("1. Gestionar tatuadores");
        System.out.println("2. Gestionar clientes");
        System.out.println("3. Gestionar citas");
        System.out.println("4. Ver citas de un tatuador");
        System.out.println("5. Ver tatuadores disponibles (por fecha y hora)");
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

    /** @return opción elegida en el submenú de citas */
    public int mostrarMenuCitas() {
        System.out.println("\n--- Gestión de Citas ---");
        System.out.println("1. Agendar cita");
        System.out.println("2. Consultar / listar citas");
        System.out.println("3. Reagendar / modificar cita (fecha, hora, zona, tamaño)");
        System.out.println("4. Cancelar cita");
        System.out.println("0. Volver");
        return leerEntero("Elige una opción: ");
    }


    /** @return un Tatuador con los datos escritos por el usuario (sin id) */
    public Tatuador pedirDatosTatuador() {
        String nombre = leerNombre("Nombre: ");
        String especialidad = leerTexto("Especialidad: ");
        double tarifa = leerDecimal("Tarifa por hora: ");
        String telefono = leerTelefono("Teléfono (solo dígitos, 7 a 15): ");
        String correo = leerCorreo("Correo: ");
        return new Tatuador(nombre, especialidad, tarifa, telefono, correo);
    }

    /** @return un Cliente con los datos escritos por el usuario (sin id) */
    public Cliente pedirDatosCliente() {
        String nombre = leerNombre("Nombre: ");
        String telefono = leerTelefono("Teléfono (solo dígitos, 7 a 15): ");
        String correo = leerCorreo("Correo: ");
        boolean mayorEdad = leerSiNo("¿Es mayor de edad?");
        return new Cliente(nombre, telefono, correo, mayorEdad);
    }

    /**
     * Pide los datos que faltan para agendar una cita. La fecha, la hora y el tatuador ya se
     * eligieron antes (así solo se ofrecen tatuadores libres en ese horario).
     *
     * @param fecha      fecha elegida (AAAA-MM-DD)
     * @param hora       hora elegida HH:MM, o null si es de todo el día
     * @param tatuadorId tatuador elegido entre los disponibles
     * @param clienteId  cliente que agenda la cita
     * @return una Cita lista para enviar (sin id; el estado lo calcula la API)
     */
    public Cita pedirDatosCita(String fecha, String hora, int tatuadorId, int clienteId) {
        String zona = leerTexto("Zona del cuerpo: ");
        int tamano = leerEnteroPositivo("Tamaño en cm: ");
        return new Cita(fecha, hora, zona, tamano, tatuadorId, clienteId);
    }

    /**
     * Pide los cambios de una cita existente. Con Enter se conserva el valor actual.
     * El tatuador y el cliente no cambian.
     *
     * @param actual cita tal como está guardada
     * @return una Cita con los datos nuevos, lista para enviar con PUT
     */
    public Cita pedirCambiosCita(Cita actual) {
        mostrarMensaje("(Pulsa Enter para conservar el valor actual)");
        String fecha = leerFechaFuturaConservando("Fecha [" + actual.getFecha() + "]: ", actual.getFecha());
        String hora = leerHoraConservando(actual.getHora());
        String zona = leerTexto("Zona del cuerpo [" + actual.getZonaCuerpo() + "]: ");
        if (zona.isEmpty()) {
            zona = actual.getZonaCuerpo();
        }
        Integer tamano = leerEnteroPositivoOpcional("Tamaño en cm [" + actual.getTamanoCm() + "]: ");
        if (tamano == null) {
            tamano = actual.getTamanoCm();
        }
        return new Cita(fecha, hora, zona, tamano, actual.getTatuadorId(), actual.getClienteId());
    }

    /**
     * Muestra los tatuadores libres y pide elegir uno. Solo acepta ids de la lista.
     *
     * @param disponibles tatuadores sin cita en el horario elegido (no vacía)
     * @return id del tatuador elegido
     */
    public int elegirTatuador(List<Tatuador> disponibles) {
        mostrarMensaje("Tatuadores disponibles en ese horario:");
        mostrarLista(disponibles);
        while (true) {
            int id = leerEntero("Id del tatuador: ");
            if (disponibles.stream().anyMatch(t -> t.getId() != null && t.getId() == id)) {
                return id;
            }
            mostrarError("Elige uno de los tatuadores de la lista.");
        }
    }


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
     * Lee un nombre: solo letras (con tildes y ñ) y espacios. Repite hasta que sea válido.
     *
     * @param mensaje texto que se muestra al usuario
     * @return nombre válido
     */
    public String leerNombre(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.length() >= 2 && NOMBRE.matcher(texto).matches()) {
                return texto;
            }
            mostrarError("Solo letras (con tildes y ñ) y espacios, mínimo 2 caracteres. Sin números ni símbolos.");
        }
    }

    /**
     * Lee un teléfono: solo dígitos, entre 7 y 15. Repite hasta que sea válido.
     *
     * @param mensaje texto que se muestra al usuario
     * @return teléfono válido
     */
    public String leerTelefono(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (TELEFONO.matcher(texto).matches()) {
                return texto;
            }
            mostrarError("Solo dígitos, de 7 a 15, sin espacios ni símbolos.");
        }
    }

    /**
     * Lee un correo con formato texto@dominio.ext. Repite hasta que sea válido.
     *
     * @param mensaje texto que se muestra al usuario
     * @return correo válido
     */
    public String leerCorreo(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (CORREO.matcher(texto).matches()) {
                return texto;
            }
            mostrarError("Correo no válido. Ejemplo: nombre@dominio.com");
        }
    }

    /**
     * Lee una fecha AAAA-MM-DD que exista y no sea anterior a hoy. Repite hasta que sea válida.
     *
     * @param mensaje texto que se muestra al usuario
     * @return fecha válida en formato AAAA-MM-DD
     */
    public String leerFechaFutura(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (esFechaFutura(texto)) {
                return texto;
            }
        }
    }

    /**
     * Igual que {@link #leerFechaFutura(String)}, pero con Enter devuelve el valor actual.
     *
     * @param mensaje texto que se muestra al usuario
     * @param actual  valor que se conserva si el usuario solo pulsa Enter
     * @return la fecha escrita (validada) o el valor actual
     */
    private String leerFechaFuturaConservando(String mensaje, String actual) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty()) {
                return actual;
            }
            if (esFechaFutura(texto)) {
                return texto;
            }
        }
    }

    /** Valida fecha real en formato AAAA-MM-DD y no pasada; si falla, muestra el motivo. */
    private boolean esFechaFutura(String texto) {
        try {
            LocalDate fecha = LocalDate.parse(texto); // formato ISO estricto: AAAA-MM-DD
            if (fecha.isBefore(LocalDate.now())) {
                mostrarError("La fecha no puede ser anterior a hoy (" + LocalDate.now() + ").");
                return false;
            }
            return true;
        } catch (DateTimeParseException e) {
            mostrarError("Fecha no válida. Usa el formato AAAA-MM-DD (ej. 2026-12-05).");
            return false;
        }
    }

    /**
     * Lee una hora HH:MM. Si el usuario deja vacío o escribe N/A, la cita es de todo el día.
     *
     * @param mensaje texto que se muestra al usuario
     * @return la hora HH:MM, o null si es de todo el día
     */
    public String leerHoraOpcional(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty() || texto.equalsIgnoreCase("N/A")) {
                return null;
            }
            if (HORA.matcher(texto).matches()) {
                return texto;
            }
            mostrarError("Hora no válida. Usa HH:MM (ej. 14:30), o deja vacío / N/A para todo el día.");
        }
    }

    /**
     * Hora al reagendar: Enter conserva la actual, N/A pasa la cita a todo el día.
     *
     * @param actual hora actual (null si es de todo el día)
     * @return la hora nueva, la actual, o null si queda de todo el día
     */
    private String leerHoraConservando(String actual) {
        String visible = (actual == null) ? "Todo el día" : actual;
        while (true) {
            String texto = leerTexto("Hora HH:MM [" + visible + "] (N/A = todo el día): ");
            if (texto.isEmpty()) {
                return actual;
            }
            if (texto.equalsIgnoreCase("N/A")) {
                return null;
            }
            if (HORA.matcher(texto).matches()) {
                return texto;
            }
            mostrarError("Hora no válida. Usa HH:MM (ej. 14:30) o N/A.");
        }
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
     * Lee un entero mayor o igual a 1; repite hasta que sea válido.
     *
     * @param mensaje texto que se muestra al usuario
     * @return número entero positivo
     */
    public int leerEnteroPositivo(String mensaje) {
        while (true) {
            int numero = leerEntero(mensaje);
            if (numero >= 1) {
                return numero;
            }
            mostrarError("Debe ser un número mayor o igual a 1.");
        }
    }

    /**
     * Como {@link #leerEnteroPositivo(String)}, pero con Enter devuelve null (sin cambio).
     *
     * @param mensaje texto que se muestra al usuario
     * @return número positivo, o null si el usuario solo pulsó Enter
     */
    public Integer leerEnteroPositivoOpcional(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                int numero = Integer.parseInt(texto);
                if (numero >= 1) {
                    return numero;
                }
                mostrarError("Debe ser un número mayor o igual a 1.");
            } catch (NumberFormatException e) {
                mostrarError("Debes escribir un número entero.");
            }
        }
    }

    /**
     * Lee un entero opcional: con Enter devuelve null.
     *
     * @param mensaje texto que se muestra al usuario
     * @return el número, o null si el usuario solo pulsó Enter
     */
    public Integer leerEnteroOpcional(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                mostrarError("Debes escribir un número entero o pulsar Enter.");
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

    /** @param mensaje texto informativo a mostrar */
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    /** @param mensaje texto de error a mostrar (sin stack trace) */
    public void mostrarError(String mensaje) {
        System.out.println("Error: " + mensaje);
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
