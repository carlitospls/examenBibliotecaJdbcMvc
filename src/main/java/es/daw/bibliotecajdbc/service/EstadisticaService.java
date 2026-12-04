package es.daw.bibliotecajdbc.service;

import es.daw.bibliotecajdbc.dto.EstadisticaAutorDto;
import es.daw.bibliotecajdbc.repository.AutorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstadisticaService {

    private final AutorRepository autorRepository;

    public List<EstadisticaAutorDto> listar() {
        return autorRepository.findEstadisticas();
    }
}