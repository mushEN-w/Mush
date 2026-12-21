# Máscara do Doom — Edição VFX 1.1 (Forge 1.20.1)

Protótipo jogável de um mod para Minecraft Java com Forge 47.x e Java 17.

## Poderes

Use a máscara uma vez para despertá-la e habilitar voo. Os atalhos podem ser alterados em **Opções → Controles**:

| Tecla padrão | Poder | Recarga |
|---|---|---:|
| Q | Rajada de repulsão em cone, dano e empurrão | 2 s |
| R | Evoca sentinela zumbi | 2 s |
| F | Raio arcano direcionado, dano e lentidão | 6 s |
| G | Impulso de voo com partículas | 6 s |
| V | Tempestade de Doom: dano em área, Wither e três sentinelas | 10 s |

**Passiva:** quando um inimigo morre a até 16 blocos de um jogador desperto com a máscara, ele ergue-se como sentinela. Os ataques e partículas são processados no servidor para funcionar em multiplayer.

## Desenvolvimento

- Requer JDK 17 e Gradle 8.x.
- Rode `gradle genIntellijRuns` ou `gradle genEclipseRuns`, depois `gradle runClient`.
- Gere o mod com `gradle build`; o JAR fica em `build/libs/`.
- Copie o JAR para a pasta `mods` de uma instalação Forge 1.20.1.

## Estado do protótipo

O item já tem um ícone pixel-art original feito para este mod, receita de criação e entrada na aba de combate. Os efeitos foram retrabalhados com paleta verde-neon/verde profundo/preto: partículas de poeira colorida, fumaça, anéis orbitais animados, espirais de ressurreição, feixes instáveis, rastros de voo, pulsos e tempestade em múltiplas camadas. A máscara desperta uma aura verde persistente ao redor do portador; as magias têm sequências animadas sincronizadas no servidor, a tempestade ergue oito colunas infernais giratórias, alvos ficam marcados com brilho sobrenatural e a ativação provoca um pulso local de vinheta/glitch verde na interface. A distorção é uma sobreposição 2D leve (não um shader de pós-processamento completo); ainda não há animação esquelética/modelo 3D customizado. Os mortos invocados são zumbis vanilla renomeados; comportamento avançado de aliados e balanceamento multiplayer seguem como refinamentos possíveis.
