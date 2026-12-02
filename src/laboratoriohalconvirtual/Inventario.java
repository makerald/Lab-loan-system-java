package laboratoriohalconvirtual;

import java.util.ArrayList;

/**
 *
 * @author carlo
 */
public class Inventario {

    // Cambie los arreglos de 50 por listas. Ahora crecen automaticamente
    private ArrayList<Recurso> recursos;
    private ArrayList<Usuario> usuarios;
    private ArrayList<Prestamo> prestamos;
    private int contadorPrestamos;   // sirve para generar el registro de los prestamos

    public Inventario() {
        recursos = new ArrayList<>();
        usuarios = new ArrayList<>();
        prestamos = new ArrayList<>();
        contadorPrestamos = 0;
    }

    // Devuelve false si el ID ya existe asi no se duplican registros
    public boolean registrarRecurso(Recurso r) {
        if (buscarRecurso(r.getId()) != null) {
            return false;
        }
        recursos.add(r);
        return true;
    }

    public boolean registrarUsuario(Usuario u) {
        if (buscarUsuario(u.getId()) != null) {
            return false;
        }
        usuarios.add(u);
        return true;
    }

    // Las busquedas regresan null cuando el ID no existe
    public Recurso buscarRecurso(String id) {
        for (Recurso r : recursos) {
            if (r.getId().equals(id)) {
                return r;
            }
        }
        return null;
    }

    public Usuario buscarUsuario(String id) {
        for (Usuario u : usuarios) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    public Prestamo buscarPrestamo(String id) {
        for (Prestamo p : prestamos) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public boolean actualizarCantidad(String id, int cantidad) {
        Recurso r = buscarRecurso(id);
        if (r == null) {
            return false;
        }
        return r.actualizarCantidad(cantidad);
    }

    public boolean actualizarEstado(String id, String estado) {
        Recurso r = buscarRecurso(id);
        if (r == null) {
            return false;
        }
        return r.setEstadoFisico(estado);
    }

    public boolean actualizarContacto(String id, String correo, String celular) {
        Usuario u = buscarUsuario(id);
        if (u == null) {
            return false;
        }
        // Primero se revisan los dos datos para no dejar el contacto a medias
        if (!Usuario.esCorreoValido(correo) || !Usuario.esCelularValido(celular)) {
            return false;
        }
        u.setCorreo(correo);
        u.setCelular(celular);
        return true;
    }

    // Busca el ID en las tres listas. Regresa un Consultable porque puede ser un recurso, un usuario o un prestamo. Quien lo recibe solo necesita pedirle su detalle.
    public Consultable buscarPorId(String id) {
        Consultable encontrado = buscarRecurso(id);
        if (encontrado == null) {
            encontrado = buscarUsuario(id);
        }
        if (encontrado == null) {
            encontrado = buscarPrestamo(id);
        }
        return encontrado;
    }

    // Antes de realizar un prestamo se revisa en orden que exista el usuario y recurso, que el recurso este disponible y que el usuario no rebase el limite de su perfil
    public String registrarPrestamo(String idUsuario, String idRecurso, String fecha) {
        Usuario u = buscarUsuario(idUsuario);
        if (u == null) {
            return "Error: no existe un usuario con el ID " + idUsuario + ".";
        }
        Recurso r = buscarRecurso(idRecurso);
        if (r == null) {
            return "Error: no existe un recurso con el ID " + idRecurso + ".";
        }
        if (!r.estaDisponible()) {
            return "Error: el recurso " + r.getNombre() + " no esta disponible (sin unidades, en mantenimiento o averiado).";
        }
        if (!u.puedePedirPrestamo()) {
            return "Error: " + u.getNombre() + " (" + u.getTipoPerfil() + ") ya tiene "
                    + u.getLimitePrestamos() + " prestamos activos. Se encuentra en su limite.";
        }
        // El recurso y el usuario ya se protegen solos. Si alguno rechaza, no se crea el prestamo
        if (!r.prestarUnidad()) {
            return "Error: el recurso " + r.getNombre() + " no se pudo prestar.";
        }
        u.sumarPrestamo();
        contadorPrestamos++;
        Prestamo p = new Prestamo("PRE_" + contadorPrestamos, u, r, fecha);
        prestamos.add(p);
        return "Prestamo " + p.getId() + " registrado: " + r.getNombre() + " para " + u.getNombre() + ".";
    }

    public String registrarDevolucion(String idPrestamo, String fecha) {
        Prestamo p = buscarPrestamo(idPrestamo);
        if (p == null) {
            return "Error: no existe un prestamo con el ID " + idPrestamo + ".";
        }
        if (!p.registrarDevolucion(fecha)) {
            return "Error: el prestamo " + idPrestamo + " ya fue devuelto.";
        }
        return "Devolucion registrada: " + p.getRecurso().getNombre() + " regreso al inventario.";
    }

    // Solo se usa al cargar el archivo. Las unidades ya se descontaron cuando se presto,
    // por eso aqui solo se le suma al usuario si el prestamo sigue activo
    boolean cargarPrestamo(Prestamo p) {
        if (buscarPrestamo(p.getId()) != null) {
            return false;
        }
        if (p.isActivo() && !p.getUsuario().sumarPrestamo()) {
            return false;
        }
        prestamos.add(p);
        contadorPrestamos++;
        return true;
    }

    // Antes de cargar se vacia todo, asi no se duplican los registros
    public void limpiar() {
        recursos.clear();
        usuarios.clear();
        prestamos.clear();
        contadorPrestamos = 0;
    }

    // Regresan copias. Quien las recibe puede leerlas pero no cambiar las listas del inventario
    public ArrayList<Recurso> getRecursos() {
        return new ArrayList<>(recursos);
    }

    public ArrayList<Usuario> getUsuarios() {
        return new ArrayList<>(usuarios);
    }

    public ArrayList<Prestamo> getPrestamos() {
        return new ArrayList<>(prestamos);
    }

    // Los tres tipos caben en una sola lista porque todos son Consultable
    public ArrayList<Consultable> getTodos() {
        ArrayList<Consultable> todos = new ArrayList<>();
        todos.addAll(recursos);
        todos.addAll(usuarios);
        todos.addAll(prestamos);
        return todos;
    }
}
