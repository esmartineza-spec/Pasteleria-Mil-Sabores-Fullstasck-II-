package mil_sabores.backend.controller;

import mil_sabores.backend.model.DetallePedido;
import mil_sabores.backend.model.Pedido;
import mil_sabores.backend.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
@CrossOrigin(origins = "http://localhost:5173")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public List<PedidoResponse> listarTodos(Authentication authentication) {
        return pedidoService.listarTodos().stream()
                .map(this::convertirPedido)
                .toList();
    }

    @GetMapping("/mis-pedidos")
    public List<PedidoResponse> listarMisPedidos(Authentication authentication) {
        return pedidoService.listarPorCliente(authentication.getName()).stream()
                .map(this::convertirPedido)
                .toList();
    }

    @GetMapping("/mis-pedidos/{codigo}")
    public PedidoResponse obtenerMiPedido(
            Authentication authentication,
            @PathVariable String codigo
    ) {
        return convertirPedido(
                pedidoService.buscarPorCodigoCliente(authentication.getName(), codigo)
        );
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> crear(
            Authentication authentication,
            @RequestBody CrearPedidoRequest request
    ) {
        Pedido pedido = pedidoService.crear(
                authentication.getName(),
                request.nombreCliente(),
                request.telefono(),
                request.direccion(),
                request.medioPago(),
                request.codigoDescuento(),
                request.items()
        );

        List<DetalleResponse> detalles = pedido.getDetalles().stream()
                .map(this::convertirDetalle)
                .toList();

        PedidoResponse response = new PedidoResponse(
                pedido.getCodigo(),
                pedido.getClienteEmail(),
                pedido.getNombreCliente(),
                pedido.getMedioPago(),
                pedido.getSubtotal(),
                pedido.getDescuento(),
                pedido.getDespacho(),
                pedido.getTotal(),
                pedido.getFechaCreacion(),
                detalles
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private PedidoResponse convertirPedido(Pedido pedido) {
        List<DetalleResponse> detalles = pedido.getDetalles().stream()
                .map(this::convertirDetalle)
                .toList();

        return new PedidoResponse(
                pedido.getCodigo(),
                pedido.getClienteEmail(),
                pedido.getNombreCliente(),
                pedido.getMedioPago(),
                pedido.getSubtotal(),
                pedido.getDescuento(),
                pedido.getDespacho(),
                pedido.getTotal(),
                pedido.getFechaCreacion(),
                detalles
        );
    }

    private DetalleResponse convertirDetalle(DetallePedido detalle) {
        return new DetalleResponse(
                detalle.getProducto().getId(),
                detalle.getNombreProducto(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario()
        );
    }

    public record CrearPedidoRequest(
            String nombreCliente,
            String telefono,
            String direccion,
            String medioPago,
            String codigoDescuento,
            List<PedidoService.ItemPedido> items
    ) {
    }

    public record DetalleResponse(
            String productoId,
            String nombreProducto,
            Integer cantidad,
            BigDecimal precioUnitario
    ) {
    }

    public record PedidoResponse(
            String codigo,
            String clienteEmail,
            String nombreCliente,
            String medioPago,
            BigDecimal subtotal,
            BigDecimal descuento,
            BigDecimal despacho,
            BigDecimal total,
            LocalDateTime fechaCreacion,
            List<DetalleResponse> detalles
    ) {
    }
}
