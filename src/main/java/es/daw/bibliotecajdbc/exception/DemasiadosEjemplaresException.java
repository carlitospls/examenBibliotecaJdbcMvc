package es.daw.bibliotecajdbc.exception;

public class DemasiadosEjemplaresException extends RuntimeException {
  public DemasiadosEjemplaresException(String titulo) {
    super("Existen demasiados ejemlares de " + titulo);
  }
}
