# ForumHub

API REST para um fórum de discussões desenvolvida em Java com Spring Boot.

## Tecnologias
- Java 23
- Spring Boot 3.5.3
- PostgreSQL
- JWT para autenticação

## Como executar
1. Clone o repositório
2. Configure o banco PostgreSQL
3. Execute: `mvn spring-boot:run`
4. Acesse: `http://localhost:8080`

## Funcionalidades
- Cadastro e login de usuários
- CRUD de tópicos
- CRUD de respostas
- Autenticação JWT
- Apenas autores podem editar/deletar seus próprios tópicos e respostas

## Endpoints principais
- `POST /auth/login` - Login
- `POST /auth/register` - Cadastro
- `GET /topicos` - Listar tópicos
- `POST /topicos` - Criar tópico
- `GET /topicos/{id}/respostas` - Listar respostas
- `POST /topicos/{id}/respostas` - Criar resposta