# Última Simulação de Clãs — Proposta 3A Pura (NÃO alterado no mod)

> Gerado por [`scripts/simulate_phase3a.py`](../scripts/simulate_phase3a.py) (`--clans-final`) com **`PARAMS_3A` pura**, **`p = 0.25`**, **`2000` duelos/par**, semente fixa (`80000+` / `90000+`), zero dano interno (`byakugan_true_target_hp_pct = 0`), zero multiplicador de TP. **Nenhum arquivo do mod foi alterado.**

## Precisão Estatística (N = 2000 duelos/par)
- Erro padrão máximo por par (`WR = 50%`, `N = 2000`): **`±1.12 p.p.`** → **IC 95% = `±2.19 p.p.`** (`±1.75 p.p.` quando `WR = 20%` ou `80%`).
- Erro no WR Geral por faixa (média contra 4 clãs, `N = 8000` duelos): **IC 95% = `±1.10 p.p.`**.

## Caso 1 — Sem Clã `1,00` (+0 pontos extras, sem TP mult)

### Resumo WR Geral, Build Vencedora (Melhor Resposta) e Amplitude (Melhor − Pior Build)

| Faixa | Clã | Build Vencedora (IBR) | WR Geral | Pior Build (vs BR) | WR Pior | Amplitude (Melhor−Pior) | Melhor vs Todas 16 Builds |
| ---: | :--- | :--- | ---: | :--- | ---: | ---: | :--- |
| 50 | **Sem Clã** | `Atual` | **8.7%** | `Mista` | 0.0% | **8.7 p.p.** | `Atual` (amp 45.6 p.p.) |
| 50 | **Uchiha** | `Atual` | **84.1%** | `Defesa` | 5.2% | **79.0 p.p.** | `Atual` (amp 49.1 p.p.) |
| 50 | **Hyuga** | `Defesa` | **59.7%** | `Mista` | 0.5% | **59.2 p.p.** | `Defesa` (amp 62.1 p.p.) |
| 50 | **Uzumaki** | `Dano` | **36.5%** | `Mista` | 0.0% | **36.5 p.p.** | `Defesa` (amp 66.3 p.p.) |
| 50 | **Senju** | `Defesa` | **61.0%** | `Mista` | 30.3% | **30.6 p.p.** | `Defesa` (amp 19.8 p.p.) |
| 100 | **Sem Clã** | `Dano` | **0.6%** | `Defesa` | 0.4% | **0.2 p.p.** | `Atual` (amp 1.7 p.p.) |
| 100 | **Uchiha** | `Dano` | **89.0%** | `Defesa` | 22.7% | **66.3 p.p.** | `Dano` (amp 69.4 p.p.) |
| 100 | **Hyuga** | `Atual` | **54.0%** | `Defesa` | 27.6% | **26.5 p.p.** | `Atual` (amp 43.8 p.p.) |
| 100 | **Uzumaki** | `Dano` | **74.8%** | `Defesa` | 34.5% | **40.4 p.p.** | `Dano` (amp 35.0 p.p.) |
| 100 | **Senju** | `Dano` | **31.5%** | `Mista` | 28.9% | **2.6 p.p.** | `Dano` (amp 5.0 p.p.) |
| 200 | **Sem Clã** | `Mista` | **5.8%** | `Defesa` | 0.6% | **5.2 p.p.** | `Mista` (amp 15.2 p.p.) |
| 200 | **Uchiha** | `Dano` | **46.6%** | `Defesa` | 5.6% | **41.0 p.p.** | `Dano` (amp 52.5 p.p.) |
| 200 | **Hyuga** | `Defesa` | **90.1%** | `Mista` | 28.6% | **61.5 p.p.** | `Defesa` (amp 55.0 p.p.) |
| 200 | **Uzumaki** | `Mista` | **53.3%** | `Defesa` | 20.9% | **32.4 p.p.** | `Mista` (amp 24.8 p.p.) |
| 200 | **Senju** | `Mista` | **54.2%** | `Defesa` | 20.1% | **34.1 p.p.** | `Mista` (amp 30.6 p.p.) |
| 400 | **Sem Clã** | `Mista` | **3.2%** | `Dano` | 0.3% | **3.0 p.p.** | `Defesa` (amp 11.6 p.p.) |
| 400 | **Uchiha** | `Dano` | **64.5%** | `Defesa` | 20.8% | **43.7 p.p.** | `Dano` (amp 46.0 p.p.) |
| 400 | **Hyuga** | `Defesa` | **87.9%** | `Mista` | 12.2% | **75.7 p.p.** | `Defesa` (amp 80.3 p.p.) |
| 400 | **Uzumaki** | `Dano` | **43.0%** | `Defesa` | 30.0% | **13.0 p.p.** | `Dano` (amp 9.2 p.p.) |
| 400 | **Senju** | `Atual` | **51.3%** | `Defesa` | 32.2% | **19.1 p.p.** | `Atual` (amp 18.3 p.p.) |

### Matriz 5 Clãs — Faixa 50 pts (Caso 1)

| Clã A (Build) \ Clã B | Sem Clã (`Atual`) | Uchiha (`Atual`) | Hyuga (`Defesa`) | Uzumaki (`Dano`) | Senju (`Defesa`) | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** (`Atual`) | — | 4.8% (11.8s) | 0.1% (13.6s) | 29.9% (12.0s) | 0.1% (16.1s) | **8.7%** |
| **Uchiha** (`Atual`) | 95.2% (11.8s) | — | 82.0% (13.8s) | 77.5% (11.7s) | 81.8% (16.0s) | **84.1%** |
| **Hyuga** (`Defesa`) | 99.9% (13.6s) | 18.0% (13.8s) | — | 68.0% (13.8s) | 53.0% (18.9s) | **59.7%** |
| **Uzumaki** (`Dano`) | 70.0% (12.0s) | 22.5% (11.7s) | 32.0% (13.8s) | — | 21.3% (15.9s) | **36.5%** |
| **Senju** (`Defesa`) | 99.8% (16.1s) | 18.2% (16.0s) | 47.0% (18.9s) | 78.7% (15.9s) | — | **61.0%** |

### Matriz 5 Clãs — Faixa 100 pts (Caso 1)

| Clã A (Build) \ Clã B | Sem Clã (`Dano`) | Uchiha (`Dano`) | Hyuga (`Atual`) | Uzumaki (`Dano`) | Senju (`Dano`) | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** (`Dano`) | — | 0.1% (8.8s) | 0.0% (12.7s) | 0.0% (9.0s) | 2.4% (11.5s) | **0.6%** |
| **Uchiha** (`Dano`) | 99.8% (8.8s) | — | 76.2% (10.9s) | 88.3% (13.2s) | 91.7% (9.8s) | **89.0%** |
| **Hyuga** (`Atual`) | 100.0% (12.7s) | 23.8% (10.9s) | — | 10.3% (11.1s) | 82.1% (14.3s) | **54.0%** |
| **Uzumaki** (`Dano`) | 100.0% (9.0s) | 11.7% (13.2s) | 89.7% (11.1s) | — | 97.8% (10.3s) | **74.8%** |
| **Senju** (`Dano`) | 97.7% (11.5s) | 8.3% (9.8s) | 17.9% (14.3s) | 2.2% (10.3s) | — | **31.5%** |

### Matriz 5 Clãs — Faixa 200 pts (Caso 1)

| Clã A (Build) \ Clã B | Sem Clã (`Mista`) | Uchiha (`Dano`) | Hyuga (`Defesa`) | Uzumaki (`Mista`) | Senju (`Mista`) | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** (`Mista`) | — | 17.9% (13.2s) | 0.0% (19.1s) | 3.5% (15.6s) | 1.9% (16.8s) | **5.8%** |
| **Uchiha** (`Dano`) | 82.2% (13.2s) | — | 31.1% (17.0s) | 40.0% (13.6s) | 33.1% (15.1s) | **46.6%** |
| **Hyuga** (`Defesa`) | 100.0% (19.1s) | 69.0% (17.0s) | — | 91.5% (22.9s) | 100.0% (22.9s) | **90.1%** |
| **Uzumaki** (`Mista`) | 96.5% (15.6s) | 60.0% (13.6s) | 8.5% (22.9s) | — | 48.2% (18.4s) | **53.3%** |
| **Senju** (`Mista`) | 98.2% (16.8s) | 66.8% (15.1s) | 0.0% (22.9s) | 51.8% (18.4s) | — | **54.2%** |

### Matriz 5 Clãs — Faixa 400 pts (Caso 1)

| Clã A (Build) \ Clã B | Sem Clã (`Mista`) | Uchiha (`Dano`) | Hyuga (`Defesa`) | Uzumaki (`Dano`) | Senju (`Atual`) | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** (`Mista`) | — | 7.2% (16.3s) | 0.0% (24.2s) | 4.8% (17.2s) | 0.9% (23.2s) | **3.2%** |
| **Uchiha** (`Dano`) | 92.8% (16.3s) | — | 20.9% (22.2s) | 94.0% (19.8s) | 50.5% (19.6s) | **64.5%** |
| **Hyuga** (`Defesa`) | 100.0% (24.2s) | 79.2% (22.2s) | — | 72.6% (24.6s) | 100.0% (30.9s) | **87.9%** |
| **Uzumaki** (`Dano`) | 95.2% (17.2s) | 6.0% (19.8s) | 27.4% (24.6s) | — | 43.4% (20.7s) | **43.0%** |
| **Senju** (`Atual`) | 99.1% (23.2s) | 49.5% (19.6s) | 0.0% (30.9s) | 56.6% (20.7s) | — | **51.3%** |

## Caso 2 — Sem Clã `+12 pontos livres` (distribuídos pela melhor build, sem TP mult)

### Resumo WR Geral, Build Vencedora (Melhor Resposta) e Amplitude (Melhor − Pior Build)

| Faixa | Clã | Build Vencedora (IBR) | WR Geral | Pior Build (vs BR) | WR Pior | Amplitude (Melhor−Pior) | Melhor vs Todas 16 Builds |
| ---: | :--- | :--- | ---: | :--- | ---: | ---: | :--- |
| 50 | **Sem Clã** | `Defesa` | **77.0%** | `Mista` | 7.0% | **69.9 p.p.** | `Defesa` (amp 60.0 p.p.) |
| 50 | **Uchiha** | `Atual` | **74.6%** | `Defesa` | 5.3% | **69.3 p.p.** | `Atual` (amp 59.0 p.p.) |
| 50 | **Hyuga** | `Defesa` | **36.4%** | `Mista` | 0.5% | **35.8 p.p.** | `Defesa` (amp 58.9 p.p.) |
| 50 | **Uzumaki** | `Dano` | **25.0%** | `Mista` | 0.0% | **25.0 p.p.** | `Defesa` (amp 55.0 p.p.) |
| 50 | **Senju** | `Dano` | **37.0%** | `Mista` | 13.5% | **23.5 p.p.** | `Defesa` (amp 21.6 p.p.) |
| 100 | **Sem Clã** | `Defesa` | **4.5%** | `Mista` | 0.9% | **4.3 p.p.** | `Defesa` (amp 18.5 p.p.) |
| 100 | **Uchiha** | `Dano` | **88.6%** | `Defesa` | 0.7% | **87.8 p.p.** | `Dano` (amp 85.8 p.p.) |
| 100 | **Hyuga** | `Atual` | **57.0%** | `Defesa` | 4.3% | **52.7 p.p.** | `Atual` (amp 58.1 p.p.) |
| 100 | **Uzumaki** | `Dano` | **74.1%** | `Defesa` | 22.4% | **51.7 p.p.** | `Dano` (amp 39.1 p.p.) |
| 100 | **Senju** | `Mista` | **25.8%** | `Atual` | 24.6% | **2.2 p.p.** | `Mista` (amp 4.5 p.p.) |
| 200 | **Sem Clã** | `Mista` | **9.9%** | `Dano` | 1.3% | **8.6 p.p.** | `Mista` (amp 23.9 p.p.) |
| 200 | **Uchiha** | `Dano` | **44.7%** | `Defesa` | 1.5% | **43.1 p.p.** | `Atual` (amp 59.9 p.p.) |
| 200 | **Hyuga** | `Defesa` | **90.1%** | `Mista` | 23.5% | **66.7 p.p.** | `Defesa` (amp 61.8 p.p.) |
| 200 | **Uzumaki** | `Mista` | **52.2%** | `Defesa` | 14.2% | **38.0 p.p.** | `Mista` (amp 26.3 p.p.) |
| 200 | **Senju** | `Atual` | **53.2%** | `Defesa` | 13.1% | **40.1 p.p.** | `Mista` (amp 33.2 p.p.) |
| 400 | **Sem Clã** | `Mista` | **4.7%** | `Dano` | 0.5% | **4.2 p.p.** | `Defesa` (amp 20.4 p.p.) |
| 400 | **Uchiha** | `Dano` | **63.8%** | `Defesa` | 17.4% | **46.4 p.p.** | `Dano` (amp 48.7 p.p.) |
| 400 | **Hyuga** | `Defesa` | **87.9%** | `Mista` | 9.5% | **78.5 p.p.** | `Defesa` (amp 83.2 p.p.) |
| 400 | **Uzumaki** | `Dano` | **42.4%** | `Defesa` | 29.7% | **12.8 p.p.** | `Dano` (amp 9.0 p.p.) |
| 400 | **Senju** | `Atual` | **51.1%** | `Defesa` | 31.7% | **19.4 p.p.** | `Atual` (amp 19.0 p.p.) |

### Matriz 5 Clãs — Faixa 50 pts (Caso 2)

| Clã A (Build) \ Clã B | Sem Clã (`Defesa`) | Uchiha (`Atual`) | Hyuga (`Defesa`) | Uzumaki (`Dano`) | Senju (`Dano`) | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** (`Defesa`) | — | 34.9% (14.5s) | 95.8% (16.6s) | 92.2% (14.0s) | 85.0% (13.4s) | **77.0%** |
| **Uchiha** (`Atual`) | 65.1% (14.5s) | — | 82.0% (13.8s) | 77.5% (11.7s) | 73.9% (11.2s) | **74.6%** |
| **Hyuga** (`Defesa`) | 4.2% (16.6s) | 18.0% (13.8s) | — | 68.0% (13.8s) | 55.4% (13.1s) | **36.4%** |
| **Uzumaki** (`Dano`) | 7.8% (14.0s) | 22.5% (11.7s) | 32.0% (13.8s) | — | 37.9% (11.1s) | **25.0%** |
| **Senju** (`Dano`) | 15.0% (13.4s) | 26.1% (11.2s) | 44.6% (13.1s) | 62.1% (11.1s) | — | **37.0%** |

### Matriz 5 Clãs — Faixa 100 pts (Caso 2)

| Clã A (Build) \ Clã B | Sem Clã (`Defesa`) | Uchiha (`Dano`) | Hyuga (`Atual`) | Uzumaki (`Dano`) | Senju (`Mista`) | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** (`Defesa`) | — | 1.4% (12.8s) | 4.2% (18.7s) | 0.1% (14.4s) | 12.4% (20.6s) | **4.5%** |
| **Uchiha** (`Dano`) | 98.5% (12.8s) | — | 76.2% (10.9s) | 88.3% (13.2s) | 91.2% (12.2s) | **88.6%** |
| **Hyuga** (`Atual`) | 95.8% (18.7s) | 23.8% (10.9s) | — | 10.3% (11.1s) | 98.1% (17.0s) | **57.0%** |
| **Uzumaki** (`Dano`) | 100.0% (14.4s) | 11.7% (13.2s) | 89.7% (11.1s) | — | 95.0% (13.2s) | **74.1%** |
| **Senju** (`Mista`) | 87.5% (20.6s) | 8.8% (12.2s) | 1.9% (17.0s) | 5.0% (13.2s) | — | **25.8%** |

### Matriz 5 Clãs — Faixa 200 pts (Caso 2)

| Clã A (Build) \ Clã B | Sem Clã (`Mista`) | Uchiha (`Dano`) | Hyuga (`Defesa`) | Uzumaki (`Mista`) | Senju (`Atual`) | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** (`Mista`) | — | 24.9% (13.1s) | 0.0% (19.6s) | 8.8% (15.9s) | 5.8% (17.1s) | **9.9%** |
| **Uchiha** (`Dano`) | 75.1% (13.1s) | — | 31.1% (17.0s) | 40.0% (13.6s) | 32.5% (15.0s) | **44.7%** |
| **Hyuga** (`Defesa`) | 100.0% (19.6s) | 69.0% (17.0s) | — | 91.5% (22.9s) | 100.0% (22.4s) | **90.1%** |
| **Uzumaki** (`Mista`) | 91.2% (15.9s) | 60.0% (13.6s) | 8.5% (22.9s) | — | 49.1% (18.2s) | **52.2%** |
| **Senju** (`Atual`) | 94.2% (17.1s) | 67.5% (15.0s) | 0.0% (22.4s) | 50.9% (18.2s) | — | **53.2%** |

### Matriz 5 Clãs — Faixa 400 pts (Caso 2)

| Clã A (Build) \ Clã B | Sem Clã (`Mista`) | Uchiha (`Dano`) | Hyuga (`Defesa`) | Uzumaki (`Dano`) | Senju (`Atual`) | **WR Geral** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** (`Mista`) | — | 10.1% (16.5s) | 0.0% (24.7s) | 7.1% (17.3s) | 1.6% (23.6s) | **4.7%** |
| **Uchiha** (`Dano`) | 89.9% (16.5s) | — | 20.9% (22.2s) | 94.0% (19.8s) | 50.5% (19.6s) | **63.8%** |
| **Hyuga** (`Defesa`) | 100.0% (24.7s) | 79.2% (22.2s) | — | 72.6% (24.6s) | 100.0% (30.9s) | **87.9%** |
| **Uzumaki** (`Dano`) | 92.9% (17.3s) | 6.0% (19.8s) | 27.4% (24.6s) | — | 43.4% (20.7s) | **42.4%** |
| **Senju** (`Atual`) | 98.3% (23.6s) | 49.5% (19.6s) | 0.0% (30.9s) | 56.6% (20.7s) | — | **51.1%** |
