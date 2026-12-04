package es.daw.bibliotecajdbc.exception;

/** Regla de negocio: no se presta un libro sin ejemplares. */
public class SinEjemplaresException extends RuntimeException {

    public SinEjemplaresException(String titulo) {
        super("No quedan ejemplares de " + titulo);
    }
}
