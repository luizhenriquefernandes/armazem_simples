import { Component } from '@angular/core';
import { ClienteComponent } from './components/cliente/cliente.component'; // tela de clientes

@Component({
  imports: [ClienteComponent], // permite usar <app-cliente /> no app.html
  selector: 'app-root',
  templateUrl: './app.html',
})
export class App {}
