# Auditoria & Correções da Simulação — Parte B

> Gerado por [`scripts/simulate_phase3b_audit.py`](../scripts/simulate_phase3b_audit.py).

## B.1 Matriz de Clãs 3A SEM o Perk +15% do Sem Clã

### Cenário 1: Mesma Faixa de Pontos (Sem Clã = +0 bônus de combate)

#### Faixa 50 Pontos

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (12.9s) | 7.0% (11.9s) | 85.5% (13.1s) | 81.0% (15.9s) | 20.0% (14.5s) | **48.4%** |
| **Uchiha** | 93.0% (11.9s) | 50.0% (15.6s) | 95.0% (11.8s) | 100.0% (13.3s) | 87.5% (13.8s) | **93.9%** |
| **Hyuga** | 14.5% (13.1s) | 5.0% (11.8s) | 50.0% (13.4s) | 19.0% (16.2s) | 11.5% (14.7s) | **12.5%** |
| **Uzumaki** | 19.0% (15.9s) | 0.0% (13.3s) | 81.0% (16.2s) | 50.0% (19.4s) | 10.5% (17.3s) | **27.6%** |
| **Senju** | 80.0% (14.5s) | 12.5% (13.8s) | 88.5% (14.7s) | 89.5% (17.3s) | 50.0% (16.9s) | **67.6%** |

#### Faixa 100 Pontos

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (14.9s) | 0.0% (10.6s) | 0.0% (14.0s) | 1.5% (14.8s) | 0.5% (16.0s) | **0.5%** |
| **Uchiha** | 100.0% (10.6s) | 50.0% (14.9s) | 47.5% (13.0s) | 80.5% (12.8s) | 79.5% (14.2s) | **76.9%** |
| **Hyuga** | 100.0% (14.0s) | 52.5% (13.0s) | 50.0% (15.9s) | 60.0% (16.5s) | 92.5% (18.2s) | **76.2%** |
| **Uzumaki** | 98.5% (14.8s) | 19.5% (12.8s) | 40.0% (16.5s) | 50.0% (16.5s) | 76.0% (18.1s) | **58.5%** |
| **Senju** | 99.5% (16.0s) | 20.5% (14.2s) | 7.5% (18.2s) | 24.0% (18.1s) | 50.0% (20.1s) | **37.9%** |

#### Faixa 200 Pontos

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (18.6s) | 0.0% (14.6s) | 1.0% (19.0s) | 0.0% (15.5s) | 0.0% (16.8s) | **0.2%** |
| **Uchiha** | 100.0% (14.6s) | 50.0% (20.7s) | 60.0% (16.9s) | 50.0% (15.0s) | 48.5% (16.6s) | **64.6%** |
| **Hyuga** | 99.0% (19.0s) | 40.0% (16.9s) | 50.0% (20.8s) | 23.0% (17.7s) | 72.5% (21.6s) | **58.6%** |
| **Uzumaki** | 100.0% (15.5s) | 50.0% (15.0s) | 77.0% (17.7s) | 50.0% (16.1s) | 33.5% (17.6s) | **65.1%** |
| **Senju** | 100.0% (16.8s) | 51.5% (16.6s) | 27.5% (21.6s) | 66.5% (17.6s) | 50.0% (19.4s) | **61.4%** |

#### Faixa 400 Pontos

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (23.5s) | 4.5% (19.2s) | 8.0% (25.0s) | 1.0% (21.5s) | 0.0% (23.3s) | **3.4%** |
| **Uchiha** | 95.5% (19.2s) | 50.0% (28.3s) | 60.5% (22.0s) | 52.5% (19.9s) | 31.0% (22.8s) | **59.9%** |
| **Hyuga** | 92.0% (25.0s) | 39.5% (22.0s) | 50.0% (27.8s) | 27.0% (24.9s) | 50.0% (29.4s) | **52.1%** |
| **Uzumaki** | 99.0% (21.5s) | 47.5% (19.9s) | 73.0% (24.9s) | 50.0% (22.6s) | 26.5% (25.2s) | **61.5%** |
| **Senju** | 100.0% (23.3s) | 69.0% (22.8s) | 50.0% (29.4s) | 73.5% (25.2s) | 50.0% (30.5s) | **73.1%** |

### Cenário 2: Mesmo Orçamento de TP (Sem Clã usa +20% TP real para comprar mais pontos)

#### Orçamento 2650 TP (Clãs = 100 pts | Sem Clã = 109 pts)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (15.1s) | 3.0% (11.5s) | 10.5% (15.2s) | 11.5% (15.7s) | 26.0% (17.3s) | **12.8%** |
| **Uchiha** | 97.0% (11.5s) | 50.0% (14.9s) | 55.5% (12.6s) | 87.0% (12.4s) | 83.5% (14.1s) | **80.8%** |
| **Hyuga** | 89.5% (15.2s) | 44.5% (12.6s) | 50.0% (15.8s) | 57.5% (16.5s) | 93.5% (18.3s) | **71.2%** |
| **Uzumaki** | 88.5% (15.7s) | 13.0% (12.4s) | 42.5% (16.5s) | 50.0% (16.4s) | 67.0% (18.4s) | **52.8%** |
| **Senju** | 74.0% (17.3s) | 16.5% (14.1s) | 6.5% (18.3s) | 33.0% (18.4s) | 50.0% (20.1s) | **32.5%** |

#### Orçamento 10300 TP (Clãs = 200 pts | Sem Clã = 219 pts)

| Clã A \ Clã B | Sem Clã | Uchiha | Hyuga | Uzumaki | Senju | **WR Geral (4 clãs)** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| **Sem Clã** | 50.0% (19.3s) | 15.0% (16.0s) | 62.0% (20.0s) | 3.0% (17.0s) | 3.5% (18.2s) | **20.9%** |
| **Uchiha** | 85.0% (16.0s) | 50.0% (21.0s) | 58.5% (17.0s) | 51.5% (14.8s) | 38.5% (16.5s) | **58.4%** |
| **Hyuga** | 38.0% (20.0s) | 41.5% (17.0s) | 50.0% (20.8s) | 20.5% (17.8s) | 76.0% (21.8s) | **44.0%** |
| **Uzumaki** | 97.0% (17.0s) | 48.5% (14.8s) | 79.5% (17.8s) | 50.0% (16.0s) | 35.5% (17.7s) | **65.1%** |
| **Senju** | 96.5% (18.2s) | 61.5% (16.5s) | 24.0% (21.8s) | 64.5% (17.7s) | 50.0% (19.6s) | **61.6%** |

---

## B.2 Explicação da Anomalia (`Híbrida 100 pts, Só Jutsu: rajada 6.0 < sustentado 7.4`)

Com `p=0.25` ligado no dummy (`Random(42)`, rolagens `[0.6394, 0.025, 0.275, 0.2232]`): no `t=0.00s` rolou `0.6394 >= 0.25` (acerto: `14.88` + fogo `2.0` = `16.88`), mas no 2º disparo (`t=2.65s`) rolou **`0.025 < 0.25` (ERRADO pelo RNG)**! Sem o 2º impacto direto, o dummy só somou `~30.0 / 5s = 6.0 DPS`, enquanto em `120s` os ~45 disparos convergiram para a média `75%` (`7.4 DPS`).
- **Corrigido (dummy determinístico `p=0.0`):** `5s = 11.5 DPS`, `120s = 10.2 DPS` (agora `rajada >= sustentado`!).

---

## B.3 & B.4 Novas Builds + DPS 5s / 20s / 120s + Matriz de Arquétipos (`p = 0.15 / 0.25 / 0.35`)

| Faixa | Arquétipo | Stats | HP | Punho % Híb. | Jutsu % Híb. | DPS 5s | DPS 20s | DPS 120s | Só Jutsu (5s / 20s / 120s) |
| ---: | :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 50 | 100% TAI | `0/50/0/0/0` | 92.5 | 7.1% | 0.0% | 17.0 | **17.0** | 17.0 | 0.0 / **0.0** / 0.0 |
| 50 | NIN/ESP (70/30) | `0/0/0/15/35` | 92.5 | 1.7% | 20.7% | 27.8 | **25.8** | 20.5 | 26.2 / **22.9** / 19.0 |
| 50 | Híbrida (25/25/15/15/20) | `13/13/7/7/10` | 119.6 | 3.1% | 0.0% | 7.4 | **7.4** | 7.4 | 0.0 / **0.0** / 0.0 |
| 50 | TAI+VIT (50/50) | `25/25/0/0/0` | 140.4 | 4.8% | 0.0% | 11.5 | **11.6** | 11.6 | 0.0 / **0.0** / 0.0 |
| 50 | TAI+NIN (50/50) | `0/25/0/0/25` | 92.5 | 4.4% | 15.8% | 15.2 | **15.2** | 11.7 | 7.6 / **7.5** / 5.5 |
| 50 | NIN+ESP+VIT (30/0/0/25/45) | `15/0/0/13/22` | 123.1 | 1.7% | 14.8% | 14.5 | **15.2** | 12.6 | 12.1 / **12.1** / 10.2 |
| 100 | 100% TAI | `0/100/0/0/0` | 155.0 | 7.3% | 0.0% | 30.0 | **30.0** | 30.0 | 0.0 / **0.0** / 0.0 |
| 100 | NIN/ESP (70/30) | `0/0/0/30/70` | 155.0 | 1.0% | 19.2% | 44.7 | **37.9** | 36.3 | 43.1 / **37.8** / 34.8 |
| 100 | Híbrida (25/25/15/15/20) | `25/25/15/15/20` | 206.1 | 2.8% | 8.2% | 19.8 | **20.1** | 15.7 | 11.5 / **11.5** / 10.2 |
| 100 | TAI+VIT (50/50) | `50/50/0/0/0` | 249.4 | 4.5% | 0.0% | 18.7 | **18.7** | 18.7 | 0.0 / **0.0** / 0.0 |
| 100 | TAI+NIN (50/50) | `0/50/0/0/50` | 155.0 | 4.1% | 15.1% | 33.1 | **24.2** | 19.4 | 24.1 / **16.8** / 14.6 |
| 100 | NIN+ESP+VIT (30/0/0/25/45) | `30/0/0/25/45` | 214.7 | 1.0% | 14.1% | 32.6 | **30.2** | 27.2 | 31.0 / **27.2** / 24.2 |
| 200 | 100% TAI | `0/200/0/0/0` | 280.0 | 7.4% | 0.0% | 56.0 | **56.0** | 56.0 | 0.0 / **0.0** / 0.0 |
| 200 | NIN/ESP (70/30) | `0/0/0/60/140` | 280.0 | 0.5% | 18.2% | 78.6 | **66.2** | 64.6 | 77.0 / **67.4** / 62.6 |
| 200 | Híbrida (25/25/15/15/20) | `50/50/30/30/40` | 380.6 | 2.6% | 11.2% | 45.4 | **43.2** | 37.2 | 29.0 / **25.4** / 24.1 |
| 200 | TAI+VIT (50/50) | `100/100/0/0/0` | 467.2 | 4.3% | 0.0% | 33.0 | **33.0** | 33.0 | 0.0 / **0.0** / 0.0 |
| 200 | TAI+NIN (50/50) | `0/100/0/0/100` | 280.0 | 3.9% | 13.7% | 57.5 | **43.7** | 34.2 | 40.7 / **28.3** / 24.5 |
| 200 | NIN+ESP+VIT (30/0/0/25/45) | `60/0/0/50/90` | 397.9 | 0.5% | 12.6% | 54.4 | **46.0** | 45.0 | 52.8 / **46.2** / 42.9 |
| 400 | 100% TAI | `0/400/0/0/0` | 530.0 | 7.4% | 0.0% | 108.0 | **108.0** | 108.0 | 0.0 / **0.0** / 0.0 |
| 400 | NIN/ESP (70/30) | `0/0/0/120/280` | 530.0 | 0.3% | 17.6% | 146.4 | **122.6** | 119.7 | 144.8 / **126.7** / 117.7 |
| 400 | Híbrida (25/25/15/15/20) | `100/100/60/60/80` | 729.8 | 2.4% | 9.7% | 76.3 | **73.9** | 65.5 | 48.4 / **44.5** / 43.4 |
| 400 | TAI+VIT (50/50) | `200/200/0/0/0` | 903.0 | 4.2% | 0.0% | 61.6 | **61.6** | 61.6 | 0.0 / **0.0** / 0.0 |
| 400 | TAI+NIN (50/50) | `0/200/0/0/200` | 530.0 | 3.8% | 12.9% | 106.3 | **81.0** | 63.7 | 73.9 / **51.2** / 44.3 |
| 400 | NIN+ESP+VIT (30/0/0/25/45) | `120/0/0/100/180` | 764.4 | 0.3% | 11.8% | 98.0 | **82.3** | 80.4 | 96.4 / **84.4** / 78.3 |

### Matriz de Arquétipos em `50 / 100 / 200 / 400` pts (`p = 0.15, 0.25, 0.35`)

#### Faixa 50 pts | `p = 0.15`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 10.0% | 100.0% | 0.0% | 100.0% | 9.2% | **43.8%** |
| **NIN/ESP** | 90.0% | 50.0% | 100.0% | 65.8% | 97.5% | 80.8% | **86.8%** |
| **Híbrida** | 0.0% | 0.0% | 50.0% | 0.0% | 1.7% | 0.0% | **0.3%** |
| **TAI+VIT** | 100.0% | 34.2% | 100.0% | 50.0% | 100.0% | 75.0% | **81.8%** |
| **TAI+NIN** | 0.0% | 2.5% | 98.3% | 0.0% | 50.0% | 2.5% | **20.7%** |
| **NIN+VIT** | 90.8% | 19.2% | 100.0% | 25.0% | 97.5% | 50.0% | **66.5%** |

#### Faixa 50 pts | `p = 0.25`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 10.8% | 100.0% | 0.0% | 100.0% | 31.7% | **48.5%** |
| **NIN/ESP** | 89.2% | 50.0% | 99.2% | 39.2% | 92.5% | 84.2% | **80.8%** |
| **Híbrida** | 0.0% | 0.8% | 50.0% | 0.0% | 2.5% | 0.0% | **0.7%** |
| **TAI+VIT** | 100.0% | 60.8% | 100.0% | 50.0% | 100.0% | 92.5% | **90.7%** |
| **TAI+NIN** | 0.0% | 7.5% | 97.5% | 0.0% | 50.0% | 8.3% | **22.7%** |
| **NIN+VIT** | 68.3% | 15.8% | 100.0% | 7.5% | 91.7% | 50.0% | **56.7%** |

#### Faixa 50 pts | `p = 0.35`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 35.8% | 100.0% | 0.0% | 100.0% | 60.8% | **59.3%** |
| **NIN/ESP** | 64.2% | 50.0% | 96.7% | 20.8% | 81.7% | 70.8% | **66.8%** |
| **Híbrida** | 0.0% | 3.3% | 50.0% | 0.0% | 5.0% | 1.7% | **2.0%** |
| **TAI+VIT** | 100.0% | 79.2% | 100.0% | 50.0% | 100.0% | 98.3% | **95.5%** |
| **TAI+NIN** | 0.0% | 18.3% | 95.0% | 0.0% | 50.0% | 12.5% | **25.2%** |
| **NIN+VIT** | 39.2% | 29.2% | 98.3% | 1.7% | 87.5% | 50.0% | **51.2%** |

#### Faixa 100 pts | `p = 0.15`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 20.0% | 10.0% | 0.0% | 44.2% | 6.7% | **16.2%** |
| **NIN/ESP** | 80.0% | 50.0% | 31.7% | 20.8% | 80.8% | 7.5% | **44.2%** |
| **Híbrida** | 90.0% | 68.3% | 50.0% | 0.0% | 86.7% | 1.7% | **49.3%** |
| **TAI+VIT** | 100.0% | 79.2% | 100.0% | 50.0% | 100.0% | 25.0% | **80.8%** |
| **TAI+NIN** | 55.8% | 19.2% | 13.3% | 0.0% | 50.0% | 0.8% | **17.8%** |
| **NIN+VIT** | 93.3% | 92.5% | 98.3% | 75.0% | 99.2% | 50.0% | **91.7%** |

#### Faixa 100 pts | `p = 0.25`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 44.2% | 15.8% | 0.0% | 66.7% | 10.0% | **27.3%** |
| **NIN/ESP** | 55.8% | 50.0% | 29.2% | 7.5% | 78.3% | 15.0% | **37.2%** |
| **Híbrida** | 84.2% | 70.8% | 50.0% | 0.0% | 91.7% | 13.3% | **52.0%** |
| **TAI+VIT** | 100.0% | 92.5% | 100.0% | 50.0% | 100.0% | 60.0% | **90.5%** |
| **TAI+NIN** | 33.3% | 21.7% | 8.3% | 0.0% | 50.0% | 6.7% | **14.0%** |
| **NIN+VIT** | 90.0% | 85.0% | 86.7% | 40.0% | 93.3% | 50.0% | **79.0%** |

#### Faixa 100 pts | `p = 0.35`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 58.3% | 48.3% | 0.0% | 82.5% | 32.5% | **44.3%** |
| **NIN/ESP** | 41.7% | 50.0% | 29.2% | 1.7% | 72.5% | 20.0% | **33.0%** |
| **Híbrida** | 51.7% | 70.8% | 50.0% | 0.0% | 80.8% | 15.0% | **43.7%** |
| **TAI+VIT** | 100.0% | 98.3% | 100.0% | 50.0% | 100.0% | 83.3% | **96.3%** |
| **TAI+NIN** | 17.5% | 27.5% | 19.2% | 0.0% | 50.0% | 11.7% | **15.2%** |
| **NIN+VIT** | 67.5% | 80.0% | 85.0% | 16.7% | 88.3% | 50.0% | **67.5%** |

#### Faixa 200 pts | `p = 0.15`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 25.0% | 0.0% | 0.0% | 75.0% | 0.8% | **20.2%** |
| **NIN/ESP** | 75.0% | 50.0% | 8.3% | 0.0% | 79.2% | 11.7% | **34.8%** |
| **Híbrida** | 100.0% | 91.7% | 50.0% | 25.0% | 100.0% | 46.7% | **72.7%** |
| **TAI+VIT** | 100.0% | 100.0% | 75.0% | 50.0% | 100.0% | 69.2% | **88.8%** |
| **TAI+NIN** | 25.0% | 20.8% | 0.0% | 0.0% | 50.0% | 0.0% | **9.2%** |
| **NIN+VIT** | 99.2% | 88.3% | 53.3% | 30.8% | 100.0% | 50.0% | **74.3%** |

#### Faixa 200 pts | `p = 0.25`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 40.0% | 0.0% | 0.0% | 91.7% | 2.5% | **26.8%** |
| **NIN/ESP** | 60.0% | 50.0% | 6.7% | 0.0% | 58.3% | 15.8% | **28.2%** |
| **Híbrida** | 100.0% | 93.3% | 50.0% | 13.3% | 100.0% | 48.3% | **71.0%** |
| **TAI+VIT** | 100.0% | 100.0% | 86.7% | 50.0% | 100.0% | 90.8% | **95.5%** |
| **TAI+NIN** | 8.3% | 41.7% | 0.0% | 0.0% | 50.0% | 0.8% | **10.2%** |
| **NIN+VIT** | 97.5% | 84.2% | 51.7% | 9.2% | 99.2% | 50.0% | **68.3%** |

#### Faixa 200 pts | `p = 0.35`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 70.0% | 1.7% | 0.0% | 92.5% | 15.0% | **35.8%** |
| **NIN/ESP** | 30.0% | 50.0% | 4.2% | 0.0% | 50.8% | 15.0% | **20.0%** |
| **Híbrida** | 98.3% | 95.8% | 50.0% | 3.3% | 100.0% | 65.8% | **72.7%** |
| **TAI+VIT** | 100.0% | 100.0% | 96.7% | 50.0% | 100.0% | 99.2% | **99.2%** |
| **TAI+NIN** | 7.5% | 49.2% | 0.0% | 0.0% | 50.0% | 4.2% | **12.2%** |
| **NIN+VIT** | 85.0% | 85.0% | 34.2% | 0.8% | 95.8% | 50.0% | **60.2%** |

#### Faixa 400 pts | `p = 0.15`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 19.2% | 0.0% | 0.0% | 76.7% | 2.5% | **19.7%** |
| **NIN/ESP** | 80.8% | 50.0% | 2.5% | 0.0% | 85.0% | 4.2% | **34.5%** |
| **Híbrida** | 100.0% | 97.5% | 50.0% | 1.7% | 100.0% | 38.3% | **67.5%** |
| **TAI+VIT** | 100.0% | 100.0% | 98.3% | 50.0% | 100.0% | 97.5% | **99.2%** |
| **TAI+NIN** | 23.3% | 15.0% | 0.0% | 0.0% | 50.0% | 0.0% | **7.7%** |
| **NIN+VIT** | 97.5% | 95.8% | 61.7% | 2.5% | 100.0% | 50.0% | **71.5%** |

#### Faixa 400 pts | `p = 0.25`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 53.3% | 0.0% | 0.0% | 83.3% | 4.2% | **28.2%** |
| **NIN/ESP** | 46.7% | 50.0% | 0.8% | 0.0% | 62.5% | 4.2% | **22.8%** |
| **Híbrida** | 100.0% | 99.2% | 50.0% | 0.0% | 100.0% | 37.5% | **67.3%** |
| **TAI+VIT** | 100.0% | 100.0% | 100.0% | 50.0% | 100.0% | 100.0% | **100.0%** |
| **TAI+NIN** | 16.7% | 37.5% | 0.0% | 0.0% | 50.0% | 0.0% | **10.8%** |
| **NIN+VIT** | 95.8% | 95.8% | 62.5% | 0.0% | 100.0% | 50.0% | **70.8%** |

#### Faixa 400 pts | `p = 0.35`

| Atacante \ Defensor | TAI | NIN/ESP | Híbrida | TAI+VIT | TAI+NIN | NIN+VIT | **WR Médio** |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| **TAI** | 50.0% | 61.7% | 0.0% | 0.0% | 87.5% | 22.5% | **34.3%** |
| **NIN/ESP** | 38.3% | 50.0% | 3.3% | 0.0% | 55.8% | 8.3% | **21.2%** |
| **Híbrida** | 100.0% | 96.7% | 50.0% | 0.0% | 100.0% | 70.0% | **73.3%** |
| **TAI+VIT** | 100.0% | 100.0% | 100.0% | 50.0% | 100.0% | 100.0% | **100.0%** |
| **TAI+NIN** | 12.5% | 44.2% | 0.0% | 0.0% | 50.0% | 0.0% | **11.3%** |
| **NIN+VIT** | 77.5% | 91.7% | 30.0% | 0.0% | 100.0% | 50.0% | **59.8%** |

---

## B.5 Papel Distinto da Flor da Fênix vs Bola de Fogo

- **Problema atual:** Após a correção dos i-frames, a `Flor da Fênix` (`6.2 * NIN`, CD `3.1s` = `2.00/s`, `aoeRadius 1.2`, gravidade `0.015`, req `NIN 28`) tem **menor DPS por segundo em alvo único** que a `Bola de Fogo` (`6.0 * NIN`, CD `2.7s` = `2.22/s`, `aoeRadius 3.0`, gravidade `0.0`, req `NIN 12`), além de custar mais chakra (`22` vs `18`).
- **Proposta de papéis distintos:**
  - **`Katon: Bola de Fogo` (Explosão em Área / Controle de Zona — média distância):** `aoeRadius = 3.0`, velocidade `1.45` (29 b/s), gravidade `0.0`, `CD 3.4s`, `CK 20`, dano `6.5 * ninMult` + `3s` fogo. Forte para acertar grupos/NPCs e punir quem não recua.
  - **`Katon: Flor da Fênix` (Rajada Veloz Anti-Esquiva / Pressão Longa Distância — req `NIN 28`):** 5 projéteis em leque (`-12°..+12°`), velocidade alta **`2.10` b/t (`42 b/s`)**, gravidade `0.0`, vida útil longa (`80 ticks`), `aoeRadius = 1.4`, `CD 2.4s`, `CK 22`, dano `6.4 * ninMult` + `4s` fogo. Na cinemática do Minecraft, a velocidade maior + leque reduz pela metade a chance de esquiva lateral `p`, tornando-a a ferramenta certa contra alvos ágeis (e ainda mantendo dano `<= 25%` HP).

---

## B.6 Dano Vanilla em `% da Vida` por Faixa

| Faixa | Fonte Vanilla | % HP (`0 VIT`) | % HP Híbrida (bruto) | % HP Híbrida (c/ defesa VIT) | % HP `100% VIT` (c/ defesa) |
| ---: | :--- | ---: | ---: | ---: | ---: |
| 50 | Queda 10 blocos (7.0 HP) | 7.57% | 5.85% | **5.02%** | 2.94% |
| 50 | Lava 1 tick / 0.5s (4.0 HP) | 4.32% | 3.34% | **2.87%** | 1.68% |
| 50 | Zumbi Normal (3.0 HP) | 3.24% | 2.51% | **2.15%** | 1.26% |
| 50 | Esqueleto Flecha (4.0 HP) | 4.32% | 3.34% | **2.87%** | 1.68% |
| 50 | Creeper 2.5m (22.0 HP) | 23.78% | 18.39% | **15.78%** | 9.25% |
| 50 | Creeper queima-roupa (43.0 HP) | 46.49% | 35.94% | **30.84%** | 18.07% |
| 100 | Queda 10 blocos (7.0 HP) | 4.52% | 3.4% | **2.81%** | 1.42% |
| 100 | Lava 1 tick / 0.5s (4.0 HP) | 2.58% | 1.94% | **1.61%** | 0.81% |
| 100 | Zumbi Normal (3.0 HP) | 1.94% | 1.46% | **1.21%** | 0.61% |
| 100 | Esqueleto Flecha (4.0 HP) | 2.58% | 1.94% | **1.61%** | 0.81% |
| 100 | Creeper 2.5m (22.0 HP) | 14.19% | 10.68% | **8.84%** | 4.45% |
| 100 | Creeper queima-roupa (43.0 HP) | 27.74% | 20.87% | **17.28%** | 8.71% |
| 200 | Queda 10 blocos (7.0 HP) | 2.5% | 1.84% | **1.42%** | 0.6% |
| 200 | Lava 1 tick / 0.5s (4.0 HP) | 1.43% | 1.05% | **0.81%** | 0.34% |
| 200 | Zumbi Normal (3.0 HP) | 1.07% | 0.79% | **0.61%** | 0.26% |
| 200 | Esqueleto Flecha (4.0 HP) | 1.43% | 1.05% | **0.81%** | 0.34% |
| 200 | Creeper 2.5m (22.0 HP) | 7.86% | 5.78% | **4.46%** | 1.89% |
| 200 | Creeper queima-roupa (43.0 HP) | 15.36% | 11.3% | **8.72%** | 3.69% |
| 400 | Queda 10 blocos (7.0 HP) | 1.32% | 0.96% | **0.65%** | 0.22% |
| 400 | Lava 1 tick / 0.5s (4.0 HP) | 0.75% | 0.55% | **0.37%** | 0.13% |
| 400 | Zumbi Normal (3.0 HP) | 0.57% | 0.41% | **0.28%** | 0.1% |
| 400 | Esqueleto Flecha (4.0 HP) | 0.75% | 0.55% | **0.37%** | 0.13% |
| 400 | Creeper 2.5m (22.0 HP) | 4.15% | 3.01% | **2.05%** | 0.7% |
| 400 | Creeper queima-roupa (43.0 HP) | 8.11% | 5.89% | **4.01%** | 1.37% |

- **Diagnóstico & Solução se ficar irrelevante:** Em `50 pts`, queda de 10 blocos (`5.5%`) e lava (`3.1%/0.5s`) ainda pressionam, e Creeper próximo tira `16–24%`. Porém em `200–400 pts` (`380–730 HP`), queda de 10 blocos cai para **`0.7%–1.5%` HP** e lava para **`0.4%–0.8%/tick`**, tornando perigos ambientais irrelevantes.
- **Solução sugerida (configurável em `NarutoConfig`):** Em `NinjaEvents#onLivingHurt`, quando `element == NinjaElement.NENHUM` e `victim instanceof ServerPlayerEntity`, aplicar opcionalmente `dano += maxHealth * fatorAmbiental` (ex.: `queda/lava/afogamento`: escalar por `(maxHealth / 20.0)` suavizado ou `base * (1 + totalPts * 0.008)` para manter queda de 10 blocos sempre em `~8–15%` da vida e lava perigosa em qualquer faixa).

---

## B.7 Efeito Cinemático de `aoeRadius` e Velocidade do Projétil sobre `p`

Considerando alvo se movendo lateralmente a `5.2 blocos/s` (`~30 AGI`) e `hitRadius = aoeRadius + 0.30 (player) + 0.125 (projétil)`:

| Projétil | `aoeRadius` | Vel. (b/s) | Raio Acerto | Distância | Tempo Voo | Desloc. Lateral | `p` Estimado |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Bola de Fogo atual | 3.0 | 29.0 | 3.42m | 8.0m | 0.28s | 1.43m | **0.00** |
| Bola de Fogo atual | 3.0 | 29.0 | 3.42m | 12.0m | 0.41s | 2.15m | **0.06** |
| Bola de Fogo atual | 3.0 | 29.0 | 3.42m | 16.0m | 0.55s | 2.87m | **0.21** |
| Bola de Fogo atual | 3.0 | 29.0 | 3.42m | 22.0m | 0.76s | 3.94m | **0.43** |
| Bala de Água atual | 2.2 | 31.0 | 2.62m | 8.0m | 0.26s | 1.34m | **0.00** |
| Bala de Água atual | 2.2 | 31.0 | 2.62m | 12.0m | 0.39s | 2.01m | **0.15** |
| Bala de Água atual | 2.2 | 31.0 | 2.62m | 16.0m | 0.52s | 2.68m | **0.34** |
| Bala de Água atual | 2.2 | 31.0 | 2.62m | 22.0m | 0.71s | 3.69m | **0.61** |
| Flor da Fênix atual (1 bola) | 1.2 | 33.0 | 1.62m | 8.0m | 0.24s | 1.26m | **0.16** |
| Flor da Fênix atual (1 bola) | 1.2 | 33.0 | 1.62m | 12.0m | 0.36s | 1.89m | **0.44** |
| Flor da Fênix atual (1 bola) | 1.2 | 33.0 | 1.62m | 16.0m | 0.48s | 2.52m | **0.65** |
| Flor da Fênix atual (1 bola) | 1.2 | 33.0 | 1.62m | 22.0m | 0.67s | 3.47m | **0.65** |
| Flor da Fênix proposta (rápida) | 1.4 | 42.0 | 1.82m | 8.0m | 0.19s | 0.99m | **0.00** |
| Flor da Fênix proposta (rápida) | 1.4 | 42.0 | 1.82m | 12.0m | 0.29s | 1.49m | **0.19** |
| Flor da Fênix proposta (rápida) | 1.4 | 42.0 | 1.82m | 16.0m | 0.38s | 1.98m | **0.38** |
| Flor da Fênix proposta (rápida) | 1.4 | 42.0 | 1.82m | 22.0m | 0.52s | 2.72m | **0.65** |

- **Conclusão (alavancas sem mexer no dano):** `aoeRadius = 3.0` (`hitRadius = 3.42m`) torna a `Bola de Fogo` praticamente impossível de desviar apenas andando de lado até ~`16m` (`p ≈ 0.00–0.05` se mirar nos pés!). Reduzir `aoeRadius` da `Bola de Fogo` de `3.0` para `2.0–2.2` eleva `p` natural em ~`+0.15`, enquanto aumentar a velocidade da `Flor da Fênix` para `2.10 b/t` (`42 b/s`) + leque de 5 bolas derruba `p` sem precisar inflar o multiplicador de dano.

---

## B.8 Efeitos Vanilla Ignorados pelo Simulador

O simulador atual modela combate ninja puro em PvP limpo e **ignora** intencionalmente:
1. **Armadura e Tenacidade Vanilla (`Armor` / `ArmorToughness`):** Armadura de Diamante completa reduz até `80%` de golpes físicos fracos (e diminui contra hits altos via fórmula da tenacidade `1.16.5`).
2. **Encantamentos Defensivos e Ofensivos:** `Protection I–IV`, `Fire Protection`, `Projectile Protection`, `Feather Falling`, `Sharpness`, `Fire Aspect`, `Knockback`.
3. **Poções Vanilla e Maçã Dourada / Encantada:** `Strength`, `Regeneration`, `Resistance`, `Absorption` (corações amarelos) e cura rápida de Maçã Dourada.
4. **Saturação / Regeneração Vanilla por Fome (`FoodData`):** Com barra de fome cheia (`>= 18`), jogadores curam `1 HP` a cada `0.5s–4s` automaticamente.
5. **Escudo Vanilla:** Bloqueia `100%` de golpes frontais e projéteis se segurando clique direito.
6. **Acerto Crítico em Pulo (`1.5x`):** Golpes dados durante queda aplicam `1.5x` no dano físico bruto antes do `LivingHurtEvent`.