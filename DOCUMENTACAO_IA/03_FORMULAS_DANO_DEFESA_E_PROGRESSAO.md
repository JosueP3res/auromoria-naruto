# 4. Fórmulas de Dano, Defesa, Atributos e Progressão

Todas as fórmulas abaixo foram extraídas para métodos estáticos puros em `NinjaFormulas.java` e conferidas diretamente em `NinjaStat.java`, `NinjaData.java`, `NinjaStatApplier.java`, `SkillExecutor.java`, `JutsuProjectileEntity.java` e `NinjaEvents.java`.

---

## 4.1 Fórmula de Progressão de Custo dos Status (TP)

O custo do próximo ponto considera o **total acumulado de pontos base** investidos em **todos os 5 atributos** (`totalUpado`, **sem** incluir bônus de clã):

```text
totalUpado = base(VIT) + base(TAI) + base(AGI) + base(ESP) + base(NIN)
custoProximoPonto = statCostBase + (totalUpado / statCostStepInterval) * statCostStepIncrease
```
*(Divisão inteira `(totalUpado / statCostStepInterval)`.)*

**Valores padrão em `NarutoConfig`:**
- `statCostBase = 2` (mín: `1`, máx: `100.000`)
- `statCostStepInterval = 2` (mín: `1`, máx: `1.000`)
- `statCostStepIncrease = 1` (mín: `0`, máx: `10.000`)
- Limite máximo de pontos base por atributo (`NinjaStat.maxBasePoints`): **`1000`** cada.

**Exemplos com a configuração padrão (`2 + totalUpado / 2`):**
- `totalUpado = 0` → `2 TP` | `totalUpado = 20` → `12 TP` (acumulado: `130 TP`)
- `totalUpado = 50` → `27 TP` (acumulado: `700 TP`)
- `totalUpado = 100` → `52 TP` (acumulado: `2.650 TP`)
- `totalUpado = 200` → `102 TP` (acumulado: `10.300 TP`)
- `totalUpado = 400` → `202 TP` (acumulado: `40.600 TP`)

**Reembolso:** `resetStatsAndRefundTp()` soma exatamente `custo(0) + custo(1) + ... + custo(totalUpado - 1)`, independente da ordem em que os atributos foram upados.

---

## 4.2 Efeitos Diretos dos 5 Atributos (`NinjaStatApplier` e `NinjaData`)

Seja `eff(STAT) = base(STAT) + bonusClaOuLivre(STAT)`:

1. **Vida Máxima (`VIT` + Total Investido) → `Attributes.MAX_HEALTH` (`ADDITION`)**
   ```text
   hpBase = 30.0 + totalUpado * 1.25 + eff(VIT) * 1.65
   hpFinal = hpBase * (1.05 se corpo_calejado) * (1.075 se uzumaki_lacos_vitais) * (1.04 se senju_heranca_ashura)
   Modificador ADDITION = hpFinal - 20.0 (base vanilla)
   ```
   *(Obs.: todos os multiplicadores e ganhos são configuráveis em `NarutoConfig`.)*
2. **Taijutsu (`TAI`) → `Attributes.ATTACK_DAMAGE` (`ADDITION`)**
   ```text
   bonusAtaque = 1.0 (base punho) + eff(TAI) * 0.13
   ```
   *(Punho base = `2.0` dano bruto com `0 TAI`; soma-se ao modificador `ADDITION` da arma na mão principal.)*
3. **Agilidade (`AGI`) → Velocidade, Esquiva, CDR e `ATTACK_SPEED`**
   ```text
   bonusMoveSpeed = min(0.60, 0.60 * eff(AGI) / (eff(AGI) + 150.0) + (0.05 se passo_silencioso))
                  + (0.12 se sharinganActive) + (0.05 se byakuganActive)
   bonusAttackSpeed = min(4.00, eff(AGI) * 0.02) + (0.60 se sharinganActive)
   esquivaAgi = 0.28 * eff(AGI) / (eff(AGI) + 120.0)
   cdrAgi = 0.35 * eff(AGI) / (eff(AGI) + 150.0)   ->  cooldownMult = 1.0 - cdrAgi
   ```
   - Enquanto `chargingChakra == true`, aplica um modificador `MULTIPLY_TOTAL` de **`-0.35`** (`-35%` de velocidade total) em `MOVEMENT_SPEED` e impede `sprint`.
4. **Espírito (`ESP`) → Chakra**
   ```text
   maxChakra = (100.0 + eff(ESP) * 15.0 + (25.0 se moldagem_basica))
             * (1.0 + (0.15 se reserva_profunda) + (0.20 se uzumaki_lacos_vitais))

   regenPassivaPorSeg = 1.2 + eff(ESP) * 0.14 + (1.2 se controle_refinado)

   cargaPorSeg = (14.0 + eff(ESP) * 0.80)
               * (1.0 + (0.10 se moldagem_basica) + (0.35 se concentracao_shinobi))

   multiplicadorCustoChakra = max(0.40, 1.0 - (0.10 se controle_refinado)
                                            - (0.10 se maestria_elemental)
                                            - (0.10 se hyuga_fluxo_tenketsu))
   ```
   - Tick de regeneração passiva: a cada `10 ticks` (`0.5s`) adiciona `regenPassivaPorSeg * 0.5` (pausado enquanto `Tenketsu` estiverem selados).
   - Tick de carregamento (`C`): a cada `5 ticks` (`0.25s`) adiciona `cargaPorSeg * 0.25`.
5. **Ninjutsu (`NIN`) → Multiplicador de Jutsu (`getNinjutsuMultiplier()`)**
   ```text
   passiveFlatNoSharingan = 1.0
                          + (0.12 se selo_rapido)
                          + (0.18 se maestria_elemental)
                          + (0.06 se fluxo_chakra_arma)
                          + (0.06 se uchiha_olho_perspicaz)

   ninjutsuMult = (passiveFlatNoSharingan + eff(NIN) * 0.068)
                * (1.12 se sharinganActive)
   ```
   *(Se o atacante estiver sob **Supressão de Ninjutsu** das Correntes Uzumaki, aplica-se `ninjutsuMult *= (1.0 - suppressPct / 100.0)`.)*

---

## 4.3 Fórmulas de Dano, Cura e Efeitos das Skills

| Técnica | Fórmula de Dano / Cura | Raio / Efeitos | Fonte de Dano |
| :--- | :--- | :--- | :--- |
| **Golpe Melee do Player** | `(1.0 + Arma + 1.0 + eff(TAI)*0.13) * meleeMult` *(reduzido por Fraqueza proporcional, piso `1.0`)* | Byakugan ativo: Fraqueza I (`-15%`, `2.5s`), drena `1.5% maxCK`, `+0.46% maxHP` interno (teto `25.0`), e `4` golpes (`>= 9t`) ativam **Selamento de Tenketsu** (`1.4s` selo + `5% maxCK` + `13s` imunidade) | `player` (`FISICO`) |
| **Rasengan** *(melee dentro de `120t` / 6s)* | Soma ao melee: `(9.0 + eff(ESP)*0.18 + eff(NIN)*0.24) * passiveNinFlat` | Empurrão (`1.4` horiz., `0.55` vert.) + `Slowness III` (`60t` = 3s) | Golpe melee (`FISICO`) |
| **Furacão da Folha** (`taijutsu_furacao`) | `(6.5 + eff(TAI) * 0.17) * meleeMult` | Caixa `inflate(3.5, 1.5, 3.5)`; empurrão (`1.1` horiz., `0.45` vert.) | `DamageSource.playerAttack(player)` (`FISICO`) |
| **Katon: Bola de Fogo** (`katon_bola_fogo`) | `6.0 * ninjutsuMult` | `aoeRadius = 3.0`; vel. `1.45`; incendeia por `3s`; não quebra blocos | `ElementalDamageSource` (`KATON`) |
| **Katon: Flor da Fênix** (`katon_flor_fenix`) | `7.2 * ninjutsuMult` por projétil (5 projéteis em leque; `1` acerto/alvo por i-frame) | `aoeRadius = 1.2`; vel. **`2.15`** (anti-esquiva); incendeia por `3s` | `ElementalDamageSource` (`KATON`) |
| **Katon: Dragão de Fogo** (`katon_dragao_fogo`, Uchiha) | `11.5 * ninjutsuMult` | `aoeRadius = 2.8`; vel. `2.00`; incendeia por `2s` | `ElementalDamageSource` (`KATON`) |
| **Genjutsu: Ilusão Sombria** (`uchiha_genjutsu_ilusao`, Uchiha) | Sem dano | Exige Sharingan ativo e alvo a até `12` blocos: `Blindness` `1.5s`, Lentidão `-20%` por `3s`, imunidade `10s` | N/A |
| **Espelho de Chakra** (`uchiha_espelho_chakra`, Uchiha) | Devolve até `20% HP máx.` do atacante | Exige Sharingan ativo (`2.5s`): anula o `1º` golpe/projétil recebido e devolve dano mágico ao atacante | `EntityDamageSource` (`auromoria_reflect`) |
| **Raiton: Chidori** (`uchiha_chidori`, Uchiha) | `12.0 * ninjutsuMult` | Avanço de até `6` blocos e impacto elétrico em linha/chegada | `ElementalDamageSource` (`RAITON`) |
| **Palma de Selamento** (`hyuga_palma_selamento`, Hyuga) | `1.0` físico + drena `20% maxCK` | Exige Byakugan: bloqueia regen de chakra por `2.5s`, `10s` imunidade pós-efeito; c/ `Marca de Tenketsu`: `+6%` dano `FISICO` por `5s` | `ElementalDamageSource` (`FISICO`) |
| **Hakke Rokujūyon Shō (64 Palmas)** (`hyuga_64_palmas`, Hyuga) | `4` golpes de `40% melee` em `2s` | Exige Byakugan (fica parado): drena `2% maxCK` por acerto | `ElementalDamageSource` (`FISICO`) |
| **Kaiten** (`hyuga_kaiten`, Hyuga) | `0.8s` imunidade | Empurra `3` blocos em raio `3`; depois `1.5s` sem regen de chakra e `-30%` velocidade | N/A |
| **Hakke Kūshō (Palma de Vácuo)** (`hyuga_palma_vacuo`, Hyuga) | `(5.0 + curva(TAI)*0.15) * meleeMult` | Projétil `FISICO` rápido, alcance `6` blocos, empurra `2` blocos | `ElementalDamageSource` (`FISICO`) |
| **Byakugan: Visão Total** (`hyuga_visao_total`, Hyuga) | N/A | Revela jogadores e NPCs em raio `30` por `8s` (`Glowing` + remove `Invisibility`/Kawarimi) | N/A |
| **Suiton: Bala de Água** (`suiton_bala_agua`) | `5.6 * ninjutsuMult` | `aoeRadius = 2.2`; `Slowness II` (`30t`), apaga fogo do lançador/alvos, empurrão (`0.7` / `0.3`) | `ElementalDamageSource` (`SUITON`) |
| **Suiton: Dragão de Água** (`suiton_dragao_agua`) | `10.5 * ninjutsuMult` | `aoeRadius = 3.2`; vel. `1.65`; lentidão `-25%` (`2s`), apaga fogo, empurrão (`0.9` / `0.35`) | `ElementalDamageSource` (`SUITON`) |
| **Fūton: Lâmina de Vento** (`futon_lamina_vento`) | `5.2 * ninjutsuMult` | Projétil fino (`aoeRadius = 0.9`); vel. **`2.90`** (`2x` Bola de Fogo) | `ElementalDamageSource` (`FUTON`) |
| **Fūton: Grande Avanço** (`futon_grande_avanco`) | `3.0 * ninjutsuMult` | Cone frontal de `5` blocos; empurrão de `~4` blocos (`push 1.6`) | `ElementalDamageSource` (`FUTON`) |
| **Doton: Armadura de Pedra** (`doton_armadura_pedra`) | Buff (`5s`) | `-20%` dano recebido, `-15%` vel. movimento, `+10%` resistência `FISICO` | N/A |
| **Doton: Tremor** (`doton_tremor`) | `4.0 * ninjutsuMult` | Raio `4` blocos (**só atinge alvos no chão**); lentidão `-25%` (`2s`) | `ElementalDamageSource` (`DOTON`) |
| **Raiton: Descarga Estática** (`raiton_descarga_estatica`) | `6.8 * ninjutsuMult` | Raio instantâneo em linha de `7` blocos; lentidão `-15%` (`1s`) | `ElementalDamageSource` (`RAITON`) |
| **Raiton: Lança de Relâmpago** (`raiton_lanca_relampago`) | `13.0 * ninjutsuMult` | Projétil vel. `2.40` **perfurante** (atravessa múltiplos alvos) | `ElementalDamageSource` (`RAITON`) |
| **Tiro de Shuriken** (`taijutsu_shuriken`) | `(4.5 + curva(TAI) * 0.12) * meleeMult` | Projétil físico; alcance máximo `20` blocos; vel. `2.20` | `ElementalDamageSource` (`FISICO`) |
| **Shunshin** (`shunshin`) | Buff melee (`+15%`, `2s`) | Avanço seguro de até `8` blocos na direção olhada; potencializa o próximo golpe melee | Golpe melee (`FISICO`) |
| **Kai (Liberação)** (`kai`) | Purificação + Imunidade | Remove efeitos negativos (poções nocivas, fogo, Fraqueza, Supressão NIN, lentidão, selo Tenketsu) + `2s` imune a novos debuffs | N/A |
| **Correntes Adamantinas** (`uzumaki_correntes`) | `(4.5 + eff(ESP)*0.18 + eff(NIN)*0.18) * passiveNinFlat` | Raio `8.5` blocos; **puxa** alvos para perto; `Slowness III` (`90t`), Fraqueza II (`-22%`, `90t`) e **Supressão NIN `-24%`** (`90t`) | `ElementalDamageSource` (`FISICO`) |
| **Fūinjutsu: Selo de Contenção** (`uzumaki_selo_contencao`, Uzumaki) | Sem dano | Alvo a até `8` blocos: `4s` sem `Kawarimi`, `Shunshin` e `Chidori`, `-15%` velocidade (`10s` imunidade depois) | N/A |
| **Correntes: Ancoragem** (`uzumaki_ancoragem`, Uzumaki) | Sem dano | Alvo ancorado por `4s`: se se afastar `> 7` blocos do ponto inicial, é puxado `3` blocos de volta | N/A |
| **Selo de Absorção** (`uzumaki_selo_absorcao`, Uzumaki) | `1.0` físico | Toque (`3` blocos): rouba `6%` do chakra máx. do alvo e devolve `50%` do roubado ao lançador | `ElementalDamageSource` (`FISICO`) |
| **Rasengan Gigante** (`uzumaki_rasengan_gigante`, Uzumaki) | Bônus `1.5x` o do `Rasengan` | Próximo golpe melee em `6s`: soma bônus ampliado, empurra `6` blocos e aplica `Slowness III` (`3s`) | Golpe melee (`FISICO`) |
| **Fôlego Uzumaki** (`uzumaki_folego`, Uzumaki) | Cura + Chakra | Restaura `12%` do chakra máx. e `5%` da vida máx. ao longo de `4s` (`CK 0`) | N/A |
| **Vitalidade Senju** (`senju_vitalidade_floresta`) | Cura instantânea: `maxHP * (0.072 + min(0.020, eff(NIN)*0.00025))` | Custo `18 + 2% maxCK`; Regen proporcional (`0.6%/s` por `5s`) + Resistência Senju (`-9%` dano por `5s`) | N/A |
| **Mokuton: Raízes Prisioneiras** (`senju_mokuton_raizes`, Senju) | Sem dano | Alvo até `8` blocos: imóvel `1.2s` + lentidão `-20%` por `2s` (`8s` imunidade depois) | N/A |
| **Mokuton: Escudo de Madeira** (`senju_mokuton_escudo`, Senju) | Absorção `min(45, 15% maxHP)` | Escudo absorve dano por `5s` (`+25%` duração com `Mente Serena`) | N/A |
| **Mokuton: Lança de Madeira** (`senju_mokuton_lanca`, Senju) | `7.5 * ninjutsuMult` | Projétil perfurante físico (atravessa múltiplos alvos) | `ElementalDamageSource` (`FISICO`) |
| **Mokuton: Surgimento da Floresta** (`senju_mokuton_floresta`, Senju) | `+1% maxHP/s` (teto `6 HP/s`) | Raio `5` (`+15%` c/ `Raízes Profundas`) por `6s` só em partículas: inimigos `-25%` vel., cura Senju na zona | N/A |
| **Modo Ashura** (`senju_modo_ashura`, Senju) | `+0.5% maxHP/s` (teto `4 HP/s`) | Alternável (`[V]`, `3.0 CK/s`): `+10%` redução de dano (teto combinado `40%`), `-15%` velocidade | N/A |
| **Kawarimi** (`kawarimi`) | N/A | Teleporte seguro até `6` blocos para trás (ou `5` à frente) + `Invisibility I` (`30t`) + `Speed II` (`40t`) | N/A |

Onde o multiplicador corpo a corpo (`getMeleeDamageMultiplier()`) é:
```text
meleeMult = 1.0
          + (0.10 se forca_explosiva)
          + (0.08 se fluxo_chakra_arma)
          + (0.10 se hyuga_fluxo_tenketsu)
          + (0.05 se byakuganActive)
```

---

## 4.4 Fórmulas de Defesa, Esquiva e Combate Elemental

A ordem exata executada no servidor dentro de `NinjaEvents#onLivingHurt`:

1. **Bônus Melee do Atacante** (apenas se `attacker instanceof ServerPlayerEntity && source.getDirectEntity() == attacker`):
   - Multiplica `event.getAmount()` por `meleeMult`, somando os modificadores condicionais ativos: `Shunshin` (`+15%`, `2s`), `Contra-golpe` (`+15%`, `3s` após esquivar), `Golpe Decisivo` (`+10%` se alvo `< 35%` HP) e `Pressão Constante` (`+2%` por golpe seguido no mesmo alvo em `3s`, máx. `+10%`).
   - Aplica Fraqueza proporcional do atacante (`max(floor, dmg * (1 - pct/100))`, piso `1.0`).
   - Se `byakuganActive`: aplica Fraqueza I no alvo, drena chakra (`1.5% maxCK`), prepara `gentleFistTrueDmg` (`min(cap 25, maxHP * 0.46%)`) e avança stacks de **Selamento de Tenketsu**.
   - Se `isRasenganReady(now)`: soma bônus linear de `Rasengan` (respeitando Supressão NIN).
2. **Defesas do Jogador Atingido** (se `victim instanceof ServerPlayerEntity`):
   - **Esquiva** (se `!source.isBypassInvul() && source != DamageSource.FALL`):
     ```text
     dodgeChance = min(0.35, 0.28 * eff(AGI)/(eff(AGI) + 120.0)
                           + (0.04 se reflexo_anbu)
                           + (0.02 se uchiha_olho_perspicaz)
                           + (0.06 se sharinganActive))
     ```
     Se rolar `< dodgeChance`, **cancela todo o evento de dano** (inclusive `gentleFistTrueDmg`) e ativa janela `Contra-golpe` (`3s`) caso possua a passiva.
   - **Dano de Queda** (`source == DamageSource.FALL`): `amount *= 0.65` se `passo_silencioso`.
   - **Defesa Corporal (`100 / (100 + X)`), Armadura de Pedra e Instinto de Sobrevivência** (se `!source.isBypassInvul()`):
     ```text
     X = eff(VIT) * 0.35 + (12.0 se corpo_calejado) + (7.0 se senju_heranca_ashura)
     amount *= 100.0 / (100.0 + X)
     ```
     Em seguida aplica `-20%` de `Doton: Armadura de Pedra` (se ativa) e `-10%` de `Instinto de Sobrevivência` (`5s` com vida `< 30%`, `CD 60s`).
3. **Resistência Senju Ativa** (em qualquer `LivingEntity` se `!source.isBypassInvul()`): `amount *= (1.0 - 0.09)` durante os `5s` de `Vitalidade Senju`.
4. **Combate Elemental e Físico (`applyElementalCombat`)** — aplicado depois dos passos acima, se `!event.isCanceled() && amount > 0 && !source.isBypassInvul()`:
   - **Identificação do Elemento (`resolveAttackElement`):**
     1. `source instanceof ElementalDamageSource` → usa o elemento da fonte (`FISICO`, `KATON`, `SUITON`, etc.).
     2. `source.getDirectEntity() instanceof JutsuProjectileEntity` → usa `proj.getElement()`.
     3. `CustomNpcCompat.isCustomNpc(attacker)` → usa `NpcElementCapability.getDamageElement()` (padrão `FISICO`).
     4. `attacker instanceof PlayerEntity` (inclui melee do player, Rasengan, Furacão e projéteis do player) → `NinjaElement.FISICO`.
     5. Dano de ambiente (queda, fogo, lava, afogamento, etc.) ou mob vanilla → `NinjaElement.NENHUM`.
   - **Cálculo com tipo de combate válido (`element.isCombatType()` — `FISICO` + 5 elementos):**
     ```text
     amount *= max(0.0, 1.0 + attackerDamageBonusPercent(element) / 100.0)
     amount *= max(0.0, 1.0 - targetResistancePercent(element) / 100.0)
     ```
5. **Punho Gentil Interno (`Byakugan`):** se `!event.isCanceled() && gentleFistTrueDmg > 0`, soma `gentleFistTrueDmg` **após** Defesa X, Resistência Senju e Resistência Elemental.
6. **Pós-armadura vanilla (`LivingDamageEvent`):** O Minecraft aplica armadura e encantamentos após `LivingHurtEvent`; o resultado final dispara `LivingDamageEvent`, onde Admins (`hasPermissions(2)`) recebem o log no chat com o dano líquido final.
