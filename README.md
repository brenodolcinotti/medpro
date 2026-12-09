# MedPro API

API REST da clínica MedPro: cadastro de médicos e pacientes, agendamento e cancelamento de consultas.
Stack: Java 25, Spring Boot 4, Spring Security com JWT, Spring Data JPA, Flyway, PostgreSQL.

## Credenciais de teste

- Login: `teste@medpro.com`
- Senha: `Teste@123`

Use `POST /login` para obter o token e envie-o no header `Authorization: Bearer <token>` nas demais rotas.

## Rodando localmente com Docker

```bash
docker compose up --build
```

A API fica em `http://localhost:8080`. O banco PostgreSQL sobe junto e as migrations são aplicadas automaticamente.

## Variáveis de ambiente

| Variável      | Descrição                                   |
|---------------|---------------------------------------------|
| `DB_URL`      | URL JDBC do PostgreSQL                      |
| `DB_USER`     | Usuário do banco                            |
| `DB_PASSWORD` | Senha do banco                              |
| `JWT_SECRET`  | Segredo para assinatura dos tokens JWT      |
| `PORT`        | Porta HTTP (definida pelo Render)           |

## Rotas

Todas as rotas, exceto `POST /login`, exigem token JWT. Sem token, a resposta é `401`.

| Método | Rota                              | Descrição                                                        |
|--------|-----------------------------------|------------------------------------------------------------------|
| POST   | `/login`                          | Autenticação (pública)                                           |
| POST   | `/medicos`                        | Cadastro de médico                                               |
| GET    | `/medicos`                        | Listagem paginada de médicos                                     |
| GET    | `/medicos/{id}`                   | Detalhe de médico                                                |
| PUT    | `/medicos/{id}`                   | Atualização de médico                                            |
| PATCH  | `/medicos/{id}/inativacao`        | Inativa o médico (não recebe novas consultas)                    |
| DELETE | `/medicos/{id}`                   | Exclusão de médico (409 se houver consultas vinculadas)          |
| POST   | `/pacientes`                      | Cadastro de paciente                                             |
| GET    | `/pacientes`                      | Listagem paginada de pacientes                                   |
| GET    | `/pacientes/{id}`                 | Detalhe de paciente                                              |
| PUT    | `/pacientes/{id}`                 | Atualização de paciente                                          |
| PATCH  | `/pacientes/{id}/inativacao`      | Inativa o paciente (não recebe novas consultas)                  |
| DELETE | `/pacientes/{id}`                 | Exclusão de paciente (409 se houver consultas vinculadas)        |
| POST   | `/consultas`                      | Agenda uma consulta (201 com header `Location`)                  |
| GET    | `/consultas`                      | Listagem paginada, ordenada por data/hora; canceladas são marcadas |
| POST   | `/consultas/{id}/cancelamento`    | Cancela uma consulta (204); motivo obrigatório                   |

### Agendamento

```json
{
  "idPaciente": 1,
  "idMedico": 2,
  "dataHora": "2026-12-15T09:00:00"
}
```

`idMedico` é opcional: se omitido, o sistema sorteia um médico ativo livre naquele horário.

Regras validadas pela API (violações retornam `400` com `{"mensagem": "..."}`):

- Funcionamento de segunda a sábado, das 07:00 às 19:00. Consultas duram 1 hora, então o início deve ser até 18:00.
- Antecedência mínima de 30 minutos.
- Paciente inativo não pode ter consulta agendada.
- Médico inativo não pode ter consulta agendada.
- Um paciente não pode ter mais de uma consulta (não cancelada) no mesmo dia.
- Um médico não pode ter duas consultas (não canceladas) na mesma data e hora.

### Cancelamento

```json
{
  "motivo": "PACIENTE_DESISTIU"
}
```

Valores aceitos para `motivo`: `PACIENTE_DESISTIU`, `MEDICO_CANCELOU`, `OUTROS`.
O cancelamento exige antecedência mínima de 24 horas e não pode ser feito duas vezes na mesma consulta.

## Estrutura das regras de negócio

As regras do agendamento ficam em classes próprias no pacote `service.validacao`, injetadas no `AgendaService` como lista. Os controllers não contêm regras de negócio.

## Migrations

- `db/migrations/` contém o histórico original (MySQL), mantido sem alterações.
- `db/migrations-postgres/` contém as migrations usadas pela aplicação, em PostgreSQL. Elas reproduzem V1 a V5, e acrescentam V6 (tabela `consultas` e campo `ativo`) e V7 (usuário de teste).
