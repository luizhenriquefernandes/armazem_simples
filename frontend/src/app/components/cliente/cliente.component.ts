import { Component, OnInit, inject, signal } from '@angular/core'; // signal: estado reativo (a tela atualiza sozinha)
import { FormsModule } from '@angular/forms'; // habilita [(ngModel)] nos inputs
import { HttpErrorResponse } from '@angular/common/http';
import { ClienteService } from '../../services/cliente.service';
import { Cliente, ErroApi } from '../../models/cliente.model';

@Component({
  selector: 'app-cliente', // tag usada no app.html: <app-cliente />
  imports: [FormsModule],
  templateUrl: './cliente.component.html',
})
export class ClienteComponent implements OnInit {
  private readonly service = inject(ClienteService);

  // ----- Estado da tela (cada signal é lido na view como clientes(), etc.) -----
  clientes = signal<Cliente[]>([]); // linhas exibidas na tabela
  carregando = signal(false); // true enquanto espera o backend
  modoEdicao = signal(false); // false = cadastrando, true = editando
  mensagemSucesso = signal('');
  mensagemErro = signal('');
  filtroAtivo = signal(false); // true quando a tabela mostra resultado de uma consulta

  // Campos ligados aos inputs via ngModel (valores simples, não precisam ser signal)
  nome = '';
  idEdicao?: number;
  termoBusca = '';

  // Roda uma vez ao abrir a tela: carrega a lista inicial.
  ngOnInit(): void {
    this.carregarClientes();
  }

  // GET /clientes: busca todos os clientes.
  carregarClientes(): void {
    this.carregando.set(true);
    this.filtroAtivo.set(false);
    this.service.listar().subscribe({
      next: (dados) => {
        this.clientes.set(dados);
        this.carregando.set(false);
      },
      error: (err) => {
        this.tratarErro(err, 'Erro ao conectar ao servidor backend.');
        this.carregando.set(false);
      },
    });
  }

  // Consulta (lupa): número => GET /clientes/{id}; texto => filtra por nome (total ou parcial).
  consultar(): void {
    this.limparMensagens();
    const termo = this.termoBusca.trim();
    if (!termo) {
      this.carregarClientes(); // campo vazio = volta a listar tudo
      return;
    }
    this.carregando.set(true);
    this.filtroAtivo.set(true);

    if (/^\d+$/.test(termo)) {
      // Só dígitos: busca pela chave primária usando o endpoint GET /clientes/{id}
      this.service.buscarPorId(Number(termo)).subscribe({
        next: (c) => {
          this.clientes.set([c]);
          this.carregando.set(false);
        },
        error: (err) => {
          this.clientes.set([]); // 404 => nenhum resultado
          this.tratarErro(err, 'Cliente não encontrado.');
          this.carregando.set(false);
        },
      });
    } else {
      // Texto: o backend não tem endpoint de busca por nome, então buscamos a lista (GET)
      // e filtramos aqui ignorando maiúsculas/acentos; "contém" cobre nome total ou parcial.
      const normaliza = (s: string) => s.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase();
      this.service.listar().subscribe({
        next: (dados) => {
          this.clientes.set(dados.filter((c) => normaliza(c.nome).includes(normaliza(termo))));
          this.carregando.set(false);
        },
        error: (err) => {
          this.tratarErro(err, 'Erro ao consultar clientes.');
          this.carregando.set(false);
        },
      });
    }
  }

  // Limpa a consulta e volta à lista completa.
  limparBusca(): void {
    this.termoBusca = '';
    this.limparMensagens();
    this.carregarClientes();
  }

  // Botão salvar: decide entre PUT (editando) e POST (novo).
  salvar(): void {
    this.limparMensagens();
    if (!this.nome.trim()) {
      this.mensagemErro.set('Por favor, informe o nome do cliente.');
      return;
    }
    const cliente: Cliente = { id_cliente: this.idEdicao, nome: this.nome.trim() };

    if (this.modoEdicao() && this.idEdicao) {
      this.service.atualizar(this.idEdicao, cliente).subscribe({
        next: () => {
          this.cancelarEdicao();
          this.mensagemSucesso.set('Cliente atualizado com sucesso!');
          this.carregarClientes();
        },
        error: (err) => this.tratarErro(err, 'Erro ao atualizar dados do cliente.'),
      });
    } else {
      this.service.cadastrar({ nome: cliente.nome }).subscribe({
        next: () => {
          this.nome = '';
          this.mensagemSucesso.set('Cliente cadastrado com sucesso!');
          this.carregarClientes();
        },
        error: (err) => this.tratarErro(err, 'Erro ao cadastrar cliente.'),
      });
    }
  }

  // Lápis: copia o cliente para o formulário e entra em modo edição.
  prepararEdicao(c: Cliente): void {
    this.limparMensagens();
    this.modoEdicao.set(true);
    this.idEdicao = c.id_cliente;
    this.nome = c.nome;
    window.scrollTo({ top: 0, behavior: 'smooth' }); // sobe até o formulário
  }

  // Cancela a edição e limpa o formulário.
  cancelarEdicao(): void {
    this.modoEdicao.set(false);
    this.idEdicao = undefined;
    this.nome = '';
    this.limparMensagens();
  }

  // X: confirma e chama DELETE /clientes/{id}.
  excluir(c: Cliente): void {
    if (!c.id_cliente) return;
    if (confirm(`Deseja realmente remover "${c.nome}" do Armazém?`)) {
      this.limparMensagens();
      this.service.excluir(c.id_cliente).subscribe({
        next: () => {
          this.mensagemSucesso.set('Cliente excluído com sucesso!');
          this.filtroAtivo() ? this.consultar() : this.carregarClientes();
        },
        error: (err) => this.tratarErro(err, 'Erro ao excluir cliente.'),
      });
    }
  }

  // Traduz o erro HTTP (formato ErroApi do Spring) em mensagem amigável.
  private tratarErro(err: HttpErrorResponse, padrao: string): void {
    const apiErro = err.error as ErroApi | null;
    if (err.status === 0 || !apiErro) {
      this.mensagemErro.set(err.status === 0 ? 'Servidor Spring Boot inacessível na porta 8080.' : padrao);
    } else if (apiErro.erros?.['nome']) {
      this.mensagemErro.set(apiErro.erros['nome']);
    } else {
      this.mensagemErro.set(apiErro.mensagem ?? padrao);
    }
  }

  private limparMensagens(): void {
    this.mensagemSucesso.set('');
    this.mensagemErro.set('');
  }
}
