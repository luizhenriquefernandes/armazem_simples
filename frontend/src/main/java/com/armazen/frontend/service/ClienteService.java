package com.armazen.frontend.service;

import com.armazen.frontend.dto.ClienteRecordDTO;
import com.armazen.frontend.model.Cliente;
import com.armazen.frontend.repository.ClienteRepository;
import com.armazen.frontend.infra.exception.ClienteNaoEncontradoException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public Cliente salvar(ClienteRecordDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome());
        return repository.save(cliente);
    }

    public List<Cliente> listarTodos() {
        return repository.findAll();
    }

    public Cliente buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente com ID " + id + " não encontrado!"));
    }

    public Cliente atualizar(Long id, ClienteRecordDTO dto) {
        Cliente clienteExistente = this.buscarPorId(id);
        clienteExistente.setNome(dto.nome());
        return repository.save(clienteExistente);
    }

    public void excluir(Long id) {
        Cliente clienteExistente = this.buscarPorId(id);
        repository.delete(clienteExistente);
    }
}