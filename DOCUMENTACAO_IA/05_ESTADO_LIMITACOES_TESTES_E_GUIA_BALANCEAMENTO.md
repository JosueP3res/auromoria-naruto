# 7. Estado dos Sistemas, 8. Limitações, 9. Testes e 10. Guia de Balanceamento

---

## 7. Sistemas Já Implementados vs. Sistemas Incompletos / Não Implementados

### Já Implementados e Funcionais
- **Progressão RPG:** 5 Status (`VIT`, `TAI`, `AGI`, `ESP`, `NIN`) com modificadores reais de atributos, fórmula global escalonada de TP configurável (`NarutoConfig`) e sincronização automática da fórmula do servidor para o cliente.
- **Clãs & Sem Clã:** 5 opções (`SEM_CLA`, `UCHIHA`, `HYUGA`, `UZUMAKI`, `SENJU`) com pool de bônus escalonado (`4 + 4% * totalBase`), sendo o pool do `Sem Clã` alocável livremente em `[K]`, além de `-20% TP` na árvore universal e `+25% TP` em missões/abates.
- **Skill Tree & Combate Unificado:** `Sharingan` e `Byakugan` como toggles contínuos dedicados na tecla `[G]` (sem desativação automática por tempo, chakra zerado, selo ou relog/morte), `Byakugan` com Punho Gentil interno (`% HP` com teto para Chefes) e `Selamento de Tenketsu`, `Correntes Adamantinas` com puxão e Supressão de Ninjutsu (`-24%`), `Vitalidade Senju` com custo escalonado e cura/regen/resistência proporcionais, e `Flor da Fênix` como projétil rápido anti-esquiva (`2.15 b/t`).
- **Fontes Elementais & Admin:** `/naruto element set|get`, `/naruto debug build`, teto configurável de resistência para players (`playerMaxElementalResistance = 75%`), passivas de resistência/bônus elemental (`Pele de Pedra`, `Véu de Chakra Elemental`, `Foco Elemental`, `Chakra do Fogo`, `Afinidade de Fogo e Raio`, `Marca de Tenketsu`, `Vontade Inabalável`, `Longa Jornada`, `Fibra de Madeira`) + `+10%` `Físico` de `Doton: Armadura de Pedra`, teto de `50%` somado na redução de debuffs (`Mente Calma` + `Mente Serena`), teto de `40%` na redução combinada de buffs defensivos, validação estrita de IDs no `unlock`, reembolso automático 1:1 (com `PaidSkillTp` / `PaidPassiveTp`), e suíte de testes JUnit 5 (`NinjaFormulasTest`, 23 testes) + simuladores Python (`scripts/simulate_phase3a.py`, `scripts/simulate_phase3b_clans.py`).
- **Catálogo de Skills & Passivas:** `42` skills (`18` universais cobrindo os 5 elementos + `24` exclusivas de clã) e `46` passivas (`22` universais + `24` exclusivas de clã).

### Incompletos, Parciais ou Não Implementados
- **Itens com Resistência/Bônus Elemental para Players:** `INinjaData` e `NinjaData` possuem os campos base e ganchos (`setItemElemental*`), **mas ainda não existem** itens/armaduras registrados no mod que concedam bônus elementais automaticamente.
- **Roda de vantagem elemental:** Intencionalmente não implementada (resistências/fraquezas dependem apenas dos `%` configurados).
- **Itens, armas, armaduras e texturas finais do mod:** Não há nenhum item/armadura/bloco registrado; as telas (`NinjaMenuScreen`, `ClanSelectionScreen`, `NpcNarutoConfigScreen`, `ChakraHudOverlay`) usam retângulos e texto como placeholder visual.
- **Treinamento ativo por mecânica própria:** Não há sistema de treino passivo/boneco/meditação no código; o treino é feito via missões/scripts externos rodando `/naruto tp add|reward`.
- **Sincronização do `NpcElementData` para clientes não-admin:** A capability elemental do NPC não é exibida em tooltip/HUD para jogadores comuns (toda a matemática ocorre no servidor).
- **Compatibilidade ativa com campos internos do `CustomNPCs-1.16.5-naruto.jar`:** O `DataStats` do jar do Custom NPCs possui campos internos antigos (`narutoCorpo`, `narutoVitalidade`, `narutoPhysicalDefensePercent`, etc.), mas o nosso mod **não** lê nem modifica esses campos internos — ele usa a capability própria `NpcElementCapability` e a vida/dano padrão do NPC.
- **Testes automatizados de integração no mundo (GameTest):** `NinjaFormulasTest` cobre fórmulas puras e regras de estado de `NinjaData` em JUnit 5, mas **não** há testes automatizados de entidades/eventos rodando dentro de um servidor Minecraft simulado.

---

## 8. Limitações Técnicas e Problemas Conhecidos (Confirmados no Código)

1. **Teto prático de atributos de velocidade e dano no player (`NinjaStatApplier` / `NarutoConfig`):**
   - `MOVEMENT_SPEED` por AGI/Passo é limitado por padrão em `+60%` (`agiMoveSpeedMax`, somado aos buffs temporários de Sharingan/Byakugan), `ATTACK_SPEED` por AGI em `+4.0D`, Esquiva em `35%` e CDR em `35%` — todos ajustáveis via `auromoria_naruto-common.toml`.
   - `NinjaStat.maxBasePoints` é `1000` por atributo (não pode ser alterado pelo `.toml`, exige edição em `NinjaStat.java`).
2. **Dano de fogo residual (`setSecondsOnFire`):**
   - O impacto de *Katon* passa por `applyElementalCombat` como `KATON`, mas os ticks de fogo seguintes (`DamageSource.ON_FIRE`) são tratados pelo Minecraft como dano ambiental (`attacker == null`) e não usam a resistência a `KATON`.
3. **Dependência entre nós de árvore após troca de clã:**
   - Na troca/reset de clã (`/naruto clan set|reset`), nós exclusivos do clã anterior são removidos e reembolsados corretamente; nós universais não são afetados porque nenhuma skill/passiva universal depende de um nó exclusivo de clã como pai.
4. **Caminho do projeto com acento e `accesstransformer.cfg`:**
   - O diretório atual contém `Área de Trabalho` (caractere acentuado). O processador de Access Transformer do ForgeGradle falha com `NoSuchFileException` no ZipFS nesse caminho; por isso o desbloqueio de `RangedAttribute.maxValue` foi feito via `ObfuscationReflectionHelper` em `NinjaStatApplier`, e **não se deve** reintroduzir `accesstransformer.cfg` enquanto o projeto estiver nesse caminho.
5. **Custom NPCs Mixins em ambiente dev (`build.gradle`):**
   - `CustomNPCs-1.16.5-naruto.jar` exige `mixin.env.remapRefMap=true` e `mixin.env.refMapRemappingFile` apontando para `build/createSrgToMcp/output.srg` nos `runs` do `build.gradle`; sem isso o `runClient`/`runServer` falha no boot com `InvalidAccessorException` em `ListNBTMixin`.
6. **Persistência ao morrer quando `keepProgressOnDeath = false`:**
   - Em `NinjaEvents#onPlayerClone`, caso `keepProgressOnDeath` seja alterado para `false`, o jogador perde TP, status, skills, passivas e resistências/bônus elementais base, mantendo apenas o Clã (`clan`, `hasChosenClan`) e a flag `starterTpGranted`.
7. **Limitações de Mecânica de Combate Vanilla + Custom NPCs (verificadas no bytecode da Fase 2.3):**
   - **Invulnerabilidade pós-dano (`hurtResistantTime` / `invulnerableTime`) limita `AGI`:** Tanto `LivingEntity.hurt` (Forge `1.16.5`) quanto `EntityNPCInterface.func_70097_a` (`CustomNPCs-1.16.5-naruto.jar`) aplicam `invulnerableTime = 20` (`1.0s`) após golpe e rejeitam dano `<= lastHurt` enquanto `invulnerableTime > 10` (`0.50s`). O NPC só zera `invulnerableTime` do *alvo que ele ataca*, nunca o dele próprio ao apanhar de players — limitando o melee efetivo a **`2.0 golpes/s`** acima de `AGI 0` (punho) ou `AGI >= 20` (espada).
   - **Punho vazio vs. Espada:** `Attributes.ATTACK_SPEED` base do player é `4.0 atk/s` (espada aplica `-2.4` → `1.6 atk/s`). Sem i-frames, `(1 + 0.5*TAI) * 4.0 > (8 + 0.5*TAI) * 1.6` já para `TAI >= 8`. Com i-frames em `2.0/s`, a espada empata na cadência em `AGI >= 20` mantendo apenas `+7.0` fixo por golpe.
   - **Cooldown visual de ataque vanilla escala dano melee:** Em `PlayerEntity.attack(Entity)`, o atributo `ATTACK_DAMAGE` (já incluindo `TAI * 0.5`) é multiplicado por `0.2 + scale^2 * 0.8` antes do `LivingHurtEvent`. Golpes spamados sem recarregar a barra dão apenas `20%` do dano base (o bônus do `Rasengan` é somado depois no `LivingHurtEvent`, fora dessa escala; além disso, se `Weakness II` reduzir o ataque base para `<= 0`, `PlayerEntity.attack` não dispara `hurt()`, impedindo o `Rasengan` de ativar).
   - **I-frames entre fontes distintas e multi-projéteis (`Flor da Fênix`):** No bytecode de `LivingEntity.hurt`, todo dano (melee, Furacão, Correntes, projéteis e ticks `ON_FIRE`) compartilha a mesma janela de `10 ticks` (`0.50s` com `invulnerableTime > 10`): dano bruto `<= lastHurt` é descartado e dano maior aplica apenas `dano - lastHurt` (nenhum jutsu do mod zera `invulnerableTime`). Em alvo único, 4 dos 5 projéteis de `Flor da Fênix` são descartados na mesma janela de `0.50s`, restando apenas `1 × 3.8 * ninMult` + fogo residual.

---

## 9. Como Realizar Testes e Validar Alterações

### 9.1 Compilação, Testes Unitários e Geração do `.jar` (PowerShell com JDK 8)
```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-1.8'
.\gradlew.bat test build --no-daemon
# Ou chamando diretamente o wrapper em ~/.gradle/wrapper/dists/gradle-7.4.2-bin/.../bin/gradle.bat
```
- Os testes JUnit 5 (23 testes) rodam em `src/test/java/com/auromoria/naruto/core/NinjaFormulasTest.java`.
- As simulações off-line rodam via `python scripts/simulate_phase3a.py` e `python scripts/simulate_phase3b_clans.py`; in-game use `/naruto debug build <vit> <tai> <agi> <esp> <nin> [cla] [passivas...]`.
- O artefato reobfuscado sai em `build/libs/auromoria_naruto-0.1.0-1.16.5.jar`.
- Nota de ambiente local: se o sistema tiver `JAVA_HOME` ou `PATH` apontando para Java 17/21, force `JAVA_HOME` para `C:\Program Files\Java\jdk-1.8` (exigido pelo Forge 1.16.5).

### 9.2 Testes In-Game (`runClient` / `runServer` / Servidor Arclight)
1. **Teste de Progressão e Custos:**
   - Execute `/naruto tp add @p 500` → abra `K` → verifique no rodapé e nos tooltips se o custo sobe a cada 2 pontos upados em **qualquer** atributo.
   - Teste `/naruto stats refund @p` (deve devolver os TP exatos) vs `/naruto reset @p` (deve zerar tudo inclusive TP e Clã).
2. **Teste de Atributos:**
   - `VIT`: confira a Barra de Vida no HUD (`Vida: X / Y`) e `/naruto status`.
   - `TAI`: bata em um NPC com e sem espada observando o dano no ToroHealth.
   - `AGI`: confira velocidade de corrida e `/attribute @p minecraft:generic.movement_speed get`.
   - `ESP`: confira barra azul de Chakra no HUD e velocidade segurando `C`.
   - `NIN`: compare dano de `Bola de Fogo` / `Bala de Água` com `NIN 0` e `NIN 100`.
3. **Teste Elemental e Balanceamento de NPCs:**
   - Abra um Custom NPC com a enxada → clique em **"Auromoria: Elementos"**.
   - Teste resistência `+50%` e `+100%` contra `Katon: Bola de Fogo` (`50%` corta à metade; `100%` zera o dano).
   - Teste no `/gamemode survival` com OP (`hasPermissions(2)`) apanhando de um NPC configurado com `Tipo de Dano = Katon` e `Bônus Dano Katon = +50%`: confira o valor exato de dano líquido no chat (`[Admin] Dano recebido: ...`).
4. **Checklist antes de subir no Arclight:**
   - Conferir `spigot.yml` (`maxHealth.max` e `attackDamage.max` >= `1000000000.0`).
   - Conferir `config/auromoria_naruto-common.toml` (`grantTpOnNpcKill = false`, fórmula de custo, `allowJutsuPvp`).
   - Testar lançamento de `Katon: Bola de Fogo` em área protegida por WorldGuard/plugin para confirmar que não aplica dano nem fogo.

---

## 10. Mapa de Consulta Rápida por Tipo de Balanceamento

| O que você precisa ajustar / balancear | Onde consultar ou alterar |
| :--- | :--- |
| **Custo de TP dos Status (`base`, `intervalo`, `aumento`), TP inicial, PvP de jutsus, morte, teto de TP** | Em runtime: `config/auromoria_naruto-common.toml`<br>Padrões no código: `src/main/java/com/auromoria/naruto/config/NarutoConfig.java` |
| **Ganho por ponto de VIT / TAI / AGI / ESP / NIN, fórmulas e caps** | `core/NinjaFormulas.java`, `NinjaStatApplier.java`, `NinjaData.java` e `NinjaStat.java` (`1000` e descrições) |
| **Bônus iniciais e multiplicador de TP dos Clãs** | `src/main/java/com/auromoria/naruto/core/ClanType.java` |
| **Custos em TP, requisitos de status/clã e coordenadas das árvores** | Passivas: `core/passive/PassiveRegistry.java`<br>Skills: `core/skill/SkillRegistry.java` |
| **Dano base, escalamento, duração, área e efeitos de cada Jutsu** | `core/skill/SkillExecutor.java`, `entity/JutsuProjectileEntity.java` e `event/NinjaEvents.java` (Rasengan/Byakugan/Esquiva/Reduções) |
| **Valores de vida, dano e resistências elementais de cada NPC/Boss** | In-game via Custom NPCs (Stats + botão `"Auromoria: Elementos"` → `NpcNarutoConfigScreen.java` / `NpcElementData.java`) |
| **Comandos para Quests, Troca de Moedas, Treino e Resets** | `src/main/java/com/auromoria/naruto/command/NarutoCommands.java` |
| **Compatibilidade Arclight, safezones e hooks de dano/abate** | `event/NinjaEvents.java`, `entity/JutsuProjectileEntity.java`, `core/skill/SkillExecutor.java`, `core/NinjaStatApplier.java` |
