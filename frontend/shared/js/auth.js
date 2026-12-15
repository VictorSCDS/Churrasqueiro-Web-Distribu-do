function getUsuarioLogado() {
  const usuario = localStorage.getItem('usuario_logado');
  return usuario ? JSON.parse(usuario) : null;
}

function estaAutenticado() {
  return getUsuarioLogado() !== null;
}

function logout() {
  localStorage.removeItem('usuario_logado');
  window.location.href = '../login/login.html';
}

function exigirAutenticacao() {
  if (!estaAutenticado()) {
    window.location.href = '../login/login.html';
  }
}

function configurarHeaderUsuario() {
  const usuario = getUsuarioLogado();
  const elNome = document.getElementById('usuarioNome');
  const elCargo = document.getElementById('usuarioCargo');
  const painel = document.querySelector('.usuario-painel');
  const btnLogin = document.querySelector('.btn-acesso-funcionario');
  const navLinks = document.querySelector('.nav-links');

  if (usuario && usuario.cargo) {
    if (elNome) elNome.textContent = usuario.nome || 'Colaborador';
    if (elCargo) elCargo.textContent = usuario.cargo || 'STAFF';
    if (painel) painel.style.display = 'flex';
    if (btnLogin) btnLogin.style.display = 'none';
    if (navLinks) navLinks.style.display = 'flex';
  } else {
    if (painel) painel.style.display = 'none';
    if (btnLogin) btnLogin.style.display = 'flex';
  }

  const btnLogout = document.getElementById('btnLogout');
  if (btnLogout) {
    btnLogout.addEventListener('click', (e) => {
      e.preventDefault();
      logout();
    });
  }
}

(function ativarRastreioConsole() {
  if (typeof window === 'undefined' || typeof window.fetch !== 'function' || window.__rastreioAtivo) return;
  window.__rastreioAtivo = true;
  const fetchOriginal = window.fetch.bind(window);

  window.fetch = async function (input, init) {
    const url = typeof input === 'string' ? input : (input && input.url ? input.url : '');
    const metodo = (init && init.method) || (input && input.method) || 'GET';
    if (!url.includes('/api/')) {
      return fetchOriginal(input, init);
    }

    const inicio = performance.now();
    try {
      const res = await fetchOriginal(input, init);
      const tempoMs = Math.round(performance.now() - inicio);
      const backend = res.headers.get('X-Backend') || 'desconhecido';
      const no = res.headers.get('X-Rastreio-No') || 'N/A';
      const banco = res.headers.get('X-Rastreio-Banco') || 'N/A';
      const msg = `[RASTREIO] ${metodo.toUpperCase()} ${url} | STATUS=${res.status} (${tempoMs}ms) | PC/BACKEND=${backend} | NO=${no} | BANCO=${banco}`;
      if (res.ok) {
        console.log(msg);
      } else {
        console.warn(msg);
      }
      return res;
    } catch (err) {
      const tempoMs = Math.round(performance.now() - inicio);
      console.warn(`[RASTREIO] ${metodo.toUpperCase()} ${url} | FALHA (${tempoMs}ms) | ${err.message}`);
      throw err;
    }
  };
})();
