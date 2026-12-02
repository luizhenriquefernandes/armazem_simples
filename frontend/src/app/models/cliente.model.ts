// Interface = "molde" do objeto que vem/vai para o backend (tabela cliente).
export interface Cliente {
  id_cliente?: number; // opcional (?) porque ao cadastrar o banco é quem gera o id
  nome: string;
}

// Molde do JSON de erro devolvido pelo GlobaleExceptionHandler do Spring.
export interface ErroApi {
  timestamp: string;
  status: number;
  mensagem?: string; // usado no 404 (cliente não encontrado)
  erros?: { [campo: string]: string }; // usado no 400 (validação por campo)
}
