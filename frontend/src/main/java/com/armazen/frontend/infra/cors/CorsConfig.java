
// 1. Declaração do pacote seguindo a arquitetura de pastas que estruturamos
package com.armazen.frontend.infra.cors;
// 2. Importação da anotação de configuração do ecossistema central do Spring
import org.springframework.context.annotation.Configuration;
// 3. Importação da interface que registra e configura as políticas de CORS
import org.springframework.web.servlet.config.annotation.CorsRegistry;
// 4. Importação da interface que permite customizar as configurações do Spring MVC
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
// 5. @Configuration avisa ao Spring Boot durante a inicialização que esta classe
@Configuration
// 6. Sobrescrevemos o método addCorsMappings fornecido pela interface WebMvcConfigurer
// para injetar nossas regras customizadas no registro central de CORS do framework.
public class CorsConfig implements WebMvcConfigurer {
@Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOrigins("http://localhost:4200").allowedMethods("GET","POST","PUT","DELETE","OPTIONS","HEAD","PATCH").allowedHeaders("*").allowCredentials(true).maxAge(3600);
    /*
    * // 7. registry.addMapping("/**") define quais rotas da API estarão sujeitas a esta regra.
        // O padrão "/**" é um curinga (wildcard) que aplica a liberação a rigorosamente
        // todos os endpoints da aplicação (ex: /clientes, /clientes/1, /produtos, etc.).
        registry.addMapping("/**")

                // 8. allowedOrigins define expressamente quais origens (endereços web) podem consumir a API.
                // Aqui colocamos a porta padrão de desenvolvimento do Angular (4200).
                // Qualquer requisição vinda de um site não listado aqui será bloqueada pelo browser.
                .allowedOrigins("http://localhost:4200")

                // 9. allowedMethods lista quais verbos HTTP a aplicação Angular tem autorização para disparar.
                // Incluímos todos os métodos do CRUD e também o OPTIONS (para o preflight request).
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD", "PATCH")

                // 10. allowedHeaders("*") autoriza o envio de qualquer cabeçalho na requisição HTTP.
                // Isso é essencial para que o Angular possa enviar cabeçalhos como "Content-Type: application/json"
                // ou tokens de autenticação futuros como "Authorization: Bearer <token>".
                .allowedHeaders("*")

                // 11. allowCredentials(true) permite o compartilhamento de credenciais, como cookies de sessão
                // ou cabeçalhos de autenticação HTTP direta, entre o front-end e o back-end.
                .allowCredentials(true)

                // 12. maxAge(3600) define o tempo em segundos (1 hora) que o navegador pode guardar em cache
                // a resposta da checagem preliminar (OPTIONS). Isso evita que o navegador fique disparando
                // duas requisições a cada clique do usuário, acelerando bastante a velocidade do sistema.
                .maxAge(3600);
    * */
}
}
