package laboratoriohalconvirtual;

/**
 *
 * @author carlo
 */
public class Docente extends Usuario {

    // Los docentes preparan practicas para varios grupos por eso tienen el limite mas alto (5).
    public Docente(String idUsuario, String nombre, String correo, String celular) {
        super(idUsuario, nombre, correo, celular);
    }

    @Override
    public String getTipoPerfil() {
        return "Docente";
    }

    @Override
    public int getLimitePrestamos() {
        return 5;
    }
}
