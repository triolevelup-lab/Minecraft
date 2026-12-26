# SEMENTERRA — documento do projeto

Jogo voxel de sobrevivência e criação, inspirado em Minecraft e em mods (Create, Botania, IndustrialCraft,
Mystcraft, Alex's Mobs, Darwin/Genetic Animals, ComputerCraft, Distant Horizons). **Tudo é gerado por código**:
texturas, modelos, animações, sons, música, mundos e criaturas. Não existe nenhum arquivo de arte no projeto.

Idioma do jogo: português do Brasil. Código: nomes de classe em inglês, chaves de conteúdo/comentários em português.

## Plataformas
- `core/`  – o jogo inteiro (Java 8, libGDX 1.14.2, API compatível com Android 7+/API 24).
- `desktop/` – lançador PC (LWJGL3). `gradle :desktop:jar` → JAR único (Windows/Linux/Mac).
- `android/` – lançador celular. `gradle :android:apk` → APK (sem Android Gradle Plugin: javac + D8 + aapt2).

## Arquitetura (pacote com.triolevelup.sementerra)
Sempre cliente/servidor, mesmo sozinho: o anfitrião roda `GameServer` numa thread a 20 ticks/s e o cliente
conversa por `Conn` (local = fila em memória, rede = TCP). Por isso LAN e um jogador são o mesmo código.

| pacote | conteúdo |
|---|---|
| util | Rng, Noise, Buf (bytes), Data (mapa tipo NBT), Dir, caixas |
| block | Block, Blocks (registro), famílias de pedra/madeira/cor, Shapes (malha + colisão) |
| item | Item, Items, ItemStack, Swords, Armors, Recipes |
| tex | pintura procedural de texturas (atlas 1024², ladrilhos 16×16), fonte |
| world | Chunk/Section, World, Light (luz do céu + RGB), Dimension, Biome, BlockEntity |
| gen | geradores por dimensão, árvores, estruturas, vilas |
| entity | Entity, Mob, Species, Genome (DNA 64 bits), IA, chefes, veículos |
| model | modelos de caixas, planos corporais, animação |
| auto | os 8 sistemas de automação |
| server / net | servidor, salvamento, protocolo (Msg), descoberta LAN |
| client | render, HUD, telas, entrada (teclado/mouse/toque) |
| audio | sintetizador de sons e música generativa |

## Convenções
- Direções: 0=baixo 1=cima 2=norte(-z) 3=sul(+z) 4=oeste(-x) 5=leste(+x); oposto = d^1.
- Chunk 16×16×256, seções 16³; índice y<<8|z<<4|x; `short id`, `byte meta`, `short luz` (céu<<12|r<<8|g<<4|b).
- Seção nula = ar com céu 15. Nível do mar 72.
- Geração é função pura de (seed, cx, cz): estágio 1 terreno, estágio 2 decoração recortada no chunk.
- Só chunks modificados são salvos.
