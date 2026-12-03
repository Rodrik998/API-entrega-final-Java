
package com.talentotech.api_entregafinal.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.talentotech.api_entregafinal.dto.PedidoRequest;
import com.talentotech.api_entregafinal.dto.PedidoResponse;
import com.talentotech.api_entregafinal.model.LineaPedido;
import com.talentotech.api_entregafinal.model.Pedido;
import com.talentotech.api_entregafinal.model.Producto;
import com.talentotech.api_entregafinal.service.PedidoService;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Crear un pedido
    @PostMapping
    public ResponseEntity<PedidoResponse> crearPedido(
            @RequestBody PedidoRequest request) {

        List<LineaPedido> lineas = request.getLineas().stream()
                .map(linea -> {
                    Producto producto = new Producto();
                    producto.setId(linea.getProductoId());

                    return new LineaPedido(producto, linea.getCantidad());
                })
                .toList();

        Pedido pedido = pedidoService.crearPedido(
            lineas,
            request.getUsuarioId()
        );

        return ResponseEntity.status(201).body(convertirRespuesta(pedido));
    }

    // Listar todos los pedidos
    @GetMapping
    public List<PedidoResponse> listarPedidos() {
        return pedidoService.listarPedidos()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    // Obtener un pedido por ID
    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> obtenerPorId(
            @PathVariable int id) {

        Pedido pedido = pedidoService.obtenerPorId(id);

        if (pedido == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertirRespuesta(pedido));
    }

    // Confirmar un pedido
    @PutMapping("/{id}/confirmar")
    public ResponseEntity<PedidoResponse> confirmarPedido(
            @PathVariable int id) {

        Pedido pedido = pedidoService.confirmarPedido(id);

        return ResponseEntity.ok(convertirRespuesta(pedido));
    }

    // Cancelar un pedido pendiente
    @PutMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponse> cancelarPedido(
            @PathVariable int id) {

        Pedido pedido = pedidoService.descartarPedido(id);

        return ResponseEntity.ok(convertirRespuesta(pedido));
    }


        @PutMapping("/{id}/enviar")
    public PedidoResponse enviarPedido(@PathVariable int id) {
        Pedido pedido = pedidoService.enviarPedido(id);
        return convertirRespuesta(pedido);
    }

    @PutMapping("/{id}/entregar")
    public PedidoResponse entregarPedido(@PathVariable int id) {
        Pedido pedido = pedidoService.entregarPedido(id);
        return convertirRespuesta(pedido);
    }

    // Convertir la entidad Pedido en su DTO de respuesta
    private PedidoResponse convertirRespuesta(Pedido pedido) {

        List<PedidoResponse.LineaPedidoResponse> lineas = pedido.getLineas()
                .stream()
                .map(linea -> new PedidoResponse.LineaPedidoResponse(
                        linea.getProducto().getId(),
                        linea.getProducto().getNombre(),
                        linea.getCantidad(),
                        linea.calcularSubtotal()))
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getTotal(),
                pedido.getEstado().name(),
                lineas);
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<PedidoResponse> listarPedidosPorUsuario(
            @PathVariable int usuarioId) {

        return pedidoService.listarPedidosPorUsuario(usuarioId)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

}
