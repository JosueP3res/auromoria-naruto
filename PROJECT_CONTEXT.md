# Auromoria Naruto — Contexto do Projeto

> Leia este arquivo no início de qualquer nova conversa para retomar o desenvolvimento com todo o contexto técnico e decisões já tomadas.

## 1. Identidade do Mod
- **Nome de exibição:** `Auromoria Naruto` (nome solicitado: `auromoria_Naruto`)
- **Mod ID:** `auromoria_naruto` *(minúsculas obrigatórias pelo Forge 1.16.5)*
- **Pacote Java base:** `com.auromoria.naruto`
- **Versão atual:** `0.1.0-1.16.5`

## 2. Ambiente e Versões Alvo
- **Minecraft:** `1.16.5`
- **Forge:** `1.16.5-36.2.39` *(compatível com servidores `36.2.39` e `36.2.42`)*
- **Servidor Híbrido Alvo:** `Arclight 1.16.5` (`1.0.25-7cf92be3`, baseado no Forge `36.2.39`)
- **Custom NPCs:** `libs/CustomNPCs-1.16.5-naruto.jar` (`modId = "customnpcs"`, API `noppes.npcs.api.*` vinculada via `flatDir` + `fg.deobf('customnpcs:CustomNPCs:1.16.5-naruto')` no `build.gradle`; dependência opcional em `mods.toml` com `ordering="AFTER"`).
- **ToroHealth:** `libs/torohealth-1.16.4-forge-4.jar` (`modId = "torohealth"`, client-side, carregado via `runtimeOnly fg.deobf('torocraft:torohealth:1.16.4-forge-4')` no `build.gradle` para testes em dev).
- **Mappings:** Mojang Official (`official`, `1.16.5`)
- **Gradle / ForgeGradle:** Gradle `7.4.2` + ForgeGradle `5.1.+`
- **Java:** JDK 8 (`C:\Program Files\Java\jdk-1.8`) para toolchain de compilação e execução do cliente/servidor `1.16.5`.

## 3. Diretrizes de Compatibilidade (Arclight + Custom NPCs)
1. **Separação estrita Cliente / Servidor:** Código exclusivo de cliente (telas, HUD, keybinds, renderizadores) deve ficar em `com.auromoria.naruto.client` e só ser acionado via `DistExecutor` / `Dist.CLIENT`. Nunca importar classes de cliente no código comum/servidor (evita `ClassNotFoundException` no Arclight).
2. **Eventos padrão do Forge e Thread Principal:** Dano, projéteis, explosões, alterações de blocos e interações devem usar eventos e APIs padrão do Forge na main thread para que plugins Bukkit/Spigot no Arclight funcionem corretamente. Jutsus só aplicam efeitos secundários se `target.hurt(...)` retornar `true` (respeitando zonas protegidas/PvP no Arclight).
3. **Custom NPCs:**
   - Acesso à API do Custom NPCs deve ficar isolado em `com.auromoria.naruto.compat.CustomNpcCompat` checando `ModList.get().isLoaded("customnpcs")`.
   - Eventos de combate/jutsus nunca devem assumir que todo `LivingEntity` é `ServerPlayerEntity`.
4. **Limite de Atributos e Configuração do Servidor:**
   - `NinjaStatApplier#unlockVanillaAttributeCaps` expande `RangedAttribute.maxValue` (`field_111118_b`) de `MAX_HEALTH` e `ATTACK_DAMAGE` para `1.000.000.000`. No servidor Arclight, aumentar também `settings.attribute.maxHealth.max` e `attackDamage.max` no `spigot.yml`.
   - `NarutoConfig` (`config/auromoria_naruto-common.toml`) desativa por padrão o ganho automático de TP ao matar NPCs (`grantTpOnNpcKill = false`), mobs (`grantTpOnMobKill = false`) e jogadores (`grantTpOnPlayerKill = false`) — TP vem via comandos de missões/treino/troca de moedas (`/naruto tp add|reward`), mantendo `maxTpPerKill`, `startingTp`, `keepProgressOnDeath`, `allowJutsuPvp` e a fórmula de custo de status (`statCostBase`, `statCostStepInterval`, `statCostStepIncrease`) configuráveis.

## 4. Design RPG Definido (Fiel ao Universo Naruto)
- **Progressão com TP Points (Training Points):**
  - NPCs **não** concedem TP ao morrer; o jogador obtém TP por **comandos** (missões do Custom NPCs, treinos e trocas usando moedas dropadas pelos NPCs via `/naruto tp add <player> <qtd>` ou `/naruto tp reward <player> <qtd>` que aplica o bônus do clã `Ninja Comum`).
  - **Custo escalonado global dos Status:** Upando qualquer atributo, o total base investido (`getTotalAllocatedStats`) sobe e aumenta o custo de TP do próximo ponto para todos os atributos (`custo = base + (totalPontos / intervalo) * aumento`, padrão `2 + (total / 2) * 1`, sincronizado do servidor para o cliente via `SyncNinjaDataPacket`). `/naruto stats reset` reembolsa exatamente a soma gasta.
  - TP é gasto para evoluir os **5 Status**, desbloquear nós na **Passive Tree** e desbloquear técnicas na **Skill Tree**.
- **Os 5 Status (`NinjaStat`):**
  1. `VITALIDADE` (`VIT`): +2.0 Vida Máxima por ponto (vigor físico estilo Uzumaki/Senju).
  2. `TAIJUTSU` (`TAI`): +0.5 Dano corpo a corpo por ponto via `Attributes.ATTACK_DAMAGE` (`ADDITION`, soma com armas corpo a corpo).
  3. `AGILIDADE` (`AGI`): +0.2% Velocidade de movimento (cap +150%) e +0.02 Velocidade de ataque (cap +4.0) por ponto.
  4. `ESPIRITO` (`ESP`): +15 Chakra Máximo por ponto (base 100 + `ESP * 15`), além de aumentar regeneração e carga de chakra.
  5. `NINJUTSU` (`NIN`): +2.5% Poder de Jutsu por ponto.
- **Clãs (`ClanType` + `ClanSelectionScreen`):**
  - `SEM_CLA` ("Ninja Comum"): +20% de ganho de TP.
  - `UCHIHA`: +2 TAI, +3 AGI, +2 ESP, +5 NIN.
  - `HYUGA`: +1 VIT, +4 TAI, +2 AGI, +5 ESP.
  - `UZUMAKI`: +6 VIT, +1 TAI, +5 ESP.
  - `SENJU`: +4 VIT, +2 TAI, +1 AGI, +2 ESP, +3 NIN.
  - Escolha única via botão **"Escolher Clã"** no menu `K` (`hasChosenClan`), resetável via `/naruto clan reset <player>`.
- **Sistema Elemental (`NinjaElement`, `NpcElementCapability` e `NinjaData`):**
  - 5 elementos: `KATON` (Fogo), `SUITON` (Água), `FUTON` (Vento), `DOTON` (Terra), `RAITON` (Relâmpago), além de `NENHUM` (padrão). Sem roda de vantagem por enquanto.
  - **Custom NPCs:** Capability `NpcElementCapability` (`auromoria_naruto:npc_element_data`) salva no NBT do NPC (persiste no Mob Cloner, restart e respawn) com **Tipo de Dano Elemental**, **Bônus de Dano por Elemento (%)** (`-100%` a `+1000%`) e **Resistência Elemental (%)** (`-100%` fraqueza a `+100%` imunidade).
  - **Menu na tela do Custom NPC:** `CustomNpcGuiHook` injeta o botão **"Auromoria: Elementos"** em `GuiNPCInterface2` (enxada do Custom NPCs), abrindo `NpcNarutoConfigScreen` (requer Admin `hasPermissions(2)` para consultar/salvar via `RequestNpcElementDataPacket` / `SyncNpcElementDataPacket` / `SaveNpcElementDataPacket`).
  - **Players:** `INinjaData` possui base pronta de `getElementalResistancePercent(element)` e `getElementalDamageBonusPercent(element)` para futuras passivas, itens e armaduras; projéteis de `Katon` e `Suiton` usam `ElementalDamageSource` e aplicam bônus/resistências automaticamente no `LivingHurtEvent`.
- **Visibilidade Exclusiva de Clã nas Árvores:**
  - Tanto na **Skill Tree** quanto na **Passive Tree**, nós exclusivos de um clã (`requiredClan != null`) ficam visíveis **apenas** para membros daquele clã.
- **Passive Tree (`PassiveRegistry` — 22 universais + 24 exclusivas de clã):**
  - Universais: `moldagem_basica`, `controle_refinado`, `concentracao_shinobi`, `reserva_profunda`, `retorno_chakra`, `veu_chakra_elemental`, `mente_calma`, `respiracao_controlada`, `passo_silencioso`, `reflexo_anbu`, `contra_golpe`, `corpo_calejado`, `pele_de_pedra`, `regeneracao_celular`, `instinto_sobrevivencia`, `forca_explosiva`, `pressao_constante`, `golpe_decisivo`, `selo_rapido`, `maestria_elemental`, `foco_elemental`, `fluxo_chakra_arma`.
  - Exclusivas de Clã: `uchiha_olho_perspicaz`, `uchiha_olhos_leem`, `uchiha_chakra_fogo`, `uchiha_afinidade_fogo_raio`, `uchiha_eficiencia_sharingan`, `uchiha_sangue_desperto`, `hyuga_fluxo_tenketsu`, `hyuga_precisao_cirurgica`, `hyuga_postura_gentil`, `hyuga_chakra_refinado`, `hyuga_avanco_gentil`, `hyuga_marca_tenketsu`, `uzumaki_lacos_vitais`, `uzumaki_chakra_denso`, `uzumaki_selos_aprimorados`, `uzumaki_vontade_inabalavel`, `uzumaki_longa_jornada`, `uzumaki_mestre_selos`, `senju_heranca_ashura`, `senju_fibra_madeira`, `senju_seiva_vital`, `senju_raizes_profundas`, `senju_harmonia_natural`, `senju_mente_serena`.
- **Skill Tree (`SkillRegistry` — 18 universais + 24 exclusivas de clã):**
  - Controle de Chakra: `andar_agua`, `andar_parede`.
  - Universais/Elementais/Taijutsu: `kawarimi`, `shunshin`, `kai`, `katon_bola_fogo`, `katon_flor_fenix`, `suiton_bala_agua`, `suiton_dragao_agua`, `futon_lamina_vento`, `futon_grande_avanco`, `doton_armadura_pedra`, `doton_tremor`, `raiton_descarga_estatica`, `raiton_lanca_relampago`, `taijutsu_shuriken`, `taijutsu_furacao`, `rasengan`.
  - Exclusivas de Clã: `uchiha_sharingan`, `uchiha_sharingan_2`, `uchiha_genjutsu_ilusao`, `uchiha_espelho_chakra`, `katon_dragao_fogo`, `uchiha_chidori`, `hyuga_byakugan`, `hyuga_palma_selamento`, `hyuga_64_palmas`, `hyuga_kaiten`, `hyuga_palma_vacuo`, `hyuga_visao_total`, `uzumaki_correntes`, `uzumaki_selo_contencao`, `uzumaki_ancoragem`, `uzumaki_selo_absorcao`, `uzumaki_rasengan_gigante`, `uzumaki_folego`, `senju_vitalidade_floresta`, `senju_mokuton_raizes`, `senju_mokuton_escudo`, `senju_mokuton_lanca`, `senju_mokuton_floresta`, `senju_modo_ashura`.
- **Controles:**
  - `K` — Menu Ninja (`Status`, `Skill Tree`, `Passive Tree`, `Escolher/Ver Clãs`)
  - `C` — Carregar Chakra (partículas azuis + desaceleração tática)
  - `R` — Próximo Jutsu (`Shift + R` volta ao anterior)
  - `Z` — Jutsu Anterior
  - `V` — Usar Jutsu Selecionado
  - `G` — Ativar / Desativar Dōjutsu (`Sharingan` / `Byakugan`, contínuo, nunca desativa automaticamente)

## 5. Estrutura Atual do Projeto
- `build.gradle` — Forge `1.16.5-36.2.39`, `official` mappings, `flatDir` em `libs/` com `fg.deobf('customnpcs:CustomNPCs:1.16.5-naruto')` e `torohealth`, e `mixin.env.remapRefMap=true` nos `runs`.
- `src/main/resources/META-INF/mods.toml` e `src/main/resources/assets/auromoria_naruto/lang/` (`pt_br.json`, `en_us.json`).
- `config/NarutoConfig.java` — Configuração `ForgeConfigSpec` (`COMMON`) para TP, PvP de jutsus e morte.
- `core/`: `ClanType`, `NinjaStat`, `NinjaFormulas`, `BuildSimulator`, `NinjaElement`, `ElementalDamageSource`, `INinjaData`, `NinjaData`, `NinjaDataCapability`, `NinjaStatApplier`, `npc/*`, `passive/*`, `skill/*`.
- `entity/`: `ModEntities`, `JutsuProjectileEntity`.
- `network/`: `ModNetwork`, `SyncNinjaDataPacket`, `SyncChakraPacket`, `SyncSkillStatePacket`, `UpgradeStatPacket`, `SetChargingChakraPacket`, `UnlockPassivePacket`, `UnlockSkillPacket`, `SelectSkillPacket`, `CastSkillPacket`, `ChooseClanPacket`.
- `compat/`: `CustomNpcCompat`.
- `event/`: `NinjaEvents` (inclui feedback de dano recebido no chat exclusivo para Admins `hasPermissions(2)`).
- `command/`: `NarutoCommands` (Player: `/naruto help`, `/naruto status`; Admin: `status <player>`, `reset <player>` wipe total, `refundall <player>`, `tp add|reward|remove|set`, `clan set|reset`, `stats set|reset|refund`, `skill unlock|reset|refund`, `passive unlock|reset|refund`, `element set|get`, `debug build`, `chakra fill`).
- `client/`: `ClientNinjaData`, `KeyBindings`, `ClientEvents` (inclui movimento suave client-side de andar na água e escalar paredes), `ClientSetup`, `render/JutsuProjectileRenderer`, `gui/ChakraHudOverlay` (cancela corações vanilla `ElementType.HEALTH` e exibe Vida + Chakra + Clã + TP + Jutsu no topo direito), `gui/ClanSelectionScreen`, `gui/NinjaMenuScreen`.

## 6. Estado Atual e Próximas Etapas
- [x] **Fase 1:** Base RPG (`NinjaData`, Rede, Atributos, CustomNPCs compat + TP, Comandos `/naruto`, Menu inicial com Tooltips).
- [x] **Fase 2:** HUD de Chakra, Carregar Chakra (`C`) com partículas e regeneração passiva, e **Passive Tree** interativa.
- [x] **Fase 3:** HUD no topo direito, **Seleção de Clãs**, **Skill Tree** interativa (12 técnicas) e teclas `R`/`V`.
- [x] **Ajustes Pré-Servidor:** Barra de Vida no HUD do jogador, tecla `Z` / `Shift+R` para voltar Jutsu, passivas exclusivas de clã e filtro de visibilidade por clã em ambas as árvores, `NarutoConfig` com teto de TP por abate e proteção de safezones Arclight (`target.hurt` check).
- [ ] **Fase 4:** Design/arte final das telas e HUD + itens/armas/roupas ninja (Kunai, Shuriken, Bandanas) + expansão de elementos (Raiton/Doton/Futon) e testes no servidor Arclight.

## 7. Registro de Mudanças
- **2026-12-05 (Setup):** Estrutura inicial criada para Forge `1.16.5-36.2.39`, wrapper atualizado para Gradle `7.4.2`, criado `PROJECT_CONTEXT.md` e pasta `libs/`.
- **2026-12-05 (Fase 1):** Vinculado `CustomNPCs-1.16.5-naruto.jar`, implementados `NinjaData` Capability, `ModNetwork`, `NinjaStatApplier`, `CustomNpcCompat`, `NinjaEvents`, `NarutoCommands` e `NinjaMenuScreen` (tecla `K`) com tooltips detalhados.
- **2026-12-05 (ToroHealth + Limite de Vida):** Integrado `torohealth-1.16.4-forge-4.jar` em `runtimeOnly` e adicionado `NinjaStatApplier#unlockVanillaAttributeCaps` para liberar Vida/Dano até `1.000.000.000`.
- **2026-12-05 (Fase 2):** Implementados `PassiveNode`/`PassiveRegistry`, carregamento de chakra (`C`), `ChakraHudOverlay` e aba `Passive Tree` interativa.
- **2026-12-05 (Fase 3):** Movido `ChakraHudOverlay` para o topo direito; implementados `ClanSelectionScreen`, `SkillNode`/`SkillRegistry`/`SkillExecutor`, `JutsuProjectileEntity`/`JutsuProjectileRenderer`, andar na água/paredes, jutsus ativos/modos de clã, teclas `R`/`V` e aba `Skill Tree` interativa.
- **2026-12-05 (Pré-Servidor + Polimento):** Adicionada Barra de Vida no `ChakraHudOverlay`, botão `Z`/`Shift+R` para jutsu anterior, 4 passivas exclusivas de clã, filtro nas duas árvores para exibir apenas exclusivas do clã do jogador, `NarutoConfig` (`auromoria_naruto-common.toml`) e checagem de `target.hurt` para respeitar proteções do Arclight.
- **2026-12-05 (Economia TP por Missão/Treino):** Desativado ganho automático de TP ao matar NPCs/mobs por padrão (`grantTpOnNpcKill = false` em `NarutoConfig`), e adicionados `/naruto tp reward` (aplica bônus de clã) e `/naruto tp remove` para quests e sistemas de moedas do Custom NPCs.
- **2026-12-05 (Custo Escalonado Global dos Status):** Implementada fórmula global `base + (totalPontos / intervalo) * aumento` em `NinjaStat`/`NinjaData`/`NarutoConfig` (sobe ao upar qualquer atributo, reembolso exato no `reset` e sincronização servidor → cliente via `SyncNinjaDataPacket`).
- **2026-12-05 (Resets, Permissões, Corações & Log de Dano Admin):** Separados comandos de Player (`help`, `status`) vs Admin (`reset` wipe total sem devolução vs `refundall` / `stats|skill|passive refund` devolvendo TP); removidos os corações vanilla (`ElementType.HEALTH`) e adicionado aviso de dano recebido no chat apenas para Admins (`hasPermissions(2)`).
- **2026-12-05 (Menu Elemental CustomNPC + Resistência Elemental):** Adicionados `NinjaElement`, `ElementalDamageSource`, `NpcElementCapability`, pacotes de sync/save do NPC, cálculos de bônus de dano (%) e resistência (%) no `LivingHurtEvent`, botão **"Auromoria: Elementos"** dentro da GUI do Custom NPCs (`CustomNpcGuiHook`) e tela `NpcNarutoConfigScreen`.
- **2026-12-05 (Documentação IA):** Criada pasta `DOCUMENTACAO_IA/` com 6 documentos técnicos para outro agente de IA.
- **2026-12-05 (Auditoria Fase 1 — Correções de Bugs):** Validação estrita de IDs em `/naruto skill|passive unlock` e `NinjaData`; reembolso e limpeza de nós de clã incompatíveis + limpeza de `selectedSkill` em `/naruto clan set|reset`; adicionado tipo `FISICO` (cobrindo melee, Rasengan, Furacão e Correntes, mantendo ambiente fora) e campo correspondente na tela do Custom NPCs; comando `/naruto element set|get`, teto configurável de resistência para players (`playerMaxElementalResistance = 75%`) e ganchos para passivas/itens; extraído `NinjaFormulas.java` e criada suíte JUnit 5 em `src/test` (`9/9` testes passando).
- **2026-12-05 (Auditoria Fase 3A + Balanceamento Unificado Implementado no Mod):** Implementadas todas as constantes configuráveis da Etapa 3A + balanceamento completo de Clãs e `Sem Clã` em `NarutoConfig.java`, `ClanType.java`, `NinjaFormulas.java`, `NinjaData.java`, `NinjaStatApplier.java`, `PassiveRegistry.java`, `SkillRegistry.java`, `SkillExecutor.java`, `NinjaEvents.java`, `BuildSimulator.java`, `NinjaMenuScreen.java` e `AllocateFreeBonusPacket`:
  - `Sem Clã` recebe o mesmo pool escalonado de pontos bônus (`4 + 4% * baseTotal`) em alocação livre no `[K]` (`Modo: Bônus`), desconto de `-20% TP` em nós universais (reembolso exato 1:1 sem exploit via `PaidSkillTp`/`PaidPassiveTp`) e `+25% TP` em missões/abates.
  - `Uchiha` com `Sharingan` em janela finita (`10s / 20s CD`, `+12%` NIN multiplicativo, `+6%` esquiva, `+12%` vel., sem penalidade de custo); `Hyuga` com `Byakugan` de Punho Gentil interno (`0.46% maxHP`, teto `25.0` vs Chefes), dreno `% CK` e **Selamento de Tenketsu** (`4` golpes -> `1.4s` selo + `13s` imunidade); `Uzumaki` com `Correntes` (`8.5` blocos, puxão + `-24% NIN` supressão) e `Linhagem +7.5% HP`; `Senju` com `Vitalidade` (custo escalonado, cura `% maxHP`, Regen/Res I proporcionais) e `Herança +4% HP / +7.0 Def X`; `Flor da Fênix` (`2.15 b/t`) como projétil rápido anti-esquiva.
  - Compilação (`gradle test build` com JDK 8) e suíte JUnit 5 (`17/17` testes em `NinjaFormulasTest`) aprovadas com `BUILD SUCCESSFUL`.
- **2026-12-06 (10 Novas Skills Universais — 5 Elementos, Mobilidade, Defesa e Shuriken):** Adicionadas `futon_lamina_vento`, `futon_grande_avanco`, `doton_armadura_pedra`, `doton_tremor`, `raiton_descarga_estatica`, `raiton_lanca_relampago`, `shunshin`, `suiton_dragao_agua`, `kai` e `taijutsu_shuriken` em `NarutoConfig`, `NinjaFormulas`, `SkillRegistry`, `SkillExecutor`, `JutsuProjectileEntity`, `NinjaData`/`INinjaData`, `NinjaStatApplier`, `NinjaEvents`, `SyncSkillStatePacket`, `ClientNinjaData`, `ChakraHudOverlay`, `BuildSimulator` e `NinjaFormulasTest`, com partículas e efeitos sonoros próprios e compatibilidade total com `NarutoConfig`/NBT/Arclight.
- **2026-12-06 (10 Novas Passivas Universais):** Adicionadas `pele_de_pedra`, `veu_chakra_elemental`, `foco_elemental`, `retorno_chakra`, `instinto_sobrevivencia`, `contra_golpe`, `golpe_decisivo`, `pressao_constante`, `mente_calma` e `respiracao_controlada` em `NarutoConfig`, `NinjaFormulas`, `PassiveRegistry`, `INinjaData`/`NinjaData`, `NinjaEvents`, `JutsuProjectileEntity`, `SkillExecutor`, `BuildSimulator` e `NinjaFormulasTest` (`18/18` testes JUnit 5 aprovados).
- **2026-12-06 (Kit Completo Uchiha — 5 Skills + 5 Passivas):** Adicionadas skills `uchiha_sharingan_2`, `uchiha_genjutsu_ilusao`, `katon_dragao_fogo`, `uchiha_espelho_chakra` e `uchiha_chidori` + passivas `uchiha_olhos_leem`, `uchiha_chakra_fogo`, `uchiha_afinidade_fogo_raio`, `uchiha_eficiencia_sharingan` e `uchiha_sangue_desperto`, todas configuráveis em `NarutoConfig` e testadas em `NinjaFormulasTest` (`19/19`).
- **2026-12-06 (Kit Completo Hyuga — 5 Skills + 5 Passivas):** Adicionadas skills `hyuga_palma_selamento`, `hyuga_64_palmas`, `hyuga_kaiten`, `hyuga_palma_vacuo` e `hyuga_visao_total` + passivas `hyuga_precisao_cirurgica`, `hyuga_postura_gentil`, `hyuga_chakra_refinado`, `hyuga_avanco_gentil` e `hyuga_marca_tenketsu`, com controle total via `NarutoConfig` e testes em `NinjaFormulasTest` (`20/20`).
- **2026-12-06 (Kit Completo Uzumaki — 5 Skills + 5 Passivas):** Adicionadas skills `uzumaki_selo_contencao`, `uzumaki_ancoragem`, `uzumaki_selo_absorcao`, `uzumaki_rasengan_gigante` e `uzumaki_folego` + passivas `uzumaki_chakra_denso`, `uzumaki_selos_aprimorados`, `uzumaki_vontade_inabalavel`, `uzumaki_longa_jornada` e `uzumaki_mestre_selos`, com `KNOCKBACK_RESISTANCE` / empurrão escalado, ancoragem periódica, controle de combate (`Longa Jornada`) e suíte `NinjaFormulasTest` (`21/21`).
- **2026-12-06 (Tecla `[G]` para Dōjutsus Contínuos):** Adicionada tecla dedicada `G` (`KeyBindings.TOGGLE_DOJUTSU` + `ToggleDojutsuPacket`) para alternar `Sharingan` e `Byakugan`, removidos da rotação `[Z/R]`/`[V]`; removidas todas as desativações automáticas (temporizador, chakra esgotado, Tenketsu seal, relog/morte) com persistência opcional no NBT (`SharinganActive`/`ByakuganActive`), HUD/Menu atualizados e suíte `NinjaFormulasTest` (`22/22`).
- **2026-12-06 (Kit Completo Senju + Tetos de Balanceamento — 5 Skills + 5 Passivas):** Adicionadas skills `senju_mokuton_raizes`, `senju_mokuton_escudo`, `senju_mokuton_lanca`, `senju_mokuton_floresta` e `senju_modo_ashura` + passivas `senju_fibra_madeira`, `senju_seiva_vital`, `senju_raizes_profundas`, `senju_harmonia_natural` e `senju_mente_serena`; aplicados tetos configuráveis em `NarutoConfig` (teto somado `50%` na redução de debuffs entre `Mente Calma`/`Mente Serena`, teto `40%` na redução combinada de buffs defensivos, teto `45 HP` no Escudo de Madeira, tetos de cura/s e expansão de área) e suíte `NinjaFormulasTest` (`23/23`).
