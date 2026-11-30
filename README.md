# LogiTrack API

API REST para rastrear cargas de transporte rodoviário e acompanhar indicadores de entrega (taxa de entrega no prazo, cargas atrasadas, tempo médio de trânsito e desempenho por transportadora).

A ideia veio de uma situação comum em operação logística: as informações de onde cada carga está ficam espalhadas entre planilha, WhatsApp e e-mail da transportadora, e no fim do mês ninguém sabe dizer com certeza qual transportadora atrasou mais. Aqui cada movimentação vira um evento no histórico da carga e os indicadores saem direto dessas informações.

O painel web que consome esta API está em [logitrack-painel](https://github.com/gusfatarelli/logitrack-painel).

## Tecnologias

Java 21, Spring Boot 3.4, Spring Data JPA, Spring Security com JWT, Flyway, PostgreSQL (H2 para rodar local sem instalar nada), JUnit 5 + Mockito, Swagger/OpenAPI, Docker e GitHub Actions.

## Como rodar

O jeito mais rápido é com o banco H2 em memória. Precisa só do Java 21 e do Maven:

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:8080` já com algumas cargas de exemplo e com um usuário de teste:

```
e-mail: operador@logitrack.dev
senha:  logitrack123
```

A documentação interativa fica em `http://localhost:8080/swagger-ui.html`. Para testar por lá, faça o login em `/api/auth/login`, copie o token e cole no botão **Authorize**.

### Com PostgreSQL (Docker)

```bash
docker compose up --build
```

Isso sobe um Postgres 16 e a API apontando pra ele (profile `postgres`). As tabelas são criadas pelo Flyway na primeira subida.

### Testes

```bash
mvn test
```

Tem teste unitário das regras da carga e dos cálculos de KPI, e um teste de integração que sobe a aplicação inteira, faz login e passa pelo fluxo de cadastro e movimentação.

## Endpoints principais

| Método | Rota | O que faz |
|---|---|---|
| POST | `/api/auth/login` | Login, devolve o token JWT |
| POST | `/api/cargas` | Cadastra uma carga (começa como `AGUARDANDO_COLETA`) |
| GET | `/api/cargas?status=EM_TRANSITO&transportadora=rota` | Lista com filtros e paginação |
| GET | `/api/cargas/{codigo}` | Detalhe da carga |
| PATCH | `/api/cargas/{codigo}/status` | Registra uma movimentação |
| GET | `/api/cargas/{codigo}/eventos` | Histórico de rastreio |
| GET | `/api/kpis?inicio=2026-11-01&fim=2026-11-30` | Indicadores do período |

Exemplo de movimentação:

```json
PATCH /api/cargas/LT-00008/status
{
  "status": "SAIU_PARA_ENTREGA",
  "local": "Florianópolis/SC",
  "observacao": "Rota da tarde"
}
```

## Regras de negócio

A carga segue um fluxo e não dá pra pular etapa:

```
AGUARDANDO_COLETA -> EM_TRANSITO -> SAIU_PARA_ENTREGA -> ENTREGUE
        |                 |                 |
        +--> CANCELADA <--+                 +--> EM_TRANSITO (tentativa de entrega falhou)
```

Se alguém tentar, por exemplo, marcar como entregue uma carga que ainda nem saiu para entrega, a API responde `422` com a mensagem explicando. Essa regra fica dentro da própria entidade `Carga` (método `atualizarStatus`), assim não tem como contornar chamando outro service.

Outras decisões:

- A data de coleta é gravada na primeira vez que a carga entra em trânsito e a de entrega quando ela é marcada como entregue. O tempo médio de trânsito usa essas duas datas.
- Entregar no mesmo dia da previsão conta como no prazo.
- O `Clock` é injetado nos services em vez de usar `LocalDate.now()` direto. Isso permite testar regras de data (atraso, previsão no passado) com uma data fixa.
- Os KPIs são calculados em memória com streams, o que é suficiente para o volume do projeto. Com uma base grande o caminho seria mover para consultas agregadas no banco.

## Estrutura

```
src/main/java/br/com/fatarelli/logitrack
├── auth        login, geração do token, usuário de demonstração
├── carga       entidade, regras de status, repository, service e controller
├── kpi         cálculo dos indicadores
├── config      segurança, CORS, Clock, dados de exemplo
└── exception   tratamento padronizado de erros
```

## Deploy

O arquivo `render.yaml` descreve a API e um Postgres gratuito no [Render](https://render.com). Em *New > Blueprint* é só apontar para este repositório e preencher a variável `DB_URL`.

## Próximos passos

- Cadastro de usuários e perfis (operador e gestor)
- Notificar o cliente por e-mail quando a carga sair para entrega
- Mover o cálculo de KPIs para consultas agregadas

---

Feito por Gustavo Fatarelli · [LinkedIn](https://www.linkedin.com/in/gustavo-fatarelli/)
