# Triple Triad — JavaFX (Unidade 02)

Evolução do jogo de cartas **Triple Triad** (inspirado em *Final Fantasy VIII*) desenvolvido na Unidade 01, agora com interface gráfica interativa em **JavaFX**, aplicando o **Paradigma Orientado a Eventos**.

## Equipe
* **Lívia Karolaine Rocha Fagundes**
* **Laís Eduarda Rocha Fagundes**

---

## Regras Implementadas
Além das regras básicas do Triple Triad (tabuleiro 3x3, valores direcionais de 1 a 10 com `A` representando 10, capturas por comparação adjacente e placar iniciando em 5 x 5), o projeto implementa as seguintes 4 regras adicionais:

* **All Open:** as cartas das mãos de ambos os jogadores permanecem visíveis durante toda a partida.
* **Swap:** no início de cada rodada, o Jogador 1 escolhe uma carta da mão do Jogador 2 e o Jogador 2 escolhe uma carta da mão do Jogador 1 para realizar a troca.
* **Combo:** capturas desencadeiam reações em cadeia recursivas nas cartas vizinhas.
* **Sudden Death:** em caso de empate ao preencher o tabuleiro (5 x 5), uma nova rodada é iniciada automaticamente até haver um vencedor.

---

## Tecnologias Utilizadas
* **Java 21**
* **JavaFX 21** (`javafx-controls`)
* **Maven** (com Maven Wrapper e `javafx-maven-plugin`)

---

## Estrutura do Projeto
```text
jogo-triple-triad/
├── src/main/
│   ├── Baralho.java         # Criação e embaralhamento das 20 cartas
│   ├── Carta.java           # Modelo da carta (nome, valores direcionais, elemento e dono)
│   ├── Jogador.java         # Controle de mão e pontuação do jogador
│   ├── Tabuleiro.java       # Lógica do tabuleiro 3x3, Swap, capturas/Combo e Sudden Death
│   └── TripleTriadApp.java  # Interface gráfica JavaFX e tratamento de eventos
├── resources/imagens/       # Imagens das 20 cartas do baralho
├── pom.xml                  # Dependências e configuração do Maven/JavaFX
├── mvnw / mvnw.cmd          # Maven Wrapper para execução via terminal
└── executar.bat             # Atalho de execução rápida no Windows
```

---

## Como Executar o Projeto

### Pré-requisitos
* **JDK 21** instalado e configurado no sistema (`JAVA_HOME`).
* Não é necessário ter o Maven instalado globalmente, pois o projeto inclui o **Maven Wrapper** (`mvnw` / `mvnw.cmd`).

### 1. Clonar o repositório
```bash
git clone https://github.com/livia612/jogo-triple-triad.git
cd jogo-triple-triad
```
> **Importante:** certifique-se de estar dentro da pasta raiz do projeto (onde está localizado o arquivo `pom.xml`) antes de rodar os comandos abaixo.

### 2. Executar pelo terminal (Recomendado)
* **Windows (PowerShell ou CMD):**
  ```bash
  .\mvnw.cmd javafx:run
  ```
* **Linux / macOS:**
  ```bash
  ./mvnw javafx:run
  ```

### 3. Executar com duplo clique no Windows (Opcional)
* Dê um duplo clique no arquivo **`executar.bat`** na raiz do projeto (ele executa automaticamente o comando `.\mvnw.cmd javafx:run`).

### 4. Executar pelo IntelliJ IDEA
1. Abra o projeto no IntelliJ e carregue o `pom.xml` como projeto Maven (**Add as Maven Project**).
2. Abra a aba **Maven** (`m`) na barra lateral direita.
3. Navegue até **jogo-triple-triad → Plugins → javafx** e dê um duplo clique em **`javafx:run`**.
> *Observação:* execute sempre via `javafx:run` (e não pelo botão Play direto na classe `TripleTriadApp`), para garantir que os módulos de runtime do JavaFX sejam carregados corretamente.

---

## Como Jogar
1. **Fase Swap:** ao iniciar a partida, o Jogador 1 clica em uma carta da mão do Jogador 2 para pegá-la; em seguida, o Jogador 2 clica em uma carta da mão do Jogador 1.
2. **Turnos:** no seu turno, clique em uma carta da sua mão (a borda ficará amarela) e depois clique em uma casa vazia do tabuleiro 3x3.
3. **Capturas e Placar:** as cartas capturadas mudam automaticamente de cor (**Azul** = Jogador 1, **Vermelho** = Jogador 2) e o placar no topo é atualizado em tempo real.
4. **Reiniciar:** utilize o botão **Reiniciar** na parte inferior da tela para começar uma nova partida a qualquer momento.