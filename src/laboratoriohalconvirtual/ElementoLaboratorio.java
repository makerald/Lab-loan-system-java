package laboratoriohalconvirtual;

/**
 *
 * @author carlo
 */
public abstract class ElementoLaboratorio implements Consultable {
    // Recurso y Usuario repetian el ID, el nombre y sus metodos. Ahora los heredan de aqui.

    private final String id;       // Una vez registrado el ID ya no se puede cambiar
    private final String nombre;

    // Ningun elemento puede crearse sin ID o sin nombre, aunque alguien se salte el menu
    public ElementoLaboratorio(String id, String nombre) {
        if (!datosBasicosValidos(id, nombre)) {
            throw new IllegalArgumentException("el ID y el nombre no pueden estar vacios.");
        }
        this.id = id;
        this.nombre = nombre;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    // Validacion comun para cualquier registro nuevo, el ID y el nombre son obligatorios
    public static boolean datosBasicosValidos(String id, String nombre) {
        return !id.isEmpty() && !nombre.isEmpty();
    }

    // Inicio del detalle que comparten todos los elementos, cada clase agrega lo suyo
    protected String detalleBasico() {
        return "ID: " + id + " / Nombre: " + nombre;
    }
}
