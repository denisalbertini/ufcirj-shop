# UFCIRJ Shop

Projeto acadêmico de sistema Web de loja virtual.

- Desenvolvido com Spring Boot
- Testado com JUnit e Testcontainers
- Banco de dados PosgtreSQL
- Sessão com Redis

## Requisitos

- JDK 25
- Apache Maven 3
- Docker

## Configuração

Crie um arquivo `secret.properties` na raiz do projeto e preencha as seguintes variáveis:

```bash
# Credenciais do banco de dados
DB_NAME=
DB_USERNAME=
DB_PASSWORD=

# Credenciais do Spring Security
SPRING_SECURITY_NAME=
SPRING_SECURITY_PASSWORD=

# Endpoint com a documentação openapi (true ou false)
SPRING_DOCS=
SPRING_DOCS_UI=

# Log das consultas realizadas pela aplicação (on, off)
HIBERNATE_LOGGING=
HIBERNATE_LOGGING_BIND=
```

## Scripts úteis

```
  Iniciar a aplicação
$ mvn spring-boot:run

  Executar os testes
$ mvn test

  Executar um módulo de testes específico
$ mvn test -Dtest=NomeDaClasse

  Executar um teste específico num módulo específico
$ mvn test -Dtest=NomeDaClasse#nomeDoMetodo
```

## Banco de dados

Existem alguns arquivos .sql com dados para popular o banco em `src/main/resources/db/data`.
