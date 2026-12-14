package mil_sabores.backend.service;

import mil_sabores.backend.model.Categoria;
import mil_sabores.backend.repository.CategoriaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import mil_sabores.backend.repository.ProductoRepository;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository
    ) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria crear(Categoria categoria) {
        if (categoria.getId() == null || categoria.getId().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El identificador es obligatorio"
            );
        }

        if (categoria.getLabel() == null || categoria.getLabel().trim().length() < 3){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El nombre debe tener al menos 3 caracteres."
            );
        }

        String id = categoria.getId().trim().toLowerCase();

        if (categoriaRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe una categoria con ese identificador"
            );
        }

        categoria.setId(id);
        categoria.setLabel(categoria.getLabel().trim());

        return categoriaRepository.save(categoria);
    }

    public Categoria actualizar(String id, Categoria cambios) {
        Categoria actual = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró la categoría."
                ));

        if (cambios.getLabel() == null || cambios.getLabel().trim().length() < 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El nombre debe tener al menos 3 caracteres."
            );
        }

        actual.setLabel(cambios.getLabel().trim());
        return categoriaRepository.save(actual);
    }

    public void eliminar(String id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró la categoría."
                ));

        if (productoRepository.existsByCategoria_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar una categoría que tiene productos asociados."
            );
        }

        categoriaRepository.delete(categoria);
    }
}
