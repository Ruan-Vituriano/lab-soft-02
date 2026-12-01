package com.ifpb.atividade.system;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ifpb.atividade.model.Tarefa;
import com.ifpb.atividade.repository.TarefaRepository;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Testes de Sistema (E2E Web UI) - Selenium WebDriver")
class TarefaSystemTest {

    @LocalServerPort
    private int porta;

    @Autowired
    private TarefaRepository tarefaRepository;

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    void iniciarNavegador() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1400,900");
        this.driver = new ChromeDriver(options);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterAll
    void encerrarNavegador() {
        if (this.driver != null) {
            this.driver.quit();
        }
    }

    @BeforeEach
    void limparBancoEAbrirPaginaInicial() {
        tarefaRepository.deleteAll();
        driver.get(urlBase());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("form-cadastro")));
    }

    private String urlBase() {
        return "http://localhost:" + porta + "/";
    }

    @Test
    @DisplayName("ST-01: Usuário cadastra nova tarefa pela interface web e visualiza na listagem (RF-01, RF-05)")
    void st01_deveCadastrarNovaTarefaPelaInterfaceWebEExibirNaListagem() {
        driver.findElement(By.id("input-titulo")).sendKeys("Elaborar plano de testes E2E");
        driver.findElement(By.id("input-descricao")).sendKeys("Validar todos os requisitos via navegador");
        driver.findElement(By.id("input-categoria")).sendKeys("Estudos");
        driver.findElement(By.id("btn-cadastrar")).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("mensagem-feedback"), "Tarefa cadastrada com sucesso!"));
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 1));

        WebElement card = driver.findElement(By.cssSelector(".tarefa-card"));
        assertEquals("Elaborar plano de testes E2E", card.findElement(By.cssSelector(".tarefa-titulo")).getText());
        assertEquals("ESTUDOS", card.findElement(By.cssSelector(".badge-categoria")).getText().toUpperCase());
        assertEquals("1", driver.findElement(By.id("contador-total")).getText());
    }

    @Test
    @DisplayName("ST-02: Interface web exibe alerta de erro ao submeter formulário sem título (RF-01)")
    void st02_deveExibirErroAoCadastrarTarefaSemTitulo() {
        driver.findElement(By.id("input-descricao")).sendKeys("Tentativa sem título");
        driver.findElement(By.id("btn-cadastrar")).click();

        WebElement alerta = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#mensagem-feedback.erro")));
        assertTrue(alerta.getText().toLowerCase().contains("título"));
        assertEquals(0, driver.findElements(By.cssSelector(".tarefa-card")).size());
    }

    @Test
    @DisplayName("ST-03: Usuário assinala e remove prioridade de uma tarefa existente pela interface web (RF-02)")
    void st03_deveAssinalarERemoverPrioridadePelaInterfaceWeb() {
        driver.findElement(By.id("input-titulo")).sendKeys("Revisar código de produção");
        driver.findElement(By.id("btn-cadastrar")).click();

        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 1));
        driver.findElement(By.cssSelector(".btn-priorizar")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".badge-prioridade")));
        wait.until(ExpectedConditions.textToBe(By.id("contador-prioritarias"), "1"));

        // Clica novamente para remover a prioridade
        driver.findElement(By.cssSelector(".btn-priorizar")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".badge-prioridade")));
        wait.until(ExpectedConditions.textToBe(By.id("contador-prioritarias"), "0"));
    }

    @Test
    @DisplayName("ST-04: Usuário cancela tarefa existente pela interface web e ações ficam bloqueadas (RF-03)")
    void st04_deveCancelarTarefaExistenteEDesabilitarAcoes() {
        driver.findElement(By.id("input-titulo")).sendKeys("Atividade substituída");
        driver.findElement(By.id("btn-cadastrar")).click();

        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 1));
        driver.findElement(By.cssSelector(".btn-cancelar")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".badge-status-CANCELADA")));
        wait.until(ExpectedConditions.textToBe(By.id("contador-canceladas"), "1"));

        WebElement card = driver.findElement(By.cssSelector(".tarefa-card"));
        assertFalse(card.findElement(By.cssSelector(".btn-finalizar")).isEnabled());
        assertFalse(card.findElement(By.cssSelector(".btn-priorizar")).isEnabled());
        assertFalse(card.findElement(By.cssSelector(".btn-cancelar")).isEnabled());
    }

    @Test
    @DisplayName("ST-05: Usuário finaliza tarefa e alterna para aba de Tarefas Finalizadas (RF-04, RF-06)")
    void st05_deveFinalizarTarefaEVisualizarNaAbaDeFinalizadas() {
        tarefaRepository.save(Tarefa.nova("Configurar Pipeline CI", "GitHub Actions", "Projeto", null, false));
        tarefaRepository.save(Tarefa.nova("Escrever Documentação", "README", "Projeto", null, false));

        driver.navigate().refresh();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 2));

        // Finaliza a primeira tarefa exibida
        List<WebElement> cards = driver.findElements(By.cssSelector(".tarefa-card"));
        String tituloFinalizado = cards.get(0).findElement(By.cssSelector(".tarefa-titulo")).getText();
        cards.get(0).findElement(By.cssSelector(".btn-finalizar")).click();

        wait.until(ExpectedConditions.textToBe(By.id("contador-finalizadas"), "1"));

        // Acessa a aba específica de Tarefas Finalizadas (RF-06)
        driver.findElement(By.id("aba-finalizadas")).click();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 1));

        WebElement unicoCard = driver.findElement(By.cssSelector(".tarefa-card"));
        assertEquals(tituloFinalizado, unicoCard.findElement(By.cssSelector(".tarefa-titulo")).getText());
        assertEquals("FINALIZADA", unicoCard.findElement(By.cssSelector(".badge-status-FINALIZADA")).getText());
    }

    @Test
    @DisplayName("ST-06: Usuário pesquisa tarefas combinando atributos no painel de busca (RF-07)")
    void st06_devePesquisarTarefasPorAtributosNaInterfaceWeb() {
        tarefaRepository.save(Tarefa.nova("Implementar Testes Selenium", "Interface Web", "Estudos",
                LocalDate.of(2026, 12, 5), true));
        tarefaRepository.save(Tarefa.nova("Implementar Testes JUnit", "Camada de Serviço", "Estudos",
                LocalDate.of(2026, 12, 8), false));
        tarefaRepository.save(Tarefa.nova("Reunião de Sprint", "Planejamento", "Trabalho",
                LocalDate.of(2026, 12, 3), true));

        driver.navigate().refresh();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 3));

        driver.findElement(By.id("busca-termo")).sendKeys("Implementar");
        driver.findElement(By.id("busca-categoria")).sendKeys("Estudos");
        new Select(driver.findElement(By.id("busca-prioritaria"))).selectByValue("true");
        driver.findElement(By.id("btn-pesquisar")).click();

        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 1));
        assertEquals("Implementar Testes Selenium",
                driver.findElement(By.cssSelector(".tarefa-titulo")).getText());

        // Limpa filtros e retorna todas as tarefas
        driver.findElement(By.id("btn-limpar-pesquisa")).click();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 3));
    }

    @Test
    @DisplayName("ST-07: Jornada completa de gerenciamento atualizando indicadores em tempo real")
    void st07_jornadaCompletaDeGerenciamentoPelaInterfaceWeb() {
        // 1. Cria tarefa já marcada como prioridade
        driver.findElement(By.id("input-titulo")).sendKeys("Entregar Trabalho Prático 02");
        driver.findElement(By.id("input-categoria")).sendKeys("Estudos");
        driver.findElement(By.id("input-prioritaria")).click();
        driver.findElement(By.id("btn-cadastrar")).click();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 1));

        // 2. Cria segunda tarefa normal
        driver.findElement(By.id("input-titulo")).sendKeys("Revisar formatação do relatório");
        driver.findElement(By.id("input-categoria")).sendKeys("Estudos");
        driver.findElement(By.id("btn-cadastrar")).click();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 2));

        // Verifica que a tarefa prioritária aparece no topo
        List<WebElement> cards = driver.findElements(By.cssSelector(".tarefa-card"));
        assertEquals("Entregar Trabalho Prático 02",
                cards.get(0).findElement(By.cssSelector(".tarefa-titulo")).getText());

        // 3. Filtra por status PENDENTE no painel de busca
        new Select(driver.findElement(By.id("busca-status"))).selectByValue("PENDENTE");
        driver.findElement(By.id("btn-pesquisar")).click();
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".tarefa-card"), 2));
        assertEquals("2", driver.findElement(By.id("contador-total")).getText());
        assertEquals("1", driver.findElement(By.id("contador-prioritarias")).getText());
    }
}
