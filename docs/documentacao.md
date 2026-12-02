# Armazém Clientes — Documentação do Frontend

Aplicação **Angular 22 + Tailwind CSS v4 + TypeScript** que conversa com o backend **Spring Boot + MariaDB** em `http://localhost:8080/clientes`.

## 1. Visão geral

### 1.1 O que a aplicação faz

| Ação | Botão | Chamada HTTP |
|---|---|---|
| Listar todos | 🔄 / abertura da tela | `GET /clientes` |
| Consultar por número (chave) | Lupa | `GET /clientes/{id}` |
| Consultar por nome (total ou parcial) | Lupa | `GET /clientes` + filtro no navegador |
| Cadastrar | Salvar | `POST /clientes` |
| Alterar | Lápis, depois Atualizar | `PUT /clientes/{id}` |
| Excluir | X | `DELETE /clientes/{id}` |

### 1.2 Estrutura de pastas

```
frontend/src
├── index.html                  página única (hospeda <app-root>)
├── main.ts                     ponto de entrada (inicia o Angular)
├── styles.css                  Tailwind + @theme (paleta, fonte, botões)
└── app
    ├── app.ts / app.html       componente raiz: só mostra <app-cliente />
    ├── app.config.ts           configuração global (HttpClient, rotas)
    ├── models
    │   └── cliente.model.ts    interfaces TypeScript
    ├── services
    │   └── cliente.service.ts  comunicação HTTP com o backend
    └── components/cliente
        ├── cliente.component.ts    lógica da tela
        └── cliente.component.html  visual (template + Tailwind)
```

### 1.3 Arquitetura em camadas

Cada camada tem uma única responsabilidade:

1. **Model** (`cliente.model.ts`): descreve o formato dos dados.
2. **Service** (`cliente.service.ts`): é o único que fala com a API.
3. **Component** (`.ts` + `.html`): controla o estado da tela e reage aos cliques.
4. **Estilos** (`styles.css`): define o design system.

Fluxo de uma ação: **clique → método do componente → service → backend → resposta → atualiza o signal → a tela se redesenha**.

---

## 2. Tailwind CSS v4 e o `@theme`

### 2.1 O que mudou em relação ao v3

No Tailwind v3 era preciso um `tailwind.config.js` e as diretivas `@tailwind base; @tailwind components; @tailwind utilities;`. No **v4** tudo é configurado **no próprio CSS**:

- `@import 'tailwindcss';` substitui as três diretivas.
- `@theme { ... }` substitui o `theme.extend` do arquivo de configuração.
- Os arquivos `tailwind.config.js` e `postcss.config.js` não são necessários. O projeto usa o `.postcssrc.json` com o plugin `@tailwindcss/postcss`.

### 2.2 Como o `@theme` funciona

Cada variável CSS declarada com um prefixo especial **gera utilitários automaticamente**:

| Variável no `@theme` | Utilitários gerados |
|---|---|
| `--color-violeta-500` | `bg-violeta-500`, `text-violeta-500`, `border-violeta-500`, `from-violeta-500`... |
| `--font-delius` | `font-delius` |
| `--shadow-flutua` | `shadow-flutua` |
| `--animate-flutuar` | `animate-flutuar` |

### 2.3 Explicação do `styles.css`, bloco a bloco

**Fonte e Tailwind**

```css
@import url('https://fonts.googleapis.com/css2?family=Delius&display=swap');
@import 'tailwindcss';
```

- A 1ª linha baixa a fonte **Delius** do Google (`display=swap` mostra texto com fonte reserva enquanto carrega).
- A 2ª carrega o Tailwind. Imports de `url()` precisam vir primeiro.

**Paleta de cores**

```css
@theme {
  --font-delius: 'Delius', 'Comic Sans MS', cursive, sans-serif;
  --color-magenta-500: #d91fb4;
  --color-rosa-500: #ff4f8b;
  --color-verde-500: #22c56b;
  --color-azul-500: #1e93f0;
  --color-violeta-500: #7c4dff;
  --color-tinta: #000000;
  --color-papel: #fff8fd;
}
```

- Cinco famílias de cor, cada uma com os tons **100** (fundo claro), **400** (preenchimento dos botões), **500** (destaque) e **600** (escuro).
- `--color-tinta` é o preto usado em todo o texto, e `--color-papel` é o fundo claro, que garante contraste.
- A fonte tem alternativas caso o Google Fonts esteja indisponível.

**Sombras e animação (antes "antigravity")**

```css
--shadow-flutua: 0 14px 28px -8px rgb(124 77 255 / 0.25), ...;
--shadow-flutua-forte: 0 22px 40px -10px ...;
--animate-flutuar: flutuar 4s ease-in-out infinite;
@keyframes flutuar {
  0%, 100% { transform: translateY(0); }
  50%      { transform: translateY(-6px); }
}
```

- Sombras em duas camadas dão a sensação de elevação (`flutua` é o normal e `flutua-forte` é o do hover).
- `@keyframes flutuar` sobe 6px e volta. Os 4s, o `ease-in-out` e o `infinite` formam um movimento suave e contínuo.

**Camada `base`**

```css
@layer base { body { font-family: var(--font-delius); color: var(--color-tinta); ... } }
```

Aplica a fonte e o texto preto ao `<body>`. O fundo usa cinco `radial-gradient`, um com cada cor da paleta, e `background-attachment: fixed` mantém o fundo parado ao rolar.

**Camada `components`: o botão `.btn-arco`**

```css
.btn-arco {
  --preenche: var(--color-violeta-400);
  border: 3px solid transparent;
  background:
    linear-gradient(var(--preenche), var(--preenche)) padding-box,
    linear-gradient(var(--preenche), var(--preenche)) border-box;
  transition: transform .2s ease, box-shadow .2s ease;
}
.btn-arco:hover {
  transform: translateY(-3px);
  background:
    linear-gradient(var(--preenche), var(--preenche)) padding-box,
    linear-gradient(120deg, magenta, rosa, verde, azul, violeta) border-box;
}
```

- A borda é **transparente** e o fundo tem **duas camadas**. A primeira (`padding-box`) pinta só o interior com a cor do botão. A segunda (`border-box`) pinta também a área da borda.
- No repouso as duas camadas têm a mesma cor, então a borda não aparece.
- No `:hover` a segunda camada vira o gradiente arco-íris, e o contorno multicolorido surge.
- `translateY(-3px)` dá a leve elevação, e a `transition` suaviza tudo.
- `--preenche` é uma variável por botão, e as classes `.btn-verde`, `.btn-azul` etc. só trocam esse valor.

**Outras classes próprias**

| Classe | Função |
|---|---|
| `.btn-icone` | Botão quadrado 2,5rem para lápis, X e lupa |
| `.cartao` | Cartão de vidro fosco (`backdrop-filter: blur`) com sombra flutuante |
| `.campo` | Input branco, borda violeta, e no `:focus` borda magenta com halo |

### 2.4 Utilitários Tailwind usados no HTML

| Classe | Significado |
|---|---|
| `max-w-4xl mx-auto px-4 py-10` | Largura máxima, centralizado, espaçamentos |
| `flex flex-col sm:flex-row gap-3` | Flexbox; coluna no celular, linha a partir de `sm` (640px) |
| `text-5xl font-bold tracking-tight` | Tamanho, peso e espaçamento de letras |
| `bg-gradient-to-r from-… via-… to-…` | Gradiente horizontal de cores |
| `bg-clip-text text-transparent` | Recorta o fundo no formato do texto (título colorido) |
| `animate-flutuar` | Animação definida no `@theme` |
| `animate-spin` | Gira o ícone 🔄 enquanto carrega |
| `overflow-x-auto` | Rolagem horizontal da tabela no celular |
| `border-b-4 border-violeta-400` | Borda inferior de 4px na cor violeta |
| `!bg-verde-100` | O `!` força prioridade sobre o estilo do `.cartao` |

---

## 3. TypeScript e as interfaces

### 3.1 O que é uma interface

Uma **interface** é um molde que só existe na compilação. Ela diz quais campos um objeto tem e de que tipo, e o compilador avisa se algo estiver errado. Não gera código JavaScript.

### 3.2 `cliente.model.ts`

```ts
export interface Cliente {
  id_cliente?: number;
  nome: string;
}

export interface ErroApi {
  timestamp: string;
  status: number;
  mensagem?: string;
  erros?: { [campo: string]: string };
}
```

- `export` permite importar a interface em outros arquivos.
- `id_cliente?: number`: o `?` torna o campo **opcional**. Ao cadastrar, quem gera o id é o banco (`IDENTITY`). O nome com underscore é igual ao da entidade Java.
- `nome: string`: obrigatório, como o `@Column(nullable = false)` do backend.
- `ErroApi` espelha o JSON do `GlobaleExceptionHandler`:
  - `erros` → resposta **400** (validação), por exemplo `{ "nome": "não pode ser vazio" }`.
  - `mensagem` → resposta **404** (cliente não encontrado).
- `{ [campo: string]: string }` é um *index signature*, um objeto cujas chaves são textos e os valores também.

### 3.3 Conceitos de TypeScript usados no projeto

| Conceito | Exemplo | Explicação |
|---|---|---|
| Tipagem | `nome = ''` | O compilador impede atribuir número a um texto |
| Genéricos | `signal<Cliente[]>([])`, `http.get<Cliente[]>(url)` | Informa o tipo que o contêiner ou a resposta carrega |
| Opcional | `idEdicao?: number` | Pode ser `undefined` |
| `readonly` | `private readonly API_URL` | Não pode ser reatribuído |
| `private` | `private tratarErro()` | Visível só dentro da classe |
| Optional chaining | `apiErro.erros?.['nome']` | Lê sem quebrar se `erros` for `undefined` |
| Nullish coalescing | `apiErro.mensagem ?? padrao` | Usa `padrao` se for `null` ou `undefined` |
| Spread | `{ ...cliente }` | Copia um objeto |
| Arrow function | `(c) => c.nome` | Função curta |
| Template string | `` `${API_URL}/${id}` `` | Texto com variáveis embutidas |
| `void` | `Observable<void>` | Sem valor de retorno (DELETE responde 204) |

---

## 4. O serviço HTTP (`cliente.service.ts`)

```ts
@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly http = inject(HttpClient);
  private readonly API_URL = 'http://localhost:8080/clientes';
  ...
}
```

- `@Injectable` marca a classe como serviço, e `providedIn: 'root'` cria **uma única instância** para o app inteiro.
- `inject(HttpClient)` é a injeção de dependência moderna, que substitui o construtor.
- Cada método devolve um **`Observable`**: ele não faz a requisição sozinho, ela só acontece quando alguém chama `.subscribe()`.
- O genérico (`get<Cliente[]>`) diz qual formato a resposta tem.

| Método | HTTP | URL |
|---|---|---|
| `listar()` | GET | `/clientes` |
| `buscarPorId(id)` | GET | `/clientes/{id}` |
| `cadastrar(c)` | POST | `/clientes` (corpo JSON) |
| `atualizar(id, c)` | PUT | `/clientes/{id}` (corpo JSON) |
| `excluir(id)` | DELETE | `/clientes/{id}` |

O **CORS** do backend (`CorsConfig`) já autoriza `http://localhost:4200` e os métodos GET, POST, PUT e DELETE.

---

## 5. O componente (`cliente.component.ts`)

### 5.1 Decorator e injeção

```ts
@Component({
  selector: 'app-cliente',
  imports: [FormsModule],
  templateUrl: './cliente.component.html',
})
export class ClienteComponent implements OnInit {
  private readonly service = inject(ClienteService);
```

- `selector` é o nome da tag HTML do componente.
- `imports: [FormsModule]` habilita o `[(ngModel)]` nos inputs. Nas versões novas do Angular o componente já é *standalone* por padrão.
- `implements OnInit` obriga a ter `ngOnInit()`, executado uma vez ao abrir a tela.

### 5.2 Estado com Signals

```ts
clientes = signal<Cliente[]>([]);
carregando = signal(false);
modoEdicao = signal(false);
mensagemSucesso = signal('');
mensagemErro = signal('');
filtroAtivo = signal(false);
```

- Um **signal** é uma caixa com um valor. Lê-se com `clientes()` e altera-se com `clientes.set(novo)`.
- Quando o valor muda, o Angular atualiza **só os pedaços da tela** que dependem dele.
- `nome`, `idEdicao` e `termoBusca` são campos comuns, ligados aos inputs com `ngModel`.

### 5.3 Métodos

| Método | O que faz |
|---|---|
| `ngOnInit()` | Chama `carregarClientes()` ao abrir a tela |
| `carregarClientes()` | `GET /clientes`, preenche a tabela e liga/desliga o `carregando` |
| `consultar()` | Lupa. Se o termo tem só dígitos (`/^\d+$/`), usa `buscarPorId`. Senão baixa a lista e filtra por nome |
| `limparBusca()` | Zera o campo e recarrega tudo |
| `salvar()` | Valida o nome. Se `modoEdicao`, faz PUT, senão POST |
| `prepararEdicao(c)` | Lápis. Copia os dados para o formulário e rola a página para cima |
| `cancelarEdicao()` | Sai do modo edição e limpa o formulário |
| `excluir(c)` | X. Pede `confirm()`, depois DELETE e recarrega |
| `tratarErro()` | Converte o erro HTTP em mensagem amigável |
| `limparMensagens()` | Esconde os avisos |

### 5.4 O `subscribe`

```ts
this.service.listar().subscribe({
  next: (dados) => { ... },   // sucesso
  error: (err)  => { ... },   // falha
});
```

`next` roda quando a resposta chega, e `error` roda se o backend devolver erro (400, 404, 500) ou estiver desligado.

### 5.5 Busca por nome (total ou parcial)

```ts
const normaliza = (s: string) =>
  s.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase();
dados.filter((c) => normaliza(c.nome).includes(normaliza(termo)));
```

- `normalize('NFD')` separa letra e acento (`é` vira `e` + `´`).
- A expressão regular `\p{Diacritic}` remove os acentos, e `toLowerCase()` ignora maiúsculas.
- `includes` aceita nome **total ou parcial**: "mar" encontra "Maria" e "Tamara".

### 5.6 Tratamento de erros

```ts
if (err.status === 0 || !apiErro)  → "Servidor inacessível" ou mensagem padrão
else if (apiErro.erros?.['nome'])  → mensagem de validação do campo nome (400)
else                               → apiErro.mensagem ?? padrao (404 etc.)
```

O status `0` significa que o navegador nem chegou ao servidor, por exemplo com o backend desligado.

---

## 6. O template (`cliente.component.html`)

### 6.1 Sintaxe do Angular

| Sintaxe | Uso |
|---|---|
| `{{ c.nome }}` | Interpolação: mostra um valor |
| `(click)="salvar()"` | Evento: executa ao clicar |
| `(ngSubmit)="salvar()"` | Evento: envio do formulário (Enter ou botão) |
| `[(ngModel)]="nome"` | Ligação de mão dupla input ↔ variável |
| `[class.animate-spin]="carregando()"` | Liga a classe CSS conforme a condição |
| `@if (...) { } @else { }` | Exibição condicional |
| `@for (c of clientes(); track c.id_cliente)` | Repetição. O `track` ajuda o Angular a reaproveitar as linhas |

### 6.2 Seções da tela

1. **Cabeçalho** com a classe `animate-flutuar` e o título em gradiente.
2. **Avisos** de sucesso (verde) e erro (rosa), exibidos só quando o signal tem texto.
3. **Formulário** que alterna entre "Novo cliente" e "Editar cliente". O botão Cancelar só existe em modo edição.
4. **Consulta**: campo de busca, lupa 🔍 e botão 🔄 para voltar à lista completa.
5. **Tabela** com Nº, Nome e Ações (lápis e X). Se estiver vazia, aparece um quadro tracejado com a mensagem.

### 6.3 Ícones

Os ícones lápis, X e lupa são **SVG inline** com `stroke="currentColor"`. Eles herdam a cor do texto (preto), não dependem de bibliotecas e não precisam de internet.

### 6.4 Acessibilidade

- `title` e `aria-label` nos botões de ícone.
- `role="status"` e `role="alert"` anunciam as mensagens em leitores de tela.
- `:focus-visible` nos botões mostra um contorno preto ao navegar pelo teclado.

---

## 7. Arquivos de configuração

**`app.config.ts`**

```ts
providers: [
  provideBrowserGlobalErrorListeners(),
  provideHttpClient(),   // habilita o HttpClient
  provideRouter(routes)
]
```

Sem `provideHttpClient()` o `ClienteService` falha ao injetar o `HttpClient`.

**`app.ts` / `app.html`**: o componente raiz importa `ClienteComponent` e o template tem apenas `<app-cliente />`.

**`index.html`**: `lang="pt-BR"` e o título "Armazém Clientes".

---

## 8. Como executar

```bash
# 1) Backend (Spring Boot, porta 8080) — com o MariaDB ligado
# 2) Frontend
cd frontend
npm install
npm start          # abre em http://localhost:4200
```

Para gerar a versão de produção: `npx ng build` (saída em `dist/`).

## 9. Possíveis melhorias

- Criar `GET /clientes?nome=...` no Spring e usar `HttpParams` no Angular, para filtrar no servidor.
- Adicionar paginação à tabela.
- Substituir o `confirm()` por um modal no mesmo estilo visual.
- Mover a `API_URL` para um arquivo de ambiente.
