package com.talentotech.api_entregafinal.dto;

import java.util.List;

public class PedidoRequest {

    private List<LineaPedidoRequest> lineas;

    private int usuarioId;

    public PedidoRequest() {
    }

    public List<LineaPedidoRequest> getLineas() {
        return lineas;
    }

    public void setLineas(List<LineaPedidoRequest> lineas) {
        this.lineas = lineas;
    }

    public int getUsuarioId() {
    return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public static class LineaPedidoRequest {

        private int productoId;
        private int cantidad;

        public LineaPedidoRequest() {
        }

        public int getProductoId() {
            return productoId;
        }

        public void setProductoId(int productoId) {
            this.productoId = productoId;
        }

        public int getCantidad() {
            return cantidad;
        }

        public void setCantidad(int cantidad) {
            this.cantidad = cantidad;
        }
    }
}