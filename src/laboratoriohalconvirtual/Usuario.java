package laboratoriohalconvirtual;

/**
 *
 * @author carlo
 */
public abstract class Usuario extends ElementoLaboratorio {
    // Es abstracta porque en el laboratorio nadie es "solo usuario" siempre es estudiante, docente o asistente.

    private String correo;
    private String celular;
    private int prestamosActivos;   // prestamos que todavia no se devuelven

    public Usuario(String idUsuario, String nombre, String correo, String celular) {
        super(idUsuario, nombre);
        if (!esCorreoValido(correo) || !esCelularValido(celular)) {
            throw new IllegalArgumentException("verifique el correo (con '@') y el celular (10 digitos).");
        }
        this.correo = correo;
        this.celular = celular;
        this.prestamosActivos = 0;
    }

    public String getCorreo() {
        return correo;
    }

    public String getCelular() {
        return celular;
    }

    public int getPrestamosActivos() {
        return prestamosActivos;
    }

    // Las reglas de los datos de contacto viven aqui, junto a los datos que protegen
    public static boolean esCorreoValido(String correo) {
        return correo.indexOf("@") > 0;
    }

    public static boolean esCelularValido(String celular) {
        return celular.length() == 10;
    }

    public boolean setCorreo(String correo) {
        if (!esCorreoValido(correo)) {
            return false;
        }
        this.correo = correo;
        return true;
    }

    public boolean setCelular(String celular) {
        if (!esCelularValido(celular)) {
            return false;
        }
        this.celular = celular;
        return true;
    }

    // Cada perfil responde distinto. Por eso estos dos se definen en las subclases
    public abstract String getTipoPerfil();

    public abstract int getLimitePrestamos();

    // El tipo de un usuario es su perfil
    @Override
    public String getTipo() {
        return getTipoPerfil();
    }

    // Aqui se usa el polimorfismo. No importa el perfil cada uno tiene su propio limite
    public boolean puedePedirPrestamo() {
        return prestamosActivos < getLimitePrestamos();
    }

    // El contador no puede pasar del limite ni bajar de cero aunque se llame de mas.
    // Sin modificador: solo el sistema registra o cierra prestamos, no cualquier clase externa.
    boolean sumarPrestamo() {
        if (!puedePedirPrestamo()) {
            return false;
        }
        prestamosActivos++;
        return true;
    }

    void restarPrestamo() {
        if (prestamosActivos > 0) {
            prestamosActivos--;
        }
    }

    @Override
    public String obtenerDetalle() {
        return detalleBasico() + " / Perfil: " + getTipoPerfil()
                + " / Correo: " + correo + " / Celular: " + celular
                + " / Prestamos activos: " + prestamosActivos + " de " + getLimitePrestamos();
    }
}
