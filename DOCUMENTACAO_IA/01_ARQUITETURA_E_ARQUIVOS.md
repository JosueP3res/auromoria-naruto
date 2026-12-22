# 1. Arquitetura Geral e 2. Inventário de Arquivos

---

## 1. Arquitetura Geral do Mod

O mod segue a arquitetura padrão do **Minecraft Forge 1.16.5** com **separação estrita entre lado Servidor/Comum e lado Cliente**, exigida para estabilidade em servidores dedicados e híbridos (**Arclight**):

### 1.1 Fluxo de Inicialização (`AuromoriaNarutoMod`)
1. No construtor de `AuromoriaNarutoMod`:
   - Registra `NarutoConfig.SPEC` como `ModConfig.Type.COMMON` (`config/auromoria_naruto-common.toml`).
   - Registra `ModEntities.REGISTER` (`DeferredRegister<EntityType<?>>`) no `ModEventBus`.
   - Registra o listener `commonSetup` no `ModEventBus`.
   - Registra `ClientSetup::init` **somente** quando `Dist.CLIENT` via `DistExecutor.safeRunWhenOn(Dist.CLIENT, ...)`.
2. No `FMLCommonSetupEvent` (`commonSetup`):
   - Registra a capability do jogador (`NinjaDataCapability.register()`).
   - Registra a capability elemental de NPCs (`NpcElementCapability.register()`).
   - Registra o canal de rede (`ModNetwork.register()`).
   - Enfileira `NinjaStatApplier::unlockVanillaAttributeCaps` para expandir os limites máximos de `Attributes.MAX_HEALTH` e `Attributes.ATTACK_DAMAGE` no Minecraft de `1024`/`2048` para `1.000.000.000`.
3. No `FMLClientSetupEvent` (`ClientSetup.onClientSetup`):
   - Registra atalhos de teclado (`KeyBindings.register()`).
   - Registra o renderizador de projéteis (`JutsuProjectileRenderer`).
   - Registra `ClientEvents` e `ChakraHudOverlay` no `MinecraftForge.EVENT_BUS`.
   - Se `CustomNpcCompat.isLoaded()` for `true`, registra `CustomNpcGuiHook` no `MinecraftForge.EVENT_BUS`.

### 1.2 Modelo de Dados e Persistência (Forge Capabilities)
- **Dados do Jogador (`INinjaData` / `NinjaData` / `NinjaDataCapability`):**
  - Anexado a todo `PlayerEntity` via `AttachCapabilitiesEvent<Entity>` sob a chave `auromoria_naruto:ninja_data`.
  - Persistido em NBT no mundo (`TpPoints`, `Clan`, `HasChosenClan`, `StarterTpGranted`, `Stats`, `CurrentChakra`, `UnlockedSkills`, `SelectedSkill`, `UnlockedPassives`, `ElementalResistances`, `ElementalDamageBonus`).
  - Estado transiente em memória (não salvo em NBT, resetado ao logar/morrer): `chargingChakra`, `sharinganActive`, `byakuganActive`, `rasenganExpireTick`, `skillCooldowns`.
  - Copiado entre mortes/troca de dimensão em `PlayerEvent.Clone` (respeitando `NarutoConfig.KEEP_PROGRESS_ON_DEATH`).
- **Dados Elementais de Custom NPCs (`INpcElementData` / `NpcElementData` / `NpcElementCapability`):**
  - Anexado a entidades reconhecidas por `CustomNpcCompat.isCustomNpc(entity)` (i.e., `EntityNPCInterface`) sob a chave `auromoria_naruto:npc_element_data`.
  - Persistido em NBT na própria entidade (`DamageElement`, `DamageBonusPercent`, `ResistancesPercent`).

### 1.3 Rede (`ModNetwork` — `SimpleChannel` `auromoria_naruto:main`, protocolo `"1"`)
Toda lógica de gasto de TP, desbloqueio de árvores, seleção de clã, uso de jutsus e cálculo de dano é **autoritativa no servidor**:

| Pacote | Direção | Função |
| :--- | :--- | :--- |
| `SyncNinjaDataPacket` | Servidor → Cliente | Envia o NBT completo de `INinjaData` + fórmula de custo de status (`costBase`, `costInterval`, `costIncrease`) + teto de resistência elemental do player (`playerMaxElemRes`). |
| `SyncChakraPacket` | Servidor → Cliente | Envia apenas `currentChakra` (`float`) e `charging` (`boolean`) para atualização leve do HUD. |
| `SyncSkillStatePacket` | Servidor → Cliente | Envia `sharinganActive`, `byakuganActive`, `rasenganExpireTick` e mapa de cooldowns ativos. |
| `UpgradeStatPacket` | Cliente → Servidor | Solicita upgrade de `1..100` pontos em um `NinjaStat`. Servidor valida TP e aplica atributos. |
| `SetChargingChakraPacket` | Cliente → Servidor | Liga/desliga o estado de carregar chakra (`C`), aplicando modificador de lentidão e sincronizando. |
| `UnlockPassivePacket` | Cliente → Servidor | Solicita compra de um nó da `PassiveTree` validando TP, pai, clã e status no servidor. |
| `UnlockSkillPacket` | Cliente → Servidor | Solicita compra de um nó da `SkillTree` validando TP, pai, clã e status no servidor. |
| `SelectSkillPacket` | Cliente → Servidor | Seleciona skill específica ou cicla `+1` / `-1` entre skills selecionáveis desbloqueadas. |
| `CastSkillPacket` | Cliente → Servidor | Dispara `SkillExecutor.tryCastSelected(player)` (tecla `V`). |
| `ChooseClanPacket` | Cliente → Servidor | Define o `ClanType` inicial se `hasChosenClan == false`. |
| `RequestNpcElementDataPacket` | Cliente → Servidor | Admin (`hasPermissions(2)`) solicita os dados elementais de um NPC pelo `entityId`. |
| `SyncNpcElementDataPacket` | Servidor → Cliente | Devolve ao admin o NBT de `NpcElementCapability` para preencher `NpcNarutoConfigScreen`. |
| `SaveNpcElementDataPacket` | Cliente → Servidor | Admin (`hasPermissions(2)`) salva alterações elementais na `NpcElementCapability` do NPC. |

### 1.4 Isolamento de Cliente e Compatibilidade
- Nenhuma classe em `core/`, `entity/`, `event/`, `network/`, `command/`, `config/` ou `compat/` importa classes de `net.minecraft.client.*` (as referências nos pacotes `PLAY_TO_CLIENT` ficam dentro de lambdas `DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...)`).
- A integração com `noppes.npcs.*` fica encapsulada em `CustomNpcCompat` (comum) e `com.auromoria.naruto.client.compat.*` (cliente).

---

## 2. Localização e Função dos Principais Arquivos

### Raiz, Build e Testes
- `build.gradle` — Configuração do Gradle/ForgeGradle (`Forge 1.16.5-36.2.39`, mappings `official`, Java 8, `flatDir` em `libs/`, `mavenCentral()`, JUnit 5 `5.9.3`, propriedades de remap de Mixins nos `runs`).
- `gradle.properties` / `settings.gradle` / `gradle/wrapper/gradle-wrapper.properties` — Wrapper Gradle `7.4.2` e memória `-Xmx3G`.
- `PROJECT_CONTEXT.md` — Diário resumido do desenvolvimento do projeto.
- `scripts/simulate_balance.py` — Simulador Python off-line de builds (rajada vs sustentado, TTK/TTD) e duelos PvP 1v1 Clã × Clã.
- `src/test/java/com/auromoria/naruto/core/NinjaFormulasTest.java` — Suíte JUnit 5 (11 testes) validando fórmulas puras (`NinjaFormulas`), `NinjaData`, compatibilidade NBT legado de NPCs e `BuildSimulator`.
- `src/main/resources/META-INF/mods.toml` — Metadados do mod `auromoria_naruto` e dependência opcional `customnpcs` (`ordering="AFTER"`).
- `src/main/resources/assets/auromoria_naruto/lang/pt_br.json` e `en_us.json` — Nomes das keybinds.

### Núcleo Comum (`src/main/java/com/auromoria/naruto/`)
- `AuromoriaNarutoMod.java` — Classe `@Mod` principal; registra config, entidades, capabilities, rede, desbloqueio de caps vanilla e `ClientSetup`.
- `config/NarutoConfig.java` — Especificação `ForgeConfigSpec` (`COMMON`) com flags de TP por abate, fórmula global de custo de status, `startingTp`, `keepProgressOnDeath`, `allowJutsuPvp` e `playerMaxElementalResistance`.
- `core/ClanType.java` — Enum dos 5 clãs (`SEM_CLA`, `UCHIHA`, `HYUGA`, `UZUMAKI`, `SENJU`), bônus de atributos e multiplicador de TP.
- `core/NinjaStat.java` — Enum dos 5 atributos (`VITALIDADE`, `TAIJUTSU`, `AGILIDADE`, `ESPIRITO`, `NINJUTSU`).
- `core/NinjaFormulas.java` — Métodos estáticos puros (sem dependência de Minecraft/Forge) com todas as fórmulas de custo de TP, reembolso, atributos, chakra, dano, esquiva, redução e cálculo elemental.
- `core/BuildSimulator.java` — Simulador puro de builds (`simulate(...)`, comparação Punho vs Espada e DPS rajada vs sustentado com carga `[C]`) usado por `/naruto debug build` e testes.
- `core/NinjaElement.java` — Enum dos 6 tipos de combate (`FISICO`, `KATON`, `SUITON`, `FUTON`, `DOTON`, `RAITON`) além de `NENHUM` (sentinela apenas para ambiente/mobs sem elemento).
- `core/ElementalDamageSource.java` — `IndirectEntityDamageSource` que carrega um `NinjaElement`.
- `core/INinjaData.java` / `core/NinjaData.java` / `core/NinjaDataCapability.java` — Interface, implementação NBT e registro da capability dos jogadores.
- `core/NinjaStatApplier.java` — Aplica `AttributeModifier`s transientes no jogador (`MAX_HEALTH`, `ATTACK_DAMAGE`, `MOVEMENT_SPEED`, `ATTACK_SPEED`, slow ao carregar chakra) e expande o teto de `RangedAttribute.maxValue` (`field_111118_b`) via `ObfuscationReflectionHelper`.
- `core/passive/PassiveNode.java` / `core/passive/PassiveRegistry.java` — Estrutura e catálogo estático de todas as passivas (12 universais + 4 de clã).
- `core/skill/SkillNode.java` / `core/skill/SkillRegistry.java` — Estrutura e catálogo estático de todas as skills (8 universais + 4 de clã).
- `core/skill/SkillExecutor.java` — Lógica server-side de execução, consumo de chakra, cooldown e efeitos de todas as skills ativas e modos ativáveis (`Sharingan`, `Byakugan`).
- `core/npc/INpcElementData.java` / `core/npc/NpcElementData.java` / `core/npc/NpcElementCapability.java` — Interface, implementação NBT e capability elemental dos Custom NPCs.
- `entity/ModEntities.java` / `entity/JutsuProjectileEntity.java` — Registro e comportamento dos projéteis `jutsu_projectile` (`KIND_FIREBALL`, `KIND_PHOENIX`, `KIND_WATER_BALL`).
- `event/NinjaEvents.java` — Event subscriber Forge: attach/clone de capabilities, login/logout/respawn, tick do jogador (chakra, manutenção de modos, controle de chakra, regeneração celular), `LivingHurtEvent` (melee, Byakugan, Rasengan, esquiva, redução de dano, cálculo elemental), `LivingDamageEvent` (log de dano para Admin) e `LivingDeathEvent` (TP por abate quando habilitado).
- `command/NarutoCommands.java` — Árvore completa de comandos `/naruto`.
- `compat/CustomNpcCompat.java` — Verifica se `customnpcs` está carregado e se uma entidade é instância de `EntityNPCInterface`.
- `network/*` — `ModNetwork` e os 13 pacotes descritos na Seção 1.3.

### Lado Cliente (`src/main/java/com/auromoria/naruto/client/`)
- `ClientSetup.java` — Registra keybinds, renderer de projéteis, eventos de cliente, HUD e hook da GUI do Custom NPCs.
- `ClientNinjaData.java` — Cache local no cliente do `INinjaData` e da fórmula de custo sincronizada pelo servidor.
- `KeyBindings.java` — Keybinds `K` (menu), `C` (carregar chakra), `R` (próximo jutsu), `Z` (jutsu anterior), `V` (usar jutsu).
- `ClientEvents.java` — Processa atalhos, envio de estado de carregamento de chakra e movimento físico suave client-side de `andar_agua` e `andar_parede`.
- `gui/ChakraHudOverlay.java` — Cancela corações vanilla (`ElementType.HEALTH`) e desenha o painel no topo direito (Clã, TP, Barra de Vida, Barra de Chakra, controles e Jutsu selecionado).
- `gui/NinjaMenuScreen.java` — Menu principal (`K`) com abas `Status`, `Skill Tree`, `Passive Tree`, tooltips e botão de Clãs.
- `gui/ClanSelectionScreen.java` — Tela de escolha única de Clã (ou visualização pós-escolha).
- `compat/CustomNpcGuiHook.java` / `compat/NpcElementClientCache.java` / `compat/NpcNarutoConfigScreen.java` — Injeta o botão `"Auromoria: Elementos"` em `GuiNPCInterface2` e abre o editor elemental do NPC.
- `render/JutsuProjectileRenderer.java` — Renderer vazio (usa partículas geradas no `tick()` do projétil).
