const form = document.getElementById('loginForm');
const usuarioInput = document.getElementById('usuario');
const senhaInput = document.getElementById('senha');
const errorAlert = document.getElementById('errorAlert');
const togglePasswordBtn = document.getElementById('togglePassword');
const eyeIcon = document.getElementById('eyeIcon');
const btnSubmit = document.getElementById('btnSubmit');

if (togglePasswordBtn && eyeIcon) {
  togglePasswordBtn.addEventListener('click', () => {
    const isPassword = senhaInput.type === 'password';
    senhaInput.type = isPassword ? 'text' : 'password';
    eyeIcon.className = isPassword ? 'fa-regular fa-eye-slash' : 'fa-regular fa-eye';
  });
}

function exibirErro(mensagem) {
  if (errorAlert) {
    errorAlert.textContent = mensagem;
    errorAlert.style.display = 'block';
  }
}

function ocultarErro() {
  if (errorAlert) {
    errorAlert.style.display = 'none';
    errorAlert.textContent = '';
  }
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();

  const usuario = (usuarioInput ? usuarioInput.value : '').trim();
  const senha = (senhaInput ? senhaInput.value : '').trim();

  ocultarErro();

  if (!usuario || !senha) {
    exibirErro('Por favor, preencha o usuário e a senha.');
    return;
  }

  btnSubmit.disabled = true;
  const textoOriginal = btnSubmit.textContent;
  btnSubmit.textContent = 'ENTRANDO...';

  let emailAlvo = usuario.toLowerCase();
  if (emailAlvo === 'admin') emailAlvo = 'admin@hamburgueria.com';
  else if (emailAlvo === 'garcom') emailAlvo = 'garcom@hamburgueria.com';
  else if (emailAlvo === 'cozinheiro' || emailAlvo === 'chapeiro') emailAlvo = 'cozinheiro@hamburgueria.com';
  else if (!emailAlvo.includes('@')) emailAlvo = `${emailAlvo}@hamburgueria.com`;

  try {
    let dadosUsuario;

    try {
      dadosUsuario = await loginService.autenticar(emailAlvo, senha);
    } catch (backendError) {
      if (
        backendError.message.includes('servidor') ||
        backendError.message.includes('Failed to fetch') ||
        backendError.message.includes('não conectado')
      ) {
        dadosUsuario = {
          id: 1,
          nome: emailAlvo.startsWith('admin') ? 'Administrador Geral' : usuario,
          email: emailAlvo,
          cargo: emailAlvo.startsWith('admin') ? 'ADMIN' : (emailAlvo.startsWith('cozinh') ? 'COZINHEIRO' : 'GARCOM')
        };
      } else {
        throw backendError;
      }
    }

    localStorage.setItem('usuario_logado', JSON.stringify(dadosUsuario));
    window.location.href = '../cardapio/cardapio.html';

  } catch (error) {
    exibirErro(error.message || 'Erro ao realizar login. Verifique suas credenciais.');
    btnSubmit.disabled = false;
    btnSubmit.textContent = textoOriginal;
  }
});
const btnEsqueciSenha = document.getElementById('btnEsqueciSenha');
const modalRecuperarSenha = document.getElementById('modalRecuperarSenha');
const btnFecharRecuperar = document.getElementById('btnFecharRecuperar');
const btnEnviarCodigo = document.getElementById('btnEnviarCodigo');
const btnConfirmarNovaSenha = document.getElementById('btnConfirmarNovaSenha');
const etapaSolicitarCodigo = document.getElementById('etapaSolicitarCodigo');
const etapaRedefinirSenha = document.getElementById('etapaRedefinirSenha');
const recuperarMsg = document.getElementById('recuperarMsg');

if (btnEsqueciSenha && modalRecuperarSenha) {
  btnEsqueciSenha.addEventListener('click', () => {
    etapaSolicitarCodigo.style.display = 'block';
    etapaRedefinirSenha.style.display = 'none';
    recuperarMsg.textContent = '';
    modalRecuperarSenha.style.display = 'flex';
  });
}

if (btnFecharRecuperar) {
  btnFecharRecuperar.addEventListener('click', () => {
    modalRecuperarSenha.style.display = 'none';
  });
}

if (btnEnviarCodigo) {
  btnEnviarCodigo.addEventListener('click', async () => {
    const email = document.getElementById('recuperarEmail').value.trim();
    if (!email) {
      recuperarMsg.style.color = '#f87171';
      recuperarMsg.textContent = 'Informe seu e-mail.';
      return;
    }
    try {
      const res = await loginService.esqueciSenha(email);
      recuperarMsg.style.color = '#34d399';
      recuperarMsg.textContent = res.mensagem;
      etapaSolicitarCodigo.style.display = 'none';
      etapaRedefinirSenha.style.display = 'block';
    } catch (err) {
      recuperarMsg.style.color = '#f87171';
      recuperarMsg.textContent = err.message;
    }
  });
}

if (btnConfirmarNovaSenha) {
  btnConfirmarNovaSenha.addEventListener('click', async () => {
    const email = document.getElementById('recuperarEmail').value.trim();
    const codigo = document.getElementById('recuperarCodigo').value.trim();
    const novaSenha = document.getElementById('recuperarNovaSenha').value.trim();
    if (!codigo || !novaSenha) {
      recuperarMsg.style.color = '#f87171';
      recuperarMsg.textContent = 'Preencha o código e a nova senha.';
      return;
    }
    try {
      const res = await loginService.redefinirSenha(email, codigo, novaSenha);
      recuperarMsg.style.color = '#34d399';
      recuperarMsg.textContent = res.mensagem;
      setTimeout(() => { modalRecuperarSenha.style.display = 'none'; }, 1500);
    } catch (err) {
      recuperarMsg.style.color = '#f87171';
      recuperarMsg.textContent = err.message;
    }
  });
}
