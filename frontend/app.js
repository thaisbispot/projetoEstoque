// ===== CONFIG =====
const API = '/api';

// ===== STATE =====
let todosOsProdutos = [];
let todasAsCategorias = [];
let usuarioLogado = null;

// ===== INIT =====
document.addEventListener('DOMContentLoaded', () => {
  setupAuth();
  setupNav();
  setupHamburger();
  const usuarioSalvo = localStorage.getItem('estoque_usuario');
  if (usuarioSalvo) {
    usuarioLogado = JSON.parse(usuarioSalvo);
    entrarNoSistema();
  }
});

// ===== NAVEGAÇÃO =====
function setupNav() {
  document.querySelectorAll('.nav-link').forEach(link => {
    link.addEventListener('click', e => {
      e.preventDefault();
      const page = link.dataset.page;
      navegarPara(page);
      // Fechar sidebar em mobile
      document.getElementById('sidebar').classList.remove('open');
    });
  });
}

function navegarPara(page) {
  document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));

  document.querySelector(`[data-page="${page}"]`).classList.add('active');
  document.getElementById(`page-${page}`).classList.add('active');
  document.getElementById('topbar-title').textContent =
    { dashboard: 'Dashboard', produtos: 'Produtos', movimentacoes: 'Movimentações', alertas: 'Alertas' }[page];

  if (page === 'dashboard')     carregarDashboard();
  if (page === 'produtos')      carregarProdutos();
  if (page === 'movimentacoes') carregarMovimentacoes();
  if (page === 'alertas')       carregarAlertas();
}

function setupHamburger() {
  document.getElementById('hamburger').addEventListener('click', () => {
    document.getElementById('sidebar').classList.toggle('open');
  });
}

// ===== AUTH =====
function setupAuth() {
  document.getElementById('form-login').addEventListener('submit', fazerLogin);
  document.getElementById('form-cadastro').addEventListener('submit', cadastrarUsuario);
}

function mostrarAuth(tipo) {
  const isLogin = tipo === 'login';
  document.getElementById('tab-login').classList.toggle('active', isLogin);
  document.getElementById('tab-cadastro').classList.toggle('active', !isLogin);
  document.getElementById('form-login').classList.toggle('active', isLogin);
  document.getElementById('form-cadastro').classList.toggle('active', !isLogin);
  document.getElementById('auth-subtitle').textContent = isLogin
    ? 'Entre com seu usuário para acessar o painel.'
    : 'Preencha seus dados para criar o acesso.';
}

async function fazerLogin(e) {
  e.preventDefault();

  const usuario = document.getElementById('login-usuario').value.trim();
  const senha = document.getElementById('login-senha').value;

  if (!usuario || !senha) {
    mostrarToast('Informe usuário e senha.', 'error');
    return;
  }

  try {
    usuarioLogado = await apiFetch('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ usuario, senha })
    });
    localStorage.setItem('estoque_usuario', JSON.stringify(usuarioLogado));
    entrarNoSistema();
    mostrarToast('Login realizado com sucesso!', 'success');
  } catch (e) {
    mostrarToast(e.message, 'error');
  }
}

async function cadastrarUsuario(e) {
  e.preventDefault();

  const dto = {
    nome: valorCampo('cad-nome'),
    sobrenome: valorCampo('cad-sobrenome'),
    matricula: valorCampo('cad-matricula'),
    cpf: valorCampo('cad-cpf'),
    sexo: valorCampo('cad-sexo'),
    dataNascimento: valorCampo('cad-data-nascimento'),
    email: valorCampo('cad-email'),
    telefone: valorCampo('cad-telefone'),
    usuario: valorCampo('cad-usuario'),
    senha: document.getElementById('cad-senha').value,
    funcao: valorCampo('cad-funcao'),
    cep: valorCampo('cad-cep'),
    endereco: valorCampo('cad-endereco'),
    cidade: valorCampo('cad-cidade'),
    bairro: valorCampo('cad-bairro'),
    estado: valorCampo('cad-estado'),
    numero: valorCampo('cad-numero'),
    complemento: valorCampo('cad-complemento') || null
  };

  const obrigatorios = [
    'nome', 'sobrenome', 'matricula', 'cpf', 'sexo', 'dataNascimento', 'email',
    'telefone', 'usuario', 'senha', 'funcao', 'cep', 'endereco', 'cidade',
    'bairro', 'estado', 'numero'
  ];

  if (obrigatorios.some(campo => !dto[campo])) {
    mostrarToast('Preencha todos os campos obrigatórios do cadastro.', 'error');
    return;
  }

  if (dto.senha.length < 6) {
    mostrarToast('A senha deve ter pelo menos 6 caracteres.', 'error');
    return;
  }

  try {
    await apiFetch('/auth/cadastro', {
      method: 'POST',
      body: JSON.stringify(dto)
    });
    document.getElementById('form-cadastro').reset();
    document.getElementById('form-login').reset();
    mostrarAuth('login');
    mostrarToast('Cadastro realizado com sucesso! Faça login para entrar.', 'success');
  } catch (e) {
    mostrarToast(e.message, 'error');
  }
}

function valorCampo(id) {
  return document.getElementById(id).value.trim();
}

function entrarNoSistema() {
  document.body.classList.add('authenticated');
  document.getElementById('topbar-user').textContent = usuarioLogado
    ? `${usuarioLogado.nome} ${usuarioLogado.sobrenome}`
    : '';
  navegarPara('dashboard');
}

function sair() {
  localStorage.removeItem('estoque_usuario');
  usuarioLogado = null;
  document.body.classList.remove('authenticated');
  document.getElementById('form-login').reset();
  mostrarAuth('login');
}

// ===== API HELPERS =====
async function apiFetch(path, options = {}) {
  try {
    const res = await fetch(API + path, {
      headers: { 'Content-Type': 'application/json' },
      ...options
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ erro: `Erro ${res.status}` }));
      throw new Error(err.erro || `Erro ${res.status}`);
    }
    if (res.status === 204) return null;
    return await res.json();
  } catch (e) {
    if (e.message.includes('fetch') || e.message.includes('Failed')) {
      throw new Error('Não foi possível conectar ao servidor. Verifique se o backend está rodando.');
    }
    throw e;
  }
}

// ===== TOAST =====
let toastTimer;
function mostrarToast(msg, tipo = 'success') {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.className = `toast show toast-${tipo}`;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { t.className = 'toast'; }, 3500);
}

// ===== UTILS =====
function statusBadge(status) {
  const map = {
    NORMAL:      ['badge-normal',      '●',  'Normal'],
    BAIXO:       ['badge-baixo',       '▲',  'Estoque Baixo'],
    CRITICO:     ['badge-critico',     '⚠',  'Crítico'],
    SEM_ESTOQUE: ['badge-sem-estoque', '✕',  'Sem Estoque'],
    MAXIMO:      ['badge-maximo',      '▼',  'Máximo'],
  };
  const [cls, icon, label] = map[status] || ['badge-normal', '●', status];
  return `<span class="badge ${cls}">${icon} ${label}</span>`;
}

function tipoBadge(tipo) {
  return tipo === 'ENTRADA'
    ? `<span class="badge badge-entrada">▲ Entrada</span>`
    : `<span class="badge badge-saida">▼ Saída</span>`;
}

function formatData(iso) {
  if (!iso) return '—';
  const d = new Date(iso);
  return d.toLocaleDateString('pt-BR') + ' ' + d.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
}

function formatMoeda(v) {
  return Number(v).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

// ===== DASHBOARD =====
async function carregarDashboard() {
  try {
    const [dash, produtos] = await Promise.all([
      apiFetch('/produtos/dashboard'),
      apiFetch('/produtos')
    ]);

    document.getElementById('kpi-total').textContent   = dash.totalProdutos ?? 0;
    document.getElementById('kpi-itens').textContent   = dash.totalItensEstoque ?? 0;
    document.getElementById('kpi-baixo').textContent   = dash.produtosEstoqueBaixo ?? 0;
    document.getElementById('kpi-critico').textContent = dash.produtosNivelCritico ?? 0;

    const tbody = document.getElementById('tbody-dashboard');
    tbody.innerHTML = produtos.map(p => `
      <tr>
        <td><span class="code-badge">${p.codigo}</span></td>
        <td>${p.nome}</td>
        <td>${p.prateleira}</td>
        <td>${p.quantidadeAtual}</td>
        <td>${p.quantidadeMinima}</td>
        <td>${statusBadge(p.statusEstoque)}</td>
      </tr>`).join('');

  } catch (e) {
    document.getElementById('tbody-dashboard').innerHTML =
      `<tr><td colspan="6" class="loading">⚠ ${e.message}</td></tr>`;
  }
}

// ===== PRODUTOS =====
async function carregarProdutos() {
  const tbody = document.getElementById('tbody-produtos');
  tbody.innerHTML = `<tr><td colspan="8" class="loading">Carregando...</td></tr>`;

  try {
    const [produtos, categorias] = await Promise.all([
      apiFetch('/produtos'),
      apiFetch('/categorias')
    ]);
    todosOsProdutos = produtos;
    todasAsCategorias = categorias;
    renderizarProdutos(produtos);
  } catch (e) {
    tbody.innerHTML = `<tr><td colspan="8" class="loading">⚠ ${e.message}</td></tr>`;
  }
}

function renderizarProdutos(produtos) {
  const tbody = document.getElementById('tbody-produtos');
  if (!produtos.length) {
    tbody.innerHTML = `<tr><td colspan="8" class="loading">Nenhum produto encontrado.</td></tr>`;
    return;
  }
  tbody.innerHTML = produtos.map(p => `
    <tr>
      <td><span class="code-badge">${p.codigo}</span></td>
      <td>${p.nome}</td>
      <td>${p.categoria?.nome || '—'}</td>
      <td>${p.prateleira}</td>
      <td>${p.quantidadeAtual} ${p.unidadeMedida || ''}</td>
      <td>${formatMoeda(p.precoUnitario)}</td>
      <td>${statusBadge(p.statusEstoque)}</td>
      <td>
        <button class="btn-icon" title="Editar" onclick="editarProduto(${p.id})">✎</button>
        <button class="btn-icon btn-danger" title="Inativar" onclick="inativarProduto(${p.id}, '${p.nome.replace(/'/g,"\\'")}')">✕</button>
      </td>
    </tr>`).join('');
}

function filtrarProdutos() {
  const q = document.getElementById('search-produto').value.toLowerCase();
  const filtrados = todosOsProdutos.filter(p =>
    p.nome.toLowerCase().includes(q) ||
    p.codigo.toLowerCase().includes(q) ||
    (p.prateleira || '').toLowerCase().includes(q)
  );
  renderizarProdutos(filtrados);
}

// ===== MOVIMENTAÇÕES =====
async function carregarMovimentacoes() {
  const tbody = document.getElementById('tbody-movimentacoes');
  tbody.innerHTML = `<tr><td colspan="8" class="loading">Carregando...</td></tr>`;
  try {
    const movs = await apiFetch('/movimentacoes');
    if (!movs.length) {
      tbody.innerHTML = `<tr><td colspan="8" class="loading">Nenhuma movimentação registrada.</td></tr>`;
      return;
    }
    tbody.innerHTML = movs.map(m => `
      <tr>
        <td style="font-family:var(--font-mono);font-size:12px;white-space:nowrap">${formatData(m.criadoEm)}</td>
        <td>${m.produto?.nome || '—'}</td>
        <td>${tipoBadge(m.tipo)}</td>
        <td><strong>${m.quantidade}</strong></td>
        <td style="color:var(--text-muted)">${m.quantidadeAntes}</td>
        <td>${m.quantidadeDepois}</td>
        <td>${m.responsavel || '—'}</td>
        <td style="color:var(--text-muted);font-size:12px">${m.observacao || '—'}</td>
      </tr>`).join('');
  } catch (e) {
    tbody.innerHTML = `<tr><td colspan="8" class="loading">⚠ ${e.message}</td></tr>`;
  }
}

// ===== ALERTAS =====
async function carregarAlertas() {
  const wrapper = document.getElementById('alertas-wrapper');
  wrapper.innerHTML = `<div class="loading">Carregando alertas...</div>`;
  try {
    const [criticos, baixo] = await Promise.all([
      apiFetch('/produtos/nivel-critico'),
      apiFetch('/produtos/estoque-baixo')
    ]);

    // Juntar e deduplicar por id
    const map = new Map();
    criticos.forEach(p => map.set(p.id, { ...p, _nivel: 'critico' }));
    baixo.forEach(p => { if (!map.has(p.id)) map.set(p.id, { ...p, _nivel: 'baixo' }); });

    const todos = [...map.values()];

    if (!todos.length) {
      wrapper.innerHTML = `<div class="alerta-empty">✓ Nenhum produto precisando de reposição!</div>`;
      return;
    }

    wrapper.innerHTML = todos.map(p => {
      const isCritico = p._nivel === 'critico';
      const semEstoque = p.quantidadeAtual === 0;
      const icon = semEstoque ? '🚨' : isCritico ? '⚠️' : '📦';
      const acao = semEstoque ? 'Emitir Nota de Compra' : isCritico ? 'Solicitar Reposição Urgente' : 'Repor Estoque';
      return `
        <div class="alerta-card alerta-${isCritico ? 'critico' : 'baixo'}">
          <span class="alerta-icon">${icon}</span>
          <div class="alerta-info">
            <div class="alerta-nome">${p.nome} <span class="code-badge" style="font-size:11px">${p.codigo}</span></div>
            <div class="alerta-detalhe">
              Prateleira: <strong>${p.prateleira}</strong> &nbsp;|&nbsp;
              Qtd atual: <strong>${p.quantidadeAtual}</strong> &nbsp;|&nbsp;
              Mínimo: <strong>${p.quantidadeMinima}</strong>
              ${semEstoque ? ' &nbsp;|&nbsp; <strong style="color:var(--accent2)">SEM ESTOQUE</strong>' : ''}
            </div>
          </div>
          <button class="alerta-acao" onclick="abrirMovComProduto(${p.id})">${acao}</button>
        </div>`;
    }).join('');
  } catch (e) {
    wrapper.innerHTML = `<div class="loading">⚠ ${e.message}</div>`;
  }
}

// ===== MODAL PRODUTO =====
async function abrirModalProduto() {
  // Garantir que categorias estejam carregadas
  if (!todasAsCategorias.length) {
    try { todasAsCategorias = await apiFetch('/categorias'); } catch {}
  }

  // Limpar form
  document.getElementById('prod-id').value       = '';
  document.getElementById('prod-codigo').value   = '';
  document.getElementById('prod-nome').value     = '';
  document.getElementById('prod-descricao').value = '';
  document.getElementById('prod-prateleira').value = '';
  document.getElementById('prod-qtd-atual').value = '0';
  document.getElementById('prod-qtd-min').value  = '5';
  document.getElementById('prod-qtd-max').value  = '100';
  document.getElementById('prod-preco').value    = '0.00';
  document.getElementById('prod-unidade').value  = 'UN';
  document.getElementById('modal-produto-title').textContent = 'Novo Produto';

  preencherSelectCategorias();
  document.getElementById('modal-produto').classList.add('open');
}

async function editarProduto(id) {
  if (!todasAsCategorias.length) {
    try { todasAsCategorias = await apiFetch('/categorias'); } catch {}
  }
  try {
    const p = await apiFetch(`/produtos/${id}`);
    document.getElementById('prod-id').value          = p.id;
    document.getElementById('prod-codigo').value      = p.codigo;
    document.getElementById('prod-nome').value        = p.nome;
    document.getElementById('prod-descricao').value   = p.descricao || '';
    document.getElementById('prod-prateleira').value  = p.prateleira;
    document.getElementById('prod-qtd-atual').value   = p.quantidadeAtual;
    document.getElementById('prod-qtd-min').value     = p.quantidadeMinima;
    document.getElementById('prod-qtd-max').value     = p.quantidadeMaxima;
    document.getElementById('prod-preco').value       = p.precoUnitario;
    document.getElementById('prod-unidade').value     = p.unidadeMedida || 'UN';
    document.getElementById('modal-produto-title').textContent = 'Editar Produto';
    preencherSelectCategorias(p.categoria?.id);
    document.getElementById('modal-produto').classList.add('open');
  } catch (e) {
    mostrarToast('Erro ao carregar produto: ' + e.message, 'error');
  }
}

function preencherSelectCategorias(selecionadoId = null) {
  const sel = document.getElementById('prod-categoria');
  sel.innerHTML = `<option value="">Sem categoria</option>` +
    todasAsCategorias.map(c =>
      `<option value="${c.id}" ${c.id == selecionadoId ? 'selected' : ''}>${c.nome}</option>`
    ).join('');
}

async function salvarProduto() {
  const id      = document.getElementById('prod-id').value;
  const codigo  = document.getElementById('prod-codigo').value.trim();
  const nome    = document.getElementById('prod-nome').value.trim();
  const prateleira = document.getElementById('prod-prateleira').value.trim();

  if (!codigo || !nome || !prateleira) {
    mostrarToast('Preencha os campos obrigatórios: Código, Nome e Prateleira.', 'error');
    return;
  }

  const dto = {
    codigo,
    nome,
    descricao:       document.getElementById('prod-descricao').value.trim() || null,
    prateleira,
    quantidadeAtual: parseInt(document.getElementById('prod-qtd-atual').value) || 0,
    quantidadeMinima: parseInt(document.getElementById('prod-qtd-min').value) || 5,
    quantidadeMaxima: parseInt(document.getElementById('prod-qtd-max').value) || 100,
    precoUnitario:   parseFloat(document.getElementById('prod-preco').value) || 0,
    unidadeMedida:   document.getElementById('prod-unidade').value.trim() || 'UN',
    categoriaId:     document.getElementById('prod-categoria').value || null,
  };

  try {
    if (id) {
      await apiFetch(`/produtos/${id}`, { method: 'PUT', body: JSON.stringify(dto) });
      mostrarToast('Produto atualizado com sucesso!', 'success');
    } else {
      await apiFetch('/produtos', { method: 'POST', body: JSON.stringify(dto) });
      mostrarToast('Produto cadastrado com sucesso!', 'success');
    }
    fecharModal('modal-produto');
    // Recarregar página atual
    const paginaAtiva = document.querySelector('.page.active').id.replace('page-', '');
    navegarPara(paginaAtiva);
  } catch (e) {
    mostrarToast('Erro: ' + e.message, 'error');
  }
}

async function inativarProduto(id, nome) {
  if (!confirm(`Deseja inativar o produto "${nome}"?`)) return;
  try {
    await apiFetch(`/produtos/${id}`, { method: 'DELETE' });
    mostrarToast('Produto inativado.', 'success');
    carregarProdutos();
  } catch (e) {
    mostrarToast('Erro: ' + e.message, 'error');
  }
}

// ===== MODAL MOVIMENTAÇÃO =====
async function abrirModalMovimentacao() {
  try {
    const produtos = await apiFetch('/produtos');
    const sel = document.getElementById('mov-produto');
    sel.innerHTML = produtos.map(p =>
      `<option value="${p.id}">${p.nome} (${p.codigo}) — Qtd: ${p.quantidadeAtual}</option>`
    ).join('');
  } catch (e) {
    mostrarToast('Erro ao carregar produtos: ' + e.message, 'error');
    return;
  }

  document.getElementById('mov-quantidade').value  = '1';
  document.getElementById('mov-responsavel').value = usuarioLogado
    ? `${usuarioLogado.nome} ${usuarioLogado.sobrenome}`
    : '';
  document.getElementById('mov-observacao').value  = '';
  document.getElementById('mov-tipo').value        = 'ENTRADA';
  document.getElementById('modal-movimentacao').classList.add('open');
}

async function abrirMovComProduto(produtoId) {
  await abrirModalMovimentacao();
  document.getElementById('mov-produto').value = produtoId;
  document.getElementById('mov-tipo').value    = 'ENTRADA';
}

async function salvarMovimentacao() {
  const produtoId  = document.getElementById('mov-produto').value;
  const tipo       = document.getElementById('mov-tipo').value;
  const quantidade = parseInt(document.getElementById('mov-quantidade').value);

  if (!produtoId) { mostrarToast('Selecione um produto.', 'error'); return; }
  if (!quantidade || quantidade < 1) { mostrarToast('Quantidade deve ser maior que zero.', 'error'); return; }

  const dto = {
    produtoId:   parseInt(produtoId),
    tipo,
    quantidade,
    responsavel: document.getElementById('mov-responsavel').value.trim() || null,
    observacao:  document.getElementById('mov-observacao').value.trim()  || null,
  };

  try {
    await apiFetch('/movimentacoes', { method: 'POST', body: JSON.stringify(dto) });
    mostrarToast(`${tipo === 'ENTRADA' ? 'Entrada' : 'Saída'} registrada com sucesso!`, 'success');
    fecharModal('modal-movimentacao');
    const paginaAtiva = document.querySelector('.page.active').id.replace('page-', '');
    navegarPara(paginaAtiva);
  } catch (e) {
    mostrarToast('Erro: ' + e.message, 'error');
  }
}

// ===== MODAL CLOSE =====
function fecharModal(id) {
  document.getElementById(id).classList.remove('open');
}

// Fechar ao clicar fora
document.querySelectorAll('.modal-overlay').forEach(overlay => {
  overlay.addEventListener('click', e => {
    if (e.target === overlay) fecharModal(overlay.id);
  });
});

// ESC fecha modais
document.addEventListener('keydown', e => {
  if (e.key === 'Escape') {
    document.querySelectorAll('.modal-overlay.open').forEach(m => m.classList.remove('open'));
  }
});
