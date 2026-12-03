package com.talentotech.api_entregafinal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.talentotech.api_entregafinal.model.Usuario;
import com.talentotech.api_entregafinal.repository.UsuarioRepository;

import java.util.List;

import com.talentotech.api_entregafinal.dto.PedidoResponse;
import com.talentotech.api_entregafinal.model.Pedido;
import com.talentotech.api_entregafinal.service.PedidoService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final PedidoService pedidoService;

    public UsuarioController(UsuarioRepository usuarioRepository, PedidoService pedidoService) {
        this.usuarioRepository = usuarioRepository;
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<Usuario> crearUsuario(
            @RequestBody Usuario usuario) {

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return ResponseEntity.status(201).body(usuarioGuardado);
    }

    @GetMapping("/{usuarioId}/pedidos")
    public List<PedidoResponse> listarPedidosPorUsuario(@PathVariable int usuarioId) {
        return pedidoService.listarPedidosPorUsuario(usuarioId)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    private PedidoResponse convertirRespuesta(Pedido pedido) {
        List<PedidoResponse.LineaPedidoResponse> lineas = pedido.getLineas().stream()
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
}