# Sementerra: documento do projeto

Sementerra é um jogo de blocos inspirado em Minecraft e em mods. Este documento explica como o código está
organizado e o que é preciso saber para mexer nele. Para jogar, veja o [LEIA-ME](../README.md).

Três regras valem para o projeto inteiro:

- **Tudo nasce de código.** Texturas, modelos, animações, sons, música, mundos e criaturas são calculados quando o
  jogo abre. Os únicos arquivos de imagem são o ícone do programa e as fotos do LEIA-ME.
- **Sozinho ou em rede, o jogo é o mesmo.** Sempre há um servidor e um cliente, mesmo com um jogador só.
- **A semente manda.** O terreno é função pura da semente e da posição. Qualquer pedaço pode ser refeito a qualquer
  momento, em qualquer ordem, com o mesmo resultado.

O jogo e os comentários estão em português do Brasil. O código usa Java 8 e só o que existe no Android 7 (API 24).

## Partes

| Pasta | O que é | Como gerar |
|---|---|---|
| `core/` | O jogo inteiro, com libGDX 1.14.2 | (entra nos outros dois) |
| `desktop/` | Abertura no PC (LWJGL 3), executáveis e provas | `gradle :desktop:jarJogo` |
| `android/` | Abertura no celular | `gradle :android:apk` |

O APK é montado sem o plugin do Android: `javac`, D8, `aapt2`, `zipalign` e `apksigner`, chamados pelo Gradle.

### Pacotes de `core/`

| Pacote | Conteúdo |
|---|---|
| (raiz) | `Jogo` (telas, laço principal, vida do servidor), `Opcoes`, `Plataforma` (o que muda entre PC e celular) |
| `util` | Números aleatórios, ruído, direções, `Buf` (bytes) e `Data` (dados com nome) |
| `block`, `item` | Registros de blocos, itens, espadas, armaduras e receitas |
| `tex` | Pintura das texturas: ladrilhos de 16×16 num atlas único |
| `model` | `Corpo` (medidas de uma criatura), `Fabrica` (caixas a partir do corpo) e `Anima` (movimentos) |
| `world`, `gen` | Colunas, luz, biomas, dimensões, relevo, árvores, construções e vilas |
| `entity` | Criaturas, chefes, poderes, DNA, projéteis e veículos |
| `auto` | Os oito sistemas de máquinas e a montagem de veículos |
| `server`, `net`, `menu` | Regras do mundo, salvamento, comandos, protocolo, descoberta na rede, mochila e baús |
| `client`, `render` | Cópia do mundo no aparelho, malhas, céu, horizonte, sombras e partículas |
| `ui`, `audio` | Telas, toque, controle, guia, sons e música |

## Servidor, cliente e rede

`GameServer` roda numa thread própria, a 20 passos por segundo. Ele é o único que decide: o cliente manda intenções
(`Msg.C_*`) e recebe resultados. O jogador local conversa por uma fila em memória e os de fora por TCP, com a mesma
interface `Conn`.

- O mundo aberto usa a porta TCP **47777** e se anuncia por UDP na **47778**. A busca combina difusão, multicast e uma
  varredura da rede, porque muitos roteadores bloqueiam um ou outro.
- `Msg.VERSAO` precisa mudar sempre que uma mensagem mudar de formato. Versões diferentes não se misturam.
- O movimento do próprio jogador é calculado no cliente e conferido no servidor.
- Cavar, comer e recarregar o golpe contam pela hora em que a mensagem chegou (`Buf.hora`), não pelos passos do servidor.
  Num aparelho lento o servidor dá menos passos do que o jogador vê, e o bloco quebrado voltaria.

### Salvamento

Cada mundo é uma pasta com `mundo.dat`, `jogadores/*.dat` e `dimN/rX.Z/cX.Z.dat`. Só vão para o disco as colunas que
alguém mudou; o resto sai da semente de novo. Cada arquivo é escrito com outro nome e só então trocado, para que uma
queda de energia não estrague nada.

O jogo salva a cada poucos segundos, ao pausar, ao fechar e quando o celular manda o app para o segundo plano. O que
está na mão do ponteiro ou na grade de fabricação também é guardado.

## Mundo

- Coluna de 16×16×256, em seções de 16³. O índice dentro da seção é `y<<8 | z<<4 | x`.
- Cada posição guarda `short` do bloco, `byte` de estado e `short` de luz (`céu<<12 | vermelho<<8 | verde<<4 | azul`).
- Seção nula é ar com luz do céu cheia. O nível do mar é 72.
- Direções: 0 baixo, 1 cima, 2 norte (−z), 3 sul (+z), 4 oeste (−x), 5 leste (+x). A oposta é `d ^ 1`.
- `yaw` 0 olha para o norte e cresce no sentido horário. `pitch` positivo olha para baixo.

A geração tem duas etapas: o terreno cru (`Bruto`) e depois plantas, construções e vilas, recortadas para a coluna que
está sendo feita. Nenhuma etapa lê uma coluna vizinha pronta. `Longe` resume o mesmo relevo para o horizonte, e o mapa
da semente desenha a partir dele antes de o mundo existir.

As dimensões-semente usam o mesmo gerador, com céu, gravidade, relevo, plantas e fauna sorteados do número delas.

## Criaturas

`Species` descreve as espécies feitas à mão numa linha: medidas do corpo, cores, orelhas, cauda, asas, vida, dano, onde
vive, o que come e o que solta. `Fabrica` transforma isso em caixas e `Anima` move as peças conforme o plano corporal
(quadrúpede, ave, peixe, aracnídeo, gente…).

`Genome` faz o mesmo a partir de um número de 64 bits. Cada característica ocupa alguns bits, então cruzar duas
criaturas é misturar pedaços de dois números. Como só o número é guardado, a variedade não custa memória nem rede.

## Máquinas

`Maq` é a base das máquinas com energia, fluidos e itens. Uma rede (cabos, canos, tubos ou eixos) é percorrida uma vez
quando muda e reaproveitada nos passos seguintes.

| Classe | Sistema |
|---|---|
| `Rubrita` | Sinal de 0 a 15 |
| `Cinetica`, `Maquinas` | Rotação com força e velocidade, rodas d'água, moinhos e o que os eixos movem |
| `Eletrica` | Geradores, cabos e baterias |
| `Fluidos`, `Tubulacao` | Canos, tanques, vapor e refino |
| `Logistica` | Tubos de itens com filtro e terminal da rede |
| `Otica` | Lasers e cores |
| `Robotica` | Robôs com cartões, drones de carga e torretas |
| `Arcana` | Mana |
| `Veiculos`, `Montagem` | Transformar blocos colados em algo que anda |
| `ReceitasAuto` | Como fabricar tudo isso |

## O Parque

O Parque Sementerra é um mundo comum, com a semente `Parques.SEMENTE`, feito em duas partes:

- `gen/Parques` desenha o que é parado: ruas, muros, pavilhões, trilhos, placas, molduras e hologramas. São peças de
  construção iguais às das vilas, e por isso saem da semente como o resto do terreno.
- `server/Parque` monta o que funciona. Quando alguém chega perto, ele constrói um pavilhão por vez com `Canteiro`, que
  coloca blocos e mexe neles pelas mesmas ações de um jogador. Depois cuida do trem, dos fogos, das máquinas que
  precisam de matéria-prima e dos veículos que foram embora. Os pavilhões prontos ficam anotados em `mundo.dat`.

Cada pavilhão usa coordenadas próprias (`a` para o leste, `h` para cima, `c` para o sul), e assim pode mudar de lugar
sem mexer no conteúdo. Se um sistema de máquinas mudar de comportamento, a prova do Parque costuma ser a primeira a
reclamar.

## Desenho

- `Terreno` monta a malha de cada seção em threads auxiliares e só desenha o que a câmera alcança sem atravessar rocha.
- `Horizonte` mostra relevo, árvores e construções muito além das colunas carregadas, em ladrilhos de vários tamanhos.
- `SombraSol` guarda dois mapas de sombra: um do terreno, refeito só quando algo muda, e outro do que se mexe. Ele
  testa três formas de guardar a distância e fica desligado se a placa não aceitar nenhuma.
- Se a imagem ficar lenta, o jogo reduz sombras, alcance e horizonte aos poucos e avisa.
- O celular pode descartar a memória de vídeo quando o app sai da tela. `Gfx.perdido()` percebe e tudo é refeito.

Os sombreadores seguem os limites mínimos do OpenGL ES 2.0.

## Telas e toque

As telas são imediatas: a cada quadro, cada uma chama `u.botao(...)` e recebe a resposta "foi apertado?".

- Todo toque e todo clique passa pela fila `Dedos`, que entrega à tela uma descida ou uma soltura por quadro, na ordem.
  **Nunca pergunte ao aparelho se o dedo está encostado** (`Gdx.input.isTouched()`): no Android a resposta muda antes de
  o aviso chegar, e o botão acende sem funcionar. Foi o defeito das versões até a 1.1.1.
- No toque há folga: encostar até 8 pontos ao lado de um botão vale, escorregar um pouco ao soltar também. Só rolar a
  lista ou sair bem para fora desiste do clique.
- O teclado do celular só se recolhe quando o dedo sai, para o botão não fugir de baixo dele, e não se recolhe ao rolar uma lista.
- No mundo, quem manda é o `Toque`. O jogo só olha os controles 20 vezes por segundo, então um toque rápido vira um contador
  (`cliquePulo`, `cliqueAtaque`, `cliqueUso`) e espera a vez dele. Os toques no chão entram numa fila com a direção **e a criatura**
  em que o dedo encostou: ela pode andar antes de o dedo soltar e o golpe continua sendo dela.
- Dois botões não podem se sobrepor: quem se desenha antes fica com o toque, mesmo que o outro apareça por cima. Os
  roteiros do `Filma` avisam quando isso acontece (`COBERTO`).
- O botão de fechar da própria tela chama `sair()`, que espera o quadro terminar. Fechar no meio do desenho faz a janela
  piscar vazia.

## Como acrescentar

**Uma receita**, em `Oficina` ou `Cozinha`. O número depois do nome é a quantidade, e `#` indica um grupo:

```java
g("tocha 4", "C|G", "C=#carvao", "G=graveto");   // com forma
x("nome_do_item", "ingrediente 2", "outro");      // sem forma
```

**Uma criatura**, em `Species`. Copie a linha de uma parecida e troque medidas, cores e biomas. Modelo, animação, som,
ovo de criação e página no bestiário aparecem sozinhos.

**Um bloco**, em `Nature`, `Build` ou no arquivo do sistema dele. A textura é uma função registrada em `Tiles`.

Depois rode `gradle :desktop:provaConteudo`. Ela acusa nome errado, item sem receita nem outra origem e textura que
falta.

## Provas e ferramentas

`gradle :desktop:provas` roda tudo. Cada parte também tem sua tarefa: `provaConteudo`, `provaToque`, `provaMundoBase`,
`provaMundoRede`, `provaMundoDims`, `provaMundoNoite`, `provaMaquinas…` e `provaParque…`. São partidas de verdade, com servidor e
jogadores-robôs que usam o mesmo cliente do jogo.

As ferramentas ficam em `desktop/src/test/java/com/triolevelup/sementerra/dev/`:

| Classe | Para que serve |
|---|---|
| `Verifica` | Contagens e erros de conteúdo |
| `Teste`, `TesteAuto`, `TesteParque` | Provas do mundo, das máquinas e do Parque |
| `OlhaParque` | Acompanha uma parte do Parque por alguns minutos e conta o que aconteceu |
| `Filma` | Joga a partir de um roteiro, com toque, teclado e controle, e tira fotos |
| `Foto`, `Iso`, `Mapa`, `Distancia` | Vistas do mundo, mapas e conferência do horizonte |
| `Gravador`, `Desfile`, `Turma`, `Par` | Câmera de cinema do `Filma`: grava quadro a quadro, com bichos em fila, amigos e dois aparelhos ao mesmo tempo |
| `TesteToque` | Milhares de toques de gente contra os botões, com quadros rápidos, lentos e travando |
| `Dedao` | Dedo de gente nas telas de verdade: toca em cada botão fora do centro, escorregando, e confere se cada toque virou um clique (`Filma … dedao:toques:semente`; com `-Dbichos=true`, só monstros andando) |
| `Bagunca` | Jogador bagunceiro: pega cada item do jogo, usa no chão, no ar e nos bichos, mexe em toda tela que abre e diz qual deles quebrou algo |
| `Toca`, `Ilha` | Gravam uma música do jogo e montam o trailer, com cortes no compasso e letreiros do próprio jogo |
| `Bichos`, `Folha`, `Icone` | Folhas de criaturas e texturas, ícone do programa |
| `Cabe` | Textos ou botões que se atropelam na tela |
