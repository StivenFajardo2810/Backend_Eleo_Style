package com.eleostyle.api.modules.cliente.service;

import com.eleostyle.api.common.dto.PageResponse;
import com.eleostyle.api.common.exception.BusinessRuleException;
import com.eleostyle.api.common.exception.ResourceNotFoundException;
import com.eleostyle.api.modules.cliente.dto.ClienteDTO;
import com.eleostyle.api.modules.cliente.dto.CreateClienteRequest;
import com.eleostyle.api.modules.cliente.dto.UpdateClienteRequest;
import com.eleostyle.api.modules.cliente.entity.Cliente;
import com.eleostyle.api.modules.cliente.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente(1L, "Laura Restrepo", "3009876543", "laura@example.com", "Cra 10 #20-30", "Detalle");
    }

    @Test
    @DisplayName("Debe listar todos los clientes")
    void debeListarTodosLosClientes() {
        when(clienteRepository.findAll()).thenReturn(List.of(cliente));

        List<ClienteDTO> resultado = clienteService.listarTodos();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Laura Restrepo");
        verify(clienteRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debe obtener cliente por ID existente")
    void debeObtenerPorIdExistente() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));

        ClienteDTO resultado = clienteService.obtenerPorId(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Debe lanzar excepción si cliente no existe por ID")
    void debeLanzarExcepcionCuandoNoExiste() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.obtenerPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Debe crear un cliente cuando no hay duplicados de email o teléfono")
    void debeCrearClienteExitosamente() {
        CreateClienteRequest request = new CreateClienteRequest("Nuevo Cliente", "3111111111", "nuevo@example.com", "Calle 1", "Nota");

        when(clienteRepository.existsByEmail("nuevo@example.com")).thenReturn(false);
        when(clienteRepository.existsByTelefono("3111111111")).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente guardado = invocation.getArgument(0);
            guardado.setId(10L);
            return guardado;
        });

        ClienteDTO creado = clienteService.crear(request);

        assertThat(creado.getId()).isEqualTo(10L);
        assertThat(creado.getNombre()).isEqualTo("Nuevo Cliente");
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    @DisplayName("Debe rechazar creación si email ya existe")
    void debeRechazarCreacionEmailDuplicado() {
        CreateClienteRequest request = new CreateClienteRequest("Duplicado", "3111111111", "laura@example.com", "Calle 1", null);

        when(clienteRepository.existsByEmail("laura@example.com")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.crear(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("email");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe buscar clientes paginados")
    void debeBuscarPaginado() {
        Pageable pageable = PageRequest.of(0, 5);
        Page<Cliente> pagina = new PageImpl<>(List.of(cliente), pageable, 1);

        when(clienteRepository.buscarPorFiltro(eq("Laura"), any(Pageable.class))).thenReturn(pagina);

        PageResponse<ClienteDTO> respuesta = clienteService.buscarPaginado("Laura", 0, 5);

        assertThat(respuesta.getContent()).hasSize(1);
        assertThat(respuesta.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Debe eliminar cliente por ID existente")
    void debeEliminarCliente() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        doNothing().when(clienteRepository).deleteById(1L);

        clienteService.eliminar(1L);

        verify(clienteRepository, times(1)).deleteById(1L);
    }
}
