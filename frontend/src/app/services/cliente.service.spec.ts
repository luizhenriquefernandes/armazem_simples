import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ClienteService } from './cliente.service';

// Testa se o serviço chama a URL e o método HTTP corretos (sem backend real).
describe('ClienteService', () => {
  let service: ClienteService;
  let http: HttpTestingController;
  const URL = 'http://localhost:8080/clientes';

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ClienteService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify()); // garante que não sobrou requisição pendente

  it('listar() faz GET /clientes', () => {
    service.listar().subscribe((r) => expect(r.length).toBe(1));
    const req = http.expectOne(URL);
    expect(req.request.method).toBe('GET');
    req.flush([{ id_cliente: 1, nome: 'João' }]);
  });

  it('buscarPorId() faz GET /clientes/{id}', () => {
    service.buscarPorId(5).subscribe((r) => expect(r.nome).toBe('Maria'));
    const req = http.expectOne(`${URL}/5`);
    expect(req.request.method).toBe('GET');
    req.flush({ id_cliente: 5, nome: 'Maria' });
  });

  it('cadastrar() faz POST /clientes com o corpo', () => {
    service.cadastrar({ nome: 'Ana' }).subscribe();
    const req = http.expectOne(URL);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ nome: 'Ana' });
    req.flush({ id_cliente: 6, nome: 'Ana' });
  });

  it('atualizar() faz PUT /clientes/{id} com o corpo', () => {
    service.atualizar(6, { id_cliente: 6, nome: 'Ana Souza' }).subscribe();
    const req = http.expectOne(`${URL}/6`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body.nome).toBe('Ana Souza');
    req.flush({ id_cliente: 6, nome: 'Ana Souza' });
  });

  it('excluir() faz DELETE /clientes/{id}', () => {
    service.excluir(6).subscribe();
    const req = http.expectOne(`${URL}/6`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('propaga o erro 404 do backend', () => {
    let status = 0;
    service.buscarPorId(9999).subscribe({ error: (e) => (status = e.status) });
    http.expectOne(`${URL}/9999`).flush(
      { status: 404, mensagem: 'Cliente com ID 9999 não encontrado!' },
      { status: 404, statusText: 'Not Found' },
    );
    expect(status).toBe(404);
  });
});
