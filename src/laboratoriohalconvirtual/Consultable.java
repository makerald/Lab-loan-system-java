package laboratoriohalconvirtual;

/**
 *
 * @author carlo
 */
public interface Consultable {
    // Todo lo que se registra en el laboratorio se puede buscar por ID y mostrar su detalle.
    // Asi el sistema puede consultar recursos, usuarios o prestamos de la misma forma.

    String getId();

    String obtenerDetalle();

    // Cada clase responde con su propio tipo, asi la tabla los distingue sin saber que objeto es
    String getTipo();
}
