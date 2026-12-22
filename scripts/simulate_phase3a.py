import concurrent.futures
import csv
import math
import os
import random
import sys
from dataclasses import dataclass, field
from typing import Dict, List, Optional, Set, Tuple

# ==============================================================================
# Protótipo Simulado — Etapa 3A (APENAS SIMULAÇÃO, NENHUMA CONSTANTE DO MOD ALTERADA)
# Testa:
#   3A.0: Distância/alcance + esquiva de projétil p (sensibilidade p=0.0, 0.25, 0.45)
#   3A.1: Caminhos (a) só HP, (b) só nerf dano, (c) combinação recomendada
#   3A.2: Efeitos proporcionais (Fraqueza -15%/-25% melee, Cura/Regen % HP, Byakugan dreno %)
#   3A.3: Paridade NIN/ESP (80-120% de TAI), Flor da Fênix 1 impacto forte, Rasengan/Furacão <=25%, desvincular andar_agua
#   3A.4: AGI -> Esquiva (cap 35%), CDR (cap 35%), Move Speed (cap +60%)
#   3A.5: Defesa com retorno decrescente 100/(100+X) incluindo VIT
# ==============================================================================

CLANS = {
    "sem_cla": {"name": "Sem Clã", "tp_mult": 1.20, "bonus": (0, 0, 0, 0, 0)},
    "uchiha":  {"name": "Uchiha",  "tp_mult": 1.00, "bonus": (0, 2, 3, 2, 5)},
    "hyuga":   {"name": "Hyuga",   "tp_mult": 1.00, "bonus": (1, 4, 2, 5, 0)},
    "uzumaki": {"name": "Uzumaki", "tp_mult": 1.00, "bonus": (6, 1, 0, 5, 0)},
    "senju":   {"name": "Senju",   "tp_mult": 1.00, "bonus": (4, 2, 1, 2, 3)},
}

PASSIVES_3A = [
    ("moldagem_basica", None, None, {}),
    ("controle_refinado", "moldagem_basica", None, {"esp": 10}),
    ("concentracao_shinobi", "controle_refinado", None, {"esp": 25}),
    ("reserva_profunda", "concentracao_shinobi", None, {"esp": 45}),
    ("passo_silencioso", "moldagem_basica", None, {"agi": 10}),
    ("reflexo_anbu", "passo_silencioso", None, {"agi": 25}),
    ("corpo_calejado", "moldagem_basica", None, {"vit": 10}),
    ("regeneracao_celular", "corpo_calejado", None, {"vit": 35}),
    ("forca_explosiva", "corpo_calejado", None, {"tai": 20}),
    ("selo_rapido", "moldagem_basica", None, {"nin": 15}),
    ("maestria_elemental", "selo_rapido", None, {"nin": 35}),
    ("fluxo_chakra_arma", "selo_rapido", None, {"tai": 15, "esp": 20}),
    ("uchiha_olho_perspicaz", "selo_rapido", "uchiha", {"nin": 20}),
    ("hyuga_fluxo_tenketsu", "controle_refinado", "hyuga", {"esp": 20}),
    ("uzumaki_lacos_vitais", "corpo_calejado", "uzumaki", {"vit": 20}),
    ("senju_heranca_ashura", "corpo_calejado", "senju", {"vit": 20}),
]

# Na proposta 3A.3, bola de fogo, bala de água e furacão não dependem mais de andar_agua (ESP >= 8)
SKILLS_3A = [
    ("andar_agua", None, None, {"esp": 8}),
    ("andar_parede", "andar_agua", None, {"esp": 15, "agi": 10}),
    ("kawarimi", "andar_agua", None, {"agi": 10, "esp": 10}),
    ("katon_bola_fogo", None, None, {"nin": 12}),
    ("katon_flor_fenix", "katon_bola_fogo", None, {"nin": 28}),
    ("suiton_bala_agua", None, None, {"nin": 12, "esp": 12}),
    ("taijutsu_furacao", None, None, {"tai": 18, "agi": 15}),
    ("rasengan", "andar_parede", None, {"nin": 28, "esp": 25}),
    ("uchiha_sharingan", "katon_bola_fogo", "uchiha", {"nin": 16, "esp": 14}),
    ("hyuga_byakugan", "taijutsu_furacao", "hyuga", {"tai": 16, "esp": 16}),
    ("uzumaki_correntes", None, "uzumaki", {"vit": 15, "esp": 16}),
    ("senju_vitalidade_floresta", None, "senju", {"vit": 14, "nin": 12}),
]


@dataclass
class BalanceParams:
    name: str
    # 3A.1 HP e Dano (Caminho C calibrado para 12-25s em todas as faixas e >=4s pior caso)
    hp_base: float = 30.0
    hp_per_total_base_pt: float = 1.25
    hp_per_eff_vit: float = 1.65
    tai_per_pt: float = 0.130
    melee_base_fist: float = 2.0
    # 3A.3 Jutsus e NIN (paridade 80-120% com TAI e dano isolado <= 25% Híbrida até em 100% NIN)
    nin_per_pt: float = 0.068
    fireball_base: float = 6.0
    fireball_cd: float = 2.7
    fireball_cost: float = 18.0
    fireball_dot: float = 2.0
    phoenix_base: float = 6.2       # 1 impacto forte em alvo único (3A.3) -> <= 25% até com 100% NIN
    phoenix_cd: float = 3.1
    phoenix_cost: float = 22.0
    phoenix_dot: float = 2.0
    water_base: float = 5.6
    water_cd: float = 2.4
    water_cost: float = 16.0
    # Linearizado para nunca passar de ~25% da vida Híbrida em nenhuma faixa
    furacao_base: float = 6.5
    furacao_tai_coef: float = 0.17
    furacao_cd: float = 5.5
    furacao_cost: float = 22.0
    rasengan_base: float = 9.0
    rasengan_esp_coef: float = 0.18
    rasengan_nin_coef: float = 0.24
    rasengan_cd: float = 8.0
    rasengan_cost: float = 36.0
    correntes_base: float = 9.5
    correntes_esp_coef: float = 0.25
    correntes_nin_coef: float = 0.30
    correntes_cd: float = 8.0
    correntes_cost: float = 32.0
    # 3A.4 AGI
    dodge_agi_max: float = 0.28
    dodge_agi_k: float = 120.0
    dodge_total_cap: float = 0.35
    cdr_agi_max: float = 0.35
    cdr_agi_k: float = 150.0
    move_speed_cap: float = 0.60
    # 3A.5 Defesa 100/(100+X)
    vit_def_coef: float = 0.35
    corpo_calejado_def: float = 12.0
    senju_ashura_def: float = 9.0
    # 3A.2 Proporcionais + Clãs (identidade + equilíbrio 45-55%, counters 55-60%)
    weak1_mult: float = 0.87   # Byakugan: -13% melee
    weak2_mult: float = 0.78   # Correntes: -22% melee
    byakugan_melee_bonus: float = 0.12
    byakugan_ck_drain_base: float = 5.0
    byakugan_ck_drain_pct: float = 0.025
    byakugan_proj_evade_bonus: float = 0.08
    sharingan_nin_bonus: float = 0.06
    sharingan_dodge_bonus: float = 0.05
    sharingan_cost_penalty: float = 1.25
    senju_res1_mult: float = 0.93  # -7% dano 3s
    senju_heal_pct_base: float = 0.06
    senju_heal_pct_nin_coef: float = 0.00018 # +0.018% por NIN (cap +2.5%)
    senju_regen2_pct_sec: float = 0.006      # +0.6% HP máx / s por 4s
    senju_cd: float = 22.0
    # Sem Clã: adaptabilidade em PvP (além de +20% TP em progressão real)
    sem_cla_adapt_bonus: float = 0.15
    apply_sem_cla_perk: bool = False
    # Desbloqueio de árvores (sem exigir andar_agua para jutsus principais)
    require_andar_agua: bool = False
    # 3A.0 Realismo
    use_distance: bool = True
    projectile_evade_p: float = 0.25


PARAMS_CAMINHO_A = BalanceParams(
    name="Caminho A (Só +HP Base)",
    hp_base=40.0, hp_per_total_base_pt=4.50, hp_per_eff_vit=2.00,
    tai_per_pt=0.50, melee_base_fist=1.0,
    nin_per_pt=0.025, fireball_base=8.0, fireball_cd=5.0, fireball_cost=30.0, fireball_dot=3.0,
    phoenix_base=3.8, phoenix_cd=7.0, phoenix_cost=45.0, phoenix_dot=2.0,
    water_base=7.0, water_cd=4.0, water_cost=28.0,
    furacao_base=6.0, furacao_tai_coef=0.65,
    rasengan_base=10.0, rasengan_esp_coef=0.40, rasengan_nin_coef=0.0,
    vit_def_coef=0.0, corpo_calejado_def=6.0, senju_ashura_def=5.0,
    use_distance=False,
)

PARAMS_CAMINHO_B = BalanceParams(
    name="Caminho B (Só Nerf Dano, HP Atual)",
    hp_base=20.0, hp_per_total_base_pt=0.0, hp_per_eff_vit=2.00,
    tai_per_pt=0.065, melee_base_fist=1.0,
    nin_per_pt=0.018, fireball_base=4.5, fireball_cd=3.5, fireball_cost=20.0, fireball_dot=1.0,
    phoenix_base=5.5, phoenix_cd=5.0, phoenix_cost=30.0, phoenix_dot=1.0,
    water_base=4.0, water_cd=3.0, water_cost=18.0,
    furacao_base=4.0, furacao_tai_coef=0.09,
    rasengan_base=6.0, rasengan_esp_coef=0.08, rasengan_nin_coef=0.10,
    vit_def_coef=0.45,
    use_distance=False,
)

PARAMS_3A = BalanceParams(name="Proposta 3A (Caminho C Combinado)")


def allocate_by_weights(total_pts: int, weights: Tuple[float, float, float, float, float]) -> Tuple[int, int, int, int, int]:
    raw = [total_pts * w for w in weights]
    floored = [int(math.floor(x)) for x in raw]
    rem = total_pts - sum(floored)
    order = sorted(range(5), key=lambda i: raw[i] - floored[i], reverse=True)
    for i in order[:rem]:
        floored[i] += 1
    return tuple(floored)  # type: ignore


def snap_tick(sec: float, dt: float = 0.05) -> float:
    return round(round(sec / dt) * dt, 4)


def resolve_unlocks(clan: str, eff: Dict[str, int], p: BalanceParams) -> Tuple[Set[str], Set[str]]:
    passives: Set[str] = set()
    changed = True
    while changed:
        changed = False
        for pid, parent, req_clan, reqs in PASSIVES_3A:
            if pid in passives:
                continue
            if req_clan is not None and req_clan != clan:
                continue
            if parent is not None and parent not in passives:
                continue
            if all(eff[k] >= v for k, v in reqs.items()):
                passives.add(pid)
                changed = True

    skills: Set[str] = set()
    changed = True
    while changed:
        changed = False
        for sid, parent, req_clan, reqs in SKILLS_3A:
            if sid in skills:
                continue
            if req_clan is not None and req_clan != clan:
                continue
            eff_parent = "andar_agua" if (p.require_andar_agua and sid in ("katon_bola_fogo", "suiton_bala_agua", "taijutsu_furacao")) else parent
            if eff_parent is not None and eff_parent not in skills:
                continue
            if all(eff[k] >= v for k, v in reqs.items()):
                skills.add(sid)
                changed = True
    return passives, skills


@dataclass
class Build3A:
    name: str
    clan: str
    base_pts: int
    alloc: Tuple[int, int, int, int, int]
    eff_vit: int
    eff_tai: int
    eff_agi: int
    eff_esp: int
    eff_nin: int
    passives: Set[str]
    skills: Set[str]
    max_hp: float
    max_chakra: float
    regen_sec: float
    charge_sec: float
    cost_mult: float
    nin_mult_base: float
    passive_nin_flat: float
    melee_mult_base: float
    dodge_base: float
    cdr_mult: float
    move_speed_bps: float
    dmg_red_mult: float
    melee_hit_fist: float
    melee_hit_sword: float
    max_single_jutsu_dmg: float
    max_single_jutsu_label: str


def build_3a(
    name: str,
    clan: str,
    alloc: Tuple[int, int, int, int, int],
    p: BalanceParams,
    bonus_override: Optional[Tuple[int, int, int, int, int]] = None,
) -> Build3A:
    bv, bt, ba, be, bn = alloc
    base_total = bv + bt + ba + be + bn
    cv, ct, ca, ce, cn = bonus_override if bonus_override is not None else CLANS[clan]["bonus"]
    ev, et, ea, ee, en = bv + cv, bt + ct, ba + ca, be + ce, bn + cn
    eff = {"vit": ev, "tai": et, "agi": ea, "esp": ee, "nin": en}
    passives, skills = resolve_unlocks(clan, eff, p)

    # 3A.1 HP combinado
    max_hp = p.hp_base + base_total * p.hp_per_total_base_pt + ev * p.hp_per_eff_vit
    if "corpo_calejado" in passives:
        max_hp *= 1.05
    if "uzumaki_lacos_vitais" in passives:
        max_hp *= 1.08
    if "senju_heranca_ashura" in passives:
        max_hp *= 1.04
    if p.apply_sem_cla_perk and clan == "sem_cla":
        max_hp *= (1.0 + p.sem_cla_adapt_bonus)

    # Chakra (mantido forte com ESP para sustentar rotação 3A.3)
    ck_base = 100.0 + ee * 15.0 + (25.0 if "moldagem_basica" in passives else 0.0)
    ck_mult = 1.0 + (0.15 if "reserva_profunda" in passives else 0.0) + (0.20 if "uzumaki_lacos_vitais" in passives else 0.0)
    max_ck = ck_base * ck_mult

    regen_sec = 1.2 + ee * 0.14 + (1.2 if "controle_refinado" in passives else 0.0)
    charge_sec = (14.0 + ee * 0.80) * (1.0 + (0.10 if "moldagem_basica" in passives else 0.0) + (0.35 if "concentracao_shinobi" in passives else 0.0))

    cost_red = (0.10 if "controle_refinado" in passives else 0.0) + (0.10 if "maestria_elemental" in passives else 0.0) + (0.10 if "hyuga_fluxo_tenketsu" in passives else 0.0)
    cost_mult = max(0.40, 1.0 - cost_red)

    passive_nin_flat = 1.0
    if "selo_rapido" in passives:
        passive_nin_flat += 0.12
    if "maestria_elemental" in passives:
        passive_nin_flat += 0.18
    if "fluxo_chakra_arma" in passives:
        passive_nin_flat += 0.06
    if "uchiha_olho_perspicaz" in passives:
        passive_nin_flat += 0.10
    if p.apply_sem_cla_perk and clan == "sem_cla":
        passive_nin_flat += p.sem_cla_adapt_bonus

    nin_mult_base = passive_nin_flat + en * p.nin_per_pt

    melee_mult = 1.0
    if "forca_explosiva" in passives:
        melee_mult += 0.10
    if "fluxo_chakra_arma" in passives:
        melee_mult += 0.08
    if "hyuga_fluxo_tenketsu" in passives:
        melee_mult += 0.10
    if p.apply_sem_cla_perk and clan == "sem_cla":
        melee_mult += p.sem_cla_adapt_bonus

    # 3A.4 AGI
    dodge_agi = p.dodge_agi_max * (ea / (ea + p.dodge_agi_k)) if ea > 0 else 0.0
    dodge_passive = (0.04 if "reflexo_anbu" in passives else 0.0) + (0.04 if "uchiha_olho_perspicaz" in passives else 0.0)
    dodge_base = min(p.dodge_total_cap, dodge_agi + dodge_passive)

    cdr_agi = p.cdr_agi_max * (ea / (ea + p.cdr_agi_k)) if ea > 0 else 0.0
    cdr_mult = max(0.65, 1.0 - cdr_agi)

    ms_bonus = p.move_speed_cap * (ea / (ea + 150.0)) + (0.05 if "passo_silencioso" in passives else 0.0)
    ms_bonus = min(p.move_speed_cap, ms_bonus)
    move_speed_bps = 4.317 * (1.0 + ms_bonus)

    # 3A.5 Defesa 100 / (100 + X)
    def_x = ev * p.vit_def_coef
    if "corpo_calejado" in passives:
        def_x += p.corpo_calejado_def
    if "senju_heranca_ashura" in passives:
        def_x += p.senju_ashura_def
    dmg_red_mult = 100.0 / (100.0 + def_x)

    atk_bonus = et * p.tai_per_pt
    melee_hit_fist = (p.melee_base_fist + atk_bonus) * melee_mult
    melee_hit_sword = (p.melee_base_fist + 7.0 + atk_bonus) * melee_mult

    # Maior dano de jutsu isolado
    nin_eff = nin_mult_base + (p.sharingan_nin_bonus if "uchiha_sharingan" in skills else 0.0)
    flat_eff = passive_nin_flat + (p.sharingan_nin_bonus if "uchiha_sharingan" in skills else 0.0)
    mel_eff = melee_mult + (p.byakugan_melee_bonus if "hyuga_byakugan" in skills else 0.0)

    cands: List[Tuple[float, str]] = []
    if "katon_bola_fogo" in skills:
        cands.append((p.fireball_base * nin_eff + p.fireball_dot, "Bola de Fogo"))
    if "katon_flor_fenix" in skills:
        cands.append((p.phoenix_base * nin_eff + p.phoenix_dot, "Flor da Fênix"))
    if "suiton_bala_agua" in skills:
        cands.append((p.water_base * nin_eff, "Bala de Água"))
    if "taijutsu_furacao" in skills:
        cands.append(((p.furacao_base + et * p.furacao_tai_coef) * mel_eff, "Furacão da Folha"))
    if "uzumaki_correntes" in skills:
        cands.append(((p.correntes_base + ee * p.correntes_esp_coef + en * p.correntes_nin_coef) * flat_eff, "Correntes"))
    if "rasengan" in skills:
        ras_b = (p.rasengan_base + ee * p.rasengan_esp_coef + en * p.rasengan_nin_coef) * flat_eff
        cands.append((melee_hit_fist + ras_b, "Golpe + Rasengan"))

    max_j_dmg, max_j_lbl = max(cands, key=lambda x: x[0]) if cands else (0.0, "Nenhum")

    return Build3A(
        name=name, clan=clan, base_pts=base_total, alloc=alloc,
        eff_vit=ev, eff_tai=et, eff_agi=ea, eff_esp=ee, eff_nin=en,
        passives=passives, skills=skills,
        max_hp=max_hp, max_chakra=max_ck, regen_sec=regen_sec, charge_sec=charge_sec,
        cost_mult=cost_mult, nin_mult_base=nin_mult_base, passive_nin_flat=passive_nin_flat,
        melee_mult_base=melee_mult, dodge_base=dodge_base, cdr_mult=cdr_mult,
        move_speed_bps=move_speed_bps, dmg_red_mult=dmg_red_mult,
        melee_hit_fist=melee_hit_fist, melee_hit_sword=melee_hit_sword,
        max_single_jutsu_dmg=max_j_dmg, max_single_jutsu_label=max_j_lbl,
    )


@dataclass
class Fighter3A:
    build: Build3A
    hp: float
    chakra: float
    charging: bool = False
    sharingan_on: bool = False
    byakugan_on: bool = False
    rasengan_until: float = -1.0
    cds: Dict[str, float] = field(default_factory=dict)
    next_melee_t: float = 0.0
    next_action_t: float = 0.0
    heal_reaction_t: float = -1.0
    kawarimi_reaction_t: float = -1.0
    iframe_until: float = -1.0
    last_hurt_raw: float = 0.0
    slow_level: int = 0
    slow_until: float = -1.0
    weakness_level: int = 0
    weakness_until: float = -1.0
    regen2_until: float = -1.0
    res1_until: float = -1.0
    fire_ticks: List[float] = field(default_factory=list)
    last_regen_passive_t: float = 0.0
    last_regen2_t: float = 0.0
    damage_dealt: float = 0.0
    kawarimi_evade_until: float = -1.0

    def active_nin_mult(self, p: BalanceParams) -> float:
        return self.build.nin_mult_base + (p.sharingan_nin_bonus if self.sharingan_on else 0.0)

    def active_flat_nin(self, p: BalanceParams) -> float:
        return self.build.passive_nin_flat + (p.sharingan_nin_bonus if self.sharingan_on else 0.0)

    def active_melee_mult(self, p: BalanceParams) -> float:
        return self.build.melee_mult_base + (p.byakugan_melee_bonus if self.byakugan_on else 0.0)

    def active_dodge(self, p: BalanceParams) -> float:
        return min(p.dodge_total_cap, self.build.dodge_base + (p.sharingan_dodge_bonus if self.sharingan_on else 0.0))

    def active_atk_spd(self) -> float:
        return 4.0 + min(4.0, self.build.eff_agi * 0.02) + (0.6 if self.sharingan_on else 0.0)


def apply_dmg_3a(
    atk: Fighter3A,
    dfn: Fighter3A,
    raw_hurt_base: float,
    t: float,
    rng: random.Random,
    p: BalanceParams,
    is_melee: bool = False,
    melee_mult_event: float = 1.0,
    weak_mult_event: float = 1.0,
    rasengan_bonus_event: float = 0.0,
    can_dodge: bool = True,
    ignores_res: bool = False,
    is_projectile: bool = False,
) -> float:
    if raw_hurt_base <= 0.0:
        return 0.0
    if is_projectile:
        evade_p = p.projectile_evade_p + (p.byakugan_proj_evade_bonus if dfn.byakugan_on else 0.0)
        if evade_p > 0.0 and rng.random() < evade_p:
            return 0.0

    if t < dfn.iframe_until - 1e-6:
        if raw_hurt_base <= dfn.last_hurt_raw + 1e-6:
            return 0.0
        hurt_after_iframe = raw_hurt_base - dfn.last_hurt_raw
        dfn.last_hurt_raw = raw_hurt_base
    else:
        hurt_after_iframe = raw_hurt_base
        dfn.last_hurt_raw = raw_hurt_base
        dfn.iframe_until = t + 0.50

    dmg = hurt_after_iframe
    if is_melee:
        # 3A.2: Fraqueza proporcional garante que o golpe nunca zera nem bloqueia o Rasengan!
        dmg = dmg * melee_mult_event * weak_mult_event + rasengan_bonus_event

    if can_dodge:
        if t < dfn.kawarimi_evade_until:
            return 0.0
        if rng.random() < dfn.active_dodge(p):
            return 0.0

    if not ignores_res:
        dmg *= dfn.build.dmg_red_mult
        if t < dfn.res1_until:
            dmg *= p.senju_res1_mult

    dfn.hp -= dmg
    atk.damage_dealt += dmg
    return dmg


def simulate_build_dps_3a(b: Build3A, p: BalanceParams, duration: float = 120.0, burst_w: float = 5.0, nin_only: bool = False) -> Tuple[float, float]:
    dt = 0.05
    rng = random.Random(42)
    dummy_b = build_3a("Dummy", "sem_cla", (0, 0, 0, 0, 0), p)

    def run(total_t: float) -> float:
        atk = Fighter3A(build=b, hp=b.max_hp, chakra=b.max_chakra)
        dummy = Fighter3A(build=dummy_b, hp=1e9, chakra=0.0)
        if "uchiha_sharingan" in b.skills and atk.chakra >= 20.0 * b.cost_mult:
            atk.chakra -= 20.0 * b.cost_mult
            atk.sharingan_on = True
        elif "hyuga_byakugan" in b.skills and atk.chakra >= 20.0 * b.cost_mult:
            atk.chakra -= 20.0 * b.cost_mult
            atk.byakugan_on = True

        steps = int(round(total_t / dt))
        for step in range(steps):
            t = round(step * dt, 4)

            still = []
            for ft in dummy.fire_ticks:
                if abs(t - ft) < dt * 0.5:
                    apply_dmg_3a(atk, dummy, 1.0, t, rng, p, can_dodge=False, ignores_res=True)
                elif ft > t:
                    still.append(ft)
            dummy.fire_ticks = still

            if step % 10 == 0 and step > 0:
                if atk.sharingan_on:
                    up = 0.75 * b.cost_mult
                    if atk.chakra >= up:
                        atk.chakra -= up
                    else:
                        atk.sharingan_on = False
                if atk.byakugan_on:
                    up = 0.75 * b.cost_mult
                    if atk.chakra >= up:
                        atk.chakra -= up
                    else:
                        atk.byakugan_on = False
                if not atk.charging:
                    atk.chakra = min(b.max_chakra, atk.chakra + b.regen_sec * 0.5)

            if atk.charging:
                if step % 5 == 0 and step > 0:
                    atk.chakra = min(b.max_chakra, atk.chakra + b.charge_sec * 0.25)
                if atk.chakra >= min(b.max_chakra * 0.85, 70.0 * b.cost_mult):
                    atk.charging = False
                continue

            nin_m = atk.active_nin_mult(p)
            flat_m = atk.active_flat_nin(p)
            melee_m = atk.active_melee_mult(p)

            cands = []
            if not nin_only and "rasengan" in b.skills and t >= atk.cds.get("rasengan", 0.0) and atk.rasengan_until < t:
                cands.append(("rasengan", p.rasengan_cost * b.cost_mult, p.rasengan_cd * b.cdr_mult, 999.0))
            if "katon_flor_fenix" in b.skills and t >= atk.cds.get("katon_flor_fenix", 0.0):
                cands.append(("katon_flor_fenix", p.phoenix_cost * b.cost_mult, p.phoenix_cd * b.cdr_mult, p.phoenix_base * nin_m))
            if not nin_only and "uzumaki_correntes" in b.skills and t >= atk.cds.get("uzumaki_correntes", 0.0):
                cands.append(("uzumaki_correntes", p.correntes_cost * b.cost_mult, p.correntes_cd * b.cdr_mult, (p.correntes_base + b.eff_esp * p.correntes_esp_coef + b.eff_nin * p.correntes_nin_coef) * flat_m))
            if "katon_bola_fogo" in b.skills and t >= atk.cds.get("katon_bola_fogo", 0.0):
                cands.append(("katon_bola_fogo", p.fireball_cost * b.cost_mult, p.fireball_cd * b.cdr_mult, p.fireball_base * nin_m))
            if "suiton_bala_agua" in b.skills and t >= atk.cds.get("suiton_bala_agua", 0.0):
                cands.append(("suiton_bala_agua", p.water_cost * b.cost_mult, p.water_cd * b.cdr_mult, p.water_base * nin_m))
            if not nin_only and "taijutsu_furacao" in b.skills and t >= atk.cds.get("taijutsu_furacao", 0.0):
                cands.append(("taijutsu_furacao", p.furacao_cost * b.cost_mult, p.furacao_cd * b.cdr_mult, (p.furacao_base + b.eff_tai * p.furacao_tai_coef) * melee_m))

            can_fire = t >= dummy.iframe_until - 1e-6
            used = False
            for jid, ck, cd, raw_est in cands:
                if atk.chakra >= ck and (can_fire or jid == "rasengan" or raw_est > dummy.last_hurt_raw + 1.0):
                    atk.chakra -= ck
                    atk.cds[jid] = t + cd
                    used = True
                    if jid == "rasengan":
                        atk.rasengan_until = t + 6.0
                    elif jid == "katon_flor_fenix":
                        d = apply_dmg_3a(atk, dummy, raw_est, t, rng, p, can_dodge=False, is_projectile=True)
                        if d > 0:
                            dummy.fire_ticks.extend([t + 1.0, t + 2.0])
                    elif jid == "katon_bola_fogo":
                        d = apply_dmg_3a(atk, dummy, raw_est, t, rng, p, can_dodge=False, is_projectile=True)
                        if d > 0:
                            dummy.fire_ticks.extend([t + 1.0, t + 2.0])
                    elif jid == "suiton_bala_agua":
                        apply_dmg_3a(atk, dummy, raw_est, t, rng, p, can_dodge=False, is_projectile=True)
                        dummy.fire_ticks.clear()
                    else:
                        apply_dmg_3a(atk, dummy, raw_est, t, rng, p, can_dodge=False)
                    break

            if not used and cands and atk.chakra < min(c[1] for c in cands):
                if nin_only or b.eff_nin > b.eff_tai or b.melee_hit_fist < 12.0:
                    atk.charging = True
                    continue

            if not nin_only:
                raw_m = p.melee_base_fist + b.eff_tai * p.tai_per_pt
                if t >= atk.next_melee_t - 1e-6 and (t >= dummy.iframe_until - 1e-6 or raw_m > dummy.last_hurt_raw + 1e-6):
                    ras_b = 0.0
                    if t <= atk.rasengan_until + 1e-6:
                        ras_b = (p.rasengan_base + b.eff_esp * p.rasengan_esp_coef + b.eff_nin * p.rasengan_nin_coef) * flat_m
                        atk.rasengan_until = -1.0
                    apply_dmg_3a(atk, dummy, raw_m, t, rng, p, is_melee=True, melee_mult_event=melee_m, rasengan_bonus_event=ras_b, can_dodge=False)
                    atk.next_melee_t = snap_tick(t + (1.0 / atk.active_atk_spd()))

        return atk.damage_dealt / total_t

    return run(burst_w), run(duration)


def simulate_pvp_3a(
    b1: Build3A,
    b2: Build3A,
    rng: random.Random,
    p: BalanceParams,
    first_actor: int = 1,
    max_time: float = 120.0,
) -> Tuple[int, float, float]:
    dt = 0.05
    r1 = snap_tick(rng.uniform(0.20, 0.50))
    r2 = snap_tick(rng.uniform(0.20, 0.50))

    f1 = Fighter3A(build=b1, hp=b1.max_hp, chakra=b1.max_chakra, next_action_t=r1, next_melee_t=r1)
    f2 = Fighter3A(build=b2, hp=b2.max_hp, chakra=b2.max_chakra, next_action_t=r2, next_melee_t=r2)

    # 3A.0: Distância simples inicial de combate (4.5 blocos; melee precisa <= 3.0)
    distance = 4.5 if p.use_distance else 2.0
    first_hit_t: Optional[float] = None

    def human_delay() -> float:
        return snap_tick(rng.uniform(0.20, 0.50))

    def step_fighter(me: Fighter3A, opp: Fighter3A, t: float, step: int) -> None:
        nonlocal distance, first_hit_t

        still = []
        for ft in me.fire_ticks:
            if abs(t - ft) < dt * 0.5:
                d_f = apply_dmg_3a(opp, me, 1.0, t, rng, p, can_dodge=False, ignores_res=True)
                if d_f > 0 and first_hit_t is None:
                    first_hit_t = t
            elif ft > t:
                still.append(ft)
        me.fire_ticks = still

        if step % 10 == 0 and step > 0:
            if me.sharingan_on:
                up = 1.15 * me.build.cost_mult
                if me.chakra >= up:
                    me.chakra -= up
                else:
                    me.sharingan_on = False
            if me.byakugan_on:
                up = 0.85 * me.build.cost_mult
                if me.chakra >= up:
                    me.chakra -= up
                else:
                    me.byakugan_on = False
            if not me.charging:
                me.chakra = min(me.build.max_chakra, me.chakra + me.build.regen_sec * 0.5)

        if t < me.regen2_until - 1e-6 and (t - me.last_regen2_t) >= 1.0 - 1e-6:
            me.last_regen2_t = t
            me.hp = min(me.build.max_hp, me.hp + me.build.max_hp * p.senju_regen2_pct_sec)

        if "regeneracao_celular" in me.build.passives and (t - me.last_regen_passive_t) >= 2.0 - 1e-6:
            me.last_regen_passive_t = t
            me.hp = min(me.build.max_hp, me.hp + me.build.max_hp * 0.005)

        if me.hp <= 0.0:
            return

        if "senju_vitalidade_floresta" in me.build.skills and me.hp < me.build.max_hp * 0.72:
            if me.heal_reaction_t < 0.0:
                me.heal_reaction_t = t + human_delay()
        else:
            me.heal_reaction_t = -1.0

        if "kawarimi" in me.build.skills and me.hp < me.build.max_hp * 0.55:
            if me.kawarimi_reaction_t < 0.0:
                me.kawarimi_reaction_t = t + human_delay()
        else:
            me.kawarimi_reaction_t = -1.0

        # Movimento por tick (3A.0): kiter recua a 0.55x (backpedal) e perseguidor corre a 1.25x (+12% se Byakugan)
        if p.use_distance:
            slow_f = 0.40 if (t < me.slow_until and me.slow_level >= 3) else (0.70 if t < me.slow_until else 1.0)
            bya_spd = 1.12 if me.byakugan_on else 1.0
            my_spd = me.build.move_speed_bps * bya_spd * slow_f * (0.65 if me.charging else 1.0) * dt
            prefers_ranged = (me.build.eff_nin > me.build.eff_tai * 1.4) and not me.charging
            if prefers_ranged:
                if distance < 7.0:
                    distance = min(10.0, distance + my_spd * 0.55)
            else:
                if distance > 2.2:
                    distance = max(2.0, distance - my_spd * 1.25)

        if t < me.next_action_t - 1e-6:
            return

        if me.charging:
            if step % 5 == 0 and step > 0:
                me.chakra = min(me.build.max_chakra, me.chakra + me.build.charge_sec * 0.25)
            if me.chakra >= min(me.build.max_chakra * 0.65, 65.0 * me.build.cost_mult):
                me.charging = False
                me.next_action_t = t + human_delay()
            return

        if "uchiha_sharingan" in me.build.skills and not me.sharingan_on and t >= me.cds.get("uchiha_sharingan", 0.0):
            c = 20.0 * me.build.cost_mult
            if me.chakra >= c + 15.0:
                me.chakra -= c
                me.cds["uchiha_sharingan"] = t + 3.0
                me.sharingan_on = True
                me.next_action_t = t + human_delay()
                return

        if "hyuga_byakugan" in me.build.skills and not me.byakugan_on and t >= me.cds.get("hyuga_byakugan", 0.0):
            c = 20.0 * me.build.cost_mult
            if me.chakra >= c + 10.0:
                me.chakra -= c
                me.cds["hyuga_byakugan"] = t + 3.0
                me.byakugan_on = True
                me.next_action_t = t + human_delay()
                return

        if ("senju_vitalidade_floresta" in me.build.skills
                and me.hp < me.build.max_hp * 0.72
                and t >= me.heal_reaction_t - 1e-6
                and t >= me.cds.get("senju_vitalidade_floresta", 0.0)):
            c = 45.0 * me.build.cost_mult
            if me.chakra >= c:
                me.chakra -= c
                me.cds["senju_vitalidade_floresta"] = t + p.senju_cd * me.build.cdr_mult
                heal_pct = p.senju_heal_pct_base + min(0.025, me.build.eff_nin * p.senju_heal_pct_nin_coef)
                me.hp = min(me.build.max_hp, me.hp + me.build.max_hp * heal_pct)
                me.regen2_until = t + 4.0
                me.res1_until = t + 3.0
                me.heal_reaction_t = -1.0
                me.next_action_t = t + human_delay()
                return

        if ("kawarimi" in me.build.skills
                and me.hp < me.build.max_hp * 0.55
                and t >= me.kawarimi_reaction_t - 1e-6
                and t >= me.cds.get("kawarimi", 0.0)):
            c = 25.0 * me.build.cost_mult
            if me.chakra >= c:
                me.chakra -= c
                me.cds["kawarimi"] = t + 14.0 * me.build.cdr_mult
                me.kawarimi_evade_until = t + 1.0
                if p.use_distance:
                    distance = min(9.0, distance + 3.0)
                me.kawarimi_reaction_t = -1.0
                me.next_action_t = t + human_delay()
                return

        nin_m = me.active_nin_mult(p)
        flat_m = me.active_flat_nin(p)
        melee_m = me.active_melee_mult(p)
        ck_pen = p.sharingan_cost_penalty if me.sharingan_on else 1.0
        can_hit = t >= opp.iframe_until - 1e-6
        used = False

        if "uzumaki_correntes" in me.build.skills and distance <= 5.5 and t >= me.cds.get("uzumaki_correntes", 0.0):
            ck = p.correntes_cost * me.build.cost_mult * ck_pen
            raw = (p.correntes_base + me.build.eff_esp * p.correntes_esp_coef + me.build.eff_nin * p.correntes_nin_coef) * flat_m
            if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                me.chakra -= ck
                me.cds["uzumaki_correntes"] = t + p.correntes_cd * me.build.cdr_mult
                if apply_dmg_3a(me, opp, raw, t, rng, p) > 0:
                    if first_hit_t is None:
                        first_hit_t = t
                    opp.slow_level = max(opp.slow_level, 3)
                    opp.slow_until = t + 3.5
                    opp.weakness_level = max(opp.weakness_level, 2)
                    opp.weakness_until = t + 4.0
                    if p.use_distance:
                        distance = max(2.0, distance - 2.5)  # Correntes puxam o alvo para perto
                used = True

        if not used and "rasengan" in me.build.skills and distance <= 4.5 and t >= me.cds.get("rasengan", 0.0) and me.rasengan_until < t:
            ck = p.rasengan_cost * me.build.cost_mult * ck_pen
            if me.chakra >= ck:
                me.chakra -= ck
                me.cds["rasengan"] = t + p.rasengan_cd * me.build.cdr_mult
                me.rasengan_until = t + 6.0
                used = True

        if not used and "katon_flor_fenix" in me.build.skills and t >= me.cds.get("katon_flor_fenix", 0.0):
            ck = p.phoenix_cost * me.build.cost_mult * ck_pen
            raw = p.phoenix_base * nin_m
            if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                me.chakra -= ck
                me.cds["katon_flor_fenix"] = t + p.phoenix_cd * me.build.cdr_mult
                if apply_dmg_3a(me, opp, raw, t, rng, p, is_projectile=True) > 0:
                    if first_hit_t is None:
                        first_hit_t = t
                    opp.fire_ticks.extend([t + 1.0, t + 2.0])
                used = True

        if not used and "katon_bola_fogo" in me.build.skills and t >= me.cds.get("katon_bola_fogo", 0.0):
            ck = p.fireball_cost * me.build.cost_mult * ck_pen
            raw = p.fireball_base * nin_m
            if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                me.chakra -= ck
                me.cds["katon_bola_fogo"] = t + p.fireball_cd * me.build.cdr_mult
                if apply_dmg_3a(me, opp, raw, t, rng, p, is_projectile=True) > 0:
                    if first_hit_t is None:
                        first_hit_t = t
                    opp.fire_ticks.extend([t + 1.0, t + 2.0])
                used = True

        if not used and "suiton_bala_agua" in me.build.skills and t >= me.cds.get("suiton_bala_agua", 0.0):
            ck = p.water_cost * me.build.cost_mult * ck_pen
            raw = p.water_base * nin_m
            if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                me.chakra -= ck
                me.cds["suiton_bala_agua"] = t + p.water_cd * me.build.cdr_mult
                me.fire_ticks.clear()
                if apply_dmg_3a(me, opp, raw, t, rng, p, is_projectile=True) > 0:
                    if first_hit_t is None:
                        first_hit_t = t
                    opp.fire_ticks.clear()
                    opp.slow_level = max(opp.slow_level, 2)
                    opp.slow_until = t + 1.5
                used = True

        if not used and "taijutsu_furacao" in me.build.skills and distance <= 3.5 and t >= me.cds.get("taijutsu_furacao", 0.0):
            ck = p.furacao_cost * me.build.cost_mult
            raw = (p.furacao_base + me.build.eff_tai * p.furacao_tai_coef) * melee_m
            if me.chakra >= ck and (can_hit or raw > opp.last_hurt_raw + 1.0):
                me.chakra -= ck
                me.cds["taijutsu_furacao"] = t + p.furacao_cd * me.build.cdr_mult
                if apply_dmg_3a(me, opp, raw, t, rng, p) > 0 and first_hit_t is None:
                    first_hit_t = t
                used = True

        if used:
            me.next_action_t = t + human_delay()
            return

        if not used and me.build.eff_nin > me.build.eff_tai and me.chakra < p.water_cost * me.build.cost_mult and me.build.melee_hit_fist < 12.0:
            me.charging = True
            return

        # Melee exige alcance <= 3.0 blocos
        if distance <= 3.0 and t >= me.next_melee_t - 1e-6:
            raw_m = p.melee_base_fist + me.build.eff_tai * p.tai_per_pt
            if t >= opp.iframe_until - 1e-6 or raw_m > opp.last_hurt_raw + 1.0:
                weak_mult = p.weak2_mult if (t < me.weakness_until and me.weakness_level >= 2) else (p.weak1_mult if t < me.weakness_until else 1.0)
                ras_b = 0.0
                if t <= me.rasengan_until + 1e-6:
                    ras_b = (p.rasengan_base + me.build.eff_esp * p.rasengan_esp_coef + me.build.eff_nin * p.rasengan_nin_coef) * flat_m
                    me.rasengan_until = -1.0
                if apply_dmg_3a(me, opp, raw_m, t, rng, p, is_melee=True, melee_mult_event=melee_m, weak_mult_event=weak_mult, rasengan_bonus_event=ras_b) > 0:
                    if first_hit_t is None:
                        first_hit_t = t
                    if me.byakugan_on:
                        opp.weakness_level = max(opp.weakness_level, 1)
                        opp.weakness_until = t + 2.5
                        drain = p.byakugan_ck_drain_base + opp.build.max_chakra * p.byakugan_ck_drain_pct
                        opp.chakra = max(0.0, opp.chakra - drain)
                me.next_melee_t = snap_tick(t + (1.0 / me.active_atk_spd()))

    steps = int(round(max_time / dt))
    for step in range(steps):
        t = round(step * dt, 4)
        order = (f1, f2) if first_actor == 1 else (f2, f1)
        step_fighter(order[0], order[1], t, step)
        if f2.hp <= 0.0:
            return 1, t, (t - first_hit_t if first_hit_t is not None else t)
        if f1.hp <= 0.0:
            return 2, t, (t - first_hit_t if first_hit_t is not None else t)
        step_fighter(order[1], order[0], t, step)
        if f2.hp <= 0.0:
            return 1, t, (t - first_hit_t if first_hit_t is not None else t)
        if f1.hp <= 0.0:
            return 2, t, (t - first_hit_t if first_hit_t is not None else t)

    r_hp1 = f1.hp / f1.build.max_hp
    r_hp2 = f2.hp / f2.build.max_hp
    w = 1 if r_hp1 > r_hp2 else (2 if r_hp2 > r_hp1 else 0)
    return w, max_time, (max_time - first_hit_t if first_hit_t is not None else max_time)


def sim_pair_3a(b1: Build3A, b2: Build3A, seed: int, p: BalanceParams, half_duels: int = 150) -> Tuple[float, float, float]:
    wins1 = 0.0
    tot_d = 0.0
    tot_a = 0.0
    for i in range(half_duels):
        ps = seed * 10007 + i
        first = 1 if (i % 2 == 0) else 2
        w1, d1, a1 = simulate_pvp_3a(b1, b2, random.Random(ps), p, first_actor=first)
        wins1 += 1.0 if w1 == 1 else (0.5 if w1 == 0 else 0.0)
        tot_d += d1
        tot_a += a1

        w2, d2, a2 = simulate_pvp_3a(b2, b1, random.Random(ps), p, first_actor=first)
        wins1 += 1.0 if w2 == 2 else (0.5 if w2 == 0 else 0.0)
        tot_d += d2
        tot_a += a2
    n = half_duels * 2
    return 100.0 * wins1 / n, tot_d / n, tot_a / n


def main() -> None:
    out_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "DOCUMENTACAO_IA")
    tiers = [50, 100, 200, 400]
    clan_keys = list(CLANS.keys())

    build_profiles = [
        ("100% TAI", (0.0, 1.0, 0.0, 0.0, 0.0)),
        ("100% NIN", (0.0, 0.0, 0.0, 0.0, 1.0)),
        ("NIN/ESP (70/30)", (0.0, 0.0, 0.0, 0.30, 0.70)),
        ("Híbrida (25/25/15/15/20)", (0.25, 0.25, 0.15, 0.15, 0.20)),
        ("100% VIT", (1.0, 0.0, 0.0, 0.0, 0.0)),
    ]

    clan_weights = {
        "sem_cla": (0.25, 0.45, 0.15, 0.15, 0.00),
        "uchiha":  (0.20, 0.10, 0.15, 0.25, 0.30),
        "hyuga":   (0.25, 0.35, 0.15, 0.25, 0.00),
        "uzumaki": (0.25, 0.20, 0.10, 0.25, 0.20),
        "senju":   (0.28, 0.27, 0.10, 0.15, 0.20),
    }
    PARAMS_PVP_3A = BalanceParams(name="Proposta 3A PvP Clãs", apply_sem_cla_perk=True)

    # 1) Comparar caminhos (a), (b), (c) no resumo 100 e 400 pts
    paths_summary = []
    for pname, par in [("Caminho (a): Só +HP", PARAMS_CAMINHO_A), ("Caminho (b): Só Nerf Dano", PARAMS_CAMINHO_B), ("Caminho (c): Proposta 3A", PARAMS_3A)]:
        for tier in [50, 100, 200, 400]:
            hyb = build_3a("Híbrida", "sem_cla", allocate_by_weights(tier, (0.25, 0.25, 0.15, 0.15, 0.20)), par)
            tai = build_3a("100% TAI", "sem_cla", allocate_by_weights(tier, (0.0, 1.0, 0.0, 0.0, 0.0)), par)
            nin = build_3a("NIN/ESP", "sem_cla", allocate_by_weights(tier, (0.0, 0.0, 0.0, 0.30, 0.70)), par)
            _, hyb_ttk, _ = sim_pair_3a(hyb, hyb, 100 + tier, par, half_duels=60)
            _, tai_ttk, _ = sim_pair_3a(tai, tai, 200 + tier, par, half_duels=60)
            _, tai_sust = simulate_build_dps_3a(tai, par)
            _, nin_sust = simulate_build_dps_3a(nin, par)
            ratio_nin_tai = 100.0 * nin_sust / max(0.1, tai_sust)
            sword_ratio = tai.melee_hit_sword / max(0.1, tai.melee_hit_fist)
            paths_summary.append({
                "caminho": pname, "tier": tier,
                "hyb_hp": round(hyb.max_hp, 1), "tai_hp": round(tai.max_hp, 1),
                "hyb_ttk": round(hyb_ttk, 2), "tai_mirror_ttk": round(tai_ttk, 2),
                "nin_tai_ratio": round(ratio_nin_tai, 1),
                "sword_vs_fist": round(sword_ratio, 2),
            })

    # 2) Métricas completas 3A (mesmas métricas de 2.5.6) para 50, 100, 200, 400
    build_rows_3a = []
    ttk_rows_3a = []
    for tier in tiers:
        tier_builds = {bn: build_3a(bn, "sem_cla", allocate_by_weights(tier, w), PARAMS_3A) for bn, w in build_profiles}
        hyb = tier_builds["Híbrida (25/25/15/15/20)"]
        _, hyb_ttk, hyb_after = sim_pair_3a(hyb, hyb, 3000 + tier, PARAMS_3A, half_duels=100)

        for bn, _ in build_profiles:
            b = tier_builds[bn]
            b_raj, b_sust = simulate_build_dps_3a(b, PARAMS_3A)
            n_raj, n_sust = simulate_build_dps_3a(b, PARAMS_3A, nin_only=True)
            build_rows_3a.append({
                "tier_pts": tier, "build": bn,
                "stats": f"{b.eff_vit}/{b.eff_tai}/{b.eff_agi}/{b.eff_esp}/{b.eff_nin}",
                "hp": round(b.max_hp, 1), "hyb_hp": round(hyb.max_hp, 1),
                "punho": round(b.melee_hit_fist, 1), "punho_pct": round(100.0 * b.melee_hit_fist / hyb.max_hp, 1),
                "espada_pct": round(100.0 * b.melee_hit_sword / hyb.max_hp, 1),
                "jutsu_lbl": b.max_single_jutsu_label, "jutsu_dmg": round(b.max_single_jutsu_dmg, 1),
                "jutsu_pct": round(100.0 * b.max_single_jutsu_dmg / hyb.max_hp, 1),
                "rajada_5s": round(b_raj, 1), "sust_120s": round(b_sust, 1),
                "so_nin_raj": round(n_raj, 1), "so_nin_sust": round(n_sust, 1),
            })

        # Pior caso entre builds genéricas + clãs
        all_b: List[Build3A] = list(tier_builds.values()) + [
            build_3a(CLANS[ck]["name"], ck, allocate_by_weights(tier, clan_weights[ck]), PARAMS_3A) for ck in clan_keys
        ]
        # Estimar pares com maior burst / menor EHP
        scored = []
        for ba in all_b:
            r_b, _ = simulate_build_dps_3a(ba, PARAMS_3A)
            for bb in all_b:
                ehp_b = bb.max_hp / bb.dmg_red_mult
                scored.append((ehp_b / max(0.1, r_b), ba, bb))
        scored.sort(key=lambda x: x[0])
        min_tot = 999.0
        min_aft = 999.0
        worst_pair = ""
        for _, ba, bb in scored[:10]:
            _, dtot, daft = sim_pair_3a(ba, bb, 4000 + tier, PARAMS_3A, half_duels=60)
            if dtot < min_tot:
                min_tot = dtot
                worst_pair = f"{ba.name} vs {bb.name}"
            if daft < min_aft:
                min_aft = daft
        ttk_rows_3a.append({
            "tier": tier, "hyb_hp": round(hyb.max_hp, 1),
            "hyb_espelho_s": round(hyb_ttk, 2), "hyb_after_s": round(hyb_after, 2),
            "pior_caso_s": round(min_tot, 2), "pior_after_s": round(min_aft, 2),
            "par_pior": worst_pair,
        })

    # 3) Matriz de Clãs 3A (usando PARAMS_PVP_3A c/ perk adaptativo Sem Clã)
    clan_matrices_3a: Dict[int, Dict[Tuple[str, str], Tuple[float, float]]] = {}
    for tier in tiers:
        clan_matrices_3a[tier] = {}
        c_builds = {ck: build_3a(CLANS[ck]["name"], ck, allocate_by_weights(tier, clan_weights[ck]), PARAMS_PVP_3A) for ck in clan_keys}
        for i, c1 in enumerate(clan_keys):
            for j in range(i, len(clan_keys)):
                c2 = clan_keys[j]
                wr, dur, _ = sim_pair_3a(c_builds[c1], c_builds[c2], 6000 + tier * 20 + i * 5 + j, PARAMS_PVP_3A, half_duels=150)
                clan_matrices_3a[tier][(c1, c2)] = (wr, dur)
                if c1 != c2:
                    clan_matrices_3a[tier][(c2, c1)] = (100.0 - wr, dur)

    # Sensibilidade 3A.0 ao parâmetro p (evasão de projétil) em 200 pts
    sens_rows = []
    for p_ev in [0.0, 0.25, 0.45]:
        p_test = BalanceParams(name=f"p={p_ev}", projectile_evade_p=p_ev, apply_sem_cla_perk=True)
        nin_b = build_3a("NIN/ESP", "sem_cla", allocate_by_weights(200, (0, 0, 0, 0.30, 0.70)), p_test)
        tai_b = build_3a("100% TAI", "sem_cla", allocate_by_weights(200, (0, 1.0, 0, 0, 0)), p_test)
        c_builds = {ck: build_3a(CLANS[ck]["name"], ck, allocate_by_weights(200, clan_weights[ck]), p_test) for ck in clan_keys}
        wrs_clan = {}
        for ck in clan_keys:
            ws = []
            for ok in clan_keys:
                if ok == ck:
                    continue
                wr, _, _ = sim_pair_3a(c_builds[ck], c_builds[ok], 7000 + int(p_ev * 100) + clan_keys.index(ck), p_test, half_duels=100)
                ws.append(wr)
            wrs_clan[ck] = round(sum(ws) / len(ws), 1)
        # WR de NIN/ESP vs TAI no duelo direto com distância + p
        wr_nin_vs_tai, _, _ = sim_pair_3a(nin_b, tai_b, 7777, p_test, half_duels=120)
        sens_rows.append({
            "p_evade": p_ev,
            "wr_nin_vs_tai_200": round(wr_nin_vs_tai, 1),
            **{f"wr_{ck}": wrs_clan[ck] for ck in clan_keys}
        })

    # Gerar DOCUMENTACAO_IA/07_PROPOSTA_FASE3A.md
    md: List[str] = [
        "# Proposta Numérica — Etapa 3A (Apenas Simulação)",
        "",
        "> Gerado por [`scripts/simulate_phase3a.py`](../scripts/simulate_phase3a.py). **Nenhuma constante do mod foi alterada.**",
        "",
        "## 3A.1 Comparação dos 3 Caminhos (Vida × Dano)",
        "",
        "| Caminho | Faixa | HP Híb. | HP TAI | TTK Espelho Híb. | TTK Espelho TAI | Razão Sust. NIN/TAI | Espada / Punho (50/400) |",
        "| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ]
    for r in paths_summary:
        md.append(
            f"| {r['caminho']} | {r['tier']} | {r['hyb_hp']} | {r['tai_hp']} | **{r['hyb_ttk']}s** | **{r['tai_mirror_ttk']}s** | "
            f"{r['nin_tai_ratio']}% | {r['sword_vs_fist']}x |"
        )

    md.extend([
        "",
        "## 3A.0 Sensibilidade à Distância e Esquiva de Projétil (`p`) — 200 pts",
        "",
        "| `p` (Evasão Projétil) | WR `NIN/ESP vs TAI` | WR Sem Clã | WR Uchiha | WR Hyuga | WR Uzumaki | WR Senju |",
        "| ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ])
    for s in sens_rows:
        md.append(
            f"| {s['p_evade']:.2f} | {s['wr_nin_vs_tai_200']}% | {s['wr_sem_cla']}% | {s['wr_uchiha']}% | {s['wr_hyuga']}% | {s['wr_uzumaki']}% | {s['wr_senju']}% |"
        )

    md.extend([
        "",
        "## Métricas das Builds na Proposta 3A (Mesmas Métricas da 2.5.6)",
        "",
        "| Faixa | Build | Stats | HP (Ref Híb.) | Punho (% Híb.) | Espada % Híb. | Maior Jutsu | Jutsu (% Híb.) | Rajada 5s | Sust. 120s | Só Jutsu (Raj./Sust.) |",
        "| ---: | :--- | :--- | ---: | ---: | ---: | :--- | ---: | ---: | ---: | ---: |",
    ])
    for r in build_rows_3a:
        md.append(
            f"| {r['tier_pts']} | {r['build']} | `{r['stats']}` | {r['hp']} ({r['hyb_hp']}) | "
            f"{r['punho']} (**{r['punho_pct']}%**) | {r['espada_pct']}% | {r['jutsu_lbl']} ({r['jutsu_dmg']}) | **{r['jutsu_pct']}%** | "
            f"{r['rajada_5s']} | **{r['sust_120s']}** | {r['so_nin_raj']} / {r['so_nin_sust']} |"
        )

    md.extend([
        "",
        "### TTK Espelho Híbrida e TTK Pior Caso na Proposta 3A",
        "",
        "| Faixa | HP Híbrida | TTK Espelho Híbrida (Total / Após 1º Hit) | Pior Caso Real (Total / Após 1º Hit) | Par do Pior Caso |",
        "| ---: | ---: | ---: | ---: | :--- |",
    ])
    for t in ttk_rows_3a:
        md.append(
            f"| {t['tier']} | {t['hyb_hp']} | **{t['hyb_espelho_s']}s** / {t['hyb_after_s']}s | **{t['pior_caso_s']}s** / {t['pior_after_s']}s | {t['par_pior']} |"
        )

    md.extend(["", "## Matriz Simétrica de Clãs na Proposta 3A (Mesma Faixa de Pontos)", ""])
    for tier in tiers:
        md.append(f"### Faixa {tier} Pontos")
        md.append("")
        md.append("| Clã A \\ Clã B | " + " | ".join(CLANS[c]["name"] for c in clan_keys) + " | **WR Geral (4 clãs)** |")
        md.append("| :--- | " + " | ".join("---:" for _ in clan_keys) + " | ---: |")
        for c1 in clan_keys:
            cells = []
            non_m = []
            for c2 in clan_keys:
                wr, dur = clan_matrices_3a[tier][(c1, c2)]
                cells.append(f"{wr:.1f}% ({dur:.1f}s)")
                if c1 != c2:
                    non_m.append(wr)
            md.append(f"| **{CLANS[c1]['name']}** | " + " | ".join(cells) + f" | **{sum(non_m)/len(non_m):.1f}%** |")
        md.append("")

    out_path = os.path.join(out_dir, "07_PROPOSTA_FASE3A.md")
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(md))

    print("Simulação 3A concluída:", out_path)


def _worker_3a_pair(args):
    key, b1, b2, seed, p, hd = args
    wr, dur, aft = sim_pair_3a(b1, b2, seed, p, half_duels=hd)
    return key, wr, dur, aft


def run_clans_final() -> None:
    out_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "DOCUMENTACAO_IA")
    tiers = [50, 100, 200, 400]
    clan_keys = list(CLANS.keys())
    build_names = ["Atual", "Dano", "Defesa", "Mista"]
    hd = 1000  # 2000 duelos por par (semente fixa, p = 0.25)
    p = PARAMS_3A
    workers = min(16, os.cpu_count() or 8)

    VARIANTS_3A = {
        "sem_cla": {
            "Atual":  (0.25, 0.45, 0.15, 0.15, 0.00),
            "Dano":   (0.15, 0.50, 0.15, 0.20, 0.00),
            "Defesa": (0.45, 0.35, 0.10, 0.10, 0.00),
            "Mista":  (0.25, 0.25, 0.15, 0.15, 0.20),
        },
        "uchiha": {
            "Atual":  (0.20, 0.10, 0.15, 0.25, 0.30),
            "Dano":   (0.15, 0.05, 0.15, 0.25, 0.40),
            "Defesa": (0.45, 0.35, 0.10, 0.10, 0.00),
            "Mista":  (0.25, 0.20, 0.15, 0.18, 0.22),
        },
        "hyuga": {
            "Atual":  (0.25, 0.35, 0.15, 0.25, 0.00),
            "Dano":   (0.15, 0.45, 0.15, 0.25, 0.00),
            "Defesa": (0.45, 0.35, 0.10, 0.10, 0.00),
            "Mista":  (0.25, 0.30, 0.15, 0.20, 0.10),
        },
        "uzumaki": {
            "Atual":  (0.25, 0.20, 0.10, 0.25, 0.20),
            "Dano":   (0.15, 0.20, 0.10, 0.25, 0.30),
            "Defesa": (0.45, 0.35, 0.10, 0.10, 0.00),
            "Mista":  (0.25, 0.22, 0.13, 0.20, 0.20),
        },
        "senju": {
            "Atual":  (0.28, 0.27, 0.10, 0.15, 0.20),
            "Dano":   (0.15, 0.30, 0.10, 0.20, 0.25),
            "Defesa": (0.45, 0.35, 0.10, 0.10, 0.00),
            "Mista":  (0.25, 0.25, 0.15, 0.15, 0.20),
        },
    }

    all_builds: Dict[Tuple[int, str, str], Build3A] = {}
    tasks = []
    for t in tiers:
        for ck in clan_keys:
            for bn in build_names:
                w = VARIANTS_3A[ck][bn]
                all_builds[(t, ck, bn)] = build_3a(f"{CLANS[ck]['name']} ({bn})", ck, allocate_by_weights(t, w), p)
        # Versão Sem Clã com +12 pontos livres distribuídos pela mesma build
        for bn in build_names:
            w = VARIANTS_3A["sem_cla"][bn]
            all_builds[(t, "sem_cla_12", bn)] = build_3a(
                f"Sem Clã +12 ({bn})", "sem_cla", allocate_by_weights(t, w), p, bonus_override=allocate_by_weights(12, w)
            )

        # Todos os pares inter-clãs (caso 1: Sem Clã 1,00 +0)
        for i, c1 in enumerate(clan_keys):
            for j in range(i + 1, len(clan_keys)):
                c2 = clan_keys[j]
                for b1i, b1 in enumerate(build_names):
                    for b2i, b2 in enumerate(build_names):
                        seed = 80000 + t * 500 + i * 80 + j * 16 + b1i * 4 + b2i
                        tasks.append(((t, c1, b1, c2, b2), all_builds[(t, c1, b1)], all_builds[(t, c2, b2)], seed, p, hd))

        # Sem Clã +12 livres vs outros 4 clãs
        for j, c2 in enumerate(clan_keys):
            if c2 == "sem_cla":
                continue
            for b1i, b1 in enumerate(build_names):
                for b2i, b2 in enumerate(build_names):
                    seed = 90000 + t * 500 + j * 16 + b1i * 4 + b2i
                    tasks.append(((t, "sem_cla_12", b1, c2, b2), all_builds[(t, "sem_cla_12", b1)], all_builds[(t, c2, b2)], seed, p, hd))

    print(f"Executando {len(tasks)} pares x {hd * 2} duelos (3A pura, p={p.projectile_evade_p})...", flush=True)
    pair_wr: Dict[Tuple[int, str, str, str, str], Tuple[float, float]] = {}
    with concurrent.futures.ProcessPoolExecutor(max_workers=workers) as pool:
        for (t, c1, b1, c2, b2), wr, dur, _ in pool.map(_worker_3a_pair, tasks):
            pair_wr[(t, c1, b1, c2, b2)] = (wr, dur)
            pair_wr[(t, c2, b2, c1, b1)] = (100.0 - wr, dur)

    def solve_mode(sem_key: str) -> Dict[int, Dict]:
        active_clans = [sem_key, "uchiha", "hyuga", "uzumaki", "senju"]
        out: Dict[int, Dict] = {}
        for t in tiers:
            # Média contra o conjunto de todas as 16 builds dos 4 outros clãs
            vs_all_scores: Dict[str, Dict[str, float]] = {}
            for c in active_clans:
                vs_all_scores[c] = {}
                for bn in build_names:
                    ws = [
                        pair_wr[(t, c, bn, oc, ob)][0]
                        for oc in active_clans if oc != c
                        for ob in build_names
                    ]
                    vs_all_scores[c][bn] = sum(ws) / len(ws)

            # Melhor resposta iterada (IBR) a partir de "Atual"
            chosen = {c: "Atual" for c in active_clans}
            history = []
            for _ in range(12):
                changed = False
                for c in active_clans:
                    best_b = max(
                        build_names,
                        key=lambda bn: sum(pair_wr[(t, c, bn, oc, chosen[oc])][0] for oc in active_clans if oc != c) / 4.0,
                    )
                    if best_b != chosen[c]:
                        chosen[c] = best_b
                        changed = True
                snap = dict(chosen)
                if not changed:
                    break
                if snap in history:
                    # Caso ocorra ciclo de 2 estados, usa melhor média contra o conjunto das 16 builds oponentes
                    chosen = {c: max(build_names, key=lambda bn: vs_all_scores[c][bn]) for c in active_clans}
                    break
                history.append(snap)

            # Matriz 5x5 usando as builds vencedoras (IBR) e amplitude Melhor-Pior contra o conjunto de oponentes
            mat5: Dict[Tuple[str, str], Tuple[float, float]] = {}
            wr_br: Dict[str, float] = {}
            for c1 in active_clans:
                for c2 in active_clans:
                    if c1 == c2:
                        mat5[(c1, c2)] = (50.0, 0.0)
                    else:
                        mat5[(c1, c2)] = pair_wr[(t, c1, chosen[c1], c2, chosen[c2])]
                wr_br[c1] = sum(mat5[(c1, c2)][0] for c2 in active_clans if c2 != c1) / 4.0

            # Também checa amplitude (melhor - pior build) contra o conjunto dos oponentes na build vencedora
            spread: Dict[str, Dict[str, float]] = {}
            for c in active_clans:
                b_scores = {}
                for bn in build_names:
                    b_scores[bn] = sum(pair_wr[(t, c, bn, oc, chosen[oc])][0] for oc in active_clans if oc != c) / 4.0
                best_bn = max(build_names, key=lambda b: b_scores[b])
                worst_bn = min(build_names, key=lambda b: b_scores[b])
                spread[c] = {
                    "best_bn": best_bn, "best_wr": b_scores[best_bn],
                    "worst_bn": worst_bn, "worst_wr": b_scores[worst_bn],
                    "amp": b_scores[best_bn] - b_scores[worst_bn],
                    "all_set_best": max(build_names, key=lambda b: vs_all_scores[c][b]),
                    "all_set_amp": max(vs_all_scores[c].values()) - min(vs_all_scores[c].values()),
                }

            out[t] = {"chosen": chosen, "mat5": mat5, "wr_br": wr_br, "spread": spread, "vs_all": vs_all_scores}
        return out

    res_base = solve_mode("sem_cla")
    res_plus12 = solve_mode("sem_cla_12")

    # Erro estatístico binomial (IC 95%)
    se_pair_50 = 100.0 * math.sqrt(0.25 / (hd * 2))
    ci95_pair_50 = 1.96 * se_pair_50
    ci95_pair_20 = 1.96 * 100.0 * math.sqrt(0.16 / (hd * 2))
    ci95_overall_50 = 1.96 * 100.0 * math.sqrt(0.25 / (hd * 2 * 4))

    md: List[str] = [
        "# Última Simulação de Clãs — Proposta 3A Pura (NÃO alterado no mod)",
        "",
        f"> Gerado por [`scripts/simulate_phase3a.py`](../scripts/simulate_phase3a.py) (`--clans-final`) com **`PARAMS_3A` pura**, **`p = {p.projectile_evade_p}`**, **`{hd * 2}` duelos/par**, semente fixa (`80000+` / `90000+`), zero dano interno (`byakugan_true_target_hp_pct = 0`), zero multiplicador de TP. **Nenhum arquivo do mod foi alterado.**",
        "",
        "## Precisão Estatística (N = 2000 duelos/par)",
        f"- Erro padrão máximo por par (`WR = 50%`, `N = 2000`): **`±{se_pair_50:.2f} p.p.`** → **IC 95% = `±{ci95_pair_50:.2f} p.p.`** (`±{ci95_pair_20:.2f} p.p.` quando `WR = 20%` ou `80%`).",
        f"- Erro no WR Geral por faixa (média contra 4 clãs, `N = 8000` duelos): **IC 95% = `±{ci95_overall_50:.2f} p.p.`**.",
        "",
    ]

    for title, sem_k, robj in [
        ("Caso 1 — Sem Clã `1,00` (+0 pontos extras, sem TP mult)", "sem_cla", res_base),
        ("Caso 2 — Sem Clã `+12 pontos livres` (distribuídos pela melhor build, sem TP mult)", "sem_cla_12", res_plus12),
    ]:
        active = [sem_k, "uchiha", "hyuga", "uzumaki", "senju"]
        lbl_map = {sem_k: "Sem Clã", "uchiha": "Uchiha", "hyuga": "Hyuga", "uzumaki": "Uzumaki", "senju": "Senju"}
        md.extend([f"## {title}", ""])

        md.append("### Resumo WR Geral, Build Vencedora (Melhor Resposta) e Amplitude (Melhor − Pior Build)")
        md.append("")
        md.append("| Faixa | Clã | Build Vencedora (IBR) | WR Geral | Pior Build (vs BR) | WR Pior | Amplitude (Melhor−Pior) | Melhor vs Todas 16 Builds |")
        md.append("| ---: | :--- | :--- | ---: | :--- | ---: | ---: | :--- |")
        for t in tiers:
            for c in active:
                ch = robj[t]["chosen"][c]
                sp = robj[t]["spread"][c]
                w_br = robj[t]["wr_br"][c]
                md.append(
                    f"| {t} | **{lbl_map[c]}** | `{ch}` | **{w_br:.1f}%** | `{sp['worst_bn']}` | {sp['worst_wr']:.1f}% | **{sp['amp']:.1f} p.p.** | `{sp['all_set_best']}` (amp {sp['all_set_amp']:.1f} p.p.) |"
                )
        md.append("")

        for t in tiers:
            md.append(f"### Matriz 5 Clãs — Faixa {t} pts ({title.split('—')[0].strip()})")
            md.append("")
            md.append("| Clã A (Build) \\ Clã B | " + " | ".join(f"{lbl_map[c]} (`{robj[t]['chosen'][c]}`)" for c in active) + " | **WR Geral** |")
            md.append("| :--- | " + " | ".join("---:" for _ in active) + " | ---: |")
            for c1 in active:
                cells = []
                for c2 in active:
                    wr, dur = robj[t]["mat5"][(c1, c2)]
                    cells.append("—" if c1 == c2 else f"{wr:.1f}% ({dur:.1f}s)")
                md.append(f"| **{lbl_map[c1]}** (`{robj[t]['chosen'][c1]}`) | " + " | ".join(cells) + f" | **{robj[t]['wr_br'][c1]:.1f}%** |")
            md.append("")

    out_path = os.path.join(out_dir, "11_ULTIMA_SIMULACAO_CLAS_3A.md")
    with open(out_path, "w", encoding="utf-8") as f:
        f.write("\n".join(md))
    print("Última simulação de clãs (3A pura) concluída:", out_path)


if __name__ == "__main__":
    if "--clans-final" in sys.argv:
        run_clans_final()
    else:
        main()
