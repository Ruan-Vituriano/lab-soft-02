# Relatório Técnico — Trabalho Prático 02: Testes de Software (T02)

**Instituição:** Instituto Federal de Educação, Ciência e Tecnologia da Paraíba (IFPB)  
**Curso:** Tecnologia em Análise e Desenvolvimento de Sistemas (ADS)  
**Disciplina:** Laboratório de Engenharia de Software  
**Professor:** Ricardo de Sousa Job  

---

## 1. Contextualização e Estratégia de Testes

Este relatório descreve a experiência prática no desenvolvimento e validação de um sistema web para **Gerenciamento de Tarefas**, construído em **Java 21** com **Spring Boot**, persistência **Spring Data JPA / H2** e interface web interativa em **HTML5, CSS3 e JavaScript**.

Para assegurar a qualidade funcional e estrutural de todos os requisitos propostos (**RF-01 a RF-07**), aplicou-se o modelo da **Pirâmide de Testes**, dividindo a verificação em três níveis complementares:

1. **Testes de Unidade (7 suítes — 37 casos de teste):** construídos com **JUnit 5** e **Mockito**, verificando de forma rápida e isolada as regras de negócio da entidade `Tarefa` e da camada `TarefaService`, sem dependência de banco de dados ou servidor HTTP.
2. **Testes de Integração (7 casos de teste):** construídos com `@SpringBootTest`, `MockMvc` e banco de dados **H2** em memória, validando a comunicação real entre `TarefaController`, `GlobalExceptionHandler`, Bean Validation, `TarefaService`, `TarefaRepository` e consultas SQL dinâmicas via `Specification`.
3. **Testes de Sistema / E2E (7 casos de teste):** construídos com `@SpringBootTest(webEnvironment = RANDOM_PORT)` e **Selenium WebDriver** (Google Chrome em modo *headless*), simulando a interação real do usuário na interface web pelo navegador.

---

## 2. Rastreabilidade entre Requisitos e Testes

| Requisito | Descrição | Suíte de Unidade | Testes de Integração | Testes de Sistema (Web UI) |
| :--- | :--- | :--- | :--- | :--- |
| **RF-01** | Cadastro de nova tarefa | `Rf01CadastroTarefaUnitTest` (6 testes) | `IT-01`, `IT-02` | `ST-01`, `ST-02`, `ST-07` |
| **RF-02** | Assinalar tarefa como prioridade | `Rf02PriorizarTarefaUnitTest` (6 testes) | `IT-03`, `IT-06` | `ST-03`, `ST-07` |
| **RF-03** | Cancelar uma tarefa existente | `Rf03CancelarTarefaUnitTest` (5 testes) | `IT-05` | `ST-04` |
| **RF-04** | Finalizar uma tarefa | `Rf04FinalizarTarefaUnitTest` (5 testes) | `IT-04`, `IT-05` | `ST-05` |
| **RF-05** | Listar as tarefas existentes | `Rf05ListarTarefasUnitTest` (4 testes) | `IT-06` | `ST-01`, `ST-05`, `ST-07` |
| **RF-06** | Listar tarefas finalizadas | `Rf06ListarTarefasFinalizadasUnitTest` (4 testes) | `IT-04` | `ST-05` |
| **RF-07** | Pesquisar por atributos das tarefas | `Rf07PesquisarTarefasUnitTest` (7 testes) | `IT-07` | `ST-06`, `ST-07` |

---

## 3. Experiências Durante o Desenvolvimento dos Testes

A elaboração das suítes de teste em paralelo com o código de produção influenciou diretamente o design de software do projeto:

- **Enriquecimento do Modelo de Domínio:** Ao planejar os cenários de borda para os testes de unidade dos requisitos **RF-02**, **RF-03** e **RF-04**, ficou evidente a necessidade de proteger as transições de estado da tarefa dentro da própria classe `Tarefa` (por exemplo: impedir que uma tarefa já cancelada seja finalizada, impedir que uma tarefa finalizada seja cancelada ou tenha sua prioridade alterada, e registrar automaticamente a data/hora `finalizadaEm`).
- **Padronização de Respostas de Erro:** Os testes de integração motivaram a criação do `GlobalExceptionHandler` para traduzir exceções de domínio (`RegraNegocioException`, `RecursoNaoEncontradoException`) e erros de validação (`@NotBlank`, `@Size`) em respostas HTTP semânticas (`400 Bad Request` e `404 Not Found`), que por sua vez são exibidas de forma clara para o usuário na interface web.
- **Testabilidade da Interface Web:** Pensar nos testes de sistema desde a concepção do HTML levou ao uso consistente de identificadores semânticos (`#form-cadastro`, `#aba-finalizadas`, `#busca-termo`, `.btn-priorizar`, `.btn-finalizar`, `.btn-cancelar`), facilitando tanto a automação com Selenium quanto a acessibilidade da página.

---

## 4. Pontos Fortes Identificados

- **Feedback imediato nos Testes de Unidade:** A divisão em uma suíte específica para cada requisito funcional tornou a bateria extremamente legível e rápida (execução na casa de milissegundos), facilitando localizar imediatamente qual requisito foi afetado caso uma regra seja alterada.
- **Validação realista das consultas no nível de Integração:** O uso do H2 em conjunto com `JpaSpecificationExecutor` permitiu comprovar que filtros combinados (termo textual em múltiplos campos, categoria case-insensitive, status, prioridade e data limite) funcionam de fato na camada relacional, algo que mocks isolados não conseguiriam garantir sozinhos.
- **Alta confiança nos Testes de Sistema:** Executar o servidor embarcado em porta aleatória e controlar um navegador real em modo *headless* comprovou que o sistema atende aos requisitos sob a ótica do usuário final — validando HTML, CSS, chamadas `fetch` assíncronas em JavaScript e renderização dinâmica do DOM.

---

## 5. Dificuldades Encontradas e Como Foram Superadas

1. **Sincronização assíncrona nos Testes de Sistema (Selenium):**  
   Como a interface web consome a API REST de forma assíncrona (`fetch`), asserções feitas imediatamente após um clique podiam falhar antes da atualização do DOM (*flaky tests*). Esse problema foi resolvido substituindo qualquer espera fixa pelo mecanismo de esperas explícitas (`WebDriverWait` e `ExpectedConditions`), aguardando condições observáveis na tela (como atualização dos contadores, exibição de badges ou número esperado de cartões).
2. **Isolamento de dados entre cenários de Integração e Sistema:**  
   Testes que compartilham o mesmo contexto Spring podem sofrer interferência mútua caso registros anteriores permaneçam no banco em memória. Para eliminar efeitos colaterais, adotou-se a limpeza explícita do repositório (`tarefaRepository.deleteAll()`) no `@BeforeEach` de cada teste, garantindo independência total da ordem de execução.
3. **Custo de inicialização do navegador nos Testes de Sistema:**  
   Abrir e fechar uma nova instância do Chrome para cada método de teste aumentava consideravelmente o tempo da bateria. A solução adotada foi utilizar `@TestInstance(Lifecycle.PER_CLASS)` para inicializar o navegador *headless* uma única vez na classe `TarefaSystemTest` e apenas reiniciar o estado do banco e da página a cada teste, reduzindo drasticamente o tempo total de execução.

---

## 6. Conclusão

A prática demonstrou na realidade do projeto que cada nível de teste cumpre um papel insubstituível: os **testes de unidade** garantem precisão nas regras de negócio e validações de fronteira; os **testes de integração** asseguram o contrato HTTP e a persistência relacional; e os **testes de sistema** confirmam que todas as funcionalidades estão efetivamente entregues e operáveis pelo usuário na interface web.
