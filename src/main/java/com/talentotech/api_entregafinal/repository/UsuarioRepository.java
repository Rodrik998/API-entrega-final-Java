package com.talentotech.api_entregafinal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.talentotech.api_entregafinal.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

}