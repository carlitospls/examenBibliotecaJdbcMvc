package es.daw.bibliotecajdbc.repository;

import es.daw.bibliotecajdbc.dto.EstadisticaAutorDto;
import es.daw.bibliotecajdbc.model.Autor;

import java.util.List;

public interface AutorRepository extends GenericRepository<Autor, Integer> {

    // EJERCICIO 4
    /** Informe: libros y ejemplares por autor, incluidos los autores sin libros. */
    List<EstadisticaAutorDto> findEstadisticas();
}
