package laboratoriohalconvirtual;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;

/**
 * Clase principal: muestra el menu, captura y valida lo que escribe el usuario despues pasa los datos revisados al Inventario.
 *
 * @author carlo
 */
public class LaboratorioHalconVirtual {

    private static Scanner sc = new Scanner(System.in);
    private static Inventario inventario = new Inventario();
    private static ArchivoDatos archivo = new ArchivoDatos("laboratorio_datos.txt");
    private static VentanaInventario ventana;   // se crea hasta que se pide mostrar el inventario

    public static void main(String[] args) {
        boolean salir = false;

        System.out.println("Bienvenido a Laboratorio Halcon Virtual");
        // Al iniciar se intenta recuperar lo que se guardo la vez anterior
        if (!opcionCargarDatos()) {
            System.out.println("Se cargan los datos de ejemplo para comenzar.");
            cargarDatosDeEjemplo();
        }

        while (!salir) {
            mostrarMenu();
            String opcion = sc.nextLine().trim();

            // Con 11 opciones el switch se lee mucho mejor que una cadena de if-else
            switch (opcion) {
                case "1":
                    opcionRegistrarRecurso();
                    break;
                case "2":
                    opcionMostrarInventario();
                    break;
                case "3":
                    opcionConsultarPorId();
                    break;
                case "4":
                    opcionActualizarRecurso();
                    break;
                case "5":
                    opcionRegistrarUsuario();
                    break;
                case "6":
                    opcionRegistrarPrestamo();
                    break;
                case "7":
                    opcionRegistrarDevolucion();
                    break;
                case "8":
                    opcionActualizarContacto();
                    break;
                case "9":
                    opcionGuardarDatos();
                    break;
                case "10":
                    opcionCargarDatos();
                    break;
                case "0":
                    opcionSalir();
                    salir = true;
                    break;
                default:
                    System.out.println("Opcion invalida, intente de nuevo.");
            }
        }
        sc.close();
    }

    private static void mostrarMenu() {
        System.out.println("\n--- MENU PRINCIPAL ---");
        System.out.println("1. Registrar recurso");
        System.out.println("2. Mostrar inventario");
        System.out.println("3. Consultar por ID (recurso, usuario o prestamo)");
        System.out.println("4. Actualizar recurso");
        System.out.println("5. Registrar usuario");
        System.out.println("6. Registrar prestamo");
        System.out.println("7. Registrar devolucion");
        System.out.println("8. Actualizar contacto de usuario");
        System.out.println("9. Guardar datos");
        System.out.println("10. Cargar datos");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opcion: ");
    }

    // Datos de ejemplo. Solo se usan la primera vez, cuando todavia no existe el archivo
    private static void cargarDatosDeEjemplo() {
        inventario.registrarRecurso(new Recurso("REC_01", "Bascula", "Medicion", 5, "Nuevo"));
        inventario.registrarRecurso(new Recurso("REC_02", "Microscopio", "Herramientas", 3, "Usado"));
        inventario.registrarRecurso(new Recurso("REC_03", "Batas", 10));   // usa el constructor corto

        inventario.registrarUsuario(new Estudiante("USR_01", "Carlos Aldrete", "Carlos2323@gmail.com", "3312345678"));
        inventario.registrarUsuario(new Docente("USR_02", "Luis Sanchez", "luisSanch@gmail.com", "3387654321"));
        inventario.registrarUsuario(new Asistente("USR_03", "Rogelio Martinez", "R0g3rM@gmail.com", "3311122233"));
    }

    private static void opcionRegistrarRecurso() {
        System.out.println("\n--- REGISTRO DE UN RECURSO NUEVO ---");
        System.out.print("ID del recurso (ej. REC_04): ");
        String id = sc.nextLine().trim();
        System.out.print("Nombre del recurso: ");
        String nombre = sc.nextLine().trim();
        System.out.print("Categoria (Opcional): ");
        String categoria = sc.nextLine().trim();
        System.out.print("Cantidad disponible: ");
        int cantidad = convertirEntero(sc.nextLine().trim());

        
        boolean hayError = !validarDatosBasicos(id, nombre);
        if (cantidad <= 0) {
            System.out.println(" Error: la cantidad debe ser un numero mayor a 0 (sin letras).");
            hayError = true;
        }
        if (hayError) {
            return;
        }

        // Si no hay categoria uso el constructor corto, si la hay se pide el estado.
        // El constructor tambien valida. Si algo se escapa, la excepcion se atrapa aqui y el menu sigue
        try {
            Recurso nuevo;
            if (categoria.isEmpty()) {
                nuevo = new Recurso(id, nombre, cantidad);
            } else {
                String estado = seleccionarEstado();
                nuevo = new Recurso(id, nombre, categoria, cantidad, estado);
            }

            if (inventario.registrarRecurso(nuevo)) {
                System.out.println("El recurso '" + nombre + "' se registro correctamente.");
            } else {
                System.out.println(" Error: ya existe un recurso con el ID " + id + ".");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(" Error: " + e.getMessage());
        }
    }

    // La ventana se crea una sola vez, despues solo se actualiza y se vuelve a mostrar
    private static void opcionMostrarInventario() {
        if (ventana == null) {
            ventana = new VentanaInventario(inventario);
        }
        ventana.actualizarTabla();
        ventana.setVisible(true);
        System.out.println("Se abrio la ventana del inventario con " + inventario.getTodos().size() + " registros.");
    }

    private static void opcionGuardarDatos() {
        try {
            int total = archivo.guardar(inventario);
            System.out.println("Se guardaron " + total + " registros en " + archivo.getRutaArchivo() + ".");
        } catch (IOException e) {
            System.out.println(" Error: no se pudo guardar el archivo (" + e.getMessage() + ").");
        }
    }

    // Regresa true si se pudo leer. Al iniciar decide si hacen falta los datos de ejemplo.
    // FileNotFoundException va antes que IOException porque es un caso particular de ella
    private static boolean opcionCargarDatos() {
        try {
            int total = archivo.cargar(inventario);
            System.out.println("Se cargaron " + total + " registros desde " + archivo.getRutaArchivo() + ".");
            if (archivo.getLineasDanadas() > 0) {
                System.out.println(" Aviso: se omitieron " + archivo.getLineasDanadas() + " lineas danadas del archivo.");
            }
            return true;
        } catch (FileNotFoundException e) {
            System.out.println(" Aviso: no se encontro el archivo " + archivo.getRutaArchivo() + ". No se cargo informacion.");
        } catch (IOException e) {
            System.out.println(" Error: no se pudo leer el archivo (" + e.getMessage() + ").");
        }
        return false;
    }

    // Se pregunta antes de salir para no perder lo registrado
    private static void opcionSalir() {
        System.out.print("Desea guardar los cambios antes de salir? (s/n): ");
        String respuesta = sc.nextLine().trim();
        if (respuesta.equalsIgnoreCase("s")) {
            opcionGuardarDatos();
        }
        if (ventana != null) {
            ventana.dispose();   // cierra la ventana si quedo abierta
        }
        System.out.println("Finalizando... Hasta luego :)");
    }

    // Una sola opcion consulta cualquier registro. No importa si es recurso, usuario o prestamo, todos son Consultable y cada uno sabe mostrar su propio detalle
    private static void opcionConsultarPorId() {
        System.out.print("\nIngrese el ID (ej. REC_01, USR_01 o PRE_1): ");
        String id = sc.nextLine().trim();
        Consultable encontrado = inventario.buscarPorId(id);
        if (encontrado == null) {
            System.out.println(" No existe ningun registro con ese ID.");
            return;
        }
        System.out.println(encontrado.obtenerDetalle());
    }

    private static void opcionActualizarRecurso() {
        System.out.print("\nIngrese el ID del recurso a actualizar: ");
        String id = sc.nextLine().trim();
        if (inventario.buscarRecurso(id) == null) {
            System.out.println(" No existe un recurso con ese ID.");
            return;
        }
        System.out.println("1. Actualizar cantidad");
        System.out.println("2. Actualizar estado fisico");
        System.out.print("Seleccione una opcion: ");
        String opcion = sc.nextLine().trim();

        if (opcion.equals("1")) {
            System.out.print("Nueva cantidad: ");
            int cantidad = convertirEntero(sc.nextLine().trim());
            if (inventario.actualizarCantidad(id, cantidad)) {
                System.out.println("Cantidad actualizada.");
            } else {
                System.out.println(" Error: la cantidad debe ser un numero mayor a 0.");
            }
        } else if (opcion.equals("2")) {
            if (inventario.actualizarEstado(id, seleccionarEstado())) {
                System.out.println("Estado actualizado.");
            }
        } else {
            System.out.println(" Opcion invalida.");
        }
    }

    private static void opcionRegistrarUsuario() {
        System.out.println("\n--- REGISTRO DE UN USUARIO NUEVO ---");
        System.out.print("ID del usuario (ej. USR_04): ");
        String id = sc.nextLine().trim();
        System.out.print("Nombre completo: ");
        String nombre = sc.nextLine().trim();
        System.out.print("Correo: ");
        String correo = sc.nextLine().trim();
        System.out.print("Celular (10 digitos): ");
        String celular = sc.nextLine().trim();

        boolean hayError = !validarDatosBasicos(id, nombre);
        if (!Usuario.esCorreoValido(correo)) {
            System.out.println(" Error: el correo debe contener '@'.");
            hayError = true;
        }
        if (!Usuario.esCelularValido(celular)) {
            System.out.println(" Error: verifique su numero de celular (10 digitos).");
            hayError = true;
        }
        if (hayError) {
            return;
        }

        // La variable es de tipo Usuario pero el objeto que se crea depende del perfil elegido
        try {
            Usuario nuevo;
            switch (seleccionarPerfil()) {
                case 1:
                    nuevo = new Estudiante(id, nombre, correo, celular);
                    break;
                case 2:
                    nuevo = new Docente(id, nombre, correo, celular);
                    break;
                default:
                    nuevo = new Asistente(id, nombre, correo, celular);
            }

            if (inventario.registrarUsuario(nuevo)) {
                System.out.println("Usuario registrado como " + nuevo.getTipoPerfil()
                        + " (puede tener hasta " + nuevo.getLimitePrestamos() + " prestamos activos).");
            } else {
                System.out.println(" Error: ya existe un usuario con el ID " + id + ".");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(" Error: " + e.getMessage());
        }
    }

    private static void opcionActualizarContacto() {
        System.out.println("\n--- ACTUALIZAR CONTACTO ---");
        System.out.print("ID del usuario: ");
        String id = sc.nextLine().trim();
        if (inventario.buscarUsuario(id) == null) {
            System.out.println(" No existe un usuario con ese ID.");
            return;
        }
        System.out.print("Nuevo correo: ");
        String correo = sc.nextLine().trim();
        System.out.print("Nuevo celular (10 digitos): ");
        String celular = sc.nextLine().trim();

        // El Usuario no deja cambiar sus datos si alguno es invalido
        if (inventario.actualizarContacto(id, correo, celular)) {
            System.out.println("Contacto actualizado.");
        } else {
            System.out.println(" Error: verifique el correo (con '@') y el celular (10 digitos). No se hicieron cambios.");
        }
    }

    private static void opcionRegistrarPrestamo() {
        System.out.println("\n--- REGISTRO DE PRESTAMO ---");
        System.out.print("ID del usuario: ");
        String idUsuario = sc.nextLine().trim();
        System.out.print("ID del recurso: ");
        String idRecurso = sc.nextLine().trim();
        System.out.print("Fecha del prestamo (dd/mm/aaaa): ");
        String fecha = sc.nextLine().trim();

        if (fecha.isEmpty()) {
            System.out.println(" Error: la fecha no puede estar vacia.");
            return;
        }
        // El Inventario hace las validaciones y regresa el mensaje del resultado
        System.out.println(inventario.registrarPrestamo(idUsuario, idRecurso, fecha));
    }

    private static void opcionRegistrarDevolucion() {
        System.out.println("\n--- REGISTRO DE DEVOLUCION ---");
        System.out.print("ID del prestamo (ej. PRE_1): ");
        String idPrestamo = sc.nextLine().trim();
        System.out.print("Fecha de devolucion (dd/mm/aaaa): ");
        String fecha = sc.nextLine().trim();

        if (fecha.isEmpty()) {
            System.out.println(" Error: la fecha no puede estar vacia.");
            return;
        }
        System.out.println(inventario.registrarDevolucion(idPrestamo, fecha));
    }

    // Metodo comun para los dos registros, antes esta revision estaba escrita dos veces
    private static boolean validarDatosBasicos(String id, String nombre) {
        if (!ElementoLaboratorio.datosBasicosValidos(id, nombre)) {
            System.out.println(" Error: el ID y el nombre no pueden estar vacios.");
            return false;
        }
        return true;
    }

    // Convierte el texto a numero. Si contiene letras regresa -1 para que se marque como error
    private static int convertirEntero(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // El do-while mantiene el ciclo hasta recibir una opcion valida
    private static String seleccionarEstado() {
        int opcion;
        do {
            System.out.println("Estado fisico: 1. Nuevo  2. Usado  3. En mantenimiento  4. Averiado");
            System.out.print("Seleccione: ");
            opcion = convertirEntero(sc.nextLine().trim());
            if (opcion < 1 || opcion > 4) {
                System.out.println(" Opcion invalida.");
            }
        } while (opcion < 1 || opcion > 4);

        switch (opcion) {
            case 1:
                return "Nuevo";
            case 2:
                return "Usado";
            case 3:
                return "En mantenimiento";
            default:
                return "Averiado";
        }
    }

    private static int seleccionarPerfil() {
        int opcion;
        do {
            System.out.println("Perfil: 1. Estudiante  2. Docente  3. Asistente");
            System.out.print("Seleccione: ");
            opcion = convertirEntero(sc.nextLine().trim());
            if (opcion < 1 || opcion > 3) {
                System.out.println(" Opcion invalida.");
            }
        } while (opcion < 1 || opcion > 3);
        return opcion;
    }
}
