package com.armazen.backend.controller;

import com.armazen.backend.infra.exception.ClienteNaoEncontradoException;
import com.armazen.backend.infra.exception.GlobaleExceptionHandler;
import com.armazen.backend.model.Cliente;
import com.armazen.backend.service.ClienteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes da camada web: o ClienteController + o GlobaleExceptionHandler,
 * com o ClienteService simulado (Mockito). Não precisa de banco nem de servidor.
 * Reproduz automaticamente os testes que foram feitos à mão no Swagger.
 */
class ClienteControllerTest {

    private ClienteService service;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        service = Mockito.mock(ClienteService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ClienteController(service))
                .setControllerAdvice(new GlobaleExceptionHandler())
                .build();
    }

    private Cliente cliente(long id, String nome) {
        Cliente c = new Cliente();
        c.setId_cliente(id);
        c.setNome(nome);
        return c;
    }

    @Test
    void listar_deveRetornar200ComALista() throws Exception {
        when(service.listarTodos()).thenReturn(List.of(cliente(1, "João"), cliente(2, "Maria")));

        mvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nome").value("João"));
    }

    @Test
    void buscarPorId_existente_deveRetornar200() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(cliente(1, "João"));

        mvc.perform(get("/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id_cliente").value(1))
                .andExpect(jsonPath("$.nome").value("João"));
    }

    @Test
    void buscarPorId_inexistente_deveRetornar404ComMensagem() throws Exception {
        when(service.buscarPorId(9999L))
                .thenThrow(new ClienteNaoEncontradoException("Cliente com ID 9999 não encontrado!"));

        mvc.perform(get("/clientes/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Cliente com ID 9999 não encontrado!"));
    }

    @Test
    void buscarPorId_naoNumerico_deveRetornar400() throws Exception {
        mvc.perform(get("/clientes/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void criar_nomeValido_deveRetornar201() throws Exception {
        when(service.salvar(any())).thenReturn(cliente(6, "Ana Costa"));

        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Ana Costa\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id_cliente").value(6))
                .andExpect(jsonPath("$.nome").value("Ana Costa"));
    }

    @Test
    void criar_campoExtra_deveSerIgnoradoERetornar201() throws Exception {
        when(service.salvar(any())).thenReturn(cliente(7, "Extra"));

        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Extra\", \"x\": 1}"))
                .andExpect(status().isCreated());
    }

    @Test
    void criar_nomeVazio_deveRetornar400ComErroNoCampo() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erros.nome").value("O nome do cliente é obrigatório"));
    }

    @Test
    void criar_nomeSoComEspacos_deveRetornar400() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").exists());
    }

    @Test
    void criar_semCampoNome_deveRetornar400() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").exists());
    }

    @Test
    void criar_nomeNulo_deveRetornar400() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": null}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void criar_jsonInvalido_deveRetornar400() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content("{nome:"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void criar_semCorpo_deveRetornar400() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void criar_contentTypeTexto_deveRetornar415() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void atualizar_valido_deveRetornar200() throws Exception {
        when(service.atualizar(eq(6L), any())).thenReturn(cliente(6, "Ana Costa Oliveira"));

        mvc.perform(put("/clientes/6").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Ana Costa Oliveira\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Costa Oliveira"));
    }

    @Test
    void atualizar_idInexistente_deveRetornar404() throws Exception {
        when(service.atualizar(eq(9999L), any()))
                .thenThrow(new ClienteNaoEncontradoException("Cliente com ID 9999 não encontrado!"));

        mvc.perform(put("/clientes/9999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Teste\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Cliente com ID 9999 não encontrado!"));
    }

    @Test
    void atualizar_nomeVazio_deveRetornar400() throws Exception {
        mvc.perform(put("/clientes/5").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.nome").exists());
    }

    @Test
    void excluir_existente_deveRetornar204SemCorpo() throws Exception {
        mvc.perform(delete("/clientes/6"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void excluir_inexistente_deveRetornar404() throws Exception {
        doThrow(new ClienteNaoEncontradoException("Cliente com ID 9999 não encontrado!"))
                .when(service).excluir(9999L);

        mvc.perform(delete("/clientes/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void metodoNaoPermitido_deveRetornar405() throws Exception {
        mvc.perform(patch("/clientes/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"x\"}"))
                .andExpect(status().isMethodNotAllowed());
    }
}
