package com.thehollow.managers;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.Random;

public class LoreBookManager {

    private final Random random = new Random();

    public ItemStack createCrypticBook() {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();
        if (meta == null) return book;

        int variant = random.nextInt(12);
        switch (variant) {
            case 0 -> {
                meta.setTitle("Registro #14");
                meta.setAuthor("ProJunior01");
                meta.addPage(
                        "02:18

" +
                        "A piramide perto do rio nao estava la ontem.
" +
                        "VOXzin jurava que tinha sido eu, mas eu fiquei minerando na camada -22 o dia inteiro.",
                        "Quando entramos nela, tinha uma tocha azul no meio.

" +
                        "Ninguem nesse mundo foi pro Nether ainda."
                );
            }
            case 1 -> {
                meta.setTitle("NAO MONTE");
                meta.setAuthor("Bloxwer7891");
                meta.addPage(
                        "Se alguem achar isso:

" +
                        "NAO faca a cruz com Obsidiana Chorona.
" +
                        "Achei que era so decoracao de mapa antigo.",
                        "Quando coloquei o quinto bloco o ceu escureceu sem chover.
" +
                        "As ovelhas pararam de andar e viraram todas pro mesmo lado."
                );
            }
            case 2 -> {
                meta.setTitle("Sem titulo");
                meta.setAuthor("VOXzin");
                meta.addPage(
                        "ProJunior01 disse que ouviu alguem quebrando ardosia atras da parede da base.

" +
                        "Abri o TAB. So tinha nos 3 online.",
                        "Cavei 4 blocos pra tras.
" +
                        "Tinha um tunel 1x2 vazio e uma tocha apagada no chao."
                );
            }
            case 3 -> {
                meta.setTitle("03:44");
                meta.setAuthor("Kael_99");
                meta.addPage(
                        "Tem algo parado entre os pinheiros a uns 30 blocos.

" +
                        "Toda vez que eu viro a camera pra olhar direito, some.",
                        "Bloxwer7891 nao responde no chat faz 25 minutos.
" +
                        "Vou fechar o jogo."
                );
            }
            case 4 -> {
                meta.setTitle("...");
                meta.setAuthor("M1ra_BR");
                meta.addPage(
                        "As portas da casa abriram sozinhas de baixo pra cima.

" +
                        "Uma por uma.
" +
                        "Como se alguem estivesse subindo a escada.",
                        "Nao tem ninguem na lista de jogadores.
" +
                        "O contador diz 4/20, mas so aparecem 3 nomes."
                );
            }
            case 5 -> {
                meta.setTitle("Camada -34");
                meta.setAuthor("S4turn_0");
                meta.addPage(
                        "Parei de minerar agora.

" +
                        "Eu ando 5 blocos e o som dos meus passos da 7.
" +
                        "Sempre 2 passos atras de mim.",
                        "Apaguei minhas tochas pra ver se era mob.
" +
                        "No escuro eu ouvi respiracao colada na minha nuca."
                );
            }
            case 6 -> {
                meta.setTitle("Floresta Norte");
                meta.setAuthor("Nyx_old");
                meta.addPage(
                        "Alguem descascou uma linha reta de troncos de carvalho indo pro meio do nada.

" +
                        "Segui a trilha por 80 blocos.",
                        "No final nao tinha bau nem placa.
" +
                        "So um poco de pedra musgosa cheio de agua parada."
                );
            }
            case 7 -> {
                meta.setTitle("Nao dorme");
                meta.setAuthor("ProJunior01");
                meta.addPage(
                        "Tentei pular a noite na cama da base.

" +
                        "Acordei antes de amanhecer com a tela preta e um batimento cardiaco muito baixo.",
                        "Esse livro estava dropado em cima do meu travesseiro.
" +
                        "Eu nunca escrevi isso."
                );
            }
            case 8 -> {
                meta.setTitle("Janela");
                meta.setAuthor("VOXzin");
                meta.addPage(
                        "01:09

" +
                        "Tinha uma silhueta colada do lado de fora do vidro da cozinha.
" +
                        "Quando olhei direto o vidro quebrou sozinho.",
                        "Nao tinha nenhum esqueleto ou creeper perto.
" +
                        "A grama fora da casa nem foi pisada."
                );
            }
            case 9 -> {
                meta.setTitle("Altar");
                meta.setAuthor("Bloxwer7891");
                meta.addPage(
                        "Depois que a cruz de obsidiana chorona foi feita tudo piorou.

" +
                        "Tentamos acender uma fogueira das almas cercada por 4 blocos de ouro.",
                        "Acalmou por um tempo.
" +
                        "Mas eu sei que ainda esta aqui."
                );
            }
            case 10 -> {
                meta.setTitle("Inventory");
                meta.setAuthor("Kael_99");
                meta.addPage(
                        "Minha picareta trocou de slot com um arbusto seco enquanto eu corria.

" +
                        "Eu nao apertei F nem abri o inventario.",
                        "M1ra_BR disse que o bau dela abriu sozinho e bateu fechando quando ela virou."
                );
            }
            default -> {
                meta.setTitle("Ultima nota");
                meta.setAuthor("M1ra_BR");
                meta.addPage(
                        "Se voce esta lendo isso sozinho no servidor:

" +
                        "Volte pra perto dos outros jogadores.
" +
                        "Nao fique no escuro.",
                        "Ele so chega perto quando voce esta sozinho."
                );
            }
        }

        book.setItemMeta(meta);
        return book;
    }
}
