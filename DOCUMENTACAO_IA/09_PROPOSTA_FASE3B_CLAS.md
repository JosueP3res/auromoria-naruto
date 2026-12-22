# Proposta 3B em Simulação — Rodada Controlada (>= 2000 duelos/par, NÃO alterado no mod)

> Gerado por [`scripts/simulate_phase3b_clans.py`](../scripts/simulate_phase3b_clans.py) com **`2000` duelos por par** e sementes fixas (`10000 + faixa*20 + i*5 + j`). **Clãs NÃO foram alterados no código Java.**

## Parâmetros do Melhor Resultado Alcançado
- **Alavanca (a) — Bônus de clã:** `Fixo +12 atual`
- **Alavanca (b) — Skills e passivas de clã:** `Senju Vitalidade` (CD `15.5s`, custo `18.0 + 2.5% CK`, dur `5.0s`, cura `6.8%`, Res I `0.900`), `Herança Ashura` (`+3.2% HP`, `+7.8 Def X`), `Uzumaki Correntes` (custo `28.0`, CD `7.8s`, dur `4.5s`, `-24% melee`, `-30% NIN`), `Linhagem Vital` (`+7.5% HP`), `Hyuga Byakugan` (custo `16.0`, upkeep `1.0/s`, `+6% melee`, `0.50% maxHP` interno), `Fluxo Tenketsu` (`+12% melee`), `Instinto Uchiha` (`+6% NIN`, `+2.0% esq`).
- **Alavanca (c) — Sharingan e Selamento Tenketsu:** `Sharingan` (`10.0s` ativo / `20.0s` CD, custo `26.0` + `1.5/s`, `1.18x NIN`, `+6.0%` esq, `1.10x` vel); `Tenketsu` (`3` golpes -> sela `2.0s` + `7.0%` CK, imunidade `10.0s`).
- **Sem Clã:** Zero bônus de HP/dano (`+35%` TP apenas fora de combate no cenário de mesmo orçamento de TP).

## Histórico das 3 Alavancas (2000 duelos/par, 1 alavanca por vez)

| Fase | Iteração | Decisão | Score | Uchiha | Hyuga | Uzumaki | Senju | Sem Clã | Counters Médios (H>S / S>Uz / Uz>Uc / Uc>H) |
| :--- | :--- | :--- | ---: | :--- | :--- | :--- | :--- | :--- | :--- |
| Baseline (+12 fixo) | 0 | **BASE** | 398.9 | 57.8-61.5% (Δ3.7) | 28.7-97.3% (Δ68.6) | 47.9-67.1% (Δ19.1) | 32.4-44.9% (Δ12.5) | 13.9-48.9% (Δ35.0) | 82.4% / 32.6% / 51.9% / 48.2% |
| Alavanca (a) | (a.1) 4% escalonado | **DESCARTADA** | 414.2 | 41.9-62.2% (Δ20.2) | 29.9-97.3% (Δ67.4) | 50.1-66.7% (Δ16.5) | 15.2-47.4% (Δ32.2) | 28.8-44.3% (Δ15.5) | 81.4% / 25.8% / 57.3% / 36.7% |
| Alavanca (a) | (a.2) 6% escalonado | **DESCARTADA** | 440.5 | 40.9-62.8% (Δ21.9) | 27.5-97.3% (Δ69.8) | 52.6-68.0% (Δ15.4) | 16.1-52.5% (Δ36.5) | 25.2-41.7% (Δ16.5) | 78.6% / 25.6% / 58.7% / 38.5% |
| Alavanca (a) | (a.3) 8% escalonado | **DESCARTADA** | 469.4 | 43.1-64.4% (Δ21.2) | 26.7-97.2% (Δ70.6) | 52.0-68.8% (Δ16.8) | 14.9-56.6% (Δ41.7) | 20.7-40.0% (Δ19.2) | 78.5% / 27.8% / 57.4% / 40.9% |
| Alavanca (a) | (a.4) 2 + 5% escalonado | **DESCARTADA** | 429.2 | 44.0-62.2% (Δ18.1) | 28.2-97.2% (Δ69.0) | 52.0-67.2% (Δ15.1) | 14.9-52.7% (Δ37.8) | 22.7-40.0% (Δ17.3) | 80.0% / 26.4% / 56.5% / 38.8% |
| Alavanca (a) | (a.5) 4 + 4% escalonado | **DESCARTADA** | 417.1 | 43.1-62.1% (Δ19.0) | 28.8-99.8% (Δ71.0) | 50.7-67.1% (Δ16.3) | 25.0-50.5% (Δ25.5) | 20.7-41.6% (Δ20.9) | 80.7% / 30.6% / 58.4% / 39.1% |
| Alavanca (b) | (b.1) Senju Vitalidade CD 15s / dur 5s / Res -10% + Herança Def+8 HP+4% | **MANTIDA** | 358.6 | 56.9-60.2% (Δ3.3) | 27.9-97.3% (Δ69.4) | 45.5-63.6% (Δ18.1) | 37.1-56.5% (Δ19.4) | 11.2-46.3% (Δ35.1) | 78.9% / 50.4% / 51.9% / 48.2% |
| Alavanca (b) | (b.2) Uzumaki Correntes custo 28 / CD 7.8s / dur 4.5s / Supressão -28% + Linhagem +7% HP | **MANTIDA** | 349.9 | 57.3-61.3% (Δ3.9) | 30.1-97.3% (Δ67.2) | 40.5-59.8% (Δ19.2) | 39.1-57.6% (Δ18.5) | 11.6-46.8% (Δ35.2) | 78.9% / 56.3% / 46.0% / 48.2% |
| Alavanca (b) | (b.3) Hyuga Byakugan custo 16 / upkeep 1.0 + Punho Gentil 0.50% maxHP alvo + Fluxo +12% | **MANTIDA** | 305.8 | 59.7-68.0% (Δ8.3) | 23.8-83.1% (Δ59.3) | 41.0-60.0% (Δ19.0) | 42.5-62.5% (Δ20.0) | 12.1-46.2% (Δ34.1) | 54.3% / 56.3% / 46.0% / 66.5% |
| Alavanca (b) | (b.4) Uchiha Passiva Instinto +6% NIN/+2% esq + ajuste Senju/Uzumaki | **MANTIDA** | 301.5 | 59.2-66.6% (Δ7.4) | 23.5-83.4% (Δ59.9) | 44.6-64.1% (Δ19.5) | 40.9-57.2% (Δ16.4) | 13.1-46.7% (Δ33.6) | 55.3% / 47.2% / 51.0% / 65.5% |
| Alavanca (b) | (b.5) Refino Byakugan 0.42% maxHP + Fluxo +10% + Senju Res -9.5% | **DESCARTADA** | 374.0 | 60.0-68.2% (Δ8.2) | 11.5-80.5% (Δ69.0) | 45.9-69.8% (Δ23.9) | 40.4-58.7% (Δ18.4) | 15.0-49.0% (Δ34.0) | 46.9% / 44.6% / 50.6% / 74.0% |
| Alavanca (c) | (c.1) Sharingan 10s/20s 1.10x +6.5%esq +13%vel | Tenketsu 4hits/1.3s/13s imu | **DESCARTADA** | 366.9 | 52.5-64.5% (Δ12.0) | 13.6-81.3% (Δ67.8) | 45.9-68.6% (Δ22.7) | 43.2-66.2% (Δ23.0) | 15.0-50.3% (Δ35.2) | 42.5% / 47.2% / 56.8% / 69.8% |
| Alavanca (c) | (c.2) Sharingan 8s/16s 1.12x +7%esq +15%vel | Tenketsu 4hits/1.2s/14s imu | **DESCARTADA** | 372.1 | 56.8-64.3% (Δ7.5) | 11.2-80.4% (Δ69.3) | 46.5-68.0% (Δ21.5) | 43.4-65.7% (Δ22.2) | 15.3-48.6% (Δ33.3) | 41.5% / 47.2% / 55.9% / 75.0% |
| Alavanca (c) | (c.3) Sharingan 10s/18s 1.09x +6.5%esq +14%vel | Tenketsu 4hits/1.1s/14s imu | **DESCARTADA** | 379.6 | 54.6-64.2% (Δ9.6) | 11.6-80.7% (Δ69.1) | 46.7-69.5% (Δ22.8) | 43.4-67.3% (Δ23.9) | 15.0-50.2% (Δ35.2) | 41.2% / 47.2% / 57.4% / 72.4% |
| Alavanca (c) | (c.4) Sharingan 9s/18s 1.08x +6.5%esq +15%vel | Tenketsu 3hits/1.1s/13s imu | **DESCARTADA** | 358.7 | 51.3-63.3% (Δ12.0) | 14.1-78.9% (Δ64.8) | 48.4-69.9% (Δ21.5) | 44.1-66.8% (Δ22.7) | 15.3-51.1% (Δ35.7) | 40.7% / 47.2% / 60.1% / 71.0% |
| Alavanca (c) | (c.5) Sharingan 10s/20s 1.08x +7%esq +14%vel | Tenketsu 4hits/1.4s/12.5s imu | **DESCARTADA** | 361.4 | 50.6-64.0% (Δ13.4) | 14.1-81.5% (Δ67.4) | 46.1-69.3% (Δ23.3) | 43.4-66.3% (Δ22.9) | 15.0-51.0% (Δ36.1) | 43.9% / 47.2% / 58.2% / 68.2% |

## Verificação das Metas Relaxadas (Item 2)
- **WR 40%–60% em todas as faixas:** NÃO ATINGIDA
- **Variação entre faixas <= 15 p.p.:** NÃO ATINGIDA
- **Counters médios 55%–65%:** PARCIAL / NÃO ATINGIDA

### Lista de Metas Não Atingidas
- WR Geral Sem Clã em 50 pts = 14.5% (meta 40.0%–60.0%)
- WR Geral Sem Clã em 100 pts = 13.1% (meta 40.0%–60.0%)
- WR Geral Sem Clã em 200 pts = 40.0% (meta 40.0%–60.0%)
- Variação entre faixas de Sem Clã = 33.6 p.p. (meta <= 15.0 p.p.)
- WR Geral Uchiha em 50 pts = 66.6% (meta 40.0%–60.0%)
- WR Geral Uchiha em 100 pts = 65.6% (meta 40.0%–60.0%)
- WR Geral Uchiha em 400 pts = 60.3% (meta 40.0%–60.0%)
- WR Geral Hyuga em 50 pts = 83.4% (meta 40.0%–60.0%)
- WR Geral Hyuga em 100 pts = 67.3% (meta 40.0%–60.0%)
- WR Geral Hyuga em 200 pts = 31.2% (meta 40.0%–60.0%)
- WR Geral Hyuga em 400 pts = 23.5% (meta 40.0%–60.0%)
- Variação entre faixas de Hyuga = 59.9 p.p. (meta <= 15.0 p.p.)
- WR Geral Uzumaki em 200 pts = 62.4% (meta 40.0%–60.0%)
- WR Geral Uzumaki em 400 pts = 64.1% (meta 40.0%–60.0%)
- Variação entre faixas de Uzumaki = 19.5 p.p. (meta <= 15.0 p.p.)
- Variação entre faixas de Senju = 16.4 p.p. (meta <= 15.0 p.p.)
- Counter Senju > Uzumaki: média 47.2% (50:46.0%, 100:46.1%, 200:54.5%, 400:42.4%) fora de 55.0%–65.0%
- Counter Uzumaki > Uchiha: média 51.0% (50:39.0%, 100:52.2%, 200:55.6%, 400:57.1%) fora de 55.0%–65.0%
- Counter Uchiha > Hyuga: média 65.5% (50:50.2%, 100:62.3%, 200:73.8%, 400:75.8%) fora de 55.0%–65.0%

---

## Matriz Simétrica dos 5 Clãs — Mesmo Orçamento de TP (`+35% TP` Sem Clã, 2000 duelos/par)

### Faixa 50 pts (Clãs = 50 pts | Sem Clã = 58 pts com +35% TP)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 oponentes)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (15.5s) | 15.8% (13.7s) | 1.0% (13.1s) | 19.6% (15.9s) | 21.6% (15.7s) | **14.5%** |
| **Uchiha** | 84.2% (13.7s) | 50.0% (14.7s) | 49.8% (12.8s) | 60.2% (14.1s) | 72.2% (14.9s) | **66.6%** |
| **Hyuga** | 99.0% (13.1s) | 50.2% (12.8s) | 50.0% (12.9s) | 98.2% (12.8s) | 86.4% (13.8s) | **83.4%** |
| **Uzumaki** | 80.3% (15.9s) | 39.8% (14.1s) | 1.8% (12.8s) | 50.0% (17.0s) | 56.4% (16.7s) | **44.6%** |
| **Senju** | 78.4% (15.7s) | 27.8% (14.9s) | 13.6% (13.8s) | 43.6% (16.7s) | 50.0% (16.3s) | **40.9%** |

### Faixa 100 pts (Clãs = 100 pts | Sem Clã = 116 pts com +35% TP)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 oponentes)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (16.7s) | 15.8% (14.1s) | 8.2% (14.6s) | 12.1% (17.5s) | 16.3% (17.6s) | **13.1%** |
| **Uchiha** | 84.2% (14.1s) | 50.0% (13.3s) | 62.5% (13.2s) | 51.5% (15.5s) | 64.2% (15.5s) | **65.6%** |
| **Hyuga** | 91.8% (14.6s) | 37.5% (13.2s) | 50.0% (14.2s) | 72.5% (15.3s) | 67.2% (16.2s) | **67.3%** |
| **Uzumaki** | 87.9% (17.5s) | 48.5% (15.5s) | 27.5% (15.3s) | 50.0% (19.8s) | 54.6% (19.7s) | **54.6%** |
| **Senju** | 83.7% (17.6s) | 35.8% (15.5s) | 32.8% (16.2s) | 45.4% (19.7s) | 50.0% (19.9s) | **49.4%** |

### Faixa 200 pts (Clãs = 200 pts | Sem Clã = 232 pts com +35% TP)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 oponentes)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (18.8s) | 36.4% (16.3s) | 75.6% (17.6s) | 23.8% (18.7s) | 24.2% (20.5s) | **40.0%** |
| **Uchiha** | 63.6% (16.3s) | 50.0% (19.6s) | 72.3% (15.6s) | 46.1% (16.2s) | 54.7% (17.3s) | **59.2%** |
| **Hyuga** | 24.4% (17.6s) | 27.7% (15.6s) | 50.0% (18.4s) | 27.5% (17.1s) | 45.4% (20.1s) | **31.2%** |
| **Uzumaki** | 76.2% (18.7s) | 53.9% (16.2s) | 72.5% (17.1s) | 50.0% (19.7s) | 46.8% (21.1s) | **62.4%** |
| **Senju** | 75.8% (20.5s) | 45.3% (17.3s) | 54.6% (20.1s) | 53.2% (21.1s) | 50.0% (23.5s) | **57.2%** |

### Faixa 400 pts (Clãs = 400 pts | Sem Clã = 465 pts com +35% TP)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 oponentes)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (26.7s) | 38.3% (22.4s) | 78.7% (23.5s) | 31.7% (26.7s) | 38.2% (30.1s) | **46.7%** |
| **Uchiha** | 61.7% (22.4s) | 50.0% (26.0s) | 77.3% (21.0s) | 44.7% (22.5s) | 57.6% (25.5s) | **60.3%** |
| **Hyuga** | 21.3% (23.5s) | 22.7% (21.0s) | 50.0% (23.9s) | 24.9% (22.9s) | 25.1% (26.3s) | **23.5%** |
| **Uzumaki** | 68.3% (26.7s) | 55.3% (22.5s) | 75.2% (22.9s) | 50.0% (26.9s) | 57.7% (30.2s) | **64.1%** |
| **Senju** | 61.8% (30.1s) | 42.4% (25.5s) | 74.8% (26.3s) | 42.3% (30.2s) | 50.0% (34.6s) | **55.3%** |

## Matriz dos 4 Clãs — Mesma Faixa de Pontos (Ciclo de Counters, 2000 duelos/par)

### Faixa 50 pts (4 Clãs)

| Clã A \ Clã B | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: |
| **Uchiha** | 50.0% (14.7s) | 50.2% (12.8s) | 61.0% (14.1s) | 70.2% (14.9s) | **60.5%** |
| **Hyuga** | 49.8% (12.8s) | 50.0% (12.8s) | 98.2% (12.9s) | 83.7% (13.8s) | **77.2%** |
| **Uzumaki** | 39.0% (14.1s) | 1.8% (12.9s) | 50.0% (16.9s) | 54.0% (16.6s) | **31.6%** |
| **Senju** | 29.8% (14.9s) | 16.3% (13.8s) | 46.0% (16.6s) | 50.0% (16.3s) | **30.7%** |

### Faixa 100 pts (4 Clãs)

| Clã A \ Clã B | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: |
| **Uchiha** | 50.0% (13.3s) | 62.3% (13.2s) | 47.8% (15.5s) | 66.7% (15.5s) | **58.9%** |
| **Hyuga** | 37.7% (13.2s) | 50.0% (14.1s) | 73.7% (15.3s) | 69.8% (16.2s) | **60.4%** |
| **Uzumaki** | 52.2% (15.5s) | 26.3% (15.3s) | 50.0% (19.8s) | 53.9% (19.7s) | **44.1%** |
| **Senju** | 33.3% (15.5s) | 30.2% (16.2s) | 46.1% (19.7s) | 50.0% (19.8s) | **36.6%** |

### Faixa 200 pts (4 Clãs)

| Clã A \ Clã B | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: |
| **Uchiha** | 50.0% (19.6s) | 73.8% (15.6s) | 44.4% (16.3s) | 55.6% (17.3s) | **57.9%** |
| **Hyuga** | 26.2% (15.6s) | 50.0% (18.4s) | 25.9% (17.0s) | 43.5% (20.1s) | **31.9%** |
| **Uzumaki** | 55.6% (16.3s) | 74.2% (17.0s) | 50.0% (19.7s) | 45.5% (21.3s) | **58.4%** |
| **Senju** | 44.4% (17.3s) | 56.5% (20.1s) | 54.5% (21.3s) | 50.0% (23.5s) | **51.8%** |

### Faixa 400 pts (4 Clãs)

| Clã A \ Clã B | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: |
| **Uchiha** | 50.0% (25.9s) | 75.8% (21.2s) | 42.9% (22.5s) | 56.0% (25.4s) | **58.2%** |
| **Hyuga** | 24.2% (21.2s) | 50.0% (23.9s) | 24.4% (22.9s) | 24.2% (26.1s) | **24.3%** |
| **Uzumaki** | 57.1% (22.5s) | 75.6% (22.9s) | 50.0% (27.0s) | 57.6% (30.1s) | **63.5%** |
| **Senju** | 44.0% (25.4s) | 75.8% (26.1s) | 42.4% (30.1s) | 50.0% (34.5s) | **54.1%** |

---

## Estabilidade Entre Faixas: Bônus Fixo `+12` vs Escalonado (`0 + 6%`)

| Modelo de Bônus | Clã | 50 pts | 100 pts | 200 pts | 400 pts | Variação (Máx−Mín) |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: |
| Bônus Fixo +12 | **Sem Clã** | 14.5% | 13.1% | 40.0% | 46.7% | **33.6 p.p.** |
| Bônus Fixo +12 | **Uchiha** | 66.6% | 65.6% | 59.2% | 60.3% | **7.4 p.p.** |
| Bônus Fixo +12 | **Hyuga** | 83.4% | 67.3% | 31.2% | 23.5% | **59.9 p.p.** |
| Bônus Fixo +12 | **Uzumaki** | 44.6% | 54.6% | 62.4% | 64.1% | **19.5 p.p.** |
| Bônus Fixo +12 | **Senju** | 40.9% | 49.4% | 57.2% | 55.3% | **16.3 p.p.** |
| Escalonado (0 + 6%) | **Sem Clã** | 14.5% | 13.1% | 40.0% | 46.7% | **33.6 p.p.** |
| Escalonado (0 + 6%) | **Uchiha** | 66.6% | 65.6% | 59.2% | 60.3% | **7.4 p.p.** |
| Escalonado (0 + 6%) | **Hyuga** | 83.4% | 67.3% | 31.2% | 23.5% | **59.9 p.p.** |
| Escalonado (0 + 6%) | **Uzumaki** | 44.6% | 54.6% | 62.4% | 64.1% | **19.5 p.p.** |
| Escalonado (0 + 6%) | **Senju** | 40.9% | 49.4% | 57.2% | 55.3% | **16.3 p.p.** |

---

## 3 Builds por Clã (200 pts — Atual, Dano e Defesa)

| Clã | WR Atual | Melhor Build (Stats) | WR Melhor | Pior Build (Stats) | WR Pior | Amplitude |
| :--- | ---: | :--- | ---: | :--- | ---: | ---: |
| **Sem Clã** | 50.4% | Dano (42/58/35/42/55) | **57.1%** | Defesa (97/51/28/33/23) | 1.0% | 56.1 p.p. |
| **Uchiha** | 71.0% | Atual (52/22/31/42/65) | **71.0%** | Defesa (80/22/33/32/45) | 56.3% | 14.7 p.p. |
| **Hyuga** | 49.1% | Defesa (91/54/22/45/0) | **55.2%** | Dano (31/94/38/49/0) | 31.6% | 23.6 p.p. |
| **Uzumaki** | 73.7% | Atual (56/37/24/49/46) | **73.7%** | Defesa (86/31/20/45/30) | 43.8% | 29.9 p.p. |
| **Senju** | 66.7% | Atual (56/42/29/42/43) | **66.7%** | Defesa (88/42/21/34/27) | 12.0% | 54.8 p.p. |

---

## Ablação por Clã (200 pts — 2000 duelos/par)

| Clã | Configuração Testada | WR Geral | Δ WR (p.p.) |
| :--- | :--- | ---: | ---: |
| **Uchiha** | Baseline Uchiha | **60.6%** | +0.0 |
| **Uchiha** | - Sem Sharingan | **41.6%** | -19.0 |
| **Uchiha** | - Sem Passiva Instinto Uchiha | **51.3%** | -9.3 |
| **Uchiha** | - Sem Bônus de Atributo do Clã | **42.7%** | -17.9 |
| **Hyuga** | Baseline Hyuga | **32.5%** | +0.0 |
| **Hyuga** | - Sem Selamento de Tenketsu | **7.4%** | -25.0 |
| **Hyuga** | - Sem Byakugan (ativo completo) | **0.2%** | -32.3 |
| **Hyuga** | - Sem Passiva Fluxo Tenketsu | **15.2%** | -17.2 |
| **Uzumaki** | Baseline Uzumaki | **62.3%** | +0.0 |
| **Uzumaki** | - Sem Correntes Adamantinas | **11.6%** | -50.8 |
| **Uzumaki** | - Sem Fraqueza/Supressão das Correntes | **24.2%** | -38.1 |
| **Uzumaki** | - Sem Passiva Linhagem Vital | **44.1%** | -18.2 |
| **Senju** | Baseline Senju | **57.0%** | +0.0 |
| **Senju** | - Sem Vitalidade Senju (skill completa) | **22.2%** | -34.8 |
| **Senju** | - Sem Resistance I | **48.1%** | -8.9 |
| **Senju** | - Sem Passiva Herança Ashura | **32.3%** | -24.8 |
| **Sem Clã** | Baseline Sem Clã (+35% TP) | **37.7%** | +0.0 |
| **Sem Clã** | - Sem Vantagem de TP (+0% TP) | **2.6%** | -35.0 |
| **Sem Clã** | - Com +20% TP atual | **19.6%** | -18.0 |