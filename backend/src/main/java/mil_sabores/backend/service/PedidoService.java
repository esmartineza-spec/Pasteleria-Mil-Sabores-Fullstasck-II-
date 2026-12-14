package mil_sabores.backend.service;

import mil_sabores.backend.model.DetallePedido;
import mil_sabores.backend.model.Pedido;
import mil_sabores.backend.model.Producto;
import mil_sabores.backend.repository.PedidoRepository;
import mil_sabores.backend.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class PedidoService {

    private static final BigDecimal COSTO_DESPACHO = new BigDecimal("3500");

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ProductoRepository productoRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional
    public Pedido crear(
            String clienteEmail,
            String nombreCliente,
            String telefono,
            String direccion,
            String medioPago,
            String codigoDescuento,
            List<ItemPedido> items
    ) {
        if (items == null || items.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El pedido debe incluir productos."
            );
        }

        if (nombreCliente == null || nombreCliente.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El nombre del cliente es obligatorio."
            );
        }

        if (medioPago == null || medioPago.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Selecciona un medio de pago."
            );
        }

        Pedido pedido = new Pedido();
        pedido.setCodigo("MS-" + UUID.randomUUID()
                .toString().substring(0, 12).toUpperCase(Locale.ROOT));
        pedido.setClienteEmail(clienteEmail);
        pedido.setNombreCliente(nombreCliente.trim());
        pedido.setTelefono(telefono);
        pedido.setDireccion(direccion);
        pedido.setMedioPago(medioPago.trim());
        pedido.setFechaCreacion(LocalDateTime.now());

        BigDecimal subtotal = BigDecimal.ZERO;

        for (ItemPedido item : items) {
            if (item.productoId() == null || item.cantidad() == null
                    || item.cantidad() <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cada producto debe tener código y cantidad mayor que cero."
                );
            }

            Producto producto = productoRepository.findByIdForUpdate(item.productoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No se encontró el producto " + item.productoId() + "."
                    ));

            if (producto.getStock() < item.cantidad()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para " + producto.getName() + "."
                );
            }

            BigDecimal precio = producto.getPrice();
            subtotal = subtotal.add(precio.multiply(
                    BigDecimal.valueOf(item.cantidad())
            ));

            producto.setStock(producto.getStock() - item.cantidad());

            DetallePedido detalle = new DetallePedido();
            detalle.setProducto(producto);
            detalle.setNombreProducto(producto.getName());
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(precio);
            pedido.agregarDetalle(detalle);
        }

        BigDecimal descuento = calcularDescuento(
                subtotal, clienteEmail, codigoDescuento
        );

        pedido.setSubtotal(subtotal);
        pedido.setDescuento(descuento);
        pedido.setDespacho(COSTO_DESPACHO);
        pedido.setTotal(subtotal.subtract(descuento).add(COSTO_DESPACHO));

        return pedidoRepository.save(pedido);
    }

    private BigDecimal calcularDescuento(
            BigDecimal subtotal,
            String email,
            String codigoDescuento
    ) {
        String codigo = codigoDescuento == null
                ? ""
                : codigoDescuento.trim().toUpperCase(Locale.ROOT);

        boolean esDuoc = email != null
                && email.toLowerCase(Locale.ROOT).endsWith("@duocuc.cl");

        int porcentaje = esDuoc ? 20 : 0;

        if (codigo.equals("FELICES50")) {
            porcentaje = Math.max(porcentaje, 10);
        } else if (codigo.equals("DUOCUMPLE") && esDuoc) {
            porcentaje = Math.max(porcentaje, 20);
        } else if (!codigo.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El código de descuento no es válido."
            );
        }

        return subtotal.multiply(BigDecimal.valueOf(porcentaje))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaCreacionDesc();
    }

    public List<Pedido> listarPorCliente(String email) {
        return pedidoRepository.findByClienteEmailIgnoreCaseOrderByFechaCreacionDesc(email);
    }

    public Pedido buscarPorCodigoCliente(String email, String codigo) {
        Pedido pedido = pedidoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el pedido."));

        if (!pedido.getClienteEmail().equalsIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No se encontró el pedido."
            );
        }
        return pedido;
    }

    public record ItemPedido(String productoId, Integer cantidad) {
    }
}