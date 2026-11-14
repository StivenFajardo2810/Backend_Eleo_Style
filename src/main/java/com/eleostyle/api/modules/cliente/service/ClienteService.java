package com.eleostyle.api.modules.cliente.service;

import com.eleostyle.api.modules.cliente.dto.ClienteDTO;
import com.eleostyle.api.modules.cliente.dto.ClienteRequest;
import com.eleostyle.api.modules.cliente.entity.Cliente;
import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteDTO> listarTodos() {
        return clienteRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClienteDTO obtenerPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
        return mapToDTO(cliente);
    }

    @Transactional
    public ClienteDTO crear(ClienteRequest request) {
        Cliente cliente = new Cliente(
                null,
                request.getNombre(),
                request.getTelefono(),
                request.getEmail(),
                request.getDireccion(),
                request.getObservaciones()
        );
        Cliente guardado = clienteRepository.save(cliente);
        return mapToDTO(guardado);
    }

    @Transactional
    public ClienteDTO actualizar(Long id, ClienteRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));

        cliente.setNombre(request.getNombre());
        cliente.setTelefono(request.getTelefono());
        cliente.setEmail(request.getEmail());
        cliente.setDireccion(request.getDireccion());
        cliente.setObservaciones(request.getObservaciones());

        Cliente actualizado = clienteRepository.save(cliente);
        return mapToDTO(actualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado");
        }
        clienteRepository.deleteById(id);
    }

    private ClienteDTO mapToDTO(Cliente c) {
        int totalPedidos = c.getPedidos() != null ? c.getPedidos().size() : 0;
        return new ClienteDTO(
                c.getId(),
                c.getNombre(),
                c.getTelefono(),
                c.getEmail(),
                c.getDireccion(),
                c.getObservaciones(),
                c.getFechaCreacion(),
                totalPedidos
        );
    }
}

