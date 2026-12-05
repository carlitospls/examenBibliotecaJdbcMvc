package es.daw.bibliotecajdbc.service;

import es.daw.bibliotecajdbc.exception.LimiteEjemplaresException;
import es.daw.bibliotecajdbc.exception.IsbnDuplicadoException;
import es.daw.bibliotecajdbc.exception.RecursoNoEncontradoException;
import es.daw.bibliotecajdbc.exception.SinEjemplaresException;
import es.daw.bibliotecajdbc.model.Autor;
import es.daw.bibliotecajdbc.model.Libro;
import es.daw.bibliotecajdbc.repository.AutorRepository;
import es.daw.bibliotecajdbc.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;



    /** Todos los filtros son opcionales. */
    /** Todos los filtros son opcionales: si llega null, ese filtro no se aplica. */
//    public List<Libro> buscar(Integer autorId, Integer anioDesde, Integer anioHasta) {
//        return libroRepository.findAll().stream()
//                .filter(l -> autorId == null || l.getAutor().getId().equals(autorId))
//                .filter(l -> anioDesde == null || l.getFechaPublicacion().getYear() >= anioDesde)
//                .filter(l -> anioHasta == null || l.getFechaPublicacion().getYear() <= anioHasta)
//                .toList();
//    }

    /** Todos los filtros son opcionales: si llega null, ese filtro no se aplica. */
    // EJERCICIO 2
    public List<Libro> buscar(Integer autorId, Integer anioDesde, Integer anioHasta,
                              String titulo, boolean soloClasicos,
                              String orden, Integer limite, boolean soloDisponibles) {



        Comparator<Libro> comparador;
        if ("titulo".equals(orden)) {
            comparador = Comparator.comparing(Libro::getTitulo);
        } else if ("ejemplares".equals(orden)) {
            comparador = Comparator.comparing(Libro::getEjemplares).reversed().thenComparing(Libro::getTitulo);
        } else {
            comparador = Comparator.comparing(Libro::getFechaPublicacion).reversed().thenComparing(Libro::getTitulo);
        }

        // Clásico: publicado hace más de 50 años
        LocalDate limiteClasico = LocalDate.now().minusYears(50);




        // Título: libros cuyo título contiene el texto, sin distinguir mayúsculas.
        // Si llega null o en blanco, el filtro no se aplica.
        String texto = (titulo == null || titulo.isBlank()) ? null : titulo.trim().toLowerCase();

        Stream<Libro> libros = libroRepository.findAll().stream()
                .filter(l -> autorId == null || l.getAutor().getId().equals(autorId))
                .filter(l -> anioDesde == null || l.getFechaPublicacion().getYear() >= anioDesde)
                .filter(l -> anioHasta == null || l.getFechaPublicacion().getYear() <= anioHasta)
                .filter(l -> texto == null || l.getTitulo().toLowerCase().contains(texto))
                .filter(l -> !soloClasicos || l.getFechaPublicacion().isBefore(limiteClasico))
                .filter(l -> !soloDisponibles || l.getEjemplares() >= 1 )
                .sorted(comparador);

        if (limite != null) {
            libros = libros.limit(limite);
        }

        return libros.toList();
    }

    public Libro buscarPorIsbn(String isbn) {
        return libroRepository.findByIsbn(isbn)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el libro con ISBN " + isbn));
    }

    public Libro crear(Libro libro) {
        // Regla de negocio: el ISBN no se puede repetir
        if (libroRepository.findByIsbn(libro.getIsbn()).isPresent()) {
            throw new IsbnDuplicadoException(libro.getIsbn());
        }
        prepararParaGuardar(libro);
        libroRepository.save(libro);
        return libro;
    }

    /**
     * El libro llega del mapper sin id, porque el DTO no lo lleva.
     * Lo localizamos por ISBN para recuperar su id, que es lo que usa el repositorio.
     */
    public Libro actualizar(Libro libro) {
        Libro existente = buscarPorIsbn(libro.getIsbn());
        libro.setId(existente.getId());
        prepararParaGuardar(libro);
        libroRepository.update(libro);
        return libro;
    }

    public void borrar(String isbn) {
        Libro libro = buscarPorIsbn(isbn);
        libroRepository.delete(libro.getId());
    }

    // Reglas comunes a crear y actualizar
    private void prepararParaGuardar(Libro libro) {
        libro.setTitulo(libro.getTitulo().trim());

        // Regla de negocio: el autor tiene que existir
        Integer autorId = libro.getAutor().getId();
        Autor autor = autorRepository.findById(autorId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el autor indicado"));
        libro.setAutor(autor);   // ahora lleva también el nombre
    }

    // EJERCICIO 1

    /**
     * Presta un ejemplar del libro y devuelve el libro actualizado.
     * Regla de negocio: debe quedar al menos un ejemplar.
     */
    public Libro prestar(String isbn) {
        Libro libro = buscarPorIsbn(isbn);

//        Libro libro1 = libroRepository.findByIsbn(isbn)
//                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el libro con ISBN " + isbn));

        if (libro.getEjemplares() == 0) {
            throw new SinEjemplaresException(libro.getTitulo());
        }

        libro.setEjemplares(libro.getEjemplares() - 1);
        libroRepository.update(libro);
        return libro;
    }

    public Libro devolver(String isbn) {
        Libro libro = buscarPorIsbn(isbn);

//        Libro libro1 = libroRepository.findByIsbn(isbn)
//                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el libro con ISBN " + isbn));

        if (libro.getEjemplares() == 99) {
            throw new LimiteEjemplaresException(libro.getTitulo());
        }

        libro.setEjemplares(libro.getEjemplares() + 1);
        libroRepository.update(libro);
        return libro;
    }
}