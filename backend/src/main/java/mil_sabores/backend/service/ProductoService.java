package mil_sabores.backend.service;

import mil_sabores.backend.model.Categoria;
import mil_sabores.backend.model.Producto;
import mil_sabores.backend.repository.CategoriaRepository;
import mil_sabores.backend.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto crear(Producto producto) {
        if (producto.getId() == null || producto.getId().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El código del producto es obligatorio."
            );
        }

        if (productoRepository.existsById(producto.getId().trim())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe un producto con ese código."
            );
        }

        if (producto.getName() == null || producto.getName().trim().length() < 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El nombre debe tener al menos 3 caracteres."
            );
        }

        if (producto.getPrice() == null || producto.getPrice().signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El precio debe ser mayor que cero."
            );
        }

        if (producto.getDescription() == null
                || producto.getDescription().trim().length() < 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La descripción debe tener al menos 5 caracteres."
            );
        }

        if (producto.getStock() == null || producto.getStock() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El stock debe ser igual o mayor que cero."
            );
        }

        if (producto.getCategoria() == null || producto.getCategoria().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Debes indicar la categoría del producto."
            );
        }

        String categoriaId = producto.getCategoria().getId();
        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "La categoría indicada no existe."
                ));

        producto.setId(producto.getId().trim());
        producto.setName(producto.getName().trim());
        producto.setDescription(producto.getDescription().trim());
        producto.setCategoria(categoria);

        return productoRepository.save(producto);
    }

    public Producto actualizar(String id, Producto cambios) {
        Producto actual = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el producto."
                ));

        if (cambios.getName() == null || cambios.getName().trim().length() < 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El nombre debe tener al menos 3 caracteres."
            );
        }

        if (cambios.getPrice() == null || cambios.getPrice().signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El precio debe ser mayor que cero."
            );
        }

        if (cambios.getDescription() == null
                || cambios.getDescription().trim().length() < 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La descripción debe tener al menos 5 caracteres."
            );
        }

        if (cambios.getStock() == null || cambios.getStock() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El stock debe ser igual o mayor que cero."
            );
        }

        if (cambios.getCategoria() == null || cambios.getCategoria().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Debes indicar la categoría del producto."
            );
        }

        Categoria categoria = categoriaRepository.findById(cambios.getCategoria().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "La categoría indicada no existe."
                ));

        actual.setName(cambios.getName().trim());
        actual.setPrice(cambios.getPrice());
        actual.setDescription(cambios.getDescription().trim());
        actual.setImage(cambios.getImage());
        actual.setStock(cambios.getStock());
        actual.setCategoria(categoria);

        return productoRepository.save(actual);
    }

    public void eliminar(String id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el producto."
                ));

        productoRepository.delete(producto);
    }
}
