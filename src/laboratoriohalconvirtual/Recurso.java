package laboratoriohalconvirtual;

/**
 *
 * @author carlo
 */
public class Recurso extends ElementoLaboratorio {

    private String categoria;
    private int cantidad;          // unidades que hay en el laboratorio en tiempo real
    private String estadoFisico;   // Nuevo, Usado, En mantenimiento o Averiado

    // Constructor completo: se usa cuando el asistente captura todos los datos
    public Recurso(String idRecurso, String nombre, String categoria, int cantidad, String estadoFisico) {
        super(idRecurso, nombre);
        validarCantidadInicial(cantidad);
        this.categoria = categoria;
        this.cantidad = cantidad;
        // Si el estado no es uno de los cuatro validos, el recurso entra como "Nuevo"
        if (esEstadoValido(estadoFisico)) {
            this.estadoFisico = estadoFisico;
        } else {
            this.estadoFisico = "Nuevo";
        }
    }

    // Constructor corto (sobrecarga): si no se indica la categoria el recurso entra como nuevo
    public Recurso(String idRecurso, String nombre, int cantidad) {
        super(idRecurso, nombre);
        validarCantidadInicial(cantidad);
        this.categoria = "Sin categoria";
        this.cantidad = cantidad;
        this.estadoFisico = "Nuevo";
    }

    // Ultimo candado: un recurso no puede tener cantidad negativa. Acepta 0 porque un recurso
    // con todas sus unidades prestadas tambien se guarda y se tiene que poder cargar.
    // Al registrar uno nuevo el menu sigue pidiendo mas de 0
    private static void validarCantidadInicial(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("la cantidad no puede ser negativa.");
        }
    }

    public String getCategoria() {
        return categoria;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getEstadoFisico() {
        return estadoFisico;
    }

    // El recurso solo acepta los cuatro estados del laboratorio, cualquier otro texto se rechaza
    public static boolean esEstadoValido(String estado) {
        return estado.equals("Nuevo") || estado.equals("Usado")
                || estado.equals("En mantenimiento") || estado.equals("Averiado");
    }

    public boolean setEstadoFisico(String estadoFisico) {
        if (!esEstadoValido(estadoFisico)) {
            return false;
        }
        this.estadoFisico = estadoFisico;
        return true;
    }

    // Solo acepta cantidades mayores a cero si no es asi avisa con false y no se actualiza
    public boolean actualizarCantidad(int cantidad) {
        if (cantidad <= 0) {
            return false;
        }
        this.cantidad = cantidad;
        return true;
    }

    // Un recurso se puede prestar si quedan unidades disponibles y no esta en mantenimiento ni averiado
    public boolean estaDisponible() {
        return cantidad > 0
                && !estadoFisico.equals("En mantenimiento")
                && !estadoFisico.equals("Averiado");
    }

    // El propio recurso revisa que se pueda prestar, asi la cantidad nunca queda en negativo.
    // Sin modificador: solo las clases del sistema (Inventario y Prestamo) pueden mover unidades.
    boolean prestarUnidad() {
        if (!estaDisponible()) {
            return false;
        }
        cantidad--;
        return true;
    }

    void devolverUnidad() {
        cantidad++;
    }

    @Override
    public String getTipo() {
        return "Recurso";
    }

    @Override
    public String obtenerDetalle() {
        String disponible = "No";
        if (estaDisponible()) {
            disponible = "Si";
        }
        return detalleBasico() + " / Categoria: " + categoria + " / Cantidad: " + cantidad
                + " / Estado: " + estadoFisico + " / Disponible: " + disponible;
    }
}
