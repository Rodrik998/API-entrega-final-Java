package com.talentotech.api_entregafinal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import com.talentotech.api_entregafinal.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    List<Pedido> findByUsuario_Id(int usuarioId);
}