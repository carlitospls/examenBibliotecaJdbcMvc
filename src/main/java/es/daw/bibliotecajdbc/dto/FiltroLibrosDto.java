package es.daw.bibliotecajdbc.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Filtros del listado de libros. Todos son opcionales. */
@Data
@NoArgsConstructor
public class FiltroLibrosDto {

    private Integer autorId;

    @Min(value = 1000, message = "{filtro.anio.rango}")
    @Max(value = 2100, message = "{filtro.anio.rango}")
    private Integer anioDesde;

    @Min(value = 1000, message = "{filtro.anio.rango}")
    @Max(value = 2100, message = "{filtro.anio.rango}")
    private Integer anioHasta;


    // EJERCICIO 2
    private String titulo;

    private boolean soloClasicos;

    private String orden;

    @Min(value = 1, message = "Debe estar entre 1 y 50")
    @Max(value = 50, message = "Debe estar entre 1 y 50")
    private Integer limite;

    private boolean soloDisponibles;

}