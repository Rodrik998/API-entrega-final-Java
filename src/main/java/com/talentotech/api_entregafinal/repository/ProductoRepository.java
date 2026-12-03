package com.talentotech.api_entregafinal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentotech.api_entregafinal.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByStockLessThanEqual(int stock);
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}