package es.daw.bibliotecajdbc.exception;

public class LimiteEjemplaresException extends RuntimeException {
  public LimiteEjemplaresException(String titulo) {
    super("Existen demasiados ejemlares de " + titulo);
  }
}
