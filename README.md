# PetroVision

Plataforma de monitoramento de producao de petroleo e energia. Esta versao entrega uma primeira base funcional com CRUDs, regras de negocio, dashboard, Swagger e telas React.

## Stack

Backend:
- Kotlin, Java 21 e Spring Boot
- PostgreSQL
- Spring Data JPA / Hibernate
- Spring Security com estrutura JWT preparada
- Swagger/OpenAPI com Springdoc
- Bean Validation

Frontend:
- React, TypeScript e Vite
- Tailwind CSS
- React Router
- Axios

## Modulos

- Plataformas
- Pocos
- Producao diaria
- Consumo energetico
- Ocorrencias operacionais
- Dashboard operacional

## Variaveis de ambiente

Backend (`backend/.env.example`):

```env
DATABASE_URL=jdbc:postgresql://localhost:5432/portfolio_db
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=postgres
JPA_DDL_AUTO=update
SERVER_PORT=8080
JWT_SECRET=change-this-development-secret-with-at-least-32-characters
JWT_EXPIRATION_MS=86400000
APP_CORS_ALLOWED_ORIGINS=http://localhost:5173
```

Frontend (`frontend/.env.example`):

```env
VITE_API_BASE_URL=http://localhost:8080
```

## Como rodar o backend

Pre-requisitos:
- JDK 21 instalado
- `JAVA_HOME` apontando para o JDK 21
- PostgreSQL rodando
- Banco `portfolio_db` criado

PowerShell:

```powershell
cd backend
.\gradlew.bat bootRun
```

Endpoints uteis:
- Health check: `GET http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`
- Dashboard: `GET http://localhost:8080/api/dashboard/resumo`

Na primeira execucao, o Hibernate cria/atualiza as tabelas com `JPA_DDL_AUTO=update` e a aplicacao insere dados iniciais de demonstracao quando nao houver plataformas cadastradas.

## Como rodar o frontend

```powershell
cd frontend
npm install
npm run dev
```

O Vite roda por padrao em `http://localhost:5173`.

## Regras implementadas

- A eficiencia da producao diaria e calculada por `barrisProduzidos / metaProducaoDiariaBarris * 100`.
- Pocos abaixo de 80% ficam `CRITICO`.
- Pocos entre 80% e 95% ficam `ATENCAO`.
- Pocos com 95% ou mais ficam `OPERANDO`.
- O status da plataforma e recalculado com base nos pocos e ocorrencias abertas.
- Ocorrencias abertas `CRITICA` colocam a plataforma como `CRITICO`.
- Ocorrencias abertas `ALTA` colocam a plataforma como `ATENCAO`, se ela ainda nao estiver critica.
- Nao permite producao duplicada para o mesmo poco na mesma data.
- Nao permite consumo duplicado para a mesma plataforma na mesma data.
- Nao permite fechar ocorrencia sem `dataFechamento`.

## Rotas principais da API

- `/api/plataformas`
- `/api/pocos`
- `/api/producoes`
- `/api/consumos-energeticos`
- `/api/ocorrencias`
- `/api/dashboard/resumo`

## Proximos passos sugeridos

- Implementar fluxo real de autenticacao com usuarios, roles e JWT.
- Trocar `ddl-auto=update` por migrations com Flyway ou Liquibase.
- Adicionar paginacao, filtros e ordenacao nos endpoints de listagem.
- Criar testes automatizados de services e controllers.
- Melhorar os graficos do dashboard com uma biblioteca dedicada.
