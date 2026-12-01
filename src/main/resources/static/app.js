const API_BASE = '/api/tarefas';

let modoVisualizacao = 'TODAS'; // 'TODAS' | 'FINALIZADAS' | 'PESQUISA'

const formCadastro = document.getElementById('form-cadastro');
const formPesquisa = document.getElementById('form-pesquisa');
const btnLimparPesquisa = document.getElementById('btn-limpar-pesquisa');
const abaTodas = document.getElementById('aba-todas');
const abaFinalizadas = document.getElementById('aba-finalizadas');
const indicadorListagem = document.getElementById('indicador-listagem');
const listaTarefasEl = document.getElementById('lista-tarefas');
const estadoVazioEl = document.getElementById('estado-vazio');
const feedbackEl = document.getElementById('mensagem-feedback');

function exibirFeedback(mensagem, tipo = 'sucesso') {
    feedbackEl.textContent = mensagem;
    feedbackEl.className = `feedback ${tipo}`;
}

function limparFeedback() {
    feedbackEl.textContent = '';
    feedbackEl.className = 'feedback oculto';
}

function escaparHtml(texto) {
    if (!texto) return '';
    const div = document.createElement('div');
    div.textContent = texto;
    return div.innerHTML;
}

function formatarData(isoDate) {
    if (!isoDate) return '';
    const partes = isoDate.split('-');
    if (partes.length !== 3) return isoDate;
    return `${partes[2]}/${partes[1]}/${partes[0]}`;
}

async function atualizarResumoGlobal() {
    try {
        const resp = await fetch(API_BASE);
        if (!resp.ok) return;
        const todas = await resp.json();
        document.getElementById('contador-total').textContent = todas.length;
        document.getElementById('contador-prioritarias').textContent = todas.filter(t => t.prioritaria && t.status === 'PENDENTE').length;
        document.getElementById('contador-finalizadas').textContent = todas.filter(t => t.status === 'FINALIZADA').length;
        document.getElementById('contador-canceladas').textContent = todas.filter(t => t.status === 'CANCELADA').length;
    } catch (_) {
        // Ignora falha silenciosa no resumo
    }
}

async function carregarTarefas() {
    let url = API_BASE;
    if (modoVisualizacao === 'FINALIZADAS') {
        url = `${API_BASE}/finalizadas`;
        indicadorListagem.textContent = 'Exibindo somente tarefas finalizadas';
    } else if (modoVisualizacao === 'PESQUISA') {
        const params = construirParametrosPesquisa();
        url = `${API_BASE}/pesquisar?${params.toString()}`;
        indicadorListagem.textContent = 'Exibindo resultados da pesquisa';
    } else {
        indicadorListagem.textContent = 'Exibindo todas as tarefas';
    }

    const resp = await fetch(url);
    if (!resp.ok) {
        exibirFeedback('Erro ao carregar lista de tarefas.', 'erro');
        return;
    }
    const tarefas = await resp.json();
    renderizarLista(tarefas);
    await atualizarResumoGlobal();
}

function construirParametrosPesquisa() {
    const params = new URLSearchParams();
    const termo = document.getElementById('busca-termo').value.trim();
    const categoria = document.getElementById('busca-categoria').value.trim();
    const status = document.getElementById('busca-status').value;
    const prioritaria = document.getElementById('busca-prioritaria').value;
    const prazoAte = document.getElementById('busca-prazo').value;

    if (termo) params.append('termo', termo);
    if (categoria) params.append('categoria', categoria);
    if (status) params.append('status', status);
    if (prioritaria) params.append('prioritaria', prioritaria);
    if (prazoAte) params.append('prazoAte', prazoAte);
    return params;
}

function renderizarLista(tarefas) {
    listaTarefasEl.innerHTML = '';
    if (!tarefas || tarefas.length === 0) {
        estadoVazioEl.classList.remove('oculto');
        return;
    }
    estadoVazioEl.classList.add('oculto');

    tarefas.forEach(tarefa => {
        const card = document.createElement('article');
        const classes = ['tarefa-card', `status-${tarefa.status}`];
        if (tarefa.prioritaria) classes.push('prioritaria');
        card.className = classes.join(' ');
        card.dataset.tarefaId = tarefa.id;
        card.dataset.status = tarefa.status;
        card.dataset.prioritaria = String(tarefa.prioritaria);

        const pendente = tarefa.status === 'PENDENTE';
        const rotuloPrioridade = tarefa.prioritaria ? 'Remover Prioridade' : 'Priorizar';

        card.innerHTML = `
            <div class="tarefa-info">
                <div class="tarefa-cabecalho">
                    <span class="tarefa-titulo">${escaparHtml(tarefa.titulo)}</span>
                    ${tarefa.prioritaria ? '<span class="badge badge-prioridade">Prioritária</span>' : ''}
                    <span class="badge badge-categoria">${escaparHtml(tarefa.categoria)}</span>
                    <span class="badge badge-status-${tarefa.status}">${tarefa.status}</span>
                </div>
                ${tarefa.descricao ? `<p class="tarefa-descricao">${escaparHtml(tarefa.descricao)}</p>` : ''}
                <div class="tarefa-meta">
                    ${tarefa.prazo ? `<span>Prazo: <strong>${formatarData(tarefa.prazo)}</strong></span>` : '<span>Sem prazo definido</span>'}
                    <span>ID #${tarefa.id}</span>
                </div>
            </div>
            <div class="tarefa-acoes">
                <button type="button"
                        class="btn btn-acao-prioridade btn-priorizar"
                        data-acao="priorizar"
                        data-id="${tarefa.id}"
                        ${!pendente ? 'disabled' : ''}>
                    ${rotuloPrioridade}
                </button>
                <button type="button"
                        class="btn btn-acao-finalizar btn-finalizar"
                        data-acao="finalizar"
                        data-id="${tarefa.id}"
                        ${!pendente ? 'disabled' : ''}>
                    Finalizar
                </button>
                <button type="button"
                        class="btn btn-acao-cancelar btn-cancelar"
                        data-acao="cancelar"
                        data-id="${tarefa.id}"
                        ${!pendente ? 'disabled' : ''}>
                    Cancelar
                </button>
            </div>
        `;
        listaTarefasEl.appendChild(card);
    });
}

// RF-01: Submissão do formulário de cadastro
formCadastro.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    limparFeedback();

    const payload = {
        titulo: document.getElementById('input-titulo').value,
        descricao: document.getElementById('input-descricao').value,
        categoria: document.getElementById('input-categoria').value,
        prazo: document.getElementById('input-prazo').value || null,
        prioritaria: document.getElementById('input-prioritaria').checked
    };

    const resp = await fetch(API_BASE, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
    });

    if (!resp.ok) {
        const erroBody = await resp.json().catch(() => ({}));
        exibirFeedback(erroBody.erro || 'Não foi possível cadastrar a tarefa.', 'erro');
        return;
    }

    formCadastro.reset();
    exibirFeedback('Tarefa cadastrada com sucesso!', 'sucesso');
    if (modoVisualizacao === 'FINALIZADAS') {
        selecionarAba('TODAS');
    } else {
        await carregarTarefas();
    }
});

// RF-02, RF-03, RF-04: Ações nos cartões da listagem
listaTarefasEl.addEventListener('click', async (evento) => {
    const botao = evento.target.closest('button[data-acao]');
    if (!botao || botao.disabled) return;

    limparFeedback();
    const id = botao.dataset.id;
    const acao = botao.dataset.acao;

    let endpoint = '';
    let mensagemSucesso = '';
    if (acao === 'priorizar') {
        endpoint = `${API_BASE}/${id}/prioridade`;
        mensagemSucesso = 'Prioridade da tarefa atualizada!';
    } else if (acao === 'finalizar') {
        endpoint = `${API_BASE}/${id}/finalizar`;
        mensagemSucesso = 'Tarefa finalizada com sucesso!';
    } else if (acao === 'cancelar') {
        endpoint = `${API_BASE}/${id}/cancelar`;
        mensagemSucesso = 'Tarefa cancelada com sucesso!';
    } else {
        return;
    }

    const resp = await fetch(endpoint, { method: 'PATCH' });
    if (!resp.ok) {
        const erroBody = await resp.json().catch(() => ({}));
        exibirFeedback(erroBody.erro || 'Operação não permitida.', 'erro');
        return;
    }

    exibirFeedback(mensagemSucesso, 'sucesso');
    await carregarTarefas();
});

// RF-05 e RF-06: Alternância de abas
function selecionarAba(novoModo) {
    modoVisualizacao = novoModo;
    abaTodas.classList.toggle('ativa', novoModo === 'TODAS');
    abaTodas.setAttribute('aria-selected', String(novoModo === 'TODAS'));
    abaFinalizadas.classList.toggle('ativa', novoModo === 'FINALIZADAS');
    abaFinalizadas.setAttribute('aria-selected', String(novoModo === 'FINALIZADAS'));
    carregarTarefas();
}

abaTodas.addEventListener('click', () => {
    limparFeedback();
    selecionarAba('TODAS');
});

abaFinalizadas.addEventListener('click', () => {
    limparFeedback();
    selecionarAba('FINALIZADAS');
});

// RF-07: Pesquisa por atributos
formPesquisa.addEventListener('submit', (evento) => {
    evento.preventDefault();
    limparFeedback();
    modoVisualizacao = 'PESQUISA';
    abaTodas.classList.remove('ativa');
    abaFinalizadas.classList.remove('ativa');
    carregarTarefas();
});

btnLimparPesquisa.addEventListener('click', () => {
    formPesquisa.reset();
    limparFeedback();
    selecionarAba('TODAS');
});

document.addEventListener('DOMContentLoaded', () => {
    carregarTarefas();
});
