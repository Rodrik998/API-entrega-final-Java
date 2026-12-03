
package com.talentotech.api_entregafinal.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.talentotech.api_entregafinal.model.Usuario;
import com.talentotech.api_entregafinal.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.talentotech.api_entregafinal.model.EstadoPedido;
import com.talentotech.api_entregafinal.model.LineaPedido;
import com.talentotech.api_entregafinal.model.Pedido;
import com.talentotech.api_entregafinal.model.Producto;
import com.talentotech.api_entregafinal.repository.PedidoRepository;
import com.talentotech.api_entregafinal.repository.ProductoRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                        ProductoRepository productoRepository,
                        UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

@Transactional
public Pedido crearPedido(List<LineaPedido> lineas, int usuarioId) {
    Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new IllegalArgumentException(
                    "No existe el usuario con ID " + usuarioId));


        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException(
                    "No se puede crear un pedido vacío.");
        }

        Map<Integer, LineaPedido> lineasConsolidadas = new LinkedHashMap<>();

        // Validar y consolidar productos repetidos.
        for (LineaPedido linea : lineas) {

            if (linea == null || linea.getProducto() == null) {
                throw new IllegalArgumentException(
                        "El pedido contiene una línea inválida.");
            }

            int idProducto = linea.getProducto().getId();
            int cantidad = linea.getCantidad();

            if (cantidad <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor a cero.");
            }

            Producto producto = productoRepository.findById(idProducto)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe el producto con ID " + idProducto));

            LineaPedido existente = lineasConsolidadas.get(idProducto);

            if (existente != null) {
                existente.setCantidad(
                        existente.getCantidad() + cantidad);
            } else {
                lineasConsolidadas.put(
                        idProducto,
                        new LineaPedido(producto, cantidad));
            }
        }

        // Comprobar el stock antes de crear el pedido.
        for (LineaPedido linea : lineasConsolidadas.values()) {

            Producto producto = linea.getProducto();

            if (linea.getCantidad() > producto.getStock()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para " + producto.getNombre()
                        + ". Disponible: " + producto.getStock());
            }
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);

        for (LineaPedido linea : lineasConsolidadas.values()) {
            pedido.agregarLinea(linea);
        }

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido confirmarPedido(int idPedido) {

        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El pedido no existe."));

        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new IllegalArgumentException(
                    "El pedido no está pendiente.");
        }

        // Volver a comprobar todo el stock antes de descontarlo.
        for (LineaPedido linea : pedido.getLineas()) {

            int idProducto = linea.getProducto().getId();

            Producto producto = productoRepository.findById(idProducto)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe el producto con ID " + idProducto));

            if (linea.getCantidad() > producto.getStock()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para " + producto.getNombre()
                        + ". Disponible: " + producto.getStock());
            }
        }

        // Descontar stock solamente después de validar todas las líneas.
        for (LineaPedido linea : pedido.getLineas()) {

            Producto producto = productoRepository.findById(
                    linea.getProducto().getId()).orElseThrow();

            producto.setStock(
                    producto.getStock() - linea.getCantidad());

            productoRepository.save(producto);
        }

        pedido.setEstado(EstadoPedido.CONFIRMADO);

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido descartarPedido(int idPedido) {

        Pedido pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El pedido no existe."));

        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new IllegalArgumentException(
                    "Solo se pueden descartar pedidos pendientes.");
        }

        pedido.setEstado(EstadoPedido.CANCELADO);

        return pedidoRepository.save(pedido);
    }

    @Transactional
public Pedido enviarPedido(int idPedido) {

    Pedido pedido = pedidoRepository.findById(idPedido)
            .orElseThrow(() -> new IllegalArgumentException(
                    "El pedido no existe."));

    if (pedido.getEstado() != EstadoPedido.CONFIRMADO) {
        throw new IllegalArgumentException(
                "Solo se pueden enviar pedidos confirmados.");
    }

    pedido.setEstado(EstadoPedido.ENVIADO);

    return pedidoRepository.save(pedido);
}

@Transactional
public Pedido entregarPedido(int idPedido) {

    Pedido pedido = pedidoRepository.findById(idPedido)
            .orElseThrow(() -> new IllegalArgumentException(
                    "El pedido no existe."));

    if (pedido.getEstado() != EstadoPedido.ENVIADO) {
        throw new IllegalArgumentException(
                "Solo se pueden entregar pedidos enviados.");
    }

    pedido.setEstado(EstadoPedido.ENTREGADO);

    return pedidoRepository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPedidos() {
        return pedidoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Pedido obtenerPorId(int idPedido) {
        return pedidoRepository.findById(idPedido).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPedidosPorUsuario(int usuarioId) {

        if (!usuarioRepository.existsById(usuarioId)) {
            throw new IllegalArgumentException(
                    "No existe el usuario con ID " + usuarioId);
        }

        return pedidoRepository.findByUsuario_Id(usuarioId);
    }
}
