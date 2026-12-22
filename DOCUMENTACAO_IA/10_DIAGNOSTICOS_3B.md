# Diagnósticos 3B (Somente Simulação — 2000 duelos/par, semente fixa)

> Gerado por [`scripts/simulate_phase3b_clans.py`](../scripts/simulate_phase3b_clans.py) (`--diagnose`) sobre o estado `(b.4)`. **Nenhum arquivo do mod foi alterado.**

## 1) Diagnóstico Hyuga em 400 pts (WR base = 23.5%)

### Ablação de Componentes + Build Defesa (400 pts, 2000 duelos/par)

| Configuração Hyuga | WR Geral | Δ WR vs Base | vs Sem Clã | vs Uchiha | vs Uzumaki | vs Senju |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| Baseline Hyuga (b.4) — Atual (100/148/82/82/0) | **23.3%** | +0.0 p.p. | 20.3% | 23.1% | 24.8% | 25.0% |
| - Sem Byakugan (ativo completo) | **0.0%** | -23.2 p.p. | 0.1% | 0.0% | 0.1% | 0.0% |
| - Sem Dreno de Chakra (Byakugan + Tenketsu) | **20.2%** | -3.0 p.p. | 21.6% | 24.4% | 24.9% | 10.1% |
| - Sem Palma / Punho Gentil interno (0.50% maxHP) | **2.3%** | -21.0 p.p. | 1.4% | 1.1% | 1.6% | 5.2% |
| - Sem Selamento de Tenketsu | **9.9%** | -13.4 p.p. | 13.4% | 3.9% | 16.9% | 5.4% |
| - Sem Passiva Fluxo Tenketsu (clã) | **7.6%** | -15.7 p.p. | 6.5% | 5.8% | 5.8% | 12.5% |
| - Sem Todas as Passivas do Hyuga | **0.0%** | -23.3 p.p. | 0.0% | 0.0% | 0.0% | 0.0% |
| - Sem Defesa 100/(100+X) dos adversários | **97.5%** | +74.2 p.p. | 99.2% | 94.5% | 97.2% | 99.2% |
| Build Defesa Hyuga (181/104/42/85/0) | **68.3%** | +45.0 p.p. | 83.2% | 22.8% | 72.5% | 94.7% |

### Telemetria de Chakra dos Oponentes em 400 pts (Hyuga Atual vs Cada Oponente)

| Oponente | CK Máx | Regen Passiva | Duração Média | Golpes Hyuga | Selamentos | CK Drenado | CK Mínimo | CK no Fim | % Lutas sem CK (<16) |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 1506 | 13.5/s | 23.6s | 34.2 | 2.00 | 983 | 202 | 204 | **0.5%** |
| **Uchiha** | 1558 | 13.9/s | 21.1s | 28.8 | 1.97 | 886 | 376 | 377 | **0.0%** |
| **Uzumaki** | 2052 | 15.4/s | 22.7s | 34.3 | 2.00 | 1342 | 396 | 397 | **0.0%** |
| **Senju** | 1558 | 13.9/s | 26.5s | 40.6 | 2.10 | 1128 | 43 | 45 | **58.0%** |

---

## 2) Diagnóstico Sem Clã — Comparação sem_cla_tp_mult (`1.00`, `1.20` e `1.35`, 2000 duelos/par)

| Cenário TP Sem Clã | 50 pts (pts Sem Clã) | 100 pts (pts Sem Clã) | 200 pts (pts Sem Clã) | 400 pts (pts Sem Clã) | Variação (Máx−Mín) |
| :--- | ---: | ---: | ---: | ---: | ---: |
| Sem multiplicador (`1.00`) | 0.0% (50 pts) | 0.2% (100 pts) | 3.0% (200 pts) | 1.4% (400 pts) | **3.0 p.p.** |
| Valor do mod (`1.20`) | 0.2% (55 pts) | 2.0% (109 pts) | 20.0% (219 pts) | 18.9% (438 pts) | **19.8 p.p.** |

### Matrizes Completas (5 Clãs) para `1.00` e `1.20` (2000 duelos/par)

#### sem_cla_tp_mult = 1.00 (Sem bônus TP)

| Faixa | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju |
| :--- | ---: | ---: | ---: | ---: | ---: |
| **50 pts** | 0.0% | 70.5% | 83.7% | 49.5% | 46.3% |
| **100 pts** | 0.2% | 69.3% | 69.3% | 57.6% | 53.5% |
| **200 pts** | 3.0% | 67.5% | 48.3% | 68.1% | 63.2% |
| **400 pts** | 1.4% | 69.6% | 42.2% | 71.9% | 64.9% |

#### sem_cla_tp_mult = 1.20 (Valor do mod)

| Faixa | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju |
| :--- | ---: | ---: | ---: | ---: | ---: |
| **50 pts** | 0.2% | 70.5% | 83.7% | 49.4% | 46.2% |
| **100 pts** | 2.0% | 68.3% | 69.1% | 57.4% | 53.2% |
| **200 pts** | 20.0% | 63.9% | 38.8% | 66.0% | 61.3% |
| **400 pts** | 18.9% | 66.0% | 32.3% | 70.0% | 62.8% |
