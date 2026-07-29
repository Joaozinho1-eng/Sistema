# Sistema de Gestão Financeira — API

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen?logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-black?logo=jsonwebtokens)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

API REST para controle de receitas e despesas pessoais/empresariais, com autenticação JWT, categorias, dashboard e exportação de relatórios em PDF/Excel.


## Tecnologias

- Java 21
- Spring Boot 3
- Spring Security + JWT (jjwt)
- PostgreSQL + JPA/Hibernate
- Apache POI (Excel) e iText 7 (PDF)
- Swagger / OpenAPI
- Docker / Docker Compose

## Como rodar

### Com Docker (recomendado)

```bash
docker compose up --build
```

A API sobe em `http://localhost:8080` e o banco PostgreSQL em `localhost:5432`.

### Localmente (sem Docker)

1. Suba um PostgreSQL local com um banco `financeiro`.
2. Copie `.env.example` para `.env` e ajuste os valores — **`JWT_SECRET` é obrigatório**, a aplicação não sobe sem ele (gere um valor único com `openssl rand -base64 32`).
3. Exporte as variáveis do `.env` no seu shell (ou configure-as na sua IDE) e rode:

```bash
mvn spring-boot:run
```

## Documentação (Swagger)

Após subir a aplicação, acesse:

```
http://localhost:8080/docs
```

## Fluxo de uso da API

1. **Registrar usuário** — `POST /api/auth/registrar`
2. **Login** — `POST /api/auth/login` → retorna o token JWT
3. Use o token no header `Authorization: Bearer <token>` nas demais rotas
4. **Criar categoria** — `POST /api/categorias`
5. **Criar transação** — `POST /api/transacoes`
6. **Ver dashboard** — `GET /api/relatorios/dashboard?inicio=2026-01-01&fim=2026-01-31`
7. **Exportar relatório** — `GET /api/exportar/pdf?inicio=...&fim=...` ou `/api/exportar/excel`

## Endpoints principais

| Método | Rota                          | Descrição                          | Autenticado |
|--------|-------------------------------|-------------------------------------|-------------|
| POST   | /api/auth/registrar           | Cadastra um novo usuário            | Não         |
| POST   | /api/auth/login                | Login e geração de token JWT        | Não         |
| POST   | /api/categorias                | Cria categoria                      | Sim         |
| GET    | /api/categorias                | Lista categorias do usuário         | Sim         |
| DELETE | /api/categorias/{id}           | Remove categoria                    | Sim         |
| POST   | /api/transacoes                | Cria receita ou despesa             | Sim         |
| GET    | /api/transacoes                | Lista transações do usuário         | Sim         |
| PUT    | /api/transacoes/{id}           | Atualiza transação                  | Sim         |
| DELETE | /api/transacoes/{id}           | Remove transação                    | Sim         |
| GET    | /api/relatorios/dashboard      | Resumo financeiro (saldo, gráficos) | Sim         |
| GET    | /api/exportar/pdf               | Exporta relatório em PDF            | Sim         |
| GET    | /api/exportar/excel             | Exporta relatório em Excel          | Sim         |

## Estrutura do projeto

```
src/main/java/com/financeiro
├── config          # Segurança e Swagger
├── security        # JWT (filtro, serviço, provider do usuário logado)
├── model           # Entidades JPA (User, Category, Transaction)
├── repository      # Interfaces Spring Data JPA
├── dto             # Records de entrada/saída da API
├── service         # Regras de negócio
├── controller      # Endpoints REST
└── exception       # Tratamento global de erros
```

## Roadmap / melhorias conhecidas

Itens que ficaram fora do escopo desta versão, por consciência e não por descuido:

- [ ] Testes automatizados (unitários e de integração)
- [ ] Migrations versionadas (Flyway) no lugar de `ddl-auto: update`
- [ ] Configuração de CORS para consumo por frontend em outra origem
- [ ] Refresh token / expiração deslizante de sessão
