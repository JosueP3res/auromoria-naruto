# Relatório de Simulação de Balanceamento — Fase 2.5 (Corrigida)

> Gerado automaticamente por [`scripts/simulate_balance.py`](../scripts/simulate_balance.py) usando **exatamente as constantes atuais do mod** (sem iniciar a Fase 3).
> CSVs brutos: [`simulacao_builds.csv`](./simulacao_builds.csv) e [`simulacao_pvp_clas.csv`](./simulacao_pvp_clas.csv).

## Premissas Corrigidas (Fase 2.5)
1. **Iniciativa Simétrica 50/50 + Reação Humana (`2.5.1`):** Cada duelo sorteia quem age primeiro (50/50) e é espelhado com ordens invertidas (`WR(A,B) + WR(B,A) = 100%`, espelho `50.0%`). Cada lutador tem atraso de reação humano aleatório de **`0.20s` a `0.50s`** no início da luta e entre decisões ativas (`[V]` / `[C]` / cura / Kawarimi). **WR Geral** = média contra os outros **4 clãs** (sem o espelho).
2. **I-Frames Unificados de `10 ticks` (`0.50s`) (`2.5.2`):** Conforme `LivingEntity.hurt` no Forge `1.16.5` (e `EntityNPCInterface`), **todo dano** (soco, Furacão, Bola de Fogo, Flor da Fênix, Bala de Água, Correntes e fogo residual) passa pela mesma janela `invulnerableTime > 10`. Dentro de `0.50s`: dano bruto `<= lastHurt` é **ignorado**; dano bruto maior aplica apenas `dano - lastHurt` (**máximo, não soma**). Nenhum jutsu do mod zera `invulnerableTime`.
3. **Flor da Fênix em alvo único (`2.5.2`):** Os 5 projéteis chegam na mesma janela de `0.50s` com mesmo dano (`3.8 * nin_mult`), então apenas **1 projétil** fere um único alvo (`4` são descartados pelos i-frames).
4. **Katon residual:** `Bola de Fogo` soma `3.0` fixos e `Flor da Fênix` soma `2.0` fixos em ticks de `1.0s` (`DamageSource.ON_FIRE`, ignoram resistência e também respeitam i-frames).
5. **Rasengan:** Dano **FÍSICO** (`(10.0 + 0.4*ESP) * nin_mult`) somado ao golpe melee.

---

## Parte 2.5.2 — Impacto da Correção de i-Frames (Antes vs Depois)

| Faixa | Build | Rajada 5s (Antes → Depois) | Sust. 120s (Antes → Depois) | Só Jutsu Sust. (Antes → Depois) |
| ---: | :--- | ---: | ---: | ---: |
| 50 | NIN/ESP (70/30) | 19.4 → **10.8** | 12.7 → **7.4** | 11.6 → **6.9** |
| 100 | NIN/ESP (70/30) | 26.6 → **14.6** | 19.8 → **11.8** | 17.6 → **10.7** |
| 100 | Híbrida (25/25/15/15/20) | 41.6 → **31.2** | 33.8 → **30.8** | 4.9 → **4.9** |
| 200 | NIN/ESP (70/30) | 41.0 → **22.3** | 31.9 → **19.4** | 29.9 → **18.3** |
| 200 | Híbrida (25/25/15/15/20) | 99.4 → **73.8** | 73.2 → **65.0** | 13.6 → **8.3** |
| 400 | NIN/ESP (70/30) | 69.7 → **37.7** | 53.6 → **32.7** | 51.6 → **31.6** |
| 400 | Híbrida (25/25/15/15/20) | 186.6 → **147.1** | 151.5 → **130.5** | 20.9 → **12.8** |

---

## Parte 2.5.6 — Tabela de Builds + % da Vida da Híbrida + TTK Espelho e Pior Caso

| Pontos | Build | Stats (V/T/A/E/N) | HP Máx (Ref Híb.) | Golpe Punho (% HP Híb.) | Espada % HP Híb. | Maior Jutsu Isolado | Jutsu (% HP Híb.) | DPS Rajada 5s | DPS Sust. 120s | Só Jutsu (Raj. / Sust.) |
| ---: | :--- | :--- | ---: | ---: | ---: | :--- | ---: | ---: | ---: | ---: |
| 50 | 100% TAI | `0/50/0/0/0` | 20.0 (52.0) | 26.0 (**50.0%**) | 63.5% | Nenhum (0.0) | **0.0%** | 52.0 | **52.0** | 0.0 / 0.0 |
| 50 | 100% NIN | `0/0/0/0/50` | 20.0 (52.0) | 1.0 (**1.9%**) | 15.4% | Nenhum (0.0) | **0.0%** | 2.0 | **2.0** | 0.0 / 0.0 |
| 50 | NIN/ESP (70/30) | `0/0/0/15/35` | 20.0 (52.0) | 1.0 (**1.9%**) | 15.4% | Bola de Fogo (+fogo) (20.0) | **38.5%** | 10.8 | **7.4** | 9.3 / 6.9 |
| 50 | Híbrida (25/25/15/15/20) | `13/13/7/7/10` | 52.0 (52.0) | 7.5 (**14.4%**) | 27.9% | Nenhum (0.0) | **0.0%** | 15.0 | **15.0** | 0.0 / 0.0 |
| 50 | 100% VIT | `50/0/0/0/0` | 126.0 (52.0) | 1.0 (**1.9%**) | 15.4% | Nenhum (0.0) | **0.0%** | 2.0 | **2.0** | 0.0 / 0.0 |
| 100 | 100% TAI | `0/100/0/0/0` | 20.0 (76.0) | 51.0 (**67.1%**) | 76.3% | Nenhum (0.0) | **0.0%** | 102.0 | **102.0** | 0.0 / 0.0 |
| 100 | 100% NIN | `0/0/0/0/100` | 20.0 (76.0) | 1.0 (**1.3%**) | 10.5% | Nenhum (0.0) | **0.0%** | 2.0 | **2.0** | 0.0 / 0.0 |
| 100 | NIN/ESP (70/30) | `0/0/0/30/70` | 20.0 (76.0) | 1.0 (**1.3%**) | 10.5% | Bola de Fogo (+fogo) (27.0) | **35.5%** | 14.6 | **11.8** | 13.2 / 10.7 |
| 100 | Híbrida (25/25/15/15/20) | `25/25/15/15/20` | 76.0 (76.0) | 14.9 (**19.5%**) | 29.7% | Furacão da Folha (24.5) | **32.2%** | 31.2 | **30.8** | 7.0 / 4.9 |
| 100 | 100% VIT | `100/0/0/0/0` | 226.0 (76.0) | 1.0 (**1.3%**) | 10.5% | Nenhum (0.0) | **0.0%** | 2.0 | **2.0** | 0.0 / 0.0 |
| 200 | 100% TAI | `0/200/0/0/0` | 20.0 (126.0) | 101.0 (**80.2%**) | 85.7% | Nenhum (0.0) | **0.0%** | 202.0 | **202.0** | 0.0 / 0.0 |
| 200 | 100% NIN | `0/0/0/0/200` | 20.0 (126.0) | 1.0 (**0.8%**) | 6.3% | Nenhum (0.0) | **0.0%** | 2.0 | **2.0** | 0.0 / 0.0 |
| 200 | NIN/ESP (70/30) | `0/0/0/60/140` | 20.0 (126.0) | 1.0 (**0.8%**) | 6.3% | Bola de Fogo (+fogo) (41.0) | **32.5%** | 22.3 | **19.4** | 20.9 / 18.3 |
| 200 | Híbrida (25/25/15/15/20) | `50/50/30/30/40` | 126.0 (126.0) | 30.7 (**24.3%**) | 30.9% | Golpe c/ Rasengan (81.3) | **64.5%** | 73.8 | **65.0** | 10.1 / 8.3 |
| 200 | 100% VIT | `200/0/0/0/0` | 426.0 (126.0) | 1.0 (**0.8%**) | 6.3% | Nenhum (0.0) | **0.0%** | 2.0 | **2.0** | 0.0 / 0.0 |
| 400 | 100% TAI | `0/400/0/0/0` | 20.0 (226.0) | 201.0 (**88.9%**) | 92.0% | Nenhum (0.0) | **0.0%** | 402.0 | **402.0** | 0.0 / 0.0 |
| 400 | 100% NIN | `0/0/0/0/400` | 20.0 (226.0) | 1.0 (**0.4%**) | 3.5% | Nenhum (0.0) | **0.0%** | 2.0 | **2.0** | 0.0 / 0.0 |
| 400 | NIN/ESP (70/30) | `0/0/0/120/280` | 20.0 (226.0) | 1.0 (**0.4%**) | 3.5% | Bola de Fogo (+fogo) (69.0) | **30.5%** | 37.7 | **32.7** | 36.3 / 31.6 |
| 400 | Híbrida (25/25/15/15/20) | `100/100/60/60/80` | 226.0 (226.0) | 60.2 (**26.6%**) | 30.3% | Golpe c/ Rasengan (172.4) | **76.3%** | 147.1 | **130.5** | 14.5 / 12.8 |
| 400 | 100% VIT | `400/0/0/0/0` | 826.0 (226.0) | 1.0 (**0.4%**) | 3.5% | Nenhum (0.0) | **0.0%** | 2.0 | **2.0** | 0.0 / 0.0 |

### TTK no Espelho (`Híbrida × Híbrida`) vs TTK no Pior Caso da Faixa

| Pontos | HP Híbrida | TTK Espelho Híbrida (Total / Após 1º Golpe) | Pior Caso Real (Total / Após 1º Golpe) | Par que produziu o Pior Caso |
| ---: | ---: | ---: | ---: | :--- |
| 50 | 52.0 | **3.8s** / 3.5s | **0.29s** / 0.0s | 100% TAI vs 100% TAI |
| 100 | 76.0 | **3.97s** / 3.67s | **0.32s** / 0.0s | 100% TAI vs 100% TAI |
| 200 | 126.0 | **2.98s** / 2.35s | **0.28s** / 0.0s | 100% TAI vs 100% TAI |
| 400 | 226.0 | **2.78s** / 2.12s | **0.29s** / 0.0s | 100% TAI vs 100% TAI |

---

## Parte 2.5.1 — Matriz PvP 1v1 Simétrica (Build Atual, WR Geral sem Espelho)

### Faixa: 50 Pontos Base (400 duelos simétricos/par)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (2.3s) | 94.0% (3.3s) | 0.0% (2.0s) | 50.0% (4.3s) | 0.0% (2.9s) | **36.0%** |
| **Uchiha** | 6.0% (3.3s) | 50.0% (3.7s) | 0.0% (2.7s) | 0.0% (4.9s) | 0.0% (3.8s) | **1.5%** |
| **Hyuga** | 100.0% (2.0s) | 100.0% (2.7s) | 50.0% (3.0s) | 100.0% (3.5s) | 100.0% (3.5s) | **100.0%** |
| **Uzumaki** | 50.0% (4.3s) | 100.0% (4.9s) | 0.0% (3.5s) | 50.0% (8.3s) | 0.0% (5.4s) | **37.5%** |
| **Senju** | 100.0% (2.9s) | 100.0% (3.8s) | 0.0% (3.5s) | 100.0% (5.4s) | 50.0% (5.3s) | **75.0%** |

### Faixa: 100 Pontos Base (400 duelos simétricos/par)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (3.0s) | 97.2% (3.2s) | 6.2% (2.3s) | 2.5% (3.9s) | 0.0% (3.9s) | **26.5%** |
| **Uchiha** | 2.8% (3.2s) | 50.0% (4.1s) | 4.2% (2.2s) | 8.8% (4.0s) | 0.0% (4.0s) | **3.9%** |
| **Hyuga** | 93.8% (2.3s) | 95.8% (2.2s) | 50.0% (2.1s) | 99.5% (3.3s) | 87.8% (4.0s) | **94.2%** |
| **Uzumaki** | 97.5% (3.9s) | 91.2% (4.0s) | 0.5% (3.3s) | 50.0% (7.4s) | 0.2% (6.7s) | **47.4%** |
| **Senju** | 100.0% (3.9s) | 100.0% (4.0s) | 12.2% (4.0s) | 99.8% (6.7s) | 50.0% (7.4s) | **78.0%** |

### Faixa: 200 Pontos Base (400 duelos simétricos/par)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (2.5s) | 95.8% (3.1s) | 6.5% (1.9s) | 2.5% (3.0s) | 10.5% (3.5s) | **28.8%** |
| **Uchiha** | 4.2% (3.1s) | 50.0% (4.7s) | 2.8% (2.4s) | 6.0% (2.9s) | 1.5% (3.2s) | **3.6%** |
| **Hyuga** | 93.5% (1.9s) | 97.2% (2.4s) | 50.0% (2.2s) | 19.8% (2.8s) | 77.8% (3.3s) | **72.1%** |
| **Uzumaki** | 97.5% (3.0s) | 94.0% (2.9s) | 80.2% (2.8s) | 50.0% (6.4s) | 3.0% (5.4s) | **68.7%** |
| **Senju** | 89.5% (3.5s) | 98.5% (3.2s) | 22.2% (3.3s) | 97.0% (5.4s) | 50.0% (5.8s) | **76.8%** |

### Faixa: 400 Pontos Base (400 duelos simétricos/par)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (2.5s) | 79.2% (2.8s) | 10.2% (1.9s) | 8.0% (2.7s) | 17.0% (3.4s) | **28.6%** |
| **Uchiha** | 20.8% (2.8s) | 50.0% (3.7s) | 3.8% (1.3s) | 27.2% (2.4s) | 24.2% (2.8s) | **19.0%** |
| **Hyuga** | 89.8% (1.9s) | 96.2% (1.3s) | 50.0% (2.2s) | 17.0% (2.8s) | 72.0% (3.5s) | **68.8%** |
| **Uzumaki** | 92.0% (2.7s) | 72.8% (2.4s) | 83.0% (2.8s) | 50.0% (2.8s) | 18.0% (4.9s) | **66.4%** |
| **Senju** | 83.0% (3.4s) | 75.8% (2.8s) | 28.0% (3.5s) | 82.0% (4.9s) | 50.0% (5.4s) | **67.2%** |

---

## Parte 2.5.4 — Comparação de 3 Builds por Clã (Atual, Dano e Defesa)

| Faixa | Clã | WR Build Atual | Melhor Build (Stats) | WR Melhor | Pior Build (Stats) | WR Pior | Amplitude |
| ---: | :--- | ---: | :--- | ---: | :--- | ---: | ---: |
| 50 | **Sem Clã** | 43.5% | Defesa (`25/10/8/5/2`) | **45.6%** | Dano (`5/30/5/5/5`) | 32.2% | 13.5 p.p. |
| 50 | **Uchiha** | 17.7% | Atual (`8/7/11/14/22`) | **17.7%** | Dano (`5/7/8/15/27`) | 1.1% | 16.6 p.p. |
| 50 | **Hyuga** | 100.0% | Atual (`11/24/10/17/0`) | **100.0%** | Dano (`6/32/7/17/0`) | 53.3% | 46.7 p.p. |
| 50 | **Uzumaki** | 41.6% | Atual (`24/9/2/20/7`) | **41.6%** | Defesa (`34/6/3/17/2`) | 25.0% | 16.6 p.p. |
| 50 | **Senju** | 91.7% | Atual (`22/15/6/9/10`) | **91.7%** | Defesa (`29/10/6/9/8`) | 87.5% | 4.2 p.p. |
| 100 | **Sem Clã** | 28.7% | Dano (`10/60/10/10/10`) | **55.2%** | Atual (`20/35/15/15/15`) | 28.7% | 26.5 p.p. |
| 100 | **Uchiha** | 6.1% | Atual (`15/12/18/27/40`) | **6.1%** | Defesa (`40/12/23/22/15`) | 0.1% | 6.0 p.p. |
| 100 | **Hyuga** | 94.2% | Defesa (`46/24/17/25/0`) | **98.5%** | Dano (`11/59/12/30/0`) | 72.8% | 25.7 p.p. |
| 100 | **Uzumaki** | 56.1% | Dano (`21/26/5/40/20`) | **57.2%** | Defesa (`61/11/5/30/5`) | 44.9% | 12.2 p.p. |
| 100 | **Senju** | 82.5% | Atual (`39/27/11/17/18`) | **82.5%** | Defesa (`54/17/11/17/13`) | 34.4% | 48.1 p.p. |
| 200 | **Sem Clã** | 36.0% | Defesa (`100/40/30/20/10`) | **59.0%** | Atual (`40/70/30/30/30`) | 36.0% | 22.9 p.p. |
| 200 | **Uchiha** | 4.0% | Defesa (`80/22/43/42/25`) | **9.1%** | Dano (`20/22/23/52/95`) | 1.5% | 7.6 p.p. |
| 200 | **Hyuga** | 84.7% | Defesa (`91/44/32/45/0`) | **94.6%** | Dano (`21/114/22/55/0`) | 59.3% | 35.3 p.p. |
| 200 | **Uzumaki** | 71.2% | Atual (`76/31/10/65/30`) | **71.2%** | Defesa (`116/21/10/55/10`) | 41.9% | 29.4 p.p. |
| 200 | **Senju** | 66.4% | Defesa (`104/32/21/32/23`) | **71.9%** | Dano (`34/92/21/32/33`) | 49.0% | 22.8 p.p. |
| 400 | **Sem Clã** | 28.7% | Defesa (`200/80/60/40/20`) | **59.9%** | Atual (`80/140/60/60/60`) | 28.7% | 31.2 p.p. |
| 400 | **Uchiha** | 10.1% | Defesa (`160/42/83/82/45`) | **31.7%** | Dano (`40/42/43/102/185`) | 9.7% | 22.0 p.p. |
| 400 | **Hyuga** | 72.4% | Defesa (`181/84/62/85/0`) | **85.1%** | Dano (`41/224/42/105/0`) | 65.6% | 19.5 p.p. |
| 400 | **Uzumaki** | 61.1% | Dano (`66/101/20/145/80`) | **74.2%** | Defesa (`226/41/20/105/20`) | 37.5% | 36.7 p.p. |
| 400 | **Senju** | 67.5% | Defesa (`204/62/41/62/43`) | **71.6%** | Dano (`64/182/41/62/63`) | 43.2% | 28.4 p.p. |

### Matriz Simétrica com a Melhor Build de Cada Clã (100 e 200 pts)

#### Faixa 100 pts (Melhor Build × Melhor Build)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (2.0s) | 99.7% (1.9s) | 0.3% (2.5s) | 55.7% (1.8s) | 13.3% (3.3s) | **42.2%** |
| **Uchiha** | 0.3% (1.9s) | 50.0% (3.8s) | 0.3% (3.5s) | 15.7% (2.8s) | 0.0% (4.0s) | **4.1%** |
| **Hyuga** | 99.7% (2.5s) | 99.7% (3.5s) | 50.0% (5.4s) | 100.0% (4.5s) | 93.0% (6.2s) | **98.1%** |
| **Uzumaki** | 44.3% (1.8s) | 84.3% (2.8s) | 0.0% (4.5s) | 50.0% (3.5s) | 0.0% (4.8s) | **32.2%** |
| **Senju** | 86.7% (3.3s) | 100.0% (4.0s) | 7.0% (6.2s) | 100.0% (4.8s) | 50.0% (7.4s) | **73.4%** |

#### Faixa 200 pts (Melhor Build × Melhor Build)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (6.4s) | 99.0% (7.2s) | 3.0% (5.4s) | 19.0% (5.7s) | 39.3% (8.1s) | **40.1%** |
| **Uchiha** | 1.0% (7.2s) | 50.0% (10.8s) | 0.3% (5.9s) | 11.7% (7.0s) | 0.3% (8.9s) | **3.3%** |
| **Hyuga** | 97.0% (5.4s) | 99.7% (5.9s) | 50.0% (5.6s) | 88.0% (5.2s) | 100.0% (6.7s) | **96.2%** |
| **Uzumaki** | 81.0% (5.7s) | 88.3% (7.0s) | 12.0% (5.2s) | 50.0% (6.4s) | 27.3% (8.1s) | **52.2%** |
| **Senju** | 60.7% (8.1s) | 99.7% (8.9s) | 0.0% (6.7s) | 72.7% (8.1s) | 50.0% (9.8s) | **58.2%** |

---

## Parte 2.5.5 — Decomposição da Vantagem do Senju (200 e 400 pts)

| Faixa | HP Senju | Configuração Testada | WR Geral (vs 4 clãs) | Δ WR (p.p.) | Dur. Média | vs Sem Clã | vs Uchiha | vs Hyuga | vs Uzumaki |
| ---: | ---: | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 200 | 186.0 | Senju Completo (Baseline) | **75.9%** | +0.0 | 3.92s | 86.5% | 98.3% | 22.0% | 96.7% |
| 200 | 186.0 | - Sem Resistance I (-20% dano 5s) | **55.2%** | -20.6 | 3.79s | 72.8% | 95.3% | 22.0% | 30.8% |
| 200 | 186.0 | - Sem Regen II (+0.8 HP/s por 5s) | **71.9%** | -4.0 | 3.9s | 77.0% | 98.3% | 22.0% | 90.3% |
| 200 | 186.0 | - Sem Cura Instantânea (6 + 0.3*NIN) | **65.6%** | -10.2 | 3.88s | 75.8% | 96.7% | 22.5% | 67.5% |
| 200 | 186.0 | - Sem Redução Passiva (-5% Ashura) | **71.0%** | -4.9 | 3.99s | 77.0% | 95.7% | 22.0% | 89.3% |
| 200 | 166.0 | - Sem HP Extra de Clã (+20 HP) | **63.2%** | -12.7 | 3.97s | 73.0% | 94.8% | 22.0% | 62.8% |
| 200 | 186.0 | - Sem Skill Vitalidade Senju (completa) | **58.2%** | -17.7 | 3.49s | 81.0% | 93.2% | 18.7% | 39.8% |
| 200 | 166.0 | - Sem TODAS as vantagens exclusivas Senju | **60.8%** | -15.1 | 3.54s | 63.0% | 95.8% | 18.7% | 65.5% |
| 400 | 326.0 | Senju Completo (Baseline) | **67.5%** | +0.0 | 3.62s | 84.7% | 75.3% | 29.0% | 80.8% |
| 400 | 326.0 | - Sem Resistance I (-20% dano 5s) | **57.8%** | -9.7 | 3.28s | 71.2% | 65.2% | 16.2% | 78.5% |
| 400 | 326.0 | - Sem Regen II (+0.8 HP/s por 5s) | **67.5%** | +0.1 | 3.62s | 84.7% | 75.3% | 29.2% | 81.0% |
| 400 | 326.0 | - Sem Cura Instantânea (6 + 0.3*NIN) | **63.4%** | -4.0 | 3.48s | 76.2% | 70.5% | 21.2% | 85.8% |
| 400 | 326.0 | - Sem Redução Passiva (-5% Ashura) | **61.8%** | -5.7 | 3.44s | 77.0% | 68.0% | 24.8% | 77.3% |
| 400 | 306.0 | - Sem HP Extra de Clã (+20 HP) | **61.8%** | -5.7 | 3.44s | 76.8% | 68.0% | 24.8% | 77.3% |
| 400 | 326.0 | - Sem Skill Vitalidade Senju (completa) | **61.2%** | -6.3 | 3.23s | 75.0% | 62.0% | 27.0% | 80.7% |
| 400 | 306.0 | - Sem TODAS as vantagens exclusivas Senju | **40.9%** | -26.5 | 2.83s | 71.0% | 55.0% | 24.3% | 13.3% |

---

## Parte 2.5.3 — Log Detalhado dos 3 Duelos

### Duelo 1: Uchiha × Uzumaki (100 pts)
- **Uchiha:** `15/12/18/27/40` | HP `56.0` | CK `530` | Melee `7.0` | NIN `2.350x`
- **Uzumaki:** `41/16/5/35/15` | HP `118.0` | CK `780` | Melee `9.7` | NIN `1.525x`
- **Resultado:** Vencedor **Uzumaki** | Duração total: **3.75s** | Após 1º golpe: **3.50s**

| Tempo | Ator | Ação / Evento | Dano / Efeito | HP A | HP B | CK A | CK B |
| ---: | :--- | :--- | :--- | ---: | ---: | ---: | ---: |
| 0.00s | - | Início (reação A=0.35s, B=0.25s, ordem=A->B) | - | 56.0/56 | 118.0/118 | 530 | 780 |
| 0.25s | Uzumaki | Correntes Adamantinas | 28.3 (bruto 30.1) | 27.7/56 | 118.0/118 | 530 | 740 |
| 0.35s | Uchiha | Ativa Sharingan | - | 27.7/56 | 118.0/118 | 514 | 740 |
| 0.75s | Uchiha | Kawarimi no Jutsu (evasão 1.2s) | - | 27.7/56 | 118.0/118 | 495 | 741 |
| 0.75s | Uzumaki | Katon: Bola de Fogo (kawarimi_evade) | 0.0 | 27.7/56 | 118.0/118 | 495 | 714 |
| 1.00s | Uchiha | Prepara Rasengan (6s) | - | 27.7/56 | 118.0/118 | 452 | 714 |
| 1.25s | Uzumaki | Suiton: Bala de Água (kawarimi_evade) | 0.0 | 27.7/56 | 118.0/118 | 452 | 691 |
| 1.40s | Uchiha | Flor da Fênix (4 proj; 3 bloq i-frame) | 8.9 (1x 9.5) | 27.7/56 | 109.1/118 | 416 | 691 |
| 1.60s | Uchiha | Katon: Bola de Fogo | 9.9 (bruto 20.0) | 27.7/56 | 99.2/118 | 392 | 693 |
| 1.75s | Uzumaki | Soco (kawarimi_evade) | 0.0 | 27.7/56 | 99.2/118 | 392 | 693 |
| 1.90s | Uchiha | Suiton: Bala de Água | 16.4 (bruto 17.5) | 27.7/56 | 82.7/118 | 370 | 693 |
| 2.00s | Uzumaki | Vigor Shinobi | +0.5 HP | 27.7/56 | 83.2/118 | 371 | 695 |
| 2.25s | Uzumaki | Soco | 9.1 (bruto 9.7) | 18.6/56 | 83.2/118 | 371 | 695 |
| 2.40s | Uchiha | Golpe + RASENGAN (zero) | 0.0 | 18.6/56 | 83.2/118 | 371 | 695 |
| 2.75s | Uzumaki | Soco | 9.1 (bruto 9.7) | 9.4/56 | 83.2/118 | 372 | 697 |
| 3.00s | Uchiha | Soco (zero) | 0.0 | 9.4/56 | 83.2/118 | 372 | 697 |
| 3.20s | Uchiha | Soco (zero) | 0.0 | 9.4/56 | 83.2/118 | 372 | 698 |
| 3.25s | Uzumaki | Soco | 9.1 (bruto 9.7) | 0.3/56 | 83.2/118 | 372 | 698 |
| 3.40s | Uchiha | Soco (zero) | 0.0 | 0.3/56 | 83.2/118 | 372 | 698 |
| 3.60s | Uchiha | Soco (zero) | 0.0 | 0.3/56 | 83.2/118 | 373 | 700 |
| 3.75s | Uzumaki | Soco | 9.1 (bruto 9.7) | 0.0/56 | 83.2/118 | 373 | 700 |
| 3.75s | Uzumaki | VITÓRIA de Uzumaki | - | 0.0/56 | 83.2/118 | 373 | 700 |

### Duelo 2: Hyuga × Senju (100 pts)
- **Hyuga:** `21/44/17/30/0` | HP `68.0` | CK `575` | Melee `27.6` | NIN `1.000x`
- **Senju:** `39/27/11/17/18` | HP `116.0` | CK `380` | Melee `16.0` | NIN `1.550x`
- **Resultado:** Vencedor **Hyuga** | Duração total: **4.25s** | Após 1º golpe: **3.85s**

| Tempo | Ator | Ação / Evento | Dano / Efeito | HP A | HP B | CK A | CK B |
| ---: | :--- | :--- | :--- | ---: | ---: | ---: | ---: |
| 0.00s | - | Início (reação A=0.45s, B=0.40s, ordem=A->B) | - | 68.0/68 | 116.0/116 | 575 | 380 |
| 0.40s | Senju | Katon: Bola de Fogo | 11.7 (bruto 12.4) | 56.3/68 | 116.0/116 | 575 | 353 |
| 0.45s | Hyuga | Ativa Byakugan | - | 56.3/68 | 116.0/116 | 559 | 353 |
| 0.65s | Senju | Soco | 2.2 (bruto 16.0) | 54.2/68 | 116.0/116 | 560 | 354 |
| 0.85s | Hyuga | Furacão da Folha | 44.7 (bruto 50.2) | 54.2/68 | 71.3/116 | 540 | 354 |
| 0.90s | Senju | Suiton: Bala de Água | 10.2 (bruto 10.8) | 44.0/68 | 71.3/116 | 540 | 329 |
| 1.25s | Senju | Vitalidade Senju | +11.4 HP (ResI/RegenII) | 44.0/68 | 82.7/116 | 541 | 290 |
| 1.30s | Senju | Regeneração II (Senju) | +1.0 HP | 44.0/68 | 83.7/116 | 541 | 290 |
| 1.35s | Hyuga | Soco (Byakugan) | 23.7 (bruto 33.4) | 44.0/68 | 60.0/116 | 541 | 285 |
| 1.65s | Senju | Kawarimi no Jutsu (evasão 1.2s) | - | 44.0/68 | 60.0/116 | 542 | 264 |
| 1.85s | Hyuga | Soco (kawarimi_evade) | 0.0 | 44.0/68 | 60.0/116 | 542 | 264 |
| 1.90s | Senju | Soco | 10.9 (bruto 11.6) | 33.1/68 | 60.0/116 | 542 | 264 |
| 2.00s | Senju | Vigor Shinobi | +0.5 HP | 33.1/68 | 60.5/116 | 543 | 265 |
| 2.20s | Hyuga | Kawarimi no Jutsu (evasão 1.2s) | - | 33.1/68 | 60.5/116 | 523 | 265 |
| 2.40s | Senju | Soco (kawarimi_evade) | 0.0 | 33.1/68 | 60.5/116 | 523 | 265 |
| 2.50s | Hyuga | Soco (kawarimi_evade) | 0.0 | 33.1/68 | 60.5/116 | 524 | 265 |
| 2.55s | Senju | Regeneração II (Senju) | +1.0 HP | 33.1/68 | 61.5/116 | 524 | 266 |
| 2.90s | Senju | Soco (kawarimi_evade) | 0.0 | 33.1/68 | 61.5/116 | 524 | 266 |
| 3.00s | Hyuga | Soco (Byakugan) | 23.7 (bruto 33.4) | 33.1/68 | 37.8/116 | 524 | 261 |
| 3.40s | Senju | Soco (kawarimi_evade) | 0.0 | 33.1/68 | 37.8/116 | 524 | 263 |
| 3.75s | Hyuga | Soco (Byakugan) | 23.7 (bruto 33.4) | 33.1/68 | 14.0/116 | 525 | 259 |
| 3.80s | Senju | Regeneração II (Senju) | +1.0 HP | 33.1/68 | 15.0/116 | 525 | 259 |
| 3.90s | Senju | Soco | 10.9 (bruto 11.6) | 22.3/68 | 15.0/116 | 525 | 259 |
| 4.00s | Senju | Vigor Shinobi | +0.5 HP | 22.3/68 | 15.5/116 | 526 | 260 |
| 4.25s | Hyuga | Soco (Byakugan) | 23.7 (bruto 33.4) | 22.3/68 | 0.0/116 | 526 | 255 |
| 4.25s | Hyuga | VITÓRIA de Hyuga | - | 22.3/68 | 0.0/116 | 526 | 255 |

### Duelo 3: Senju × Hyuga (400 pts)
- **Senju:** `144/102/41/62/63` | HP `326.0` | CK `1213` | Melee `61.4` | NIN `2.875x`
- **Hyuga:** `81/164/62/105/0` | HP `188.0` | CK `1955` | Melee `99.6` | NIN `1.000x`
- **Resultado:** Vencedor **Hyuga** | Duração total: **3.75s** | Após 1º golpe: **3.30s**

| Tempo | Ator | Ação / Evento | Dano / Efeito | HP A | HP B | CK A | CK B |
| ---: | :--- | :--- | :--- | ---: | ---: | ---: | ---: |
| 0.00s | - | Início (reação A=0.20s, B=0.50s, ordem=A->B) | - | 326.0/326 | 188.0/188 | 1213 | 1955 |
| 0.20s | Senju | Prepara Rasengan (6s) | - | 326.0/326 | 188.0/188 | 1169 | 1955 |
| 0.45s | Senju | Flor da Fênix (4 proj; 3 bloq i-frame) | 10.3 (1x 10.9) | 326.0/326 | 177.7/188 | 1133 | 1955 |
| 0.50s | Hyuga | Ativa Byakugan | - | 326.0/326 | 177.7/188 | 1136 | 1939 |
| 0.80s | Hyuga | Furacão da Folha | 145.3 (bruto 163.3) | 180.7/326 | 177.7/188 | 1136 | 1919 |
| 0.95s | Senju | Katon: Bola de Fogo | 21.6 (bruto 23.0) | 180.7/326 | 156.1/188 | 1112 | 1919 |
| 1.25s | Senju | Vitalidade Senju | +24.9 HP (ResI/RegenII) | 205.6/326 | 156.1/188 | 1079 | 1922 |
| 1.30s | Senju | Regeneração II (Senju) | +1.0 HP | 206.6/326 | 156.1/188 | 1079 | 1922 |
| 1.30s | Hyuga | Soco (Byakugan) | 85.7 (bruto 120.4) | 120.9/326 | 156.1/188 | 1074 | 1922 |
| 1.45s | Hyuga | Queimadura Katon | -1.0 HP em Hyuga | 120.9/326 | 155.1/188 | 1074 | 1922 |
| 1.60s | Senju | Suiton: Bala de Água | 18.0 (bruto 20.1) | 120.9/326 | 137.1/188 | 1054 | 1925 |
| 1.80s | Hyuga | Soco (Byakugan) | 85.7 (bruto 120.4) | 35.2/326 | 137.1/188 | 1049 | 1925 |
| 2.00s | Senju | Vigor Shinobi | +0.5 HP | 35.7/326 | 137.1/188 | 1051 | 1925 |
| 2.00s | Hyuga | Vigor Shinobi | +0.5 HP | 35.7/326 | 137.6/188 | 1051 | 1928 |
| 2.10s | Senju | Kawarimi no Jutsu (evasão 1.2s) | - | 35.7/326 | 137.6/188 | 1031 | 1928 |
| 2.30s | Hyuga | Soco (kawarimi_evade) | 0.0 | 35.7/326 | 137.6/188 | 1031 | 1928 |
| 2.40s | Senju | Furacão da Folha | 80.2 (bruto 85.3) | 35.7/326 | 57.4/188 | 1011 | 1928 |
| 2.55s | Senju | Regeneração II (Senju) | +1.0 HP | 36.7/326 | 57.4/188 | 1014 | 1932 |
| 2.80s | Hyuga | Kawarimi no Jutsu (evasão 1.2s) | - | 36.7/326 | 57.4/188 | 1014 | 1912 |
| 2.90s | Senju | Golpe + RASENGAN (kawarimi_evade) | 0.0 | 36.7/326 | 57.4/188 | 1014 | 1912 |
| 3.25s | Hyuga | Soco (kawarimi_evade) | 0.0 | 36.7/326 | 57.4/188 | 1017 | 1915 |
| 3.40s | Senju | Soco (kawarimi_evade) | 0.0 | 36.7/326 | 57.4/188 | 1017 | 1915 |
| 3.75s | Hyuga | Soco (Byakugan) | 85.7 (bruto 120.4) | 0.0/326 | 57.4/188 | 1014 | 1918 |
| 3.75s | Hyuga | VITÓRIA de Hyuga | - | 0.0/326 | 57.4/188 | 1014 | 1918 |
