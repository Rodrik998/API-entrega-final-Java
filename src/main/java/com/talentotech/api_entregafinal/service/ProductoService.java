package com.talentotech.api_entregafinal.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.talentotech.api_entregafinal.model.Producto;
import com.talentotech.api_entregafinal.repository.ProductoRepository;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public Producto obtenerPorId(int id) {
        return productoRepository.findById(id).orElse(null);
    }

    public Producto actualizar(int id, Producto productoActualizado) {
        Producto productoExistente = obtenerPorId(id);

        if (productoExistente == null) {
            return null;
        }

        productoExistente.setNombre(productoActualizado.getNombre());
        productoExistente.setDescripcion(productoActualizado.getDescripcion());
        productoExistente.setPrecio(productoActualizado.getPrecio());
        productoExistente.setStock(productoActualizado.getStock());
        productoExistente.setCategoria(productoActualizado.getCategoria());
        productoExistente.setImagenUrl(productoActualizado.getImagenUrl());

        return productoRepository.save(productoExistente);
    }

    public boolean eliminar(int id) {
        if (!productoRepository.existsById(id)) {
            return false;
        }

        productoRepository.deleteById(id);
        return true;
    }

    public List<Producto> listarProductosConStockBajo(int stockMinimo) {
        return productoRepository.findByStockLessThanEqual(stockMinimo);
    }

    public List<Producto> buscarPorNombre(String nombre) {
    return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

}