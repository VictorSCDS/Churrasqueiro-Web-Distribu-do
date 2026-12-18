document.addEventListener('DOMContentLoaded', () => {
    const PEDIDOS_KEY = 'churrasqueiro_pedidos';

    const containerGrid = document.getElementById('pedidosContainer');
    const estadoVazio = document.getElementById('estadoVazioCozinha');
    const btnAtualizar = document.getElementById('btnAtualizarPedidos');

    const countRecebidos = document.getElementById('countRecebidos');
    const countEmPreparo = document.getElementById('countEmPreparo');
    const countProntos = document.getElementById('countProntos');

    const resumoFaturamento = document.getElementById('resumoFaturamento');
    const resumoTicketMedio = document.getElementById('resumoTicketMedio');
    const resumoEntregues = document.getElementById('resumoEntregues');

    function formatarMoeda(valor) {
        return Number(valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
    }

    async function atualizarResumoFinanceiro() {
        if (typeof pedidosCozinhaService === 'undefined' || !pedidosCozinhaService.obterResumo) return;
        const resumo = await pedidosCozinhaService.obterResumo();
        if (resumoFaturamento) resumoFaturamento.textContent = formatarMoeda(resumo.faturamentoTotal);
        if (resumoTicketMedio) resumoTicketMedio.textContent = formatarMoeda(resumo.ticketMedio);
        if (resumoEntregues) resumoEntregues.textContent = resumo.pedidosEntregues ?? 0;
    }

    function obterPedidos() {
        try {
            const data = localStorage.getItem(PEDIDOS_KEY);
            return data ? JSON.parse(data) : [];
        } catch (_) {
            return [];
        }
    }

    if (typeof configurarHeaderUsuario === 'function') {
        configurarHeaderUsuario();
    }

    function salvarPedidos(pedidos) {
        if (typeof pedidosCozinhaService !== 'undefined' && pedidosCozinhaService.salvarPedidos) {
            pedidosCozinhaService.salvarPedidos(pedidos);
        } else {
            localStorage.setItem(PEDIDOS_KEY, JSON.stringify(pedidos));
            window.dispatchEvent(new Event('storage'));
        }
        renderizarPainel();
    }

    async function alterarStatusPedido(pedidoId, novoStatus) {
        if (typeof pedidosCozinhaService !== 'undefined' && pedidosCozinhaService.alterarStatus) {
            await pedidosCozinhaService.alterarStatus(pedidoId, novoStatus);
            renderizarPainel();
            await atualizarResumoFinanceiro();
        } else {
            const pedidos = obterPedidos();
            const index = pedidos.findIndex(p => p.id === Number(pedidoId));
            if (index > -1) {
                pedidos[index].status = novoStatus;
                salvarPedidos(pedidos);
            }
        }
    }

    function renderizarPainel() {
        const todosPedidos = obterPedidos();
        containerGrid.innerHTML = '';

        const recebidos = todosPedidos.filter(p => p.status === 'RECEBIDO').length;
        const preparo = todosPedidos.filter(p => p.status === 'EM_PREPARO').length;
        const prontos = todosPedidos.filter(p => p.status === 'PRONTO').length;

        countRecebidos.textContent = recebidos;
        countEmPreparo.textContent = preparo;
        countProntos.textContent = prontos;

        const pedidosAtivos = todosPedidos.filter(p => p.status !== 'ENTREGUE');

        if (pedidosAtivos.length === 0) {
            containerGrid.style.display = 'none';
            estadoVazio.style.display = 'block';
            return;
        }

        containerGrid.style.display = 'grid';
        estadoVazio.style.display = 'none';

        pedidosAtivos.forEach(pedido => {
            const card = document.createElement('div');
            card.className = `pedido-card-kds status-${pedido.status}`;

            const itensHtml = pedido.itens.map(i => `
        <li class="item-pedido-linha">
          <span><strong class="item-qtd-destaque">${i.quantidade}x</strong> ${i.nome}</span>
        </li>
      `).join('');

            let botaoAcaoHtml = '';
            if (pedido.status === 'RECEBIDO') {
                botaoAcaoHtml = `
          <button type="button" class="btn-status-acao btn-iniciar-preparo" data-id="${pedido.id}">
            <i class="fa-solid fa-fire"></i> INICIAR PREPARO
          </button>
        `;
            } else if (pedido.status === 'EM_PREPARO') {
                botaoAcaoHtml = `
          <button type="button" class="btn-status-acao btn-finalizar-preparo" data-id="${pedido.id}">
            <i class="fa-solid fa-check"></i> MARCAR COMO PRONTO
          </button>
        `;
            } else if (pedido.status === 'PRONTO') {
                botaoAcaoHtml = `
          <button type="button" class="btn-status-acao btn-concluir-entrega" data-id="${pedido.id}">
            <i class="fa-solid fa-bell-concierge"></i> FINALIZAR / ENTREGUE
          </button>
        `;
            }

            const formaPgto = pedido.formaPagamento || 'ESPECIE';
            const statusPgto = pedido.statusPagamento || 'PENDENTE';
            const isPago = statusPgto === 'PAGO';
            const pagamentoHtml = `
              <div style="margin-top: 10px; padding: 8px 12px; border-radius: 8px; display: flex; justify-content: space-between; align-items: center; gap: 8px; background: ${isPago ? 'rgba(16, 185, 129, 0.12)' : 'rgba(245, 158, 11, 0.12)'}; border: 1px solid ${isPago ? 'rgba(16, 185, 129, 0.35)' : 'rgba(245, 158, 11, 0.35)'}; color: ${isPago ? '#34d399' : '#fbbf24'}; font-size: 0.8rem; font-weight: 700;">
                <span>
                  <i class="fa-solid ${isPago ? 'fa-circle-check' : 'fa-clock'}"></i>
                  ${formaPgto} • ${statusPgto}
                </span>
                ${!isPago ? `<button type="button" class="btn-confirmar-pgto" data-id="${pedido.id}" style="background: #10b981; color: #052e16; border: none; border-radius: 6px; padding: 4px 10px; font-weight: 700; cursor: pointer; font-size: 0.75rem;">Confirmar</button>` : ''}
              </div>
            `;

            card.innerHTML = `
        <div class="pedido-kds-header">
          <span class="pedido-numero-tag">Comanda #${pedido.id}</span>
          <span class="pedido-mesa-badge"><i class="fa-solid fa-chair"></i> ${pedido.mesa}</span>
        </div>

        <div class="pedido-kds-corpo">
          <ul class="lista-itens-pedido">
            ${itensHtml}
          </ul>

          ${pedido.observacoes ? `
            <div class="pedido-observacao">
              <i class="fa-regular fa-comment-dots"></i>
              <span>Obs: ${pedido.observacoes}</span>
            </div>
          ` : ''}

          ${pagamentoHtml}
        </div>

        <div class="pedido-kds-footer" style="display: flex; gap: 8px; align-items: center;">
          ${botaoAcaoHtml}
          <button type="button" class="btn-cancelar-pedido" data-id="${pedido.id}" title="Cancelar / Excluir Pedido" style="background: rgba(239, 68, 68, 0.15); color: #ef4444; border: 1px solid rgba(239, 68, 68, 0.35); border-radius: 8px; padding: 10px 12px; cursor: pointer; font-weight: 600;">
            <i class="fa-solid fa-trash"></i>
          </button>
        </div>
      `;

            const btnAcao = card.querySelector('.btn-status-acao');
            if (btnAcao) {
                btnAcao.addEventListener('click', () => {
                    if (pedido.status === 'RECEBIDO') {
                        alterarStatusPedido(pedido.id, 'EM_PREPARO');
                    } else if (pedido.status === 'EM_PREPARO') {
                        alterarStatusPedido(pedido.id, 'PRONTO');
                    } else if (pedido.status === 'PRONTO') {
                        alterarStatusPedido(pedido.id, 'ENTREGUE');
                    }
                });
            }

            const btnConfirmarPgto = card.querySelector('.btn-confirmar-pgto');
            if (btnConfirmarPgto) {
                btnConfirmarPgto.addEventListener('click', async () => {
                    if (typeof pedidosCozinhaService !== 'undefined' && pedidosCozinhaService.confirmarPagamento) {
                        await pedidosCozinhaService.confirmarPagamento(pedido.id);
                    }
                    renderizarPainel();
                });
            }

            const btnCancelar = card.querySelector('.btn-cancelar-pedido');
            if (btnCancelar) {
                btnCancelar.addEventListener('click', async () => {
                    if (!confirm(`Deseja realmente cancelar e excluir a Comanda #${pedido.id}?`)) return;
                    if (typeof pedidosCozinhaService !== 'undefined' && pedidosCozinhaService.deletarPedido) {
                        await pedidosCozinhaService.deletarPedido(pedido.id);
                    } else {
                        const filtrados = obterPedidos().filter(p => p.id !== Number(pedido.id));
                        salvarPedidos(filtrados);
                    }
                    renderizarPainel();
                    await atualizarResumoFinanceiro();
                });
            }

            containerGrid.appendChild(card);
        });
    }

    async function sincronizarEAtualizar() {
        if (typeof pedidosCozinhaService !== 'undefined' && pedidosCozinhaService.obterPedidos) {
            await pedidosCozinhaService.obterPedidos();
        }
        renderizarPainel();
        await atualizarResumoFinanceiro();
    }

    btnAtualizar.addEventListener('click', sincronizarEAtualizar);
    window.addEventListener('storage', renderizarPainel);

    sincronizarEAtualizar();
    setInterval(sincronizarEAtualizar, 3000);
});
