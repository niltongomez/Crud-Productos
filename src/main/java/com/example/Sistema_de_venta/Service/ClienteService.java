package com.example.Sistema_de_venta.Service;

import com.example.Sistema_de_venta.Entity.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteService {
    Cliente guardar(Cliente cliente);
    List<Cliente> obtenerTodos();
    Optional<Cliente> obtenerPorId(Long id);
    Cliente actualizar(Long id, Cliente cliente);
    void eliminar(Long id);
    Optional<Cliente> buscarPorEmail(String email);
    Optional<Cliente> buscarPorDni(String dni);
}
