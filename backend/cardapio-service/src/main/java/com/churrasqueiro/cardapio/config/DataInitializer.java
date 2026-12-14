package com.churrasqueiro.cardapio.config;

import com.churrasqueiro.cardapio.model.CategoriaProduto;
import com.churrasqueiro.cardapio.model.Produto;
import com.churrasqueiro.cardapio.repository.ProdutoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {

    private static final String IMG_BURGER = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=800&auto=format&fit=crop&q=80";
    private static final String IMG_BACON = "https://images.unsplash.com/photo-1553979459-d2229ba7433b?w=800&auto=format&fit=crop&q=80";
    private static final String IMG_SMASH = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=800&auto=format&fit=crop&q=80";
    private static final String IMG_COMBO = "https://images.unsplash.com/photo-1594212699903-ec8a3eca50f5?w=800&auto=format&fit=crop&q=80";
    private static final String IMG_FRITAS = "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=800&auto=format&fit=crop&q=80";
    private static final String IMG_ONION = "https://images.unsplash.com/photo-1639024471283-03518883512d?w=800&auto=format&fit=crop&q=80";
    private static final String IMG_BEBIDA = "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=800&auto=format&fit=crop&q=80";
    private static final String IMG_DOCE = "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=800&auto=format&fit=crop&q=80";

    private Produto criar(
            String nome,
            CategoriaProduto categoria,
            String preco,
            String descricao,
            String imagem,
            boolean destaque,
            int tempoPreparo) {
        return Produto.builder()
                .nome(nome)
                .categoria(categoria)
                .preco(new BigDecimal(preco))
                .descricao(descricao)
                .imagem(imagem)
                .disponivel(true)
                .destaque(destaque)
                .tempoPreparoMinutos(tempoPreparo)
                .build();
    }

    @Bean
    public CommandLineRunner seedDatabase(ProdutoRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                List<Produto> produtos = List.of(
                    criar("Super Bacon", CategoriaProduto.BURGERS, "35.00",
                        "Pão brioche, 2 blends de 120g na brasa, cheddar, cream cheese, bacon, salada e maionese artesanal.",
                        IMG_BACON, true, 15),
                    criar("Super Triplo", CategoriaProduto.BURGERS, "35.00",
                        "Pão brioche, 3 blends de 120g na brasa, cream cheese, cheddar, requeijão, bacon, salada e maionese artesanal.",
                        IMG_BURGER, false, 18),
                    criar("Matuto", CategoriaProduto.BURGERS, "35.00",
                        "Pão brioche, blend de 150g na brasa, queijo coalho, bacon, carne de sol na brasa, salada e maionese artesanal.",
                        IMG_BURGER, true, 16),
                    criar("Sertanejo", CategoriaProduto.BURGERS, "35.00",
                        "Pão brioche, blend de 150g na brasa, charque na brasa, bacon, queijo coalho, salada e maionese artesanal.",
                        IMG_BURGER, false, 16),
                    criar("Costela", CategoriaProduto.BURGERS, "35.00",
                        "Pão brioche, blend de 150g na brasa, costela na brasa, cream cheese, onions, barbecue, bacon e salada.",
                        IMG_BURGER, true, 16),
                    criar("Moda da Casa", CategoriaProduto.BURGERS, "30.00",
                        "Pão brioche, blend de 120g na brasa, cheddar, bacon, geleia de frutas vermelhas, salada e maionese artesanal.",
                        IMG_BACON, false, 14),
                    criar("Doritos", CategoriaProduto.BURGERS, "30.00",
                        "Pão brioche, blend de 120g na brasa, cheddar cremoso, Doritos crocante e maionese artesanal.",
                        IMG_BURGER, false, 12),
                    criar("Requeijão Especial", CategoriaProduto.BURGERS, "30.00",
                        "Pão brioche, blend de 120g na brasa, requeijão cremoso, bacon, salada e maionese artesanal.",
                        IMG_BURGER, false, 12),
                    criar("Onions BBB", CategoriaProduto.BURGERS, "30.00",
                        "Pão brioche, blend de 120g na brasa, cheddar, onion rings, salada, barbecue e maionese artesanal.",
                        IMG_BURGER, false, 14),
                    criar("Coalho Especial", CategoriaProduto.BURGERS, "30.00",
                        "Pão brioche, blend de 120g na brasa, queijo coalho, bacon, geleia de pimenta, salada e maionese artesanal.",
                        IMG_BURGER, false, 14),
                    criar("Creme Cheese Especial", CategoriaProduto.BURGERS, "30.00",
                        "Pão brioche, blend de 120g na brasa, cream cheese, bacon, salada e maionese artesanal.",
                        IMG_BURGER, false, 12),
                    criar("Moda do Chefe", CategoriaProduto.BURGERS, "30.00",
                        "Pão brioche, blend de 120g na brasa, cheddar, bacon, cebola crispy, salada e maionese artesanal.",
                        IMG_BACON, false, 14),
                    criar("Combo Família", CategoriaProduto.BURGERS, "90.00",
                        "4 hambúrgueres gourmet, 1 batata frita grande com cheddar e bacon e refrigerante 1L.",
                        IMG_COMBO, true, 25),
                    criar("Combo dos Amigos", CategoriaProduto.BURGERS, "65.00",
                        "3 hambúrgueres da categoria gourmet, fritas média e refrigerante de 1L.",
                        IMG_COMBO, false, 20),
                    criar("Combo Casal", CategoriaProduto.BURGERS, "50.00",
                        "2 hambúrgueres gourmet, fritas média e 2 refrigerantes lata.",
                        IMG_COMBO, false, 18),

                    criar("Cheddar Burguer", CategoriaProduto.SMASHES, "20.00",
                        "Pão brioche, blend de 120g na brasa, cheddar, maionese artesanal e salada.",
                        IMG_SMASH, false, 10),
                    criar("X-Bacon", CategoriaProduto.SMASHES, "20.00",
                        "Pão brioche, blend de 120g na brasa, mussarela, bacon e cebola caramelizada.",
                        IMG_BACON, false, 10),
                    criar("Chicken Crispy Salada", CategoriaProduto.SMASHES, "20.00",
                        "Pão brioche, peito de frango temperado e empanado, salada e maionese artesanal.",
                        IMG_SMASH, false, 12),
                    criar("Egg Burguer", CategoriaProduto.SMASHES, "20.00",
                        "Pão brioche, blend de 120g na brasa, mussarela, ovo e cebola caramelizada.",
                        IMG_SMASH, false, 10),
                    criar("Creme Cheese", CategoriaProduto.SMASHES, "20.00",
                        "Pão brioche, blend de 120g na brasa, cream cheese, maionese artesanal e salada.",
                        IMG_SMASH, false, 10),
                    criar("Coalho", CategoriaProduto.SMASHES, "20.00",
                        "Pão brioche, blend de 120g na brasa, queijo coalho, maionese artesanal e salada.",
                        IMG_SMASH, false, 10),
                    criar("2 Queijos (Mussarela e Coalho)", CategoriaProduto.SMASHES, "20.00",
                        "Pão brioche, blend de 120g na brasa, mussarela e coalho, maionese da casa e cebola caramelizada.",
                        IMG_SMASH, false, 10),
                    criar("2X - X-Bacon", CategoriaProduto.SMASHES, "28.00",
                        "Promoção em dobro: 2x pão brioche, blend 100g na brasa, mussarela, bacon, maionese e cebola caramelizada.",
                        IMG_BACON, true, 14),
                    criar("2X - Cheddar Burguer", CategoriaProduto.SMASHES, "28.00",
                        "Promoção em dobro: 2x pão brioche, blend 100g na brasa, cheddar, maionese da casa e cebola caramelizada.",
                        IMG_SMASH, false, 14),
                    criar("2X - Moda da Casa", CategoriaProduto.SMASHES, "45.00",
                        "Promoção especial em dobro: 2x pão brioche, blend 100g na brasa, mussarela, cheddar, bacon e geleia de frutas vermelhas.",
                        IMG_COMBO, false, 16),

                    criar("Batata Frita Grande Recheada", CategoriaProduto.ACOMPANHAMENTOS, "28.00",
                        "Batata frita grande recheada com carne de sol, costela ou charque e queijo opcional (cheddar, cream cheese ou requeijão).",
                        IMG_FRITAS, true, 12),
                    criar("Batata Frita Grande com Bacon", CategoriaProduto.ACOMPANHAMENTOS, "22.00",
                        "Batata frita grande crocante com bacon e queijo opcional (cheddar ou cream cheese).",
                        IMG_FRITAS, false, 10),
                    criar("Fritas Grande", CategoriaProduto.ACOMPANHAMENTOS, "15.00",
                        "Deliciosa batata frita grande crocante servida em porção generosa.",
                        IMG_FRITAS, false, 8),
                    criar("10 Unidades de Onion Rings", CategoriaProduto.ACOMPANHAMENTOS, "18.00",
                        "Porção com 10 deliciosas Onion Rings crocantes, perfeitas para compartilhar.",
                        IMG_ONION, false, 8),
                    criar("Porção de Coxinha (5 unid.)", CategoriaProduto.ACOMPANHAMENTOS, "8.00",
                        "Porção com 5 unidades de mini coxinha de frango crocante.",
                        IMG_FRITAS, false, 8),

                    criar("Coca-Cola 1L", CategoriaProduto.BEBIDAS, "12.00",
                        "Coca-Cola gelada de 1 litro para acompanhar seu lanche.",
                        IMG_BEBIDA, false, 2),
                    criar("Coca-Cola Lata", CategoriaProduto.BEBIDAS, "8.00",
                        "Coca-Cola clássica em lata 350ml bem gelada.",
                        IMG_BEBIDA, false, 2),
                    criar("Coca-Zero Lata", CategoriaProduto.BEBIDAS, "8.00",
                        "Coca-Cola Zero Açúcar em lata 350ml.",
                        IMG_BEBIDA, false, 2),
                    criar("Antártica 1L", CategoriaProduto.BEBIDAS, "10.00",
                        "Guaraná Antarctica geladíssimo 1 litro.",
                        IMG_BEBIDA, false, 2),
                    criar("Antártica Lata", CategoriaProduto.BEBIDAS, "7.00",
                        "Guaraná Antarctica lata 350ml bem gelado.",
                        IMG_BEBIDA, false, 2),
                    criar("Del Valle Laranja 450ml", CategoriaProduto.BEBIDAS, "8.00",
                        "Suco Del Valle sabor laranja 450ml.",
                        IMG_BEBIDA, false, 2),
                    criar("H2O! Limoneto", CategoriaProduto.BEBIDAS, "8.00",
                        "Bebida refrescante sabor limão e hortelã.",
                        IMG_BEBIDA, false, 2),
                    criar("Água Mineral", CategoriaProduto.BEBIDAS, "3.50",
                        "Água mineral sem gás 500ml.",
                        IMG_BEBIDA, false, 1),
                    criar("Água com Gás", CategoriaProduto.BEBIDAS, "4.00",
                        "Água mineral com gás 500ml.",
                        IMG_BEBIDA, false, 1),

                    criar("Burger Nutella", CategoriaProduto.SOBREMESAS, "20.00",
                        "Pão brioche, blend de 120g na brasa, Nutella cremosa e maionese artesanal.",
                        IMG_DOCE, false, 10),
                    criar("Romeu e Julieta", CategoriaProduto.SOBREMESAS, "20.00",
                        "Pão brioche, blend de 120g na brasa, queijo coalho, goiabada derretida e maionese da casa.",
                        IMG_DOCE, false, 10)
                );

                repository.saveAll(produtos);
                System.out.println(">>> [SEED] Cardápio real O Churrasqueiro carregado com sucesso (" + produtos.size() + " itens)!");
            }
        };
    }
}
