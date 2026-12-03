package com.talentotech.api_entregafinal.dto;

import java.util.List;

public class PedidoResponse {

    private int id;
    private double total;
    private String estado;
    private List<LineaPedidoResponse> lineas;

    public PedidoResponse() {
    }

    public PedidoResponse(int id, double total, String estado,
                          List<LineaPedidoResponse> lineas) {
        this.id = id;
        this.total = total;
        this.estado = estado;
        this.lineas = lineas;
    }

    public int getId() {
        return id;
    }

    public double getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public List<LineaPedidoResponse> getLineas() {
        return lineas;
    }

    public static class LineaPedidoResponse {

        private int productoId;
        private String nombreProducto;
        private int cantidad;
        private double subtotal;

        public LineaPedidoResponse() {
        }

        public LineaPedidoResponse(int productoId, String nombreProducto,
                                   int cantidad, double subtotal) {
            this.productoId = productoId;
            this.nombreProducto = nombreProducto;
            this.cantidad = cantidad;
            this.subtotal = subtotal;
        }

        public int getProductoId() {
            return productoId;
        }

        public String getNombreProducto() {
            return nombreProducto;
        }

        public int getCantidad() {
            return cantidad;
        }

        public double getSubtotal() {
            return subtotal;
        }
    }
}