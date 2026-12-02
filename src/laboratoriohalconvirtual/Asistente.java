package laboratoriohalconvirtual;

/**
 *
 * @author carlo
 */
public class Asistente extends Usuario {
    
    // El asistente usa material para preparar las sesiones con un limite intermedio (3).
    public Asistente(String idUsuario, String nombre, String correo, String celular) {
        super(idUsuario, nombre, correo, celular);
    }

    @Override
    public String getTipoPerfil() {
        return "Asistente";
    }

    @Override
    public int getLimitePrestamos() {
        return 3;
    }
}
