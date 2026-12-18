document.addEventListener('DOMContentLoaded', () => {
    const PEDIDOS_KEY = 'churrasqueiro_pedidos';

    const numeroComanda = document.getElementById('numeroComanda');
    const nomeMesa = document.getElementById('nomeMesa');
    const linhaProgresso = document.getElementById('linhaProgresso');

    const etapaRecebido = document.getElementById('etapaRecebido');
    const etapaPreparo = document.getElementById('etapaPreparo');
    const etapaPronto = document.getElementById('etapaPronto');
    const etapaEntregue = document.getElementById('etapaEntregue');

    const tituloMensagem = document.getElementById('tituloMensagem');
    const subtituloMensagem = document.getElementById('subtituloMensagem');
    const listaItensCliente = document.getElementById('listaItensCliente');
    const valorTotalCliente = document.getElementById('valorTotalCliente');

    const staffNav = document.getElementById('staffNav');
    const staffUserPanel = document.getElementById('staffUserPanel');
    const seletorComandasBox = document.getElementById('seletorComandasBox');
    const selectComandaAtiva = document.getElementById('selectComandaAtiva');
    const mapaMesasGrid = document.getElementById('mapaMesasGrid');
    const pedidosOnlineGrid = document.getElementById('pedidosOnlineGrid');
    const inputBuscarComanda = document.getElementById('inputBuscarComanda');
    const btnBuscarComanda = document.getElementById('btnBuscarComanda');

    const MESAS_SALAO = ['Mesa 01', 'Mesa 02', 'Mesa 03', 'Mesa 04', 'Mesa 05', 'Mesa 06', 'Mesa 07', 'Mesa 08'];

    const usuarioLogado = typeof getUsuarioLogado === 'function' ? getUsuarioLogado() : null;
    const isStaff = Boolean(usuarioLogado && usuarioLogado.cargo);

    if (isStaff) {
        if (staffNav) staffNav.style.display = 'flex';
        if (staffUserPanel) staffUserPanel.style.display = 'flex';
        if (typeof configurarHeaderUsuario === 'function') {
            configurarHeaderUsuario();
        }
    }

    function obterTodosPedidos() {
        try {
            const data = localStorage.getItem(PEDIDOS_KEY);
            return data ? JSON.parse(data) : [];
        } catch (_) {
            return [];
        }
    }

    function obterIdPedidoAlvo() {

        const params = new URLSearchParams(window.location.search);
        const paramId = params.get('id');
        if (paramId) return Number(paramId);

        if (selectComandaAtiva && selectComandaAtiva.value) {
            return Number(selectComandaAtiva.value);
        }

        const ultimoId = localStorage.getItem('churrasqueiro_ultimo_pedido_id');
        if (ultimoId) return Number(ultimoId);

        const pedidos = obterTodosPedidos();
        return pedidos.length > 0 ? pedidos[0].id : null;
    }

    function obterPedidoAtual() {
        const pedidos = obterTodosPedidos();
        if (pedidos.length === 0) return null;

        const idAlvo = obterIdPedidoAlvo();
        if (idAlvo) {
            const encontrado = pedidos.find(p => p.id === idAlvo);
            if (encontrado) return encontrado;
        }

        return pedidos[0];
    }

    function formatarMoeda(valor) {
        return (valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
    }

    function atualizarSeletorComandas(pedidos, pedidoAtual) {
        if (!seletorComandasBox) return;

        if (!isStaff) {
            seletorComandasBox.style.display = 'none';
            return;
        }

        seletorComandasBox.style.display = 'block';
        const pedidosAtivos = pedidos.filter(p => p.status !== 'ENTREGUE');
        const contagemLivresEl = document.getElementById('contagemMesasLivres');
        const contagemOcupadasEl = document.getElementById('contagemMesasOcupadas');
        const pedidosOnlineSecao = document.getElementById('pedidosOnlineSecao');
        let totalLivres = 0;
        let totalOcupadas = 0;

        if (mapaMesasGrid) {
            mapaMesasGrid.innerHTML = '';
            MESAS_SALAO.forEach(nomeMesaSalao => {
                const numeroMesa = nomeMesaSalao.replace(/\D/g, '');
                const pedidoMesa = pedidosAtivos.find(p =>
                    (p.mesa || '').toLowerCase().includes(nomeMesaSalao.toLowerCase())
                );
                const card = document.createElement('button');
                card.type = 'button';

                if (pedidoMesa) {
                    totalOcupadas++;
                    const isSelecionada = pedidoAtual && pedidoAtual.id === pedidoMesa.id;
                    card.className = `mesa-card mesa-ocupada ${isSelecionada ? 'mesa-selecionada' : ''}`;
                    const clienteInfo = (pedidoMesa.mesa || '')
                        .replace(new RegExp(nomeMesaSalao, 'i'), '')
                        .replace(/^[\s\-|•]+/, '')
                        .trim();
                    const nomeClienteExibicao = clienteInfo || 'Cliente no salão';
                    const statusLabel = (pedidoMesa.status || '').replace('_', ' ');

                    card.innerHTML = `
                        <div class="mesa-card-topo">
                            <span class="mesa-comanda-tag">Comanda #${pedidoMesa.id}</span>
                            <span class="mesa-badge">Ocupada</span>
                        </div>
                        <div class="mesa-ilustracao">
                            <span class="cadeira cadeira-top"></span>
                            <span class="cadeira cadeira-bottom"></span>
                            <span class="cadeira cadeira-left"></span>
                            <span class="cadeira cadeira-right"></span>
                            <div class="tampo-mesa">
                                <span class="tampo-numero">${numeroMesa}</span>
                                <span class="tampo-sub">Mesa</span>
                            </div>
                        </div>
                        <div class="mesa-rodape">
                            <div class="mesa-cliente-nome" title="${nomeClienteExibicao}">
                                <i class="fa-solid fa-user" style="font-size: 0.72rem; color: #a1a1aa;"></i>
                                <span>${nomeClienteExibicao}</span>
                            </div>
                            <div class="mesa-status-linha">
                                <span class="mesa-valor">${formatarMoeda(pedidoMesa.total)}</span>
                                <span class="mesa-status-pill">${statusLabel}</span>
                            </div>
                        </div>
                    `;
                    card.addEventListener('click', () => {
                        localStorage.setItem('churrasqueiro_ultimo_pedido_id', String(pedidoMesa.id));
                        renderizarPedido();
                    });
                } else {
                    totalLivres++;
                    card.className = 'mesa-card mesa-livre';
                    card.innerHTML = `
                        <div class="mesa-card-topo">
                            <span class="mesa-comanda-tag" style="color: #86efac;">${nomeMesaSalao}</span>
                            <span class="mesa-badge">Livre</span>
                        </div>
                        <div class="mesa-ilustracao">
                            <span class="cadeira cadeira-top"></span>
                            <span class="cadeira cadeira-bottom"></span>
                            <span class="cadeira cadeira-left"></span>
                            <span class="cadeira cadeira-right"></span>
                            <div class="tampo-mesa">
                                <span class="tampo-numero">${numeroMesa}</span>
                                <span class="tampo-sub">Livre</span>
                            </div>
                        </div>
                        <div class="mesa-rodape" style="border-top-color: rgba(34, 197, 94, 0.22);">
                            <div class="mesa-cliente-nome">
                                <i class="fa-solid fa-plus-circle"></i>
                                <span>Abrir Comanda</span>
                            </div>
                            <div class="mesa-status-linha" style="justify-content: center; color: #86efac; opacity: 0.85;">
                                <span>Clique para atender</span>
                            </div>
                        </div>
                    `;
                    card.addEventListener('click', () => {
                        window.location.href = `../cardapio/cardapio.html?mesa=${encodeURIComponent(nomeMesaSalao)}`;
                    });
                }
                mapaMesasGrid.appendChild(card);
            });
        }

        if (contagemLivresEl) contagemLivresEl.textContent = String(totalLivres);
        if (contagemOcupadasEl) contagemOcupadasEl.textContent = String(totalOcupadas);

        if (pedidosOnlineGrid) {
            pedidosOnlineGrid.innerHTML = '';
            const outrosAtivos = pedidosAtivos.filter(p =>
                !MESAS_SALAO.some(m => (p.mesa || '').toLowerCase().includes(m.toLowerCase()))
            );
            if (pedidosOnlineSecao) {
                pedidosOnlineSecao.style.display = outrosAtivos.length > 0 ? 'block' : 'none';
            }
            outrosAtivos.forEach(pedido => {
                const isSelecionada = pedidoAtual && pedidoAtual.id === pedido.id;
                const isDelivery = (pedido.mesa || '').startsWith('Delivery');
                const icone = isDelivery ? 'fa-motorcycle' : 'fa-bag-shopping';
                const statusLabel = (pedido.status || '').replace('_', ' ');
                const card = document.createElement('button');
                card.type = 'button';
                card.className = `online-card ${isSelecionada ? 'mesa-selecionada' : ''}`;
                card.innerHTML = `
                    <div class="mesa-card-topo">
                        <span><i class="fa-solid ${icone}" style="color: var(--primary-red); margin-right: 6px;"></i>Comanda #${pedido.id}</span>
                        <span class="mesa-status-pill">${statusLabel}</span>
                    </div>
                    <div class="mesa-cliente-nome" style="justify-content: flex-start;">${pedido.mesa}</div>
                    <div class="mesa-status-linha">
                        <span style="color: #a1a1aa;">Total do pedido</span>
                        <span class="mesa-valor">${formatarMoeda(pedido.total)}</span>
                    </div>
                `;
                card.addEventListener('click', () => {
                    localStorage.setItem('churrasqueiro_ultimo_pedido_id', String(pedido.id));
                    renderizarPedido();
                });
                pedidosOnlineGrid.appendChild(card);
            });
        }
    }

    if (btnBuscarComanda && inputBuscarComanda) {
        btnBuscarComanda.addEventListener('click', async () => {
            const idBuscado = Number(inputBuscarComanda.value);
            if (!idBuscado || idBuscado <= 0) return;

            const pedidoEncontrado = await pedidosClienteService.obterPedidoPorId(idBuscado);
            if (!pedidoEncontrado) {
                alert(`Comanda #${idBuscado} não encontrada.`);
                return;
            }

            localStorage.setItem('churrasqueiro_ultimo_pedido_id', String(idBuscado));
            await atualizarTudo();
        });
    }

    if (selectComandaAtiva) {
        selectComandaAtiva.addEventListener('change', () => {
            localStorage.setItem('churrasqueiro_ultimo_pedido_id', selectComandaAtiva.value);
            renderizarPedido();
        });
    }

    function atualizarStatusVisual(status, mesaLabel) {
        etapaRecebido.classList.remove('ativa', 'concluida');
        etapaPreparo.classList.remove('ativa', 'concluida');
        etapaPronto.classList.remove('ativa', 'concluida');
        if (etapaEntregue) etapaEntregue.classList.remove('ativa', 'concluida');

        const isDelivery = (mesaLabel || '').startsWith('Delivery');
        const isRetirada = (mesaLabel || '').startsWith('Retirada');

        if (status === 'EM_PREPARO') {
            linhaProgresso.style.width = '35%';

            etapaRecebido.classList.add('concluida');
            etapaPreparo.classList.add('ativa');

            tituloMensagem.textContent = 'O seu pedido está na brasa!';
            subtituloMensagem.textContent = 'Os nossos churrasqueiros já estão preparando seus hambúrgueres na chapa quente.';
        } else if (status === 'PRONTO') {
            linhaProgresso.style.width = '70%';

            etapaRecebido.classList.add('concluida');
            etapaPreparo.classList.add('concluida');
            etapaPronto.classList.add('ativa');

            tituloMensagem.textContent = 'O seu pedido está pronto!';
            if (isDelivery) {
                subtituloMensagem.textContent = 'Tudo pronto! O seu pedido acabou de sair para entrega.';
            } else if (isRetirada) {
                subtituloMensagem.textContent = 'Tudo pronto! Você já pode retirar o seu pedido no balcão.';
            } else {
                subtituloMensagem.textContent = 'Tudo no ponto certo! O garçom está a caminho para levar à sua mesa.';
            }
        } else if (status === 'ENTREGUE') {
            linhaProgresso.style.width = '100%';

            etapaRecebido.classList.add('concluida');
            etapaPreparo.classList.add('concluida');
            etapaPronto.classList.add('concluida');
            if (etapaEntregue) etapaEntregue.classList.add('ativa', 'concluida');

            tituloMensagem.textContent = 'Pedido entregue! Bom apetite!';
            subtituloMensagem.textContent = 'Esperamos que você aprecie a verdadeira experiência do churrasco artesanal.';
        } else {
            linhaProgresso.style.width = '0%';

            etapaRecebido.classList.add('ativa');

            tituloMensagem.textContent = 'O seu pedido foi recebido!';
            subtituloMensagem.textContent = 'A equipe da chapa já recebeu a sua comanda e iniciará o preparo em instantes.';
        }
    }

    function renderizarPedido() {
        const todosPedidos = obterTodosPedidos();
        const pedido = obterPedidoAtual();

        atualizarSeletorComandas(todosPedidos, pedido);

        if (!pedido) {
            numeroComanda.textContent = '#---';
            nomeMesa.textContent = 'Mesa --';
            tituloMensagem.textContent = 'Nenhum pedido encontrado';
            subtituloMensagem.textContent = 'Faça um pedido no cardápio para acompanhar o status e o preparo em tempo real.';
            listaItensCliente.innerHTML = '<li class="item-cliente-linha" style="color: var(--text-muted); padding: 16px 0;"><span>Nenhum pedido ativo no momento</span></li>';
            valorTotalCliente.textContent = formatarMoeda(0);
            linhaProgresso.style.width = '0%';
            etapaRecebido.classList.remove('ativa', 'concluida');
            etapaPreparo.classList.remove('ativa', 'concluida');
            etapaPronto.classList.remove('ativa', 'concluida');
            if (etapaEntregue) etapaEntregue.classList.remove('ativa', 'concluida');
            return;
        }

        numeroComanda.textContent = `#${pedido.id || '101'}`;
        nomeMesa.textContent = pedido.mesa || 'Mesa 01';

        atualizarStatusVisual(pedido.status || 'RECEBIDO', pedido.mesa || '');

        if (pedido.itens && pedido.itens.length > 0) {
            listaItensCliente.innerHTML = pedido.itens.map(item => `
                <li class="item-cliente-linha">
                  <div style="display: flex; align-items: center; gap: 10px;">
                    <span class="item-qtd-badge">${item.quantidade}x</span>
                    <span class="item-nome-texto">${item.nome}</span>
                  </div>
                  <span class="item-preco-texto">${formatarMoeda(item.preco * item.quantidade)}</span>
                </li>
            `).join('');
        }

        const totalCalculado = pedido.total || (pedido.itens || []).reduce((acc, i) => acc + (i.preco * i.quantidade), 0);
        valorTotalCliente.textContent = formatarMoeda(totalCalculado);
    }

    async function sincronizarBackend() {
        if (typeof pedidosClienteService !== 'undefined' && pedidosClienteService.obterPedidos) {
            await pedidosClienteService.obterPedidos();
        }
    }

    async function atualizarTudo() {
        await sincronizarBackend();
        renderizarPedido();
    }

    window.addEventListener('storage', renderizarPedido);

    atualizarTudo();
    setInterval(atualizarTudo, 3000);
});
