# Gerenciador de Tarefas — Trabalho Prático 02 (Testes de Software)

Aplicação web desenvolvida para a disciplina de **Laboratório de Engenharia de Software** (ADS — IFPB, Prof. Ricardo de Sousa Job), contemplando implementação completa dos requisitos funcionais **RF-01 a RF-07** e bateria automatizada de testes de **Unidade**, **Integração** e **Sistema (E2E)**.
---
## Aluno: Ruan Vituriano Claudino
---
## Requisitos Funcionais Implementados

- **RF-01:** Cadastro de nova tarefa (título, descrição, categoria, prazo e prioridade inicial)
- **RF-02:** Assinalar ou remover tarefa como prioridade
- **RF-03:** Cancelar uma tarefa existente
- **RF-04:** Finalizar uma tarefa existente (com registro de data/hora de conclusão)
- **RF-05:** Listar todas as tarefas existentes (ordenadas por prioridade e data de criação)
- **RF-06:** Listar exclusivamente as tarefas finalizadas
- **RF-07:** Pesquisar tarefas combinando atributos (termo livre, categoria, status, prioridade e prazo limite)

## Tecnologias Utilizadas

- **Java 21** + **Spring Boot 4.2.0** (Spring WebMVC, Spring Data JPA, Bean Validation)
- **H2 Database** (banco relacional em memória)
- **HTML5 + CSS3 + JavaScript (ES6+)** para a interface web responsiva
- **JUnit 5 + JUnit Platform Suite + Mockito** (Testes de Unidade)
- **Spring Boot Test + MockMvc** (Testes de Integração)
- **Selenium WebDriver (Chrome Headless)** (Testes de Sistema / E2E)

## Como Executar a Aplicação Web

Na raiz do repositório `lab-soft-02`:

```powershell
.\mvnw.cmd spring-boot:run
```

Acesse no navegador: `http://localhost:8080`

## Como Executar os Testes

### Executar toda a bateria (Unidade + Integração + Sistema)
```powershell
.\mvnw.cmd test
```

### Executar apenas as 7 Suítes de Testes de Unidade
```powershell
.\mvnw.cmd test "-Dtest=*UnitTest"
```
*(Ou pela suíte agregadora JUnit Platform: `.\mvnw.cmd test "-Dtest=SuiteTestesUnidade"`)*

### Executar apenas os Testes de Integração
```powershell
.\mvnw.cmd test "-Dtest=TarefaIntegrationTest"
```

### Executar apenas os Testes de Sistema (Selenium Headless)
```powershell
.\mvnw.cmd test "-Dtest=TarefaSystemTest"
```

## Relatório de Testes

O relatório sobre o desenvolvimento dos testes, experiências, pontos fortes e dificuldades encontradas está disponível em [RELATORIO.md](./RELATORIO.md).
