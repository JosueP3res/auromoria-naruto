# 5. Sistema de Recompensas, Experiência e Drops & 6. Integração com Servidor

---

## 5. Sistema de Recompensas, Experiência e Drops

### 5.1 O que o mod controla diretamente
- **Moeda de progressão:** **TP (`TpPoints`)**, armazenada em `INinjaData`.
- **TP por Abate (`NinjaEvents#onLivingDeath`):**
  - **Desativado por padrão** em `NarutoConfig`:
    - `grantTpOnNpcKill = false` (nenhum Custom NPC dá TP ao morrer).
    - `grantTpOnMobKill = false` (nenhum mob hostil dá TP ao morrer).
    - `grantTpOnPlayerKill = false` (derrotar players não dá TP ao morrer).
  - Caso sejam ativados no `.toml`, a fórmula de base seria:
    - Custom NPC: `max(5, round(maxHealth * npcTpMultiplier))` (padrão `0.25`)
    - Player: `max(10, round(maxHealth * playerTpMultiplier))` (padrão `0.30`)
    - Mob hostil (`IMob`): `max(2, round(maxHealth * mobTpMultiplier))` (padrão `0.20`)
    - Limitado por `maxTpPerKill` (padrão `250`) e multiplicado por `clan.getTpMultiplier()` (`1.20x` para `sem_cla`, `1.00x` nos demais), também capado por `maxTpPerKill`.
- **TP Inicial (`startingTp`):** Configurável em `NarutoConfig` (padrão `0`). Concedido uma única vez no primeiro login (`!data.isStarterTpGranted()`).
- **TP por Comandos (Missões / Treinos / Trocas de Moedas):**
  - `/naruto tp add <player> <qtd>` — adiciona exatamente `<qtd>` de TP (ideal para troca de moedas do Custom NPCs ou premiação fixa).
  - `/naruto tp reward <player> <qtd>` — adiciona `max(1, round(qtd * clan.getTpMultiplier()))`, aplicando o bônus `+20%` do clã `Ninja Comum` (ideal para missões e treinos).
  - `/naruto tp remove <player> <qtd>` — remove `<qtd>` TP (mínimo `0`).
  - `/naruto tp set <player> <qtd>` — define valor exato.

### 5.2 O que NÃO é controlado pelo mod (delegado ao Custom NPCs / Vanilla / Plugins)
- **Drops de moedas e itens de NPCs/mobs:** **Não implementado no mod.** Os drops, tabelas de loot e moedas dropadas pelos NPCs são configurados diretamente no **Custom NPCs** (aba *Inventory / Drops* do NPC).
- **Experiência (XP) / Nível RPG próprio:** **Não implementado no mod.** O mod usa apenas TP e total de pontos investidos; o XP vanilla do Minecraft continua independente.
- **Sistemas de Quests, Diálogos e Lojas:** Gerenciados pelo **Custom NPCs**, executando os comandos `/naruto ...`.

---

## 6. Dependências, Comandos e Integração com o Servidor

### 6.1 Dependências e Ambiente (`build.gradle` e `mods.toml`)
- **Minecraft:** `1.16.5`
- **Forge:** `1.16.5-36.2.39` (declarado `versionRange="[36,)"` em `mods.toml`, compatível com `36.2.39` e `36.2.42`).
- **Java:** JDK 8 (`JavaLanguageVersion.of(8)`).
- **Custom NPCs (`libs/CustomNPCs-1.16.5-naruto.jar`):** `modId = "customnpcs"`, `mandatory = false`, `ordering = "AFTER"` em `mods.toml`. Em compile/runtime dev usa `fg.deobf('customnpcs:CustomNPCs:1.16.5-naruto')`.
- **ToroHealth (`libs/torohealth-1.16.4-forge-4.jar`):** Apenas `runtimeOnly` para testes visuais em `runClient` (mod `side="CLIENT"`, não necessário no servidor).
- **Build final para distribuição:** `build/libs/auromoria_naruto-0.1.0-1.16.5.jar` (gerado por `reobfJar`). Deve ir na pasta `mods/` do servidor e dos clientes.

### 6.2 Integração com Arclight (`1.16.5-1.0.25-7cf92be3`)
1. **Proteção de Terreno e PvP (WorldGuard / Bukkit Plugins):**
   - Projéteis (`JutsuProjectileEntity`) e skills de área (`SkillExecutor`) usam `target.hurt(...)` na thread principal do servidor e **não quebram blocos**.
   - Efeitos secundários (fogo, lentidão, fraqueza, empurrão) só são aplicados se `target.hurt(...)` retornar `true`.
   - `NarutoConfig.ALLOW_JUTSU_PVP` (`allowJutsuPvp`, padrão `true`) permite desligar PvP de jutsus globalmente pelo config do mod.
   - `NarutoConfig.PLAYER_MAX_ELEMENTAL_RESISTANCE` (`playerMaxElementalResistance`, padrão `75.0%`, faixa `0..100`) define o teto efetivo de resistência física/elemental dos jogadores.
2. **Limites de Vida e Dano no Arclight / Spigot:**
   - O mod expande `RangedAttribute.maxValue` em memória para `1_000_000_000.0` (`NinjaStatApplier.unlockVanillaAttributeCaps()`).
   - **Obrigatório no servidor Arclight:** Configurar `settings.attribute.maxHealth.max` e `settings.attribute.attackDamage.max` no `spigot.yml` para valores altos (ex.: `1000000000.0`), pois o Spigot limita esses atributos em `2048.0` por padrão.

### 6.3 Integração com Custom NPCs (`1.16.5`)
- **Tela Elemental no Editor do NPC:** `CustomNpcGuiHook` injeta o botão **"Auromoria: Elementos"** em qualquer `GuiNPCInterface2` (quando `!hasSubGui()`). Ao salvar na `NpcNarutoConfigScreen`, envia `SaveNpcElementDataPacket` (validado com `player.hasPermissions(2)`).
- **Combate Elemental:** Quando um Custom NPC ataca (melee ou projétil onde `source.getEntity()` seja o NPC), `NinjaEvents` aplica automaticamente o `DamageElement` e `DamageBonusPercent` do NPC e a `ResistancePercent` do alvo.
- **Compatibilidade de comandos para Quests/Scripts:** Todos os comandos administrativos exigem nível de permissão `2` (compatível com console, blocos de comando e `executeCommand` do Custom NPCs).

### 6.4 Referência Completa de Comandos (`/naruto ...`)

**Acesso livre para qualquer jogador (permissão `0`):**
- `/naruto help` — lista comandos do jogador (e lista comandos de admin caso o remetente tenha permissão `2`).
- `/naruto status` — exibe Clã, TP, Total Upado, Custo do próximo ponto, Chakra e os 5 Status do próprio jogador.

**Exclusivos de Admin / Console / Custom NPCs (`hasPermission(2)`):**
- `/naruto status <player>` — inspeciona status de outro jogador.
- `/naruto reset <player>` — **wipe completo sem reembolso**: zera `TP=0`, `Stats=0`, limpa Skills, Passivas, resistências/bônus elementais base e reseta o Clã para `Sem Clã` (`hasChosenClan=false`).
- `/naruto refundall <player>` — reseta Status, Skills e Passivas **devolvendo todo o TP gasto** (mantém Clã e TP prévio).
- `/naruto tp add <player> <1..1000000>` — adiciona TP exato.
- `/naruto tp reward <player> <1..1000000>` — adiciona TP com multiplicador do clã (`+20%` para `sem_cla`).
- `/naruto tp remove <player> <1..1000000>` — subtrai TP.
- `/naruto tp set <player> <0..1000000>` — define TP exato.
- `/naruto clan set <player> <sem_cla|uchiha|hyuga|uzumaki|senju>` — define o clã e marca `hasChosenClan=true`.
- `/naruto clan reset <player>` — volta para `sem_cla` e `hasChosenClan=false` (libera nova escolha na UI).
- `/naruto stats set <player> <vitalidade|taijutsu|agilidade|espirito|ninjutsu> <0..1000>` — define status base.
- `/naruto stats reset <player>` — zera status **sem** devolver TP.
- `/naruto stats refund <player>` — zera status **devolvendo** o TP gasto.
- `/naruto skill unlock <player> <id>` — desbloqueia uma skill gratuitamente (rejeita IDs inexistentes).
- `/naruto skill reset <player>` — limpa skills **sem** devolver TP.
- `/naruto skill refund <player>` — limpa skills **devolvendo** o TP gasto.
- `/naruto passive unlock <player> <id>` — desbloqueia uma passiva gratuitamente e reaplica atributos (rejeita IDs inexistentes).
- `/naruto passive reset <player>` — limpa passivas **sem** devolver TP.
- `/naruto passive refund <player>` — limpa passivas **devolvendo** o TP gasto.
- `/naruto element set <player> <fisico|katon|suiton|futon|doton|raiton> <resistencia|bonus> <valor>` — define resistência base (`-100..100`, respeita teto efetivo do config) ou bônus de dano (`-100..1000`) do jogador.
- `/naruto element get <player>` — exibe todas as resistências e bônus de dano do jogador.
- `/naruto debug build <vit> <tai> <agi> <esp> <nin> [cla] [passivas...]` — simula sem alterar nenhum jogador: HP, dano por golpe e DPS (punho vs espada, teórico vs i-frame `2.0/s`), chakra/regen, multiplicador NIN, DPS rajada vs sustentado de cada jutsu, esquiva e redução de dano (`passivas` aceita `all` para todas as passivas disponíveis do clã, `none`, ou IDs separados por espaço).
- `/naruto chakra fill <player>` — enche o chakra ao máximo.
