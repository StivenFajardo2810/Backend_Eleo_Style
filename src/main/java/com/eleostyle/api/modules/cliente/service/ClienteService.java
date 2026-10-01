package com.eleostyle.api.modules.cliente.service;

import com.eleostyle.api.common.dto.PageResponse;
import com.eleostyle.api.modules.cliente.dto.ClienteDTO;
import com.eleostyle.api.modules.cliente.dto.CreateClienteRequest;
import com.eleostyle.api.modules.cliente.dto.UpdateClienteRequest;
import com.eleostyle.api.modules.cliente.entity.Cliente;
import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import com.eleostyle.api.common.exception.BusinessRuleException;
import com.eleostyle.api.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteDTO> listarTodos() {
        return clienteRepository.findAll().stream()
                .map(ClienteDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteDTO obtenerPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));
        return ClienteDTO.fromEntity(cliente);
    }

    @Transactional
    public ClienteDTO crear(CreateClienteRequest request) {
        if (clienteRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Ya existe un cliente con el email: " + request.getEmail());
        }
        if (clienteRepository.existsByTelefono(request.getTelefono())) {
            throw new BusinessRuleException("Ya existe un cliente con el teléfono: " + request.getTelefono());
        }
        Cliente cliente = new Cliente();
        cliente.setNombre(request.getNombre());
        cliente.setTelefono(request.getTelefono());
        cliente.setEmail(request.getEmail().toLowerCase().trim());
        cliente.setDireccion(request.getDireccion());
        cliente.setObservaciones(request.getObservaciones());
        Cliente guardado = clienteRepository.save(cliente);
        return ClienteDTO.fromEntity(guardado);
    }

    @Transactional
    public ClienteDTO actualizar(Long id, UpdateClienteRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", "id", id));
        if (!cliente.getEmail().equalsIgnoreCase(request.getEmail()) && clienteRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Ya existe otro cliente con el email: " + request.getEmail());
        }
        if (!cliente.getTelefono().equals(request.getTelefono()) && clienteRepository.existsByTelefono(request.getTelefono())) {
            throw new BusinessRuleException("Ya existe otro cliente con el teléfono: " + request.getTelefono());
        }
        cliente.setNombre(request.getNombre());
        cliente.setTelefono(request.getTelefono());
        cliente.setEmail(request.getEmail().toLowerCase().trim());
        cliente.setDireccion(request.getDireccion());
        cliente.setObservaciones(request.getObservaciones());
        Cliente actualizado = clienteRepository.save(cliente);
        return ClienteDTO.fromEntity(actualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cliente", "id", id);
        }
        clienteRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public PageResponse<ClienteDTO> buscarPaginado(String termino, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Cliente> pagina = clienteRepository.buscarPorFiltro(termino, pageable);
        return PageResponse.fromPage(pagina.map(ClienteDTO::fromEntity));
    }
}
