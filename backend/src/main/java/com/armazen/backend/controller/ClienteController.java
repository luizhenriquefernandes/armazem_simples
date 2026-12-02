package com.armazen.backend.controller;
import com.armazen.backend.dto.ClienteRecordDTO;
import com.armazen.backend.model.Cliente;
import com.armazen.backend.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes", description = "Cadastro, consulta, alteração e exclusão de clientes")
public class ClienteController {
    private final ClienteService service;
    public ClienteController(ClienteService service) {
        this.service = service;
    }
    @Operation(summary = "Listar todos os clientes")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    @GetMapping
    public ResponseEntity<List<Cliente>> listar() {
        return ResponseEntity.ok(service.listarTodos());
    }
    @Operation(summary = "Cadastrar um novo cliente")
    @ApiResponse(responseCode = "201", description = "Cliente criado")
    @ApiResponse(responseCode = "400", description = "Nome em branco (erro de validação)")
    @PostMapping
    public ResponseEntity<Cliente> criar(@RequestBody @Valid ClienteRecordDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }
    @Operation(summary = "Buscar cliente por ID")
    @ApiResponse(responseCode = "200", description = "Cliente encontrado")
    @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscarPorId(
            @Parameter(description = "Chave do cliente", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }
    @Operation(summary = "Atualizar um cliente")
    @ApiResponse(responseCode = "200", description = "Cliente atualizado")
    @ApiResponse(responseCode = "400", description = "Nome em branco (erro de validação)")
    @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    @PutMapping("/{id}")
    public ResponseEntity<Cliente> atualizar(
            @Parameter(description = "Chave do cliente", example = "1") @PathVariable Long id,
            @RequestBody @Valid ClienteRecordDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }
    @Operation(summary = "Excluir um cliente")
    @ApiResponse(responseCode = "204", description = "Cliente excluído (sem corpo)")
    @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Chave do cliente", example = "1") @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}