import { Injectable, inject } from '@angular/core'; // Injectable: registra a classe como serviço; inject: pede dependências
import { HttpClient } from '@angular/common/http'; // cliente HTTP do Angular
import { Observable } from 'rxjs'; // tipo de retorno assíncrono das chamadas
import { Cliente } from '../models/cliente.model';

// providedIn: 'root' => uma única instância compartilhada em toda a aplicação.
@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly http = inject(HttpClient); // injeta o HttpClient
  private readonly API_URL = 'http://localhost:8080/clientes'; // rota base do Spring Boot

  // GET /clientes
  listar(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(this.API_URL);
  }

  // GET /clientes/{id}
  buscarPorId(id: number): Observable<Cliente> {
    return this.http.get<Cliente>(`${this.API_URL}/${id}`);
  }

  // POST /clientes  (corpo = JSON do cliente)
  cadastrar(cliente: Cliente): Observable<Cliente> {
    return this.http.post<Cliente>(this.API_URL, cliente);
  }

  // PUT /clientes/{id}
  atualizar(id: number, cliente: Cliente): Observable<Cliente> {
    return this.http.put<Cliente>(`${this.API_URL}/${id}`, cliente);
  }

  // DELETE /clientes/{id}  (resposta 204 sem corpo)
  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${id}`);
  }
}
