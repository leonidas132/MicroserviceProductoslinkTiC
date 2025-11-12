package com.linktic.microservice.productos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.linktic.microservice.productos.model.entity.Productos;

@Repository
public interface ProductoRepository extends JpaRepository<Productos, Long> {
}
