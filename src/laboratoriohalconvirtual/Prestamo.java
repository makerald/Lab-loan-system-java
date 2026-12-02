package laboratoriohalconvirtual;

/**
 * Une a un usuario con el recurso que se llevo, guarda cuando salio y cuando regreso.
 *
 * @author carlo
 */
public class Prestamo implements Consultable {

    private final String idPrestamo;
    private final Usuario usuario;     // un prestamo siempre pertenece al mismo usuario y recurso
    private final Recurso recurso;
    private final String fechaPrestamo;
    private String fechaDevolucion;
    private boolean activo;

    public Prestamo(String idPrestamo, Usuario usuario, Recurso recurso, String fechaPrestamo) {
        this.idPrestamo = idPrestamo;
        this.usuario = usuario;
        this.recurso = recurso;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = "Pendiente";   // todavia no se devuelve
        this.activo = true;
    }

    // Constructor sobrecargado para leer el archivo. Recibe la devolucion y el estado
    // para no perder el historial del prestamo
    public Prestamo(String idPrestamo, Usuario usuario, Recurso recurso, String fechaPrestamo,
            String fechaDevolucion, boolean activo) {
        this.idPrestamo = idPrestamo;
        this.usuario = usuario;
        this.recurso = recurso;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.activo = activo;
    }

    @Override
    public String getId() {
        return idPrestamo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Recurso getRecurso() {
        return recurso;
    }

    public String getFechaPrestamo() {
        return fechaPrestamo;
    }

    public String getFechaDevolucion() {
        return fechaDevolucion;
    }

    public boolean isActivo() {
        return activo;
    }

    @Override
    public String getTipo() {
        return "Prestamo";
    }

    // Al devolver se cierra el prestamo y se regresa la unidad al inventario.
    // Si ya estaba cerrado no hace nada, asi no se regresan unidades de mas.
    public boolean registrarDevolucion(String fecha) {
        if (!activo) {
            return false;
        }
        this.activo = false;
        this.fechaDevolucion = fecha;
        recurso.devolverUnidad();
        usuario.restarPrestamo();
        return true;
    }

    @Override
    public String obtenerDetalle() {
        String estado = "Devuelto";
        if (activo) {
            estado = "Activo";
        }
        return "ID: " + idPrestamo + " / Usuario: " + usuario.getNombre() + " (" + usuario.getTipoPerfil() + ")"
                + " / Recurso: " + recurso.getNombre() + " / Salida: " + fechaPrestamo
                + " / Devolucion: " + fechaDevolucion + " / Estado: " + estado;
    }
}
