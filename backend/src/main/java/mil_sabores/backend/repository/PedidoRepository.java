package mil_sabores.backend.repository;

import mil_sabores.backend.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    Optional<Pedido> findByCodigo(String codigo);

    List<Pedido> findAllByOrderByFechaCreacionDesc();

    List<Pedido> findByClienteEmailIgnoreCaseOrderByFechaCreacionDesc(
            String clienteEmail
    );
}
