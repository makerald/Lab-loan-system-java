package laboratoriohalconvirtual;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 *
 * @author carlo
 */
public class ArchivoDatos {

    // Cada linea del archivo es un registro y la letra inicial dice de que tipo es
    //   R;id;nombre;categoria;cantidad;estado
    //   U;perfil;id;nombre;correo;celular
    //   P;id;idUsuario;idRecurso;fechaPrestamo;fechaDevolucion;activo

    private final String rutaArchivo;
    private int lineasDanadas;   // lineas que no se pudieron leer en la ultima carga

    public ArchivoDatos(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.lineasDanadas = 0;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public int getLineasDanadas() {
        return lineasDanadas;
    }

    // Primero van recursos y usuarios porque al cargar los prestamos los necesitan
    public int guardar(Inventario inventario) throws IOException {
        int total = 0;
        PrintWriter escritor = new PrintWriter(new FileWriter(rutaArchivo));
        try {
            for (Recurso r : inventario.getRecursos()) {
                escritor.println("R;" + limpiar(r.getId()) + ";" + limpiar(r.getNombre()) + ";"
                        + limpiar(r.getCategoria()) + ";" + r.getCantidad() + ";" + r.getEstadoFisico());
                total++;
            }
            for (Usuario u : inventario.getUsuarios()) {
                escritor.println("U;" + u.getTipoPerfil() + ";" + limpiar(u.getId()) + ";" + limpiar(u.getNombre()) + ";"
                        + limpiar(u.getCorreo()) + ";" + limpiar(u.getCelular()));
                total++;
            }
            for (Prestamo p : inventario.getPrestamos()) {
                escritor.println("P;" + p.getId() + ";" + p.getUsuario().getId() + ";" + p.getRecurso().getId() + ";"
                        + limpiar(p.getFechaPrestamo()) + ";" + limpiar(p.getFechaDevolucion()) + ";" + p.isActivo());
                total++;
            }
        } finally {
            escritor.close();   // se cierra aunque falle para no dejar el archivo a medias
        }
        return total;
    }

    // Si el archivo no existe la excepcion sale antes de limpiar, asi no se pierde lo que ya estaba en memoria
    public int cargar(Inventario inventario) throws FileNotFoundException, IOException {
        BufferedReader lector = new BufferedReader(new FileReader(rutaArchivo));
        inventario.limpiar();
        lineasDanadas = 0;
        int cargados = 0;
        try {
            String linea = lector.readLine();
            while (linea != null) {
                if (!linea.trim().isEmpty()) {
                    // Una linea danada no detiene la carga, se cuenta y se sigue con la siguiente
                    try {
                        if (procesarLinea(linea, inventario)) {
                            cargados++;
                        } else {
                            lineasDanadas++;
                        }
                    } catch (IllegalArgumentException e) {
                        lineasDanadas++;   // texto donde iba un numero o datos que el constructor rechaza
                    } catch (ArrayIndexOutOfBoundsException e) {
                        lineasDanadas++;   // la linea trae menos datos de los esperados
                    }
                }
                linea = lector.readLine();
            }
        } finally {
            lector.close();
        }
        return cargados;
    }

    // La letra inicial indica que objeto se crea
    private boolean procesarLinea(String linea, Inventario inventario) {
        String[] datos = linea.split(";");
        switch (datos[0]) {
            case "R":
                Recurso r = new Recurso(datos[1], datos[2], datos[3], Integer.parseInt(datos[4]), datos[5]);
                return inventario.registrarRecurso(r);
            case "U":
                return inventario.registrarUsuario(crearUsuario(datos));
            case "P":
                Usuario u = inventario.buscarUsuario(datos[2]);
                Recurso rp = inventario.buscarRecurso(datos[3]);
                if (u == null || rp == null) {
                    return false;   // el prestamo apunta a un usuario o recurso que no existe
                }
                Prestamo p = new Prestamo(datos[1], u, rp, datos[4], datos[5], Boolean.parseBoolean(datos[6]));
                return inventario.cargarPrestamo(p);
            default:
                return false;
        }
    }

    // El perfil guardado decide la subclase, igual que en el menu
    private Usuario crearUsuario(String[] datos) {
        switch (datos[1]) {
            case "Estudiante":
                return new Estudiante(datos[2], datos[3], datos[4], datos[5]);
            case "Docente":
                return new Docente(datos[2], datos[3], datos[4], datos[5]);
            case "Asistente":
                return new Asistente(datos[2], datos[3], datos[4], datos[5]);
            default:
                throw new IllegalArgumentException("perfil desconocido: " + datos[1]);
        }
    }

    // Un punto y coma dentro de un texto romperia la linea, por eso se cambia por coma
    private String limpiar(String texto) {
        return texto.replace(";", ",");
    }
}
