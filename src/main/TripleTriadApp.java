package main;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.Random;

public class TripleTriadApp extends Application {

    private final Label titulo = new Label("Triple Triad");
    private final Label placar = new Label("Jogador 1: 5  x  5 :Jogador 2");
    private final Label mensagem = new Label();

    private final Button[][] botoesTabuleiro = new Button[3][3];
    private final VBox boxMaoJ1 = new VBox(8);
    private final VBox boxMaoJ2 = new VBox(8);

    private Tabuleiro jogo;
    private Jogador jogadorAtual;
    private Carta cartaSelecionada = null;
    private Carta cartaSwapJ1 = null;

    // 1 = J1 escolhe carta do J2 (Swap) | 2 = J2 escolhe carta do J1 (Swap) | 3 = Jogo normal
    private int fase = 1;
    private boolean encerrado = false;

    @Override
    public void start(Stage janela) {
        iniciarNovaPartida();

        Scene cena = new Scene(montarTela(), 920, 720);
        janela.setTitle("Triple Triad");
        janela.setScene(cena);
        janela.setResizable(false);
        janela.show();
    }

    private void iniciarNovaPartida() {
        try {
            jogo = new Tabuleiro("Jogador 1", "Jogador 2");
        } catch (Exception e) {
            e.printStackTrace();
        }
        jogadorAtual = new Random().nextBoolean() ? jogo.getJogador1() : jogo.getJogador2();
        cartaSelecionada = null;
        cartaSwapJ1 = null;
        fase = 1;
        encerrado = false;
    }

    private BorderPane montarTela() {
        BorderPane tela = new BorderPane();
        tela.setPadding(new Insets(15));
        tela.setStyle("-fx-background-color: #1e1e2e;");

        // TOPO: Título, Placar e Mensagem de turno/regra
        titulo.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white;");
        placar.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");
        mensagem.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #facc15;");

        VBox topo = new VBox(6, titulo, placar, mensagem);
        topo.setAlignment(Pos.CENTER);
        topo.setPadding(new Insets(0, 0, 10, 0));
        tela.setTop(topo);

        // CENTRO: Grade 3x3 do tabuleiro
        GridPane gridpane = new GridPane();
        gridpane.setHgap(8);
        gridpane.setVgap(8);
        gridpane.setAlignment(Pos.CENTER);
        criarCasas(gridpane);
        tela.setCenter(gridpane);

        // ESQUERDA e DIREITA: Mãos dos jogadores (regra All Open)
        boxMaoJ1.setAlignment(Pos.CENTER);
        boxMaoJ1.setPrefWidth(170);
        boxMaoJ2.setAlignment(Pos.CENTER);
        boxMaoJ2.setPrefWidth(170);
        tela.setLeft(boxMaoJ1);
        tela.setRight(boxMaoJ2);

        // BASE: Botão Reiniciar (igual ao laboratório)
        Button btnReiniciar = new Button("Reiniciar");
        btnReiniciar.setPrefSize(140, 40);
        btnReiniciar.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        btnReiniciar.setOnAction(e -> reiniciar());

        HBox base = new HBox(btnReiniciar);
        base.setAlignment(Pos.CENTER);
        base.setPadding(new Insets(10, 0, 0, 0));
        tela.setBottom(base);

        atualizarTela();
        return tela;
    }

    private void criarCasas(GridPane grade) {
        for (int linha = 0; linha < 3; linha++) {
            for (int coluna = 0; coluna < 3; coluna++) {
                int l = linha;
                int c = coluna;

                Button casa = new Button("");
                casa.setPrefSize(135, 135);
                casa.setStyle("-fx-background-color: #313244; -fx-border-color: #585b70; -fx-border-width: 2;");

                casa.setOnAction(evento -> jogar(l, c));

                botoesTabuleiro[linha][coluna] = casa;
                grade.add(casa, coluna, linha);
            }
        }
    }

    private void clicarCarta(Jogador donoDaMao, Carta carta) {
        if (encerrado) {
            return;
        }

        // Regra SWAP: J1 escolhe uma carta da mão do J2
        if (fase == 1 && donoDaMao == jogo.getJogador2()) {
            cartaSwapJ1 = carta;
            fase = 2;
            atualizarTela();
            return;
        }

        // Regra SWAP: J2 escolhe uma carta da mão do J1 e efetua a troca
        if (fase == 2 && donoDaMao == jogo.getJogador1()) {
            jogo.trocarCartas(cartaSwapJ1, carta);
            fase = 3;
            atualizarTela();
            return;
        }

        // Jogo normal: só pode selecionar carta da própria mão
        if (fase == 3 && donoDaMao == jogadorAtual) {
            cartaSelecionada = carta;
            atualizarTela();
        }
    }

    private void jogar(int linha, int coluna) {
        if (encerrado || fase != 3 || cartaSelecionada == null) {
            return;
        }

        // Se a posição já estiver ocupada, realizarJogada retorna false e nada acontece
        boolean jogadaValida = jogo.realizarJogada(jogadorAtual, cartaSelecionada, linha, coluna);
        if (!jogadaValida) {
            return;
        }

        cartaSelecionada = null;

        // Verifica se o tabuleiro encheu (9 cartas)
        if (!jogo.continuarJogo()) {
            int p1 = jogo.getJogador1().getPontos();
            int p2 = jogo.getJogador2().getPontos();

            if (p1 == p2) {
                // Regra SUDDEN DEATH: empate inicia nova rodada automaticamente
                jogo.reiniciarSuddenDeath();
                fase = 1;
                cartaSwapJ1 = null;
                atualizarTela();
                mensagem.setText("EMPATE (Sudden Death)! Nova rodada: Jogador 1 escolha 1 carta do Jogador 2.");
                mensagem.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #facc15;");
                return;
            }

            encerrado = true;
            atualizarTela();
            if (p1 > p2) {
                mensagem.setText("Jogador 1 venceu com " + p1 + " pontos!");
                mensagem.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #60a5fa;");
            } else {
                mensagem.setText("Jogador 2 venceu com " + p2 + " pontos!");
                mensagem.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #f87171;");
            }
            return;
        }

        // Troca o jogador da vez
        jogadorAtual = (jogadorAtual == jogo.getJogador1()) ? jogo.getJogador2() : jogo.getJogador1();
        atualizarTela();
    }

    private void atualizarTela() {
        // Atualiza placar
        placar.setText(jogo.getJogador1().getNome() + " (Azul): " + jogo.getJogador1().getPontos()
                + "   x   "
                + jogo.getJogador2().getPontos() + " :" + jogo.getJogador2().getNome() + " (Vermelho)");

        // Atualiza mensagem da vez (se não acabou)
        if (!encerrado) {
            if (fase == 1) {
                mensagem.setText("SWAP: Jogador 1, clique em uma carta do Jogador 2 para pegar.");
                mensagem.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #facc15;");
            } else if (fase == 2) {
                mensagem.setText("SWAP: Jogador 2, clique em uma carta do Jogador 1 para pegar.");
                mensagem.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #facc15;");
            } else {
                String corVez = (jogadorAtual == jogo.getJogador1()) ? "#60a5fa" : "#f87171";
                mensagem.setText("Vez de " + jogadorAtual.getNome() + " — selecione uma carta e clique no tabuleiro");
                mensagem.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + corVez + ";");
            }
        }

        // Atualiza as duas mãos
        atualizarMao(boxMaoJ1, jogo.getJogador1(), "#60a5fa");
        atualizarMao(boxMaoJ2, jogo.getJogador2(), "#f87171");

        // Atualiza as 9 casas do tabuleiro
        Carta[][] matriz = jogo.getMatriz();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                Button casa = botoesTabuleiro[i][j];
                if (matriz[i][j] == null) {
                    casa.setGraphic(null);
                    casa.setStyle("-fx-background-color: #313244; -fx-border-color: #585b70; -fx-border-width: 2;");
                } else {
                    Carta c = matriz[i][j];
                    String corFundo = "J1".equals(c.dono) ? "#1e3a8a" : "#7f1d1d";
                    String corBorda = "J1".equals(c.dono) ? "#60a5fa" : "#f87171";
                    casa.setGraphic(montarVisualCarta(c, 120, 120));
                    casa.setStyle("-fx-background-color: " + corFundo + "; -fx-border-color: " + corBorda + "; -fx-border-width: 3; -fx-padding: 2;");
                }
            }
        }
    }

    private void atualizarMao(VBox container, Jogador jogador, String corTitulo) {
        container.getChildren().clear();

        Label lblNome = new Label(jogador.getNome());
        lblNome.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + corTitulo + ";");
        container.getChildren().add(lblNome);

        for (Carta carta : jogador.getMao()) {
            Button btnCarta = new Button();
            btnCarta.setPrefSize(130, 100);
            btnCarta.setGraphic(montarVisualCarta(carta, 118, 90));

            String corFundo = "J1".equals(carta.dono) ? "#1e3a8a" : "#7f1d1d";
            boolean selecionada = (carta == cartaSelecionada);
            String corBorda = selecionada ? "#facc15" : corTitulo;
            String larguraBorda = selecionada ? "4" : "2";

            btnCarta.setStyle("-fx-background-color: " + corFundo + "; -fx-border-color: " + corBorda + "; -fx-border-width: " + larguraBorda + "; -fx-padding: 2;");
            btnCarta.setOnAction(evento -> clicarCarta(jogador, carta));

            container.getChildren().add(btnCarta);
        }
    }

    private StackPane montarVisualCarta(Carta c, double largura, double altura) {
        StackPane painel = new StackPane();
        painel.setPrefSize(largura, altura);

        // Carrega a imagem em resources/imagens/<nome>.png
        InputStream imgStream = getClass().getResourceAsStream("/imagens/" + c.nome + ".png");
        if (imgStream != null) {
            ImageView img = new ImageView(new Image(imgStream));
            img.setFitWidth(largura - 6);
            img.setFitHeight(altura - 6);
            img.setPreserveRatio(true);
            painel.getChildren().add(img);
        }

        // Valores direcionais (10 vira 'A')
        Label cima = criarNumero(c.cima);
        Label baixo = criarNumero(c.baixo);
        Label esq = criarNumero(c.esquerdo);
        Label dir = criarNumero(c.direito);

        Label nome = new Label(c.nome);
        nome.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: white; -fx-background-color: rgba(0,0,0,0.65); -fx-padding: 1 3 1 3;");

        StackPane.setAlignment(cima, Pos.TOP_CENTER);
        StackPane.setAlignment(baixo, Pos.BOTTOM_CENTER);
        StackPane.setAlignment(esq, Pos.CENTER_LEFT);
        StackPane.setAlignment(dir, Pos.CENTER_RIGHT);
        StackPane.setAlignment(nome, Pos.CENTER);

        painel.getChildren().addAll(nome, cima, baixo, esq, dir);
        return painel;
    }

    private Label criarNumero(int valor) {
        String texto = (valor == 10) ? "A" : String.valueOf(valor);
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: white; -fx-background-color: rgba(0,0,0,0.7); -fx-padding: 0 4 0 4;");
        return lbl;
    }

    private void reiniciar() {
        iniciarNovaPartida();
        atualizarTela();
    }

    public static void main(String[] args) {
        launch(args);
    }
}