package laboratoriohalconvirtual;

/**
 *
 * @author carlo
 */
public class Estudiante extends Usuario {

    // Los estudiantes solo pueden tener 2 recursos a la vez para mayor control.
    public Estudiante(String idUsuario, String nombre, String correo, String celular) {
        super(idUsuario, nombre, correo, celular);
    }

    @Override
    public String getTipoPerfil() {
        return "Estudiante";
    }

    @Override
    public int getLimitePrestamos() {
        return 2;
    }
}
