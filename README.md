# Sementerra

![Vila da savana ao entardecer, com um dirigível caído e uma fortaleza no horizonte](docs/imagens/capa.jpg)

Sementerra é um jogo de mundo aberto feito de blocos, em Java, para celular Android e para PC. Uma semente
decide o mundo inteiro: o relevo, as vilas, as masmorras, as dimensões e até as espécies de bichos que vivem
nele. Dá para jogar sozinho ou com quem estiver no mesmo Wi-Fi, com celular e computador no mesmo mundo.

Nenhuma imagem, som ou modelo vem pronto. Texturas, animações, efeitos e música são criados por código quando
o jogo abre, e por isso a versão de celular inteira tem 2,5 MB.

- [Abrir o jogo](#abrir-o-jogo)
- [O Parque Sementerra](#o-parque-sementerra)
- [Jogar com outras pessoas no mesmo Wi-Fi](#jogar-com-outras-pessoas-no-mesmo-wi-fi)
- [O mundo](#o-mundo)
- [Criaturas](#criaturas)
- [Máquinas e veículos](#máquinas-e-veículos)
- [Modos de jogo](#modos-de-jogo)
- [Controles](#controles)
- [Para quem programa](#para-quem-programa)
- [O que já foi testado](#o-que-já-foi-testado)
- [Inspirações](#inspirações)

## Abrir o jogo

| Onde | Arquivo | Como abrir |
|---|---|---|
| Android 7 ou mais novo | `Sementerra.apk` | Toque no arquivo e permita instalar apps dessa origem |
| Windows de 64 bits | `Sementerra-Instalador.exe` | Instala na sua conta, sem senha de administrador, e cria os atalhos |
| Windows, sem instalar | `Sementerra-Windows.zip` | Extraia a pasta e abra `Sementerra.exe` (o Java já vem junto) |
| Windows, Linux ou Mac com Java 8 ou mais novo | `Sementerra.jar` | Dois cliques, ou `java -jar Sementerra.jar` |

O programa não tem assinatura paga. Se o Windows avisar que não conhece o editor, escolha **Mais informações** e
**Executar assim mesmo**. Os executáveis não ficam guardados neste repositório; veja como
[gerar os seus](#gerar-os-executáveis).

### Atualizar

Instale a versão nova por cima da antiga, sem desinstalar: os mundos continuam lá. Desinstalar apaga os mundos do celular.

### Se o Android recusar o APK

Olhe a mensagem que apareceu:

- **"O app não foi instalado."**, sem explicação: o arquivo é da versão 1.0 ou 1.1. Elas saíram com um defeito de
  montagem, e o Android 11 ou mais novo recusa. Baixe a versão mais nova.
- **Aviso de que o desenvolvedor não é verificado:** o jogo não vem de um desenvolvedor registrado no Google. Esse
  registro passou a ser cobrado no Brasil em 30 de setembro de 2026, começando pelas lojas de aplicativos. Há dois
  caminhos oficiais:
  - *No próprio celular (fluxo avançado).* Ative o modo de desenvolvedor nas configurações, siga o fluxo para apps de
    desenvolvedores não verificados e reinicie. Na primeira vez há uma espera de um dia. Depois confirme com a digital
    ou o PIN, abra o APK de novo e escolha instalar mesmo assim.
  - *Por um computador, sem espera.* Ligue a depuração USB e rode `adb install Sementerra.apk`.
- **Conflito com um pacote que já existe:** há outra cópia do jogo, gerada por outra pessoa. Desinstale-a antes; os
  mundos salvos nela se perdem.

O Google explica as regras na [página de perguntas](https://developer.android.com/developer-verification/guides/faq?hl=pt-br).

## O Parque Sementerra

![O Parque visto de cima, os fogos, a garagem, as engrenagens, os portais, o arsenal e o museu das criaturas](docs/imagens/parque.jpg)

É o melhor primeiro passeio. **Visitar o Parque Sementerra**, na tela inicial, abre um mundo pronto, no modo criativo,
com quase tudo do jogo já montado e funcionando. São quinze pavilhões, e as placas explicam o que cada coisa faz. Para
passear com mais gente, escolha **Jogar em rede (Wi-Fi)** e depois **Abrir o Parque**.

- **Trem.** Suba a escada do portão e sente num carrinho. Ele dá a volta no Parque por cima dos pavilhões.
- **Garagem, lago, pista e heliponto.** Oito veículos para dirigir. Quando alguém leva um embora, outro aparece no lugar.
- **Caixa de música.** Um botão toca a Ode à Alegria com blocos musicais e repetidores de verdade.
- **Passagem secreta.** Uma alavanca abre a parede com pistões.
- **Portais.** Sete, um para cada dimensão e um para uma dimensão inventada pela semente.
- **Museu.** Todas as espécies em miniatura, vivas, em hologramas.
- **Fogos.** Toda noite, em oito desenhos. As asas e os foguetes da sua barra servem para voar no meio deles.

Se alguém quebrar alguma coisa, `/parque refazer` põe tudo de volta. O Parque também aparece em qualquer mundo criado
com a semente `me surpreenda`.

## Jogar com outras pessoas no mesmo Wi-Fi

![Celular e computador no mesmo mundo, um vendo o outro](docs/imagens/rede.jpg)

1. Quem tem o mundo entra nele, aperta **Esc** (no celular, o botão de pausa) e escolhe **Abrir para a rede (Wi-Fi)**.
2. As outras pessoas escolhem **Jogar em rede (Wi-Fi)** na tela inicial. O mundo aparece sozinho na lista.
3. Se não aparecer, digite o endereço que a tela de pausa mostra, algo como `192.168.0.10`.

Todos precisam estar na mesma rede. Wi-Fi de visitantes e algumas redes de escola ou empresa impedem que um
aparelho fale com o outro. Na primeira vez, o Windows pergunta sobre o firewall: marque **Redes privadas** e permita.
O jogo usa a porta 47777 (e a 47778 para anunciar o mundo). O mundo fica guardado no aparelho de quem abriu, com a
mochila de cada jogador.

## O mundo

![Mapa de uma semente antes de o mundo existir](docs/imagens/mapa-da-semente.jpg)

Ao criar um mundo, o mapa da semente mostra continentes, vilas e construções antes de tudo começar. Toque num lugar
para nascer ali. O botão de calendário dá a semente do dia, que é igual para todo mundo.

| | |
|---|---|
| Blocos | 1.549 |
| Itens | 2.480, com 2.680 receitas em 19 bancadas e máquinas |
| Biomas | 35 na superfície e 25 nas outras dimensões |
| Vilas | 6 povos, cada um com 6 tamanhos, do acampamento à metrópole murada |
| Construções da superfície | 15, de navio naufragado a ofurô de capivaras |
| Construções das cavernas | 12, de mina abandonada a forja anã |
| Grandes, com chefe | Fortaleza do Rei Caveira, Templo do Boitatá e Covil do Mapinguari |
| Espadas | 101 |
| Armaduras | 32 conjuntos, feitos na bancada, no tear, na forja, no altar ou na montadora |
| Encantamentos e poções | 33 e 22 |
| Decoração | Placas com letra colorida, molduras, 43 quadros, suportes de armadura com 12 poses, hologramas e 8 fogos de artifício |
| Conquistas | 64 |

![Vilas dos seis povos](docs/imagens/vilas.jpg)

### Dimensões

Há seis dimensões fixas, cada uma com blocos, criaturas, construções e chefe próprios, e uma quantidade sem fim de
outras. O altar cria a Semente Primordial, que abre uma dimensão nova: céu, gravidade, relevo, plantas e bichos saem
do número dela.

| Dimensão | Como chegar |
|---|---|
| Abismo Ígneo | Portal de obsidiana aceso com isqueiro |
| Vazio Estelar | Siga o Olho-Guia até a Fortaleza do Vazio |
| Crisália | Moldura de cristal |
| Engrenária | Moldura de latão com engrenagem |
| Micélia | Anel de cogumelos |
| Oníria | Durma na Cama dos Sonhos |

![Seis dimensões fixas e duas inventadas por número](docs/imagens/dimensoes.jpg)

![Fortaleza do Rei Caveira e o Boitatá à noite](docs/imagens/chefes.jpg)

## Criaturas

![Criaturas andando, voando e nadando](docs/imagens/criaturas.gif)

São 154 espécies feitas à mão, todas animadas: onça, capivara, arara, boto, tamanduá, as assombrações do folclore, os
monstros de cada dimensão e 10 chefes.

![As 154 espécies](docs/imagens/especies.jpg)

Além delas, cada mundo inventa as suas. Uma criatura inteira cabe em um único número de 64 bits: corpo, cores, voz,
temperamento, poderes e o sabor da carne. Como nada disso ocupa espaço em disco, a variedade não deixa o jogo pesado.
Dá para tirar DNA com a seringa, misturar dois na incubadora e criar uma espécie que nunca existiu.

![Sessenta das espécies que nascem de um número](docs/imagens/dna.jpg)

### Espadas e armaduras

![As 101 espadas](docs/imagens/espadas.png)

![Os 32 conjuntos de armadura](docs/imagens/armaduras.jpg)

## Máquinas e veículos

![Rodas d'água, moinho, oficina, eletricidade, lasers e magia](docs/imagens/maquinas.jpg)

São oito sistemas de automação, e eles conversam entre si:

| Sistema | O que tem |
|---|---|
| Rubrita | Pó, tochas, repetidores, comparadores, pistões, sensores e relógios, com sinal de 0 a 15 |
| Rotação | Rodas d'água (madeira, cobre, grande, de magma e estelar), moinhos de vento, eixos, engrenagens, prensa, serra e moedor |
| Eletricidade | Geradores a carvão, a combustível, geotérmicos, solares e eólicos, coletor de raios, reator nuclear, cabos e baterias |
| Canos e vapor | Bombas, tanques, caldeiras, turbinas e refinaria |
| Entrega de itens | Funis, esteiras, tubos com filtro, terminal que procura em todos os baús e drones |
| Luz | Lasers, espelhos, prismas e filtros: cada cor faz uma coisa |
| Robôs | Programados com cartões: plantar, colher, minerar, guardar |
| Mana | Cristais, linhas de ley que mudam com a semente, totens e pedestais |

A rotação tem força e velocidade: uma engrenagem pequena numa grande dobra ou divide o giro, e pedir força demais
para tudo. A eletricidade pede materiais mais raros e fabricação em etapas.

![Carro, avião, helicóptero, trator e tuneladora no deserto](docs/imagens/veiculos.jpg)

Veículos são construídos bloco a bloco. Coloque um chassi, encoste rodas, motor, pedais e assento, passe cola no que
deve ir junto e bata no chassi com a chave. Com casco ele boia, com balões e queimador vira dirigível, com asas e
hélice é avião. Há oito projetos prontos para começar, do kart ao helicóptero.

## Modos de jogo

| Modo | Como é |
|---|---|
| Sobrevivência | Junte, construa, coma, lute |
| Criativo | Tudo liberado e voo |
| Hardcore | Uma vida só, na dificuldade máxima |
| Espectador | Atravessa paredes e só observa |
| Modo Caos | Sobrevivência com 25 acontecimentos sorteados: chuva de galinhas, gravidade de lua, o chão é lava… |

## Controles

| Ação | Teclado e mouse | Celular | Controle |
|---|---|---|---|
| Andar | W A S D | Arrastar no lado esquerdo | Alavanca esquerda |
| Correr | Ctrl, ou W duas vezes | Empurrar até o fim | Apertar a alavanca esquerda |
| Olhar | Mouse | Arrastar no lado direito | Alavanca direita |
| Pular (duas vezes voa no criativo) | Espaço | Botão de subir | A |
| Agachar | Shift | Botão de descer | B |
| Quebrar e atacar | Botão esquerdo | Segurar no bloco, tocar na criatura | Gatilho direito |
| Colocar e usar | Botão direito | Tocar; segurar com comida, arco ou escudo | Gatilho esquerdo |
| Trocar de item | 1 a 9 ou a roda | Tocar na barra | LB e RB |
| Mochila | E | Botão ao lado da barra | Y |
| Mapa | M | Tocar no mapinha | Direcional para a esquerda |
| Câmera | F5 | Botão da câmera | Direcional para cima |
| Conversar | T | Botão do balão | Select |
| Pausa | Esc | Botão de pausa | Start |
| Fechar uma tela | Esc | X vermelho ao lado da janela, ou a seta no alto | B |

As teclas podem ser trocadas em **Opções**. O jogo tem um guia completo em **Como jogar**, na tela inicial e na pausa.

![O jogo no celular](docs/imagens/celular.jpg)

Num mundo criado com comandos, aperte **/** para ver a lista. `/localizar vila`, `/veiculo carro`,
`/criatura semente`, `/dimensao crisalia` e `/dar foguete_capivara 16` são bons começos.

## Para quem programa

| Pasta | O que é |
|---|---|
| `core/` | O jogo inteiro, em Java 8 com [libGDX](https://libgdx.com) |
| `desktop/` | Abertura no PC, empacotamento para Windows e provas automáticas |
| `android/` | Abertura no celular e montagem do APK |
| `docs/PROJETO.md` | Arquitetura, convenções e regras de cada sistema |

### Gerar os executáveis

É preciso ter o JDK 17 ou mais novo e o Gradle 8.

```bash
gradle :desktop:jarJogo     # desktop/build/pronto/Sementerra.jar
gradle :android:apk         # android/build/apk/Sementerra.apk
gradle :desktop:zipWindows :desktop:instaladorWindows -PjdkWindows=/pasta/do/jdk-do-windows
```

- O APK usa as ferramentas do Android SDK (`ANDROID_HOME`) ou, no Ubuntu, os pacotes
  `aapt apksigner zipalign android-sdk-platform-23`.
- A versão para Windows pode ser gerada no Linux. Ela precisa do `mingw-w64`, do `nsis` e de um JDK de Windows com a
  mesma versão do JDK em uso.
- `android/depuracao.keystore` é uma chave de testes, publicada de propósito. Para colocar o jogo numa loja, assine com
  uma chave sua e não a guarde aqui.

### Provas automáticas

```bash
gradle :desktop:provas
```

Elas ligam servidor e clientes de verdade, sem abrir janela, e conferem entrada no mundo, blocos, criaturas, combate,
partida com vários jogadores, dimensões, salvamento, cada sistema de máquinas, veículos, telas e o Parque inteiro.

## O que já foi testado

| Onde | O que foi conferido |
|---|---|
| Provas automáticas | 336 verificações, no PC e também dentro do Android 9 |
| Jogador bagunceiro | Cada um dos 2.480 itens usado no chão, no ar e nos bichos, e a tela de cada bloco clicada ao acaso, com o jogo desenhando |
| Chefes e monstros | Os 10 chefes, os 45 monstros e 36 chefes de DNA lutando até o fim dos golpes |
| Mundos antigos | Um mundo salvo na versão 1.0, com máquinas e itens, aberto na 1.1 sem perder nada |
| Arquivo `.jar` | Jogado com mouse e teclado no Linux: criar mundo, construir, fabricar, salvar, fechar à força e voltar |
| Windows | Instalador e programa abertos no Wine, que imita o Windows |
| Android | O APK num Android 14 completo, em máquina virtual: instalar, atualizar por cima sem perder o mundo e jogar com o dedo. A versão 1.1.1 também foi instalada e jogada em um celular de verdade |
| Toques | Um dedo simulado, que escorrega e toca fora do centro, em todas as telas: cada toque precisa virar um clique, mesmo com o aparelho travando. No mundo também: pular, agachar, mapa e acertar um monstro que está andando |
| Aparelho lento | Servidor dando 7 passos por segundo em vez de 20: o bloco quebrado não volta e a comida conta |
| Rede | PC e Android no mesmo mundo, cada um na vez de anfitrião, cada um com seu endereço numa rede simulada |

Ainda falta testar em outros celulares, em Windows de verdade, em Mac e com um controle físico. Quase todos os
testes foram feitos em um servidor, sem placa de vídeo nem som, então a velocidade no seu aparelho e o volume dos sons
são as partes menos conferidas. Se a imagem ficar lenta, o jogo diminui os efeitos sozinho; dá para ajustar tudo em
**Opções**.

## Inspirações

O ponto de partida é o Minecraft. Estes mods ajudaram a escolher os sistemas:

- [Create](https://create.fandom.com/wiki/Kinetic_Stress): força e velocidade da rotação,
  [moinhos](https://create.fandom.com/wiki/Windmill), [rodas d'água](https://git.grimmauld.de/mirrors/Create/wiki/Waterwheel)
  e veículos montados com blocos.
- [River Power](https://www.curseforge.com/minecraft/mc-mods/river-power): rodas d'água maiores e mais fortes, em vários materiais.
- [Genetic Animals](https://www.curseforge.com/minecraft/mc-mods/genetic-animals),
  [Darwin](https://www.curseforge.com/minecraft/mc-mods/darwin) e
  [Origins of Life](https://www.curseforge.com/minecraft/mc-mods/origins-of-life): criaturas com DNA.
- Uma [lista de mods populares em 2026](https://www.hostinger.com/uk/tutorials/best-minecraft-mods/), para ver o que
  as pessoas mais jogam.

Sementerra não usa código, imagem nem som de Minecraft ou de qualquer mod, e não tem ligação com eles.
