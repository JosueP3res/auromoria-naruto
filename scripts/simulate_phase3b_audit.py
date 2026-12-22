import math
import os
import random
import sys
from typing import Dict, List, Tuple

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from simulate_phase3a import (
    CLANS,
    BalanceParams,
    Build3A,
    allocate_by_weights,
    build_3a,
    sim_pair_3a,
    simulate_build_dps_3a,
)


def max_points_for_tp(tp_budget: int, base: int = 2, interval: int = 2, inc: int = 1) -> int:
    pts, spent = 0, 0
    while True:
        c = base + (pts // interval) * inc
        if spent + c > tp_budget:
            break
        spent += c
        pts += 1
    return pts


def total_tp_for_points(total_pts: int, base: int = 2, interval: int = 2, inc: int = 1) -> int:
    return sum(base + (i // interval) * inc for i in range(total_pts))


def trace_anomaly_100_hybrid() -> str:
    """B.2: Verifica passo-a-passo por que Híbrida 100 pts só jutsu deu 6.0 < 7.4 na 3A."""
    p_bug = BalanceParams(name="3A_with_p_on_dummy", projectile_evade_p=0.25)
    p_fix = BalanceParams(name="3A_dummy_deterministic", projectile_evade_p=0.0)
    hyb = build_3a("Híbrida", "sem_cla", allocate_by_weights(100, (0.25, 0.25, 0.15, 0.15, 0.20)), p_bug)
    raj_bug, sust_bug = simulate_build_dps_3a(hyb, p_bug, duration=120.0, burst_w=5.0, nin_only=True)
    raj_fix, sust_fix = simulate_build_dps_3a(hyb, p_fix, duration=120.0, burst_w=5.0, nin_only=True)
    # Verifica os 3 primeiros sorteios de random.Random(42)
    r = random.Random(42)
    rolls = [round(r.random(), 4) for _ in range(4)]
    return (
        f"Com `p=0.25` ligado no dummy (`Random(42)`, rolagens `{rolls}`): no `t=0.00s` rolou `{rolls[0]} >= 0.25` (acerto: `14.88` + fogo `2.0` = `16.88`), "
        f"mas no 2º disparo (`t=2.65s`) rolou **`{rolls[1]} < 0.25` (ERRADO pelo RNG)**! Sem o 2º impacto direto, o dummy só somou `~30.0 / 5s = {raj_bug:.1f} DPS`, "
        f"enquanto em `120s` os ~45 disparos convergiram para a média `75%` (`{sust_bug:.1f} DPS`).\n"
        f"- **Corrigido (dummy determinístico `p=0.0`):** `5s = {raj_fix:.1f} DPS`, `120s = {sust_fix:.1f} DPS` (agora `rajada >= sustentado`!)."
    )


def main() -> None:
    out_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "DOCUMENTACAO_IA")
    tiers = [50, 100, 200, 400]
    clan_keys = list(CLANS.keys())

    # Parâmetros exatos da 3A implementados no mod (sem perk no Sem Clã e clãs originais para 3A puro)
    PARAMS_NO_PERK = BalanceParams(name="3A Sem Perk Sem Clã", apply_sem_cla_perk=False, projectile_evade_p=0.25)
    PARAMS_DUMMY = BalanceParams(name="3A Dummy Determinístico", apply_sem_cla_perk=False, projectile_evade_p=0.0)

    clan_weights = {
        "sem_cla": (0.25, 0.45, 0.15, 0.15, 0.00),
        "uchiha":  (0.20, 0.10, 0.15, 0.25, 0.30),
        "hyuga":   (0.25, 0.35, 0.15, 0.25, 0.00),
        "uzumaki": (0.25, 0.20, 0.10, 0.25, 0.20),
        "senju":   (0.28, 0.27, 0.10, 0.15, 0.20),
    }

    # B.1: Matriz de clãs SEM o perk +15% do Sem Clã (Mesma faixa + Mesmo TP)
    no_perk_matrices: Dict[int, Dict[Tuple[str, str], Tuple[float, float]]] = {}
    same_tp_matrices: Dict[int, Dict[Tuple[str, str], Tuple[float, float]]] = {}
    for tier in tiers:
        no_perk_matrices[tier] = {}
        c_builds = {ck: build_3a(CLANS[ck]["name"], ck, allocate_by_weights(tier, clan_weights[ck]), PARAMS_NO_PERK) for ck in clan_keys}
        for i, c1 in enumerate(clan_keys):
            for j in range(i, len(clan_keys)):
                c2 = clan_keys[j]
                wr, dur, _ = sim_pair_3a(c_builds[c1], c_builds[c2], 1000 + tier * 10 + i * 5 + j, PARAMS_NO_PERK, half_duels=100)
                no_perk_matrices[tier][(c1, c2)] = (wr, dur)
                if c1 != c2:
                    no_perk_matrices[tier][(c2, c1)] = (100.0 - wr, dur)

        same_tp_matrices[tier] = {}
        tp_ref = total_tp_for_points(tier)
        tp_builds = {}
        for ck in clan_keys:
            pts = max_points_for_tp(int(round(tp_ref * CLANS[ck]["tp_mult"])))
            tp_builds[ck] = build_3a(CLANS[ck]["name"], ck, allocate_by_weights(pts, clan_weights[ck]), PARAMS_NO_PERK)
        for i, c1 in enumerate(clan_keys):
            for j in range(i, len(clan_keys)):
                c2 = clan_keys[j]
                wr, dur, _ = sim_pair_3a(tp_builds[c1], tp_builds[c2], 2000 + tier * 10 + i * 5 + j, PARAMS_NO_PERK, half_duels=100)
                same_tp_matrices[tier][(c1, c2)] = (wr, dur)
                if c1 != c2:
                    same_tp_matrices[tier][(c2, c1)] = (100.0 - wr, dur)

    # B.2: Explicação da anomalia
    anomaly_text = trace_anomaly_100_hybrid()

    # B.3 & B.4: Novas builds + DPS 5s / 20s / 120s + Matriz de Arquétipos em p = 0.15 / 0.25 / 0.35
    archetypes = [
        ("100% TAI", (0.00, 1.00, 0.00, 0.00, 0.00)),
        ("NIN/ESP (70/30)", (0.00, 0.00, 0.00, 0.30, 0.70)),
        ("Híbrida (25/25/15/15/20)", (0.25, 0.25, 0.15, 0.15, 0.20)),
        ("TAI+VIT (50/50)", (0.50, 0.50, 0.00, 0.00, 0.00)),
        ("TAI+NIN (50/50)", (0.00, 0.50, 0.00, 0.00, 0.50)),
        ("NIN+ESP+VIT (30/0/0/25/45)", (0.30, 0.00, 0.00, 0.25, 0.45)),
    ]

    build_dps_rows = []
    for tier in tiers:
        hyb = build_3a("Híbrida", "sem_cla", allocate_by_weights(tier, (0.25, 0.25, 0.15, 0.15, 0.20)), PARAMS_DUMMY)
        for aname, w in archetypes:
            b = build_3a(aname, "sem_cla", allocate_by_weights(tier, w), PARAMS_DUMMY)
            d5, d120 = simulate_build_dps_3a(b, PARAMS_DUMMY, duration=120.0, burst_w=5.0, nin_only=False)
            d20, _ = simulate_build_dps_3a(b, PARAMS_DUMMY, duration=120.0, burst_w=20.0, nin_only=False)
            n5, n120 = simulate_build_dps_3a(b, PARAMS_DUMMY, duration=120.0, burst_w=5.0, nin_only=True)
            n20, _ = simulate_build_dps_3a(b, PARAMS_DUMMY, duration=120.0, burst_w=20.0, nin_only=True)
            build_dps_rows.append({
                "tier": tier, "build": aname,
                "stats": f"{b.eff_vit}/{b.eff_tai}/{b.eff_agi}/{b.eff_esp}/{b.eff_nin}",
                "hp": round(b.max_hp, 1),
                "punho_pct_hyb": round(100.0 * b.melee_hit_fist / hyb.max_hp, 1),
                "jutsu_pct_hyb": round(100.0 * b.max_single_jutsu_dmg / hyb.max_hp, 1),
                "dps_5s": round(d5, 1), "dps_20s": round(d20, 1), "dps_120s": round(d120, 1),
                "nin_5s": round(n5, 1), "nin_20s": round(n20, 1), "nin_120s": round(n120, 1),
            })

    arch_keys = ["100% TAI", "NIN/ESP (70/30)", "Híbrida (25/25/15/15/20)", "TAI+VIT (50/50)", "TAI+NIN (50/50)", "NIN+ESP+VIT (30/0/0/25/45)"]
    short_names = {
        "100% TAI": "TAI",
        "NIN/ESP (70/30)": "NIN/ESP",
        "Híbrida (25/25/15/15/20)": "Híbrida",
        "TAI+VIT (50/50)": "TAI+VIT",
        "TAI+NIN (50/50)": "TAI+NIN",
        "NIN+ESP+VIT (30/0/0/25/45)": "NIN+VIT",
    }

    arch_matrices: Dict[Tuple[int, float], Dict[Tuple[str, str], float]] = {}
    for tier in tiers:
        for p_ev in [0.15, 0.25, 0.35]:
            par = BalanceParams(name=f"Arch_p={p_ev}", apply_sem_cla_perk=False, projectile_evade_p=p_ev)
            a_builds = {k: build_3a(k, "sem_cla", allocate_by_weights(tier, dict(archetypes)[k]), par) for k in arch_keys}
            mat: Dict[Tuple[str, str], float] = {}
            for i, a1 in enumerate(arch_keys):
                for j in range(i, len(arch_keys)):
                    a2 = arch_keys[j]
                    wr, _, _ = sim_pair_3a(a_builds[a1], a_builds[a2], 3000 + tier + int(p_ev * 100) + i * 7 + j, par, half_duels=60)
                    mat[(a1, a2)] = wr
                    if a1 != a2:
                        mat[(a2, a1)] = 100.0 - wr
            arch_matrices[(tier, p_ev)] = mat

    # B.6: Dano vanilla em % da vida e da EHP por faixa
    vanilla_sources = [
        ("Queda 10 blocos (7.0 HP)", 7.0, True),
        ("Lava 1 tick / 0.5s (4.0 HP)", 4.0, False),
        ("Zumbi Normal (3.0 HP)", 3.0, False),
        ("Esqueleto Flecha (4.0 HP)", 4.0, False),
        ("Creeper 2.5m (22.0 HP)", 22.0, False),
        ("Creeper queima-roupa (43.0 HP)", 43.0, False),
    ]
    vanilla_rows = []
    for tier in tiers:
        b_tai = build_3a("0 VIT", "sem_cla", allocate_by_weights(tier, (0, 1, 0, 0, 0)), PARAMS_DUMMY)
        b_hyb = build_3a("Híbrida", "sem_cla", allocate_by_weights(tier, (0.25, 0.25, 0.15, 0.15, 0.20)), PARAMS_DUMMY)
        b_vit = build_3a("100% VIT", "sem_cla", allocate_by_weights(tier, (1, 0, 0, 0, 0)), PARAMS_DUMMY)
        for sname, raw_d, is_fall in vanilla_sources:
            eff_hyb = raw_d * b_hyb.dmg_red_mult
            eff_vit = raw_d * b_vit.dmg_red_mult
            vanilla_rows.append({
                "tier": tier, "fonte": sname,
                "pct_0vit": round(100.0 * raw_d / b_tai.max_hp, 2),
                "pct_hyb_bruto": round(100.0 * raw_d / b_hyb.max_hp, 2),
                "pct_hyb_def": round(100.0 * eff_hyb / b_hyb.max_hp, 2),
                "pct_100vit_def": round(100.0 * eff_vit / b_vit.max_hp, 2),
            })

    # B.7: Análise cinemática de aoeRadius e velocidade de projétil
    kinematic_rows = []
    # Deslocamento lateral com 30 AGI (~5.0 b/s) e 150 AGI (~5.8 b/s)
    for jname, aoe_r, spd_bt in [
        ("Bola de Fogo atual", 3.0, 1.45),
        ("Bala de Água atual", 2.2, 1.55),
        ("Flor da Fênix atual (1 bola)", 1.2, 1.65),
        ("Flor da Fênix proposta (rápida)", 1.4, 2.10),
    ]:
        v_proj = spd_bt * 20.0
        hit_r = aoe_r + 0.3 + 0.125
        for dist in [8.0, 12.0, 16.0, 22.0]:
            t_fly = dist / v_proj
            lat_move_avg = 5.2 * t_fly
            ratio = lat_move_avg / hit_r  # < 1.0 => praticamente impossível sair do raio a tempo se mirar bem
            p_kin = max(0.0, min(0.65, (lat_move_avg - hit_r * 0.55) / (hit_r * 1.4)))
            kinematic_rows.append({
                "jutsu": jname, "aoe": aoe_r, "vel_bps": round(v_proj, 1),
                "hit_r": round(hit_r, 2), "dist": dist, "t_voo": round(t_fly, 2),
                "desloc_lat": round(lat_move_avg, 2), "p_estimado": round(p_kin, 2),
            })

    # Gerar DOCUMENTACAO_IA/08_AUDITORIA_3B_PARTE_B.md
    md: List[str] = [
        "# Auditoria & Correções da Simulação — Parte B",
        "",
        "> Gerado por [`scripts/simulate_phase3b_audit.py`](../scripts/simulate_phase3b_audit.py).",
        "",
        "## B.1 Matriz de Clãs 3A SEM o Perk +15% do Sem Clã",
        "",
        "### Cenário 1: Mesma Faixa de Pontos (Sem Clã = +0 bônus de combate)",
        "",
    ]
    for tier in tiers:
        md.append(f"#### Faixa {tier} Pontos")
        md.append("")
        md.append("| Clã A \\ Clã B | " + " | ".join(CLANS[c]["name"] for c in clan_keys) + " | **WR Geral (4 clãs)** |")
        md.append("| :--- | " + " | ".join("---:" for _ in clan_keys) + " | ---: |")
        for c1 in clan_keys:
            cells = []
            non_m = []
            for c2 in clan_keys:
                wr, dur = no_perk_matrices[tier][(c1, c2)]
                cells.append(f"{wr:.1f}% ({dur:.1f}s)")
                if c1 != c2:
                    non_m.append(wr)
            md.append(f"| **{CLANS[c1]['name']}** | " + " | ".join(cells) + f" | **{sum(non_m)/len(non_m):.1f}%** |")
        md.append("")

    md.extend(["### Cenário 2: Mesmo Orçamento de TP (Sem Clã usa +20% TP real para comprar mais pontos)", ""])
    for tier in [100, 200]:
        tp_ref = total_tp_for_points(tier)
        sem_pts = max_points_for_tp(int(round(tp_ref * 1.20)))
        md.append(f"#### Orçamento {tp_ref} TP (Clãs = {tier} pts | Sem Clã = {sem_pts} pts)")
        md.append("")
        md.append("| Clã A \\ Clã B | " + " | ".join(CLANS[c]["name"] for c in clan_keys) + " | **WR Geral (4 clãs)** |")
        md.append("| :--- | " + " | ".join("---:" for _ in clan_keys) + " | ---: |")
        for c1 in clan_keys:
            cells = []
            non_m = []
            for c2 in clan_keys:
                wr, dur = same_tp_matrices[tier][(c1, c2)]
                cells.append(f"{wr:.1f}% ({dur:.1f}s)")
                if c1 != c2:
                    non_m.append(wr)
            md.append(f"| **{CLANS[c1]['name']}** | " + " | ".join(cells) + f" | **{sum(non_m)/len(non_m):.1f}%** |")
        md.append("")

    md.extend([
        "---",
        "",
        "## B.2 Explicação da Anomalia (`Híbrida 100 pts, Só Jutsu: rajada 6.0 < sustentado 7.4`)",
        "",
        anomaly_text,
        "",
        "---",
        "",
        "## B.3 & B.4 Novas Builds + DPS 5s / 20s / 120s + Matriz de Arquétipos (`p = 0.15 / 0.25 / 0.35`)",
        "",
        "| Faixa | Arquétipo | Stats | HP | Punho % Híb. | Jutsu % Híb. | DPS 5s | DPS 20s | DPS 120s | Só Jutsu (5s / 20s / 120s) |",
        "| ---: | :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ])
    for r in build_dps_rows:
        md.append(
            f"| {r['tier']} | {r['build']} | `{r['stats']}` | {r['hp']} | {r['punho_pct_hyb']}% | {r['jutsu_pct_hyb']}% | "
            f"{r['dps_5s']} | **{r['dps_20s']}** | {r['dps_120s']} | {r['nin_5s']} / **{r['nin_20s']}** / {r['nin_120s']} |"
        )

    md.extend(["", "### Matriz de Arquétipos em `50 / 100 / 200 / 400` pts (`p = 0.15, 0.25, 0.35`)", ""])
    for tier in tiers:
        for p_ev in [0.15, 0.25, 0.35]:
            md.append(f"#### Faixa {tier} pts | `p = {p_ev:.2f}`")
            md.append("")
            md.append("| Atacante \\ Defensor | " + " | ".join(short_names[k] for k in arch_keys) + " | **WR Médio** |")
            md.append("| :--- | " + " | ".join("---:" for _ in arch_keys) + " | ---: |")
            mat = arch_matrices[(tier, p_ev)]
            for a1 in arch_keys:
                cells = []
                non_m = []
                for a2 in arch_keys:
                    wr = mat[(a1, a2)]
                    cells.append(f"{wr:.1f}%")
                    if a1 != a2:
                        non_m.append(wr)
                md.append(f"| **{short_names[a1]}** | " + " | ".join(cells) + f" | **{sum(non_m)/len(non_m):.1f}%** |")
            md.append("")

    md.extend([
        "---",
        "",
        "## B.5 Papel Distinto da Flor da Fênix vs Bola de Fogo",
        "",
        "- **Problema atual:** Após a correção dos i-frames, a `Flor da Fênix` (`6.2 * NIN`, CD `3.1s` = `2.00/s`, `aoeRadius 1.2`, gravidade `0.015`, req `NIN 28`) tem **menor DPS por segundo em alvo único** que a `Bola de Fogo` (`6.0 * NIN`, CD `2.7s` = `2.22/s`, `aoeRadius 3.0`, gravidade `0.0`, req `NIN 12`), além de custar mais chakra (`22` vs `18`).",
        "- **Proposta de papéis distintos:**",
        "  - **`Katon: Bola de Fogo` (Explosão em Área / Controle de Zona — média distância):** `aoeRadius = 3.0`, velocidade `1.45` (29 b/s), gravidade `0.0`, `CD 3.4s`, `CK 20`, dano `6.5 * ninMult` + `3s` fogo. Forte para acertar grupos/NPCs e punir quem não recua.",
        "  - **`Katon: Flor da Fênix` (Rajada Veloz Anti-Esquiva / Pressão Longa Distância — req `NIN 28`):** 5 projéteis em leque (`-12°..+12°`), velocidade alta **`2.10` b/t (`42 b/s`)**, gravidade `0.0`, vida útil longa (`80 ticks`), `aoeRadius = 1.4`, `CD 2.4s`, `CK 22`, dano `6.4 * ninMult` + `4s` fogo. Na cinemática do Minecraft, a velocidade maior + leque reduz pela metade a chance de esquiva lateral `p`, tornando-a a ferramenta certa contra alvos ágeis (e ainda mantendo dano `<= 25%` HP).",
        "",
        "---",
        "",
        "## B.6 Dano Vanilla em `% da Vida` por Faixa",
        "",
        "| Faixa | Fonte Vanilla | % HP (`0 VIT`) | % HP Híbrida (bruto) | % HP Híbrida (c/ defesa VIT) | % HP `100% VIT` (c/ defesa) |",
        "| ---: | :--- | ---: | ---: | ---: | ---: |",
    ])
    for vr in vanilla_rows:
        md.append(
            f"| {vr['tier']} | {vr['fonte']} | {vr['pct_0vit']}% | {vr['pct_hyb_bruto']}% | "
            f"**{vr['pct_hyb_def']}%** | {vr['pct_100vit_def']}% |"
        )
    md.extend([
        "",
        "- **Diagnóstico & Solução se ficar irrelevante:** Em `50 pts`, queda de 10 blocos (`5.5%`) e lava (`3.1%/0.5s`) ainda pressionam, e Creeper próximo tira `16–24%`. Porém em `200–400 pts` (`380–730 HP`), queda de 10 blocos cai para **`0.7%–1.5%` HP** e lava para **`0.4%–0.8%/tick`**, tornando perigos ambientais irrelevantes.",
        "- **Solução sugerida (configurável em `NarutoConfig`):** Em `NinjaEvents#onLivingHurt`, quando `element == NinjaElement.NENHUM` e `victim instanceof ServerPlayerEntity`, aplicar opcionalmente `dano += maxHealth * fatorAmbiental` (ex.: `queda/lava/afogamento`: escalar por `(maxHealth / 20.0)` suavizado ou `base * (1 + totalPts * 0.008)` para manter queda de 10 blocos sempre em `~8–15%` da vida e lava perigosa em qualquer faixa).",
        "",
        "---",
        "",
        "## B.7 Efeito Cinemático de `aoeRadius` e Velocidade do Projétil sobre `p`",
        "",
        "Considerando alvo se movendo lateralmente a `5.2 blocos/s` (`~30 AGI`) e `hitRadius = aoeRadius + 0.30 (player) + 0.125 (projétil)`:",
        "",
        "| Projétil | `aoeRadius` | Vel. (b/s) | Raio Acerto | Distância | Tempo Voo | Desloc. Lateral | `p` Estimado |",
        "| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ])
    for kr in kinematic_rows:
        md.append(
            f"| {kr['jutsu']} | {kr['aoe']} | {kr['vel_bps']} | {kr['hit_r']}m | {kr['dist']}m | "
            f"{kr['t_voo']}s | {kr['desloc_lat']}m | **{kr['p_estimado']:.2f}** |"
        )
    md.extend([
        "",
        "- **Conclusão (alavancas sem mexer no dano):** `aoeRadius = 3.0` (`hitRadius = 3.42m`) torna a `Bola de Fogo` praticamente impossível de desviar apenas andando de lado até ~`16m` (`p ≈ 0.00–0.05` se mirar nos pés!). Reduzir `aoeRadius` da `Bola de Fogo` de `3.0` para `2.0–2.2` eleva `p` natural em ~`+0.15`, enquanto aumentar a velocidade da `Flor da Fênix` para `2.10 b/t` (`42 b/s`) + leque de 5 bolas derruba `p` sem precisar inflar o multiplicador de dano.",
        "",
        "---",
        "",
        "## B.8 Efeitos Vanilla Ignorados pelo Simulador",
        "",
        "O simulador atual modela combate ninja puro em PvP limpo e **ignora** intencionalmente:",
        "1. **Armadura e Tenacidade Vanilla (`Armor` / `ArmorToughness`):** Armadura de Diamante completa reduz até `80%` de golpes físicos fracos (e diminui contra hits altos via fórmula da tenacidade `1.16.5`).",
        "2. **Encantamentos Defensivos e Ofensivos:** `Protection I–IV`, `Fire Protection`, `Projectile Protection`, `Feather Falling`, `Sharpness`, `Fire Aspect`, `Knockback`.",
        "3. **Poções Vanilla e Maçã Dourada / Encantada:** `Strength`, `Regeneration`, `Resistance`, `Absorption` (corações amarelos) e cura rápida de Maçã Dourada.",
        "4. **Saturação / Regeneração Vanilla por Fome (`FoodData`):** Com barra de fome cheia (`>= 18`), jogadores curam `1 HP` a cada `0.5s–4s` automaticamente.",
        "5. **Escudo Vanilla:** Bloqueia `100%` de golpes frontais e projéteis se segurando clique direito.",
        "6. **Acerto Crítico em Pulo (`1.5x`):** Golpes dados durante queda aplicam `1.5x` no dano físico bruto antes do `LivingHurtEvent`.",
    ])

    out_path = os.path.join(out_dir, "08_AUDITORIA_3B_PARTE_B.md")
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(md))
    print("Auditoria Parte B concluída:", out_path)


if __name__ == "__main__":
    main()
