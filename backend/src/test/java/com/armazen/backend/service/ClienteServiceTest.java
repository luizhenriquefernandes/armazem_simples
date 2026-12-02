package com.armazen.backend.service;

import com.armazen.backend.dto.ClienteRecordDTO;
import com.armazen.backend.infra.exception.ClienteNaoEncontradoException;
import com.armazen.backend.model.Cliente;
import com.armazen.backend.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Testes unitários do ClienteService, com o repositório simulado (sem banco). */
class ClienteServiceTest {

    private ClienteRepository repository;
    private ClienteService service;

    @BeforeEach
    void preparar() {
        repository = Mockito.mock(ClienteRepository.class);
        service = new ClienteService(repository);
    }

    private Cliente cliente(long id, String nome) {
        Cliente c = new Cliente();
        c.setId_cliente(id);
        c.setNome(nome);
        return c;
    }

    @Test
    void salvar_devePersistirONomeInformado() {
        when(repository.save(any(Cliente.class))).thenAnswer(i -> {
            Cliente c = i.getArgument(0);
            c.setId_cliente(1L);
            return c;
        });

        Cliente salvo = service.salvar(new ClienteRecordDTO("Ana"));

        assertEquals(1L, salvo.getId_cliente());
        assertEquals("Ana", salvo.getNome());
    }

    @Test
    void listarTodos_deveRetornarOQueORepositorioDevolve() {
        when(repository.findAll()).thenReturn(List.of(cliente(1, "A"), cliente(2, "B")));

        assertEquals(2, service.listarTodos().size());
    }

    @Test
    void buscarPorId_existente_deveRetornarOCliente() {
        when(repository.findById(1L)).thenReturn(Optional.of(cliente(1, "A")));

        assertEquals("A", service.buscarPorId(1L).getNome());
    }

    @Test
    void buscarPorId_inexistente_deveLancarExcecaoComMensagem() {
        when(repository.findById(9999L)).thenReturn(Optional.empty());

        ClienteNaoEncontradoException ex = assertThrows(ClienteNaoEncontradoException.class,
                () -> service.buscarPorId(9999L));
        assertEquals("Cliente com ID 9999 não encontrado!", ex.getMessage());
    }

    @Test
    void atualizar_deveTrocarONomeESalvar() {
        when(repository.findById(6L)).thenReturn(Optional.of(cliente(6, "Ana")));
        when(repository.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));

        Cliente atualizado = service.atualizar(6L, new ClienteRecordDTO("Ana Oliveira"));

        assertEquals("Ana Oliveira", atualizado.getNome());
        assertEquals(6L, atualizado.getId_cliente());
    }

    @Test
    void atualizar_inexistente_deveLancarExcecaoESemSalvar() {
        when(repository.findById(9999L)).thenReturn(Optional.empty());

        assertThrows(ClienteNaoEncontradoException.class,
                () -> service.atualizar(9999L, new ClienteRecordDTO("X")));
        verify(repository, never()).save(any());
    }

    @Test
    void excluir_existente_deveChamarDelete() {
        Cliente c = cliente(6, "Ana");
        when(repository.findById(6L)).thenReturn(Optional.of(c));

        service.excluir(6L);

        verify(repository).delete(c);
    }

    @Test
    void excluir_inexistente_deveLancarExcecaoESemDeletar() {
        when(repository.findById(9999L)).thenReturn(Optional.empty());

        assertThrows(ClienteNaoEncontradoException.class, () -> service.excluir(9999L));
        verify(repository, never()).delete(any());
    }
}
