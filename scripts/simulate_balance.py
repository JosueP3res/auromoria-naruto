import csv
import math
import os
import random
from dataclasses import dataclass, field
from typing import Dict, List, Optional, Set, Tuple

# ==============================================================================
# Simulador de Balanceamento - Auromoria Naruto (Fase 2.5)
# - Espelha exatamente as fórmulas atuais (sem alterar constantes do mod).
# - Corrige 2.5.1 (iniciativa simétrica 50/50 + reação humana 0.2..0.5s + WR sem espelho)
# - Corrige 2.5.2 (i-frames unificados de 10 ticks / 0.50s com regra max-não-soma)
# - Gera 2.5.3 (logs segundo a segundo), 2.5.4 (3 builds/clã), 2.5.5 (ablação Senju)
# - Calcula 2.5.6 (% HP da Híbrida, TTK espelho Híbrida, TTK pior caso da faixa)
# ==============================================================================

CLANS = {
    "sem_cla": {"name": "Sem Clã", "tp_mult": 1.20, "bonus": (0, 0, 0, 0, 0)},
    "uchiha":  {"name": "Uchiha",  "tp_mult": 1.00, "bonus": (0, 2, 3, 2, 5)},
    "hyuga":   {"name": "Hyuga",   "tp_mult": 1.00, "bonus": (1, 4, 2, 5, 0)},
    "uzumaki": {"name": "Uzumaki", "tp_mult": 1.00, "bonus": (6, 1, 0, 5, 0)},
    "senju":   {"name": "Senju",   "tp_mult": 1.00, "bonus": (4, 2, 1, 2, 3)},
}

PASSIVES = [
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

SKILLS = [
    ("andar_agua", None, None, {"esp": 8}, 0.0, 0.0),
    ("andar_parede", "andar_agua", None, {"esp": 15, "agi": 10}, 0.0, 0.0),
    ("kawarimi", "andar_agua", None, {"agi": 10, "esp": 10}, 25.0, 12.0),
    ("katon_bola_fogo", "andar_agua", None, {"nin": 12}, 30.0, 5.0),
    ("katon_flor_fenix", "katon_bola_fogo", None, {"nin": 28}, 45.0, 7.0),
    ("suiton_bala_agua", "andar_agua", None, {"nin": 12, "esp": 12}, 28.0, 4.0),
    ("taijutsu_furacao", "andar_agua", None, {"tai": 18, "agi": 15}, 25.0, 6.0),
    ("rasengan", "andar_parede", None, {"nin": 28, "esp": 25}, 55.0, 8.0),
    ("uchiha_sharingan", "katon_bola_fogo", "uchiha", {"nin": 20, "esp": 18}, 20.0, 3.0),
    ("hyuga_byakugan", "taijutsu_furacao", "hyuga", {"tai": 18, "esp": 20}, 20.0, 3.0),
    ("uzumaki_correntes", "andar_agua", "uzumaki", {"vit": 20, "esp": 22}, 45.0, 9.0),
    ("senju_vitalidade_floresta", "andar_agua", "senju", {"vit": 18, "nin": 18}, 45.0, 12.0),
]


def tp_cost_for_total(total_pts: int, base: int = 2, interval: int = 2, inc: int = 1) -> int:
    return base + (total_pts // interval) * inc


def total_tp_for_points(total_pts: int, base: int = 2, interval: int = 2, inc: int = 1) -> int:
    return sum(tp_cost_for_total(i, base, interval, inc) for i in range(total_pts))


def max_points_for_tp(tp_budget: int, base: int = 2, interval: int = 2, inc: int = 1) -> int:
    pts = 0
    spent = 0
    while True:
        c = tp_cost_for_total(pts, base, interval, inc)
        if spent + c > tp_budget:
            break
        spent += c
        pts += 1
    return pts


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


@dataclass
class BuildStats:
    name: str
    clan: str
    base_stats: Tuple[int, int, int, int, int]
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
    melee_mult_base: float
    dodge_base: float
    dmg_red_mult: float
    melee_hit_fist: float
    melee_hit_sword: float
    fist_aps_theory: float
    fist_aps_eff: float
    sword_aps_theory: float
    sword_aps_eff: float
    max_single_jutsu_dmg: float
    max_single_jutsu_label: str
    # Flags de ablação (2.5.5)
    enable_senju_res1: bool = True
    enable_senju_regen2: bool = True
    enable_senju_heal: bool = True


def resolve_unlocks(clan: str, eff: Dict[str, int]) -> Tuple[Set[str], Set[str]]:
    passives: Set[str] = set()
    changed = True
    while changed:
        changed = False
        for pid, parent, req_clan, reqs in PASSIVES:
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
        for sid, parent, req_clan, reqs, _, _ in SKILLS:
            if sid in skills:
                continue
            if req_clan is not None and req_clan != clan:
                continue
            if parent is not None and parent not in skills:
                continue
            if all(eff[k] >= v for k, v in reqs.items()):
                skills.add(sid)
                changed = True

    return passives, skills


def build_from_allocation(
    name: str,
    clan: str,
    alloc: Tuple[int, int, int, int, int],
    unlock_trees: bool = True,
    ignore_clan_hp_bonus: bool = False,
    ignore_senju_passive_red: bool = False,
    enable_senju_res1: bool = True,
    enable_senju_regen2: bool = True,
    enable_senju_heal: bool = True,
) -> BuildStats:
    bv, bt, ba, be, bn = alloc
    cv, ct, ca, ce, cn = CLANS[clan]["bonus"]
    if ignore_clan_hp_bonus:
        cv_hp = 0
    else:
        cv_hp = cv
    ev, et, ea, ee, en = bv + cv, bt + ct, ba + ca, be + ce, bn + cn
    eff_dict = {"vit": ev, "tai": et, "agi": ea, "esp": ee, "nin": en}

    if unlock_trees:
        passives, skills = resolve_unlocks(clan, eff_dict)
    else:
        passives, skills = set(), set()

    hp_vit = (bv + cv_hp) * 2.0
    max_hp = 20.0 + hp_vit
    if "corpo_calejado" in passives:
        max_hp += 6.0
    if "uzumaki_lacos_vitais" in passives:
        max_hp += 10.0
    if "senju_heranca_ashura" in passives and not ignore_clan_hp_bonus:
        max_hp += 12.0

    ck_base = 100.0 + ee * 15.0 + (25.0 if "moldagem_basica" in passives else 0.0)
    ck_mult = 1.0 + (0.15 if "reserva_profunda" in passives else 0.0) + (0.20 if "uzumaki_lacos_vitais" in passives else 0.0)
    max_ck = ck_base * ck_mult

    regen_sec = 0.6 + ee * 0.06 + (1.0 if "controle_refinado" in passives else 0.0)
    charge_sec = (12.0 + ee * 0.65) * (1.0 + (0.10 if "moldagem_basica" in passives else 0.0) + (0.35 if "concentracao_shinobi" in passives else 0.0))

    cost_red = (0.10 if "controle_refinado" in passives else 0.0) + (0.10 if "maestria_elemental" in passives else 0.0) + (0.10 if "hyuga_fluxo_tenketsu" in passives else 0.0)
    cost_mult = max(0.40, 1.0 - cost_red)

    nin_mult = 1.0 + en * 0.025
    if "selo_rapido" in passives:
        nin_mult += 0.10
    if "maestria_elemental" in passives:
        nin_mult += 0.15
    if "fluxo_chakra_arma" in passives:
        nin_mult += 0.05
    if "uchiha_olho_perspicaz" in passives:
        nin_mult += 0.10

    melee_mult = 1.0
    if "forca_explosiva" in passives:
        melee_mult += 0.10
    if "fluxo_chakra_arma" in passives:
        melee_mult += 0.08
    if "hyuga_fluxo_tenketsu" in passives:
        melee_mult += 0.10

    dodge = (0.08 if "reflexo_anbu" in passives else 0.0) + (0.05 if "uchiha_olho_perspicaz" in passives else 0.0)
    dodge = min(0.60, dodge)

    dmg_red = (0.06 if "corpo_calejado" in passives else 0.0) + (0.05 if ("senju_heranca_ashura" in passives and not ignore_senju_passive_red) else 0.0)
    dmg_red_mult = max(0.25, 1.0 - dmg_red)

    atk_bonus = et * 0.5
    melee_hit_fist = (1.0 + atk_bonus) * melee_mult
    melee_hit_sword = (1.0 + 7.0 + atk_bonus) * melee_mult

    agi_atk_spd = min(4.0, ea * 0.02)
    fist_aps_theory = 4.0 + agi_atk_spd
    sword_aps_theory = max(0.1, 1.6 + agi_atk_spd)
    fist_aps_eff = min(2.0, fist_aps_theory)
    sword_aps_eff = min(2.0, sword_aps_theory)

    # Maior dano de jutsu isolado desbloqueado (com i-frame real: Flor da Fênix acerta 1 projétil por alvo)
    nin_eff = nin_mult + (0.15 if "uchiha_sharingan" in skills else 0.0)
    mel_eff = melee_mult + (0.25 if "hyuga_byakugan" in skills else 0.0)
    jutsu_candidates: List[Tuple[float, str]] = []
    if "katon_bola_fogo" in skills:
        jutsu_candidates.append((8.0 * nin_eff + 3.0, "Bola de Fogo (+fogo)"))
    if "katon_flor_fenix" in skills:
        jutsu_candidates.append((3.8 * nin_eff + 2.0, "Flor da Fênix (1 hit)"))
    if "suiton_bala_agua" in skills:
        jutsu_candidates.append((7.0 * nin_eff, "Bala de Água"))
    if "taijutsu_furacao" in skills:
        jutsu_candidates.append(((6.0 + et * 0.65) * mel_eff, "Furacão da Folha"))
    if "uzumaki_correntes" in skills:
        jutsu_candidates.append(((7.5 + ee * 0.35) * nin_eff, "Correntes Adamantinas"))
    if "rasengan" in skills:
        ras_total = (1.0 + atk_bonus) * mel_eff + (10.0 + ee * 0.40) * nin_eff
        jutsu_candidates.append((ras_total, "Golpe c/ Rasengan"))

    if jutsu_candidates:
        max_j_dmg, max_j_lbl = max(jutsu_candidates, key=lambda x: x[0])
    else:
        max_j_dmg, max_j_lbl = 0.0, "Nenhum"

    return BuildStats(
        name=name, clan=clan, base_stats=alloc,
        eff_vit=ev, eff_tai=et, eff_agi=ea, eff_esp=ee, eff_nin=en,
        passives=passives, skills=skills,
        max_hp=max_hp, max_chakra=max_ck, regen_sec=regen_sec, charge_sec=charge_sec,
        cost_mult=cost_mult, nin_mult_base=nin_mult, melee_mult_base=melee_mult,
        dodge_base=dodge, dmg_red_mult=dmg_red_mult,
        melee_hit_fist=melee_hit_fist, melee_hit_sword=melee_hit_sword,
        fist_aps_theory=fist_aps_theory, fist_aps_eff=fist_aps_eff,
        sword_aps_theory=sword_aps_theory, sword_aps_eff=sword_aps_eff,
        max_single_jutsu_dmg=max_j_dmg, max_single_jutsu_label=max_j_lbl,
        enable_senju_res1=enable_senju_res1,
        enable_senju_regen2=enable_senju_regen2,
        enable_senju_heal=enable_senju_heal,
    )


@dataclass
class FighterState:
    build: BuildStats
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
    # I-frames unificados no DEFENSOR (LivingEntity.hurt: 10 ticks = 0.50s)
    iframe_until: float = -1.0
    last_hurt_raw: float = 0.0
    # Buffs / Debuffs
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

    def active_nin_mult(self) -> float:
        return self.build.nin_mult_base + (0.15 if self.sharingan_on else 0.0)

    def active_melee_mult(self) -> float:
        return self.build.melee_mult_base + (0.25 if self.byakugan_on else 0.0)

    def active_dodge(self) -> float:
        return min(0.60, self.build.dodge_base + (0.15 if self.sharingan_on else 0.0))

    def active_atk_spd(self) -> float:
        return 4.0 + min(4.0, self.build.eff_agi * 0.02) + (0.6 if self.sharingan_on else 0.0)


def apply_damage_to_target(
    attacker: FighterState,
    defender: FighterState,
    raw_hurt_base: float,
    t: float,
    rng: random.Random,
    is_melee: bool = False,
    melee_mult_in_event: float = 1.0,
    rasengan_bonus_in_event: float = 0.0,
    can_dodge: bool = True,
    ignores_res: bool = False,
    elem_res_pct: float = 0.0,
    shared_iframe: bool = True,
) -> Tuple[float, str]:
    """
    Replica exatamente net.minecraft.entity.LivingEntity.hurt + NinjaEvents.onLivingHurt.
    Retorna (dano_liquido_aplicado, motivo_ou_ok).
    """
    if raw_hurt_base <= 0.0:
        return 0.0, "zero"

    if shared_iframe:
        if t < defender.iframe_until - 1e-6:
            if raw_hurt_base <= defender.last_hurt_raw + 1e-6:
                return 0.0, "iframe_blocked"
            hurt_after_iframe = raw_hurt_base - defender.last_hurt_raw
            defender.last_hurt_raw = raw_hurt_base
            reason_prefix = "iframe_diff"
        else:
            hurt_after_iframe = raw_hurt_base
            defender.last_hurt_raw = raw_hurt_base
            defender.iframe_until = t + 0.50
            reason_prefix = "ok"
    else:
        hurt_after_iframe = raw_hurt_base
        reason_prefix = "ok"

    # Dentro de actuallyHurt -> LivingHurtEvent (NinjaEvents)
    dmg = hurt_after_iframe
    if is_melee:
        dmg = dmg * melee_mult_in_event + rasengan_bonus_in_event

    if can_dodge:
        if t < defender.kawarimi_evade_until:
            return 0.0, "kawarimi_evade"
        if rng.random() < defender.active_dodge():
            return 0.0, "dodge"

    if not ignores_res:
        dmg *= defender.build.dmg_red_mult
        if t < defender.res1_until:
            dmg *= 0.80
        dmg *= max(0.0, 1.0 - elem_res_pct / 100.0)

    defender.hp -= dmg
    attacker.damage_dealt += dmg
    return dmg, reason_prefix


def simulate_build_dps(
    b: BuildStats,
    duration: float = 120.0,
    window_burst: float = 5.0,
    use_all_unlocked_jutsus: bool = True,
    shared_iframe: bool = True,
) -> Dict[str, float]:
    """
    Simula DPS contra alvo neutro com (shared_iframe=True) ou sem (shared_iframe=False) i-frames unificados.
    """
    dt = 0.05
    rng = random.Random(42)
    dummy_build = build_from_allocation("Dummy", "sem_cla", (0, 0, 0, 0, 0), unlock_trees=False)

    def run_sim(total_time: float) -> Tuple[float, float]:
        atk = FighterState(build=b, hp=b.max_hp, chakra=b.max_chakra)
        dummy = FighterState(build=dummy_build, hp=1e9, chakra=0.0)

        if "uchiha_sharingan" in b.skills and atk.chakra >= 20.0 * b.cost_mult:
            atk.chakra -= 20.0 * b.cost_mult
            atk.sharingan_on = True
        elif "hyuga_byakugan" in b.skills and atk.chakra >= 20.0 * b.cost_mult:
            atk.chakra -= 20.0 * b.cost_mult
            atk.byakugan_on = True

        melee_legacy_iframe = -1.0
        steps = int(round(total_time / dt))
        for step in range(steps):
            t = round(step * dt, 4)

            still_burning = []
            for ft in dummy.fire_ticks:
                if abs(t - ft) < dt * 0.5:
                    apply_damage_to_target(
                        atk, dummy, 1.0, t, rng,
                        can_dodge=False, ignores_res=True, shared_iframe=shared_iframe
                    )
                elif ft > t:
                    still_burning.append(ft)
            dummy.fire_ticks = still_burning

            if step % 10 == 0 and step > 0:
                if atk.sharingan_on:
                    upkeep = 1.0 * b.cost_mult
                    if atk.chakra >= upkeep:
                        atk.chakra -= upkeep
                    else:
                        atk.sharingan_on = False
                if atk.byakugan_on:
                    upkeep = 1.0 * b.cost_mult
                    if atk.chakra >= upkeep:
                        atk.chakra -= upkeep
                    else:
                        atk.byakugan_on = False
                if not atk.charging:
                    atk.chakra = min(b.max_chakra, atk.chakra + b.regen_sec * 0.5)

            if atk.charging:
                if step % 5 == 0 and step > 0:
                    atk.chakra = min(b.max_chakra, atk.chakra + b.charge_sec * 0.25)
                if atk.chakra >= min(b.max_chakra * 0.85, 90.0 * b.cost_mult):
                    atk.charging = False
                continue

            used_jutsu = False
            if use_all_unlocked_jutsus:
                nin_m = atk.active_nin_mult()
                melee_m = atk.active_melee_mult()
                candidates = []
                if "rasengan" in b.skills and t >= atk.cds.get("rasengan", 0.0) and atk.rasengan_until < t:
                    candidates.append(("rasengan", 55.0 * b.cost_mult, 8.0, 999.0))
                if "katon_flor_fenix" in b.skills and t >= atk.cds.get("katon_flor_fenix", 0.0):
                    candidates.append(("katon_flor_fenix", 45.0 * b.cost_mult, 7.0, 3.8 * nin_m))
                if "uzumaki_correntes" in b.skills and t >= atk.cds.get("uzumaki_correntes", 0.0):
                    candidates.append(("uzumaki_correntes", 45.0 * b.cost_mult, 9.0, (7.5 + b.eff_esp * 0.35) * nin_m))
                if "katon_bola_fogo" in b.skills and t >= atk.cds.get("katon_bola_fogo", 0.0):
                    candidates.append(("katon_bola_fogo", 30.0 * b.cost_mult, 5.0, 8.0 * nin_m))
                if "suiton_bala_agua" in b.skills and t >= atk.cds.get("suiton_bala_agua", 0.0):
                    candidates.append(("suiton_bala_agua", 28.0 * b.cost_mult, 4.0, 7.0 * nin_m))
                if "taijutsu_furacao" in b.skills and t >= atk.cds.get("taijutsu_furacao", 0.0):
                    candidates.append(("taijutsu_furacao", 25.0 * b.cost_mult, 6.0, (6.0 + b.eff_tai * 0.65) * melee_m))

                # Evita desperdiçar jutsu enquanto o alvo está em i-frame com last_hurt >= dano do jutsu
                can_fire_into_target = (not shared_iframe) or (t >= dummy.iframe_until - 1e-6)
                for jid, ck_cost, cd, raw_est in candidates:
                    if atk.chakra >= ck_cost and (can_fire_into_target or jid == "rasengan" or raw_est > dummy.last_hurt_raw + 1.0):
                        atk.chakra -= ck_cost
                        atk.cds[jid] = t + cd
                        used_jutsu = True
                        if jid == "rasengan":
                            atk.rasengan_until = t + 6.0
                        elif jid == "katon_flor_fenix":
                            hit_any = False
                            for _ in range(5):
                                d, _ = apply_damage_to_target(
                                    atk, dummy, 3.8 * nin_m, t, rng, can_dodge=False, shared_iframe=shared_iframe
                                )
                                if d > 0:
                                    hit_any = True
                            if hit_any:
                                dummy.fire_ticks.extend([t + 1.0, t + 2.0])
                        elif jid == "uzumaki_correntes":
                            apply_damage_to_target(atk, dummy, raw_est, t, rng, can_dodge=False, shared_iframe=shared_iframe)
                        elif jid == "katon_bola_fogo":
                            d, _ = apply_damage_to_target(atk, dummy, raw_est, t, rng, can_dodge=False, shared_iframe=shared_iframe)
                            if d > 0:
                                dummy.fire_ticks.extend([t + 1.0, t + 2.0, t + 3.0])
                        elif jid == "suiton_bala_agua":
                            apply_damage_to_target(atk, dummy, raw_est, t, rng, can_dodge=False, shared_iframe=shared_iframe)
                            dummy.fire_ticks.clear()
                        elif jid == "taijutsu_furacao":
                            apply_damage_to_target(atk, dummy, raw_est, t, rng, can_dodge=False, shared_iframe=shared_iframe)
                        break

                if not used_jutsu and candidates and atk.chakra < min(c[1] for c in candidates):
                    if b.eff_nin > b.eff_tai or b.melee_hit_fist < 10.0:
                        atk.charging = True
                        continue

            # Ataque melee (punho)
            melee_ready = (t >= atk.next_melee_t - 1e-6)
            if shared_iframe:
                raw_melee = 1.0 + b.eff_tai * 0.5
                iframe_ok = (t >= dummy.iframe_until - 1e-6) or (raw_melee > dummy.last_hurt_raw + 1e-6)
                if melee_ready and iframe_ok:
                    melee_m = atk.active_melee_mult()
                    ras_b = 0.0
                    if t <= atk.rasengan_until + 1e-6:
                        ras_b = (10.0 + b.eff_esp * 0.40) * atk.active_nin_mult()
                        atk.rasengan_until = -1.0
                    apply_damage_to_target(
                        atk, dummy, raw_melee, t, rng,
                        is_melee=True, melee_mult_in_event=melee_m, rasengan_bonus_in_event=ras_b,
                        can_dodge=False, shared_iframe=True
                    )
                    atk.next_melee_t = snap_tick(t + (1.0 / atk.active_atk_spd()))
            else:
                if melee_ready and t >= melee_legacy_iframe - 1e-6:
                    melee_m = atk.active_melee_mult()
                    ras_b = 0.0
                    if t <= atk.rasengan_until + 1e-6:
                        ras_b = (10.0 + b.eff_esp * 0.40) * atk.active_nin_mult()
                        atk.rasengan_until = -1.0
                    apply_damage_to_target(
                        atk, dummy, 1.0 + b.eff_tai * 0.5, t, rng,
                        is_melee=True, melee_mult_in_event=melee_m, rasengan_bonus_in_event=ras_b,
                        can_dodge=False, shared_iframe=False
                    )
                    atk.next_melee_t = snap_tick(t + (1.0 / atk.active_atk_spd()))
                    melee_legacy_iframe = t + 0.5

        return atk.damage_dealt / total_time, atk.damage_dealt

    burst_dps, _ = run_sim(window_burst)
    sust_dps, _ = run_sim(duration)
    return {"burst_dps_5s": burst_dps, "sustained_dps_120s": sust_dps}


def simulate_ninjutsu_only_sustained(b: BuildStats, duration: float = 120.0, shared_iframe: bool = True) -> Tuple[float, float]:
    dt = 0.05
    rng = random.Random(7)
    dummy_build = build_from_allocation("Dummy", "sem_cla", (0, 0, 0, 0, 0), unlock_trees=False)

    def run(total_t: float) -> float:
        atk = FighterState(build=b, hp=b.max_hp, chakra=b.max_chakra)
        dummy = FighterState(build=dummy_build, hp=1e9, chakra=0.0)
        steps = int(round(total_t / dt))
        for step in range(steps):
            t = round(step * dt, 4)
            still_burning = []
            for ft in dummy.fire_ticks:
                if abs(t - ft) < dt * 0.5:
                    apply_damage_to_target(atk, dummy, 1.0, t, rng, can_dodge=False, ignores_res=True, shared_iframe=shared_iframe)
                elif ft > t:
                    still_burning.append(ft)
            dummy.fire_ticks = still_burning

            if step % 10 == 0 and step > 0 and not atk.charging:
                atk.chakra = min(b.max_chakra, atk.chakra + b.regen_sec * 0.5)

            if atk.charging:
                if step % 5 == 0 and step > 0:
                    atk.chakra = min(b.max_chakra, atk.chakra + b.charge_sec * 0.25)
                if atk.chakra >= min(b.max_chakra * 0.85, 75.0 * b.cost_mult):
                    atk.charging = False
                continue

            nin_m = atk.active_nin_mult()
            candidates = []
            if "katon_flor_fenix" in b.skills and t >= atk.cds.get("katon_flor_fenix", 0.0):
                candidates.append(("katon_flor_fenix", 45.0 * b.cost_mult, 7.0, 3.8 * nin_m))
            if "katon_bola_fogo" in b.skills and t >= atk.cds.get("katon_bola_fogo", 0.0):
                candidates.append(("katon_bola_fogo", 30.0 * b.cost_mult, 5.0, 8.0 * nin_m))
            if "suiton_bala_agua" in b.skills and t >= atk.cds.get("suiton_bala_agua", 0.0):
                candidates.append(("suiton_bala_agua", 28.0 * b.cost_mult, 4.0, 7.0 * nin_m))

            can_fire = (not shared_iframe) or (t >= dummy.iframe_until - 1e-6)
            fired = False
            for jid, ck_cost, cd, raw_est in candidates:
                if atk.chakra >= ck_cost and (can_fire or raw_est > dummy.last_hurt_raw + 1.0):
                    atk.chakra -= ck_cost
                    atk.cds[jid] = t + cd
                    fired = True
                    if jid == "katon_flor_fenix":
                        hit_any = False
                        for _ in range(5):
                            d, _ = apply_damage_to_target(atk, dummy, 3.8 * nin_m, t, rng, can_dodge=False, shared_iframe=shared_iframe)
                            if d > 0:
                                hit_any = True
                        if hit_any:
                            dummy.fire_ticks.extend([t + 1.0, t + 2.0])
                    elif jid == "katon_bola_fogo":
                        d, _ = apply_damage_to_target(atk, dummy, raw_est, t, rng, can_dodge=False, shared_iframe=shared_iframe)
                        if d > 0:
                            dummy.fire_ticks.extend([t + 1.0, t + 2.0, t + 3.0])
                    elif jid == "suiton_bala_agua":
                        apply_damage_to_target(atk, dummy, raw_est, t, rng, can_dodge=False, shared_iframe=shared_iframe)
                        dummy.fire_ticks.clear()
                    break

            if not fired and candidates and atk.chakra < min(c[1] for c in candidates):
                atk.charging = True
        return atk.damage_dealt / total_t

    return run(5.0), run(duration)


def simulate_pvp_duel(
    b1: BuildStats,
    b2: BuildStats,
    rng: random.Random,
    first_actor: int = 1,
    max_time: float = 120.0,
    human_reaction: bool = True,
    shared_iframe: bool = True,
    capture_log: bool = False,
) -> Tuple[int, float, float, List[Dict[str, str]]]:
    """
    Simula um duelo 1v1 entre b1 e b2.
    Retorna (vencedor: 1|2|0, duracao_total_s, duracao_apos_1o_golpe_s, log_eventos).
    """
    dt = 0.05
    r1 = snap_tick(rng.uniform(0.20, 0.50)) if human_reaction else 0.0
    r2 = snap_tick(rng.uniform(0.20, 0.50)) if human_reaction else 0.0

    f1 = FighterState(build=b1, hp=b1.max_hp, chakra=b1.max_chakra, next_action_t=r1, next_melee_t=r1)
    f2 = FighterState(build=b2, hp=b2.max_hp, chakra=b2.max_chakra, next_action_t=r2, next_melee_t=r2)

    logs: List[Dict[str, str]] = []
    first_damage_t: Optional[float] = None

    def log_ev(t: float, actor_lbl: str, action: str, dmg_txt: str) -> None:
        if not capture_log:
            return
        logs.append({
            "t": f"{t:.2f}s",
            "ator": actor_lbl,
            "acao": action,
            "dano": dmg_txt,
            "hp_a": f"{max(0.0, f1.hp):.1f}/{b1.max_hp:.0f}",
            "hp_b": f"{max(0.0, f2.hp):.1f}/{b2.max_hp:.0f}",
            "ck_a": f"{f1.chakra:.0f}",
            "ck_b": f"{f2.chakra:.0f}",
        })

    if capture_log:
        log_ev(0.0, "-", f"Início (reação A={r1:.2f}s, B={r2:.2f}s, ordem={'A->B' if first_actor == 1 else 'B->A'})", "-")

    def human_delay() -> float:
        return snap_tick(rng.uniform(0.20, 0.50)) if human_reaction else 0.0

    def step_fighter(me: FighterState, opp: FighterState, me_lbl: str, t: float, step: int) -> None:
        nonlocal first_damage_t

        # 1) Fogo residual (1.0 bruto, ignora resistência, passa pelos i-frames compartilhados)
        still_burning = []
        for ft in me.fire_ticks:
            if abs(t - ft) < dt * 0.5:
                d_fire, reason = apply_damage_to_target(
                    opp, me, 1.0, t, rng, can_dodge=False, ignores_res=True, shared_iframe=shared_iframe
                )
                if d_fire > 0.0:
                    if first_damage_t is None:
                        first_damage_t = t
                    log_ev(t, me_lbl, "Queimadura Katon", f"-{d_fire:.1f} HP em {me_lbl}")
            elif ft > t:
                still_burning.append(ft)
        me.fire_ticks = still_burning

        # 2) Manutenção de modos + regen passiva (0.5s)
        if step % 10 == 0 and step > 0:
            if me.sharingan_on:
                up = 1.0 * me.build.cost_mult
                if me.chakra >= up:
                    me.chakra -= up
                else:
                    me.sharingan_on = False
                    log_ev(t, me_lbl, "Sharingan desativado (sem CK)", "-")
            if me.byakugan_on:
                up = 1.0 * me.build.cost_mult
                if me.chakra >= up:
                    me.chakra -= up
                else:
                    me.byakugan_on = False
                    log_ev(t, me_lbl, "Byakugan desativado (sem CK)", "-")
            if not me.charging:
                me.chakra = min(me.build.max_chakra, me.chakra + me.build.regen_sec * 0.5)

        # 3) Regen II Senju (1.25s = 0.8 HP/s) e Vigor Shinobi (2.0s = +0.5 HP)
        if t < me.regen2_until - 1e-6 and (t - me.last_regen2_t) >= 1.25 - 1e-6:
            me.last_regen2_t = t
            prev_hp = me.hp
            me.hp = min(me.build.max_hp, me.hp + 1.0)
            if me.hp > prev_hp:
                log_ev(t, me_lbl, "Regeneração II (Senju)", f"+{me.hp - prev_hp:.1f} HP")

        if "regeneracao_celular" in me.build.passives and (t - me.last_regen_passive_t) >= 2.0 - 1e-6:
            me.last_regen_passive_t = t
            prev_hp = me.hp
            me.hp = min(me.build.max_hp, me.hp + 0.5)
            if me.hp > prev_hp:
                log_ev(t, me_lbl, "Vigor Shinobi", f"+{me.hp - prev_hp:.1f} HP")

        if me.hp <= 0.0:
            return

        # Marcar reação humana quando cai abaixo do gatilho defensivo
        if "senju_vitalidade_floresta" in me.build.skills and me.hp < me.build.max_hp * 0.75:
            if me.heal_reaction_t < 0.0:
                me.heal_reaction_t = t + human_delay()
        else:
            me.heal_reaction_t = -1.0

        if "kawarimi" in me.build.skills and me.hp < me.build.max_hp * 0.60:
            if me.kawarimi_reaction_t < 0.0:
                me.kawarimi_reaction_t = t + human_delay()
        else:
            me.kawarimi_reaction_t = -1.0

        # Atraso de reação inicial / troca de ação
        if t < me.next_action_t - 1e-6:
            return

        # 4) Carregando chakra [C]
        if me.charging:
            if step % 5 == 0 and step > 0:
                me.chakra = min(me.build.max_chakra, me.chakra + me.build.charge_sec * 0.25)
            if me.chakra >= min(me.build.max_chakra * 0.65, 65.0 * me.build.cost_mult):
                me.charging = False
                me.next_action_t = t + human_delay()
                log_ev(t, me_lbl, "Para de carregar [C]", "-")
            return

        # 5) Ativar Dojutsu do Clã
        if "uchiha_sharingan" in me.build.skills and not me.sharingan_on and t >= me.cds.get("uchiha_sharingan", 0.0):
            c_act = 20.0 * me.build.cost_mult
            if me.chakra >= c_act + 15.0:
                me.chakra -= c_act
                me.cds["uchiha_sharingan"] = t + 3.0
                me.sharingan_on = True
                me.next_action_t = t + human_delay()
                log_ev(t, me_lbl, "Ativa Sharingan", "-")
                return

        if "hyuga_byakugan" in me.build.skills and not me.byakugan_on and t >= me.cds.get("hyuga_byakugan", 0.0):
            c_act = 20.0 * me.build.cost_mult
            if me.chakra >= c_act + 10.0:
                me.chakra -= c_act
                me.cds["hyuga_byakugan"] = t + 3.0
                me.byakugan_on = True
                me.next_action_t = t + human_delay()
                log_ev(t, me_lbl, "Ativa Byakugan", "-")
                return

        # 6) Cura Senju (após atraso de reação)
        if ("senju_vitalidade_floresta" in me.build.skills
                and (me.build.enable_senju_heal or me.build.enable_senju_regen2 or me.build.enable_senju_res1)
                and me.hp < me.build.max_hp * 0.75
                and t >= me.heal_reaction_t - 1e-6
                and t >= me.cds.get("senju_vitalidade_floresta", 0.0)):
            c_heal = 45.0 * me.build.cost_mult
            if me.chakra >= c_heal:
                me.chakra -= c_heal
                me.cds["senju_vitalidade_floresta"] = t + 12.0
                heal_val = (6.0 + me.build.eff_nin * 0.30) if me.build.enable_senju_heal else 0.0
                prev_hp = me.hp
                me.hp = min(me.build.max_hp, me.hp + heal_val)
                if me.build.enable_senju_regen2:
                    me.regen2_until = t + 5.0
                if me.build.enable_senju_res1:
                    me.res1_until = t + 5.0
                me.heal_reaction_t = -1.0
                me.next_action_t = t + human_delay()
                log_ev(t, me_lbl, "Vitalidade Senju", f"+{me.hp - prev_hp:.1f} HP (ResI/RegenII)")
                return

        # 7) Kawarimi defensivo
        if ("kawarimi" in me.build.skills
                and me.hp < me.build.max_hp * 0.60
                and t >= me.kawarimi_reaction_t - 1e-6
                and t >= me.cds.get("kawarimi", 0.0)):
            c_kw = 25.0 * me.build.cost_mult
            if me.chakra >= c_kw:
                me.chakra -= c_kw
                me.cds["kawarimi"] = t + 12.0
                me.kawarimi_evade_until = t + 1.2
                me.kawarimi_reaction_t = -1.0
                me.next_action_t = t + human_delay()
                log_ev(t, me_lbl, "Kawarimi no Jutsu (evasão 1.2s)", "-")
                return

        # 8) Skills ofensivas (evita gastar CD/CK em vão se o alvo está em i-frame >= dano da skill)
        nin_m = me.active_nin_mult()
        melee_m = me.active_melee_mult()
        can_hit_target = (not shared_iframe) or (t >= opp.iframe_until - 1e-6)
        used_skill = False

        if "uzumaki_correntes" in me.build.skills and t >= me.cds.get("uzumaki_correntes", 0.0):
            cost = 45.0 * me.build.cost_mult
            dmg_raw = (7.5 + me.build.eff_esp * 0.35) * nin_m
            if me.chakra >= cost and (can_hit_target or dmg_raw > opp.last_hurt_raw + 1.0):
                me.chakra -= cost
                me.cds["uzumaki_correntes"] = t + 9.0
                d, reason = apply_damage_to_target(me, opp, dmg_raw, t, rng, shared_iframe=shared_iframe)
                if d > 0.0:
                    if first_damage_t is None:
                        first_damage_t = t
                    opp.slow_level = max(opp.slow_level, 4)
                    opp.slow_until = t + 4.0
                    opp.weakness_level = max(opp.weakness_level, 2)
                    opp.weakness_until = t + 4.0
                    log_ev(t, me_lbl, "Correntes Adamantinas", f"{d:.1f} (bruto {dmg_raw:.1f})")
                else:
                    log_ev(t, me_lbl, f"Correntes Adamantinas ({reason})", "0.0")
                used_skill = True

        if not used_skill and "rasengan" in me.build.skills and t >= me.cds.get("rasengan", 0.0) and me.rasengan_until < t:
            cost = 55.0 * me.build.cost_mult
            if me.chakra >= cost:
                me.chakra -= cost
                me.cds["rasengan"] = t + 8.0
                me.rasengan_until = t + 6.0
                log_ev(t, me_lbl, "Prepara Rasengan (6s)", "-")
                used_skill = True

        if not used_skill and "katon_flor_fenix" in me.build.skills and t >= me.cds.get("katon_flor_fenix", 0.0):
            cost = 45.0 * me.build.cost_mult
            ball_raw = 3.8 * nin_m
            if me.chakra >= cost and (can_hit_target or ball_raw > opp.last_hurt_raw + 1.0):
                me.chakra -= cost
                me.cds["katon_flor_fenix"] = t + 7.0
                proj_hits = 3 if t < opp.kawarimi_evade_until else 4
                hit_dmg = 0.0
                blocked = 0
                dodged = 0
                for _ in range(proj_hits):
                    d, reason = apply_damage_to_target(me, opp, ball_raw, t, rng, shared_iframe=shared_iframe)
                    if d > 0.0:
                        hit_dmg += d
                    elif reason == "iframe_blocked":
                        blocked += 1
                    elif reason in ("dodge", "kawarimi_evade"):
                        dodged += 1
                if hit_dmg > 0.0:
                    if first_damage_t is None:
                        first_damage_t = t
                    opp.fire_ticks.extend([t + 1.0, t + 2.0])
                    log_ev(t, me_lbl, f"Flor da Fênix ({proj_hits} proj; {blocked} bloq i-frame)", f"{hit_dmg:.1f} (1x {ball_raw:.1f})")
                else:
                    log_ev(t, me_lbl, f"Flor da Fênix (esquiva/i-frame: {dodged}/{blocked})", "0.0")
                used_skill = True

        if not used_skill and "katon_bola_fogo" in me.build.skills and t >= me.cds.get("katon_bola_fogo", 0.0):
            cost = 30.0 * me.build.cost_mult
            dmg_raw = 8.0 * nin_m
            if me.chakra >= cost and (can_hit_target or dmg_raw > opp.last_hurt_raw + 1.0):
                me.chakra -= cost
                me.cds["katon_bola_fogo"] = t + 5.0
                d, reason = apply_damage_to_target(me, opp, dmg_raw, t, rng, shared_iframe=shared_iframe)
                if d > 0.0:
                    if first_damage_t is None:
                        first_damage_t = t
                    opp.fire_ticks.extend([t + 1.0, t + 2.0, t + 3.0])
                    log_ev(t, me_lbl, "Katon: Bola de Fogo", f"{d:.1f} (bruto {dmg_raw:.1f})")
                else:
                    log_ev(t, me_lbl, f"Katon: Bola de Fogo ({reason})", "0.0")
                used_skill = True

        if not used_skill and "suiton_bala_agua" in me.build.skills and t >= me.cds.get("suiton_bala_agua", 0.0):
            cost = 28.0 * me.build.cost_mult
            dmg_raw = 7.0 * nin_m
            if me.chakra >= cost and (can_hit_target or dmg_raw > opp.last_hurt_raw + 1.0):
                me.chakra -= cost
                me.cds["suiton_bala_agua"] = t + 4.0
                me.fire_ticks.clear()
                d, reason = apply_damage_to_target(me, opp, dmg_raw, t, rng, shared_iframe=shared_iframe)
                if d > 0.0:
                    if first_damage_t is None:
                        first_damage_t = t
                    opp.fire_ticks.clear()
                    opp.slow_level = max(opp.slow_level, 2)
                    opp.slow_until = t + 3.0
                    log_ev(t, me_lbl, "Suiton: Bala de Água", f"{d:.1f} (bruto {dmg_raw:.1f})")
                else:
                    log_ev(t, me_lbl, f"Suiton: Bala de Água ({reason})", "0.0")
                used_skill = True

        if not used_skill and "taijutsu_furacao" in me.build.skills and t >= me.cds.get("taijutsu_furacao", 0.0):
            cost = 25.0 * me.build.cost_mult
            dmg_raw = (6.0 + me.build.eff_tai * 0.65) * melee_m
            if me.chakra >= cost and (can_hit_target or dmg_raw > opp.last_hurt_raw + 1.0):
                me.chakra -= cost
                me.cds["taijutsu_furacao"] = t + 6.0
                d, reason = apply_damage_to_target(me, opp, dmg_raw, t, rng, shared_iframe=shared_iframe)
                if d > 0.0:
                    if first_damage_t is None:
                        first_damage_t = t
                    log_ev(t, me_lbl, "Furacão da Folha", f"{d:.1f} (bruto {dmg_raw:.1f})")
                else:
                    log_ev(t, me_lbl, f"Furacão da Folha ({reason})", "0.0")
                used_skill = True

        if used_skill:
            # Pequeno atraso humano após castar jutsu antes de clicar de novo
            me.next_action_t = t + human_delay()
            return

        # Carregar [C] para builds dependentes de jutsu
        if not used_skill and me.build.eff_nin > me.build.eff_tai and me.chakra < 25.0 * me.build.cost_mult and me.build.melee_hit_fist < 12.0:
            me.charging = True
            log_ev(t, me_lbl, "Carregando Chakra [C]", "-")
            return

        # 9) Ataque Melee (respeita cadência + janela de i-frame unificada)
        weak_penalty = (4.0 * me.weakness_level) if t < me.weakness_until else 0.0
        raw_melee = max(0.0, (1.0 + me.build.eff_tai * 0.5) - weak_penalty)
        iframe_ok = (not shared_iframe) or (t >= opp.iframe_until - 1e-6) or (raw_melee > opp.last_hurt_raw + 1e-6)
        if t >= me.next_melee_t - 1e-6 and iframe_ok:
            slow_miss_chance = 0.25 if (t < me.slow_until and me.slow_level >= 4) else (0.10 if t < me.slow_until else 0.0)
            if rng.random() >= slow_miss_chance:
                ras_b = 0.0
                used_rasengan = False
                if t <= me.rasengan_until + 1e-6:
                    ras_b = (10.0 + me.build.eff_esp * 0.40) * nin_m
                    me.rasengan_until = -1.0
                    used_rasengan = True
                d, reason = apply_damage_to_target(
                    me, opp, raw_melee, t, rng,
                    is_melee=True, melee_mult_in_event=melee_m, rasengan_bonus_in_event=ras_b,
                    shared_iframe=shared_iframe
                )
                if d > 0.0:
                    if first_damage_t is None:
                        first_damage_t = t
                    if me.byakugan_on:
                        opp.weakness_level = max(opp.weakness_level, 1)
                        opp.weakness_until = t + 2.5
                        opp.chakra = max(0.0, opp.chakra - 5.0)
                    tag = "Golpe + RASENGAN" if used_rasengan else ("Soco (Byakugan)" if me.byakugan_on else "Soco")
                    log_ev(t, me_lbl, tag, f"{d:.1f} (bruto {raw_melee * melee_m + ras_b:.1f})")
                else:
                    tag = "Golpe + RASENGAN" if used_rasengan else "Soco"
                    log_ev(t, me_lbl, f"{tag} ({reason})", "0.0")
            me.next_melee_t = snap_tick(t + (1.0 / me.active_atk_spd()))

    steps = int(round(max_time / dt))
    for step in range(steps):
        t = round(step * dt, 4)
        if first_actor == 1:
            step_fighter(f1, f2, b1.name, t, step)
            if f2.hp <= 0.0:
                log_ev(t, b1.name, f"VITÓRIA de {b1.name}", "-")
                return 1, t, (t - first_damage_t if first_damage_t is not None else t), logs
            step_fighter(f2, f1, b2.name, t, step)
            if f1.hp <= 0.0:
                log_ev(t, b2.name, f"VITÓRIA de {b2.name}", "-")
                return 2, t, (t - first_damage_t if first_damage_t is not None else t), logs
        else:
            step_fighter(f2, f1, b2.name, t, step)
            if f1.hp <= 0.0:
                log_ev(t, b2.name, f"VITÓRIA de {b2.name}", "-")
                return 2, t, (t - first_damage_t if first_damage_t is not None else t), logs
            step_fighter(f1, f2, b1.name, t, step)
            if f2.hp <= 0.0:
                log_ev(t, b1.name, f"VITÓRIA de {b1.name}", "-")
                return 1, t, (t - first_damage_t if first_damage_t is not None else t), logs

    if f1.hp / f1.build.max_hp > f2.hp / f2.build.max_hp:
        return 1, max_time, (max_time - first_damage_t if first_damage_t is not None else max_time), logs
    elif f2.hp / f2.build.max_hp > f1.hp / f1.build.max_hp:
        return 2, max_time, (max_time - first_damage_t if first_damage_t is not None else max_time), logs
    return 0, max_time, (max_time - first_damage_t if first_damage_t is not None else max_time), logs


def simulate_symmetric_pair(
    b1: BuildStats,
    b2: BuildStats,
    seed_base: int,
    half_duels: int = 200,
    human_reaction: bool = True,
    shared_iframe: bool = True,
) -> Tuple[float, float, float]:
    """
    2.5.1: Executa half_duels com ordem (b1, b2) e half_duels com ordem (b2, b1) + iniciativa 50/50.
    Retorna (win_rate_b1_pct, avg_dur_total, avg_dur_after_first_hit).
    """
    rng = random.Random(seed_base)
    wins_1 = 0.0
    total_dur = 0.0
    total_after = 0.0
    total_n = half_duels * 2

    for i in range(half_duels):
        pair_seed = seed_base * 10007 + i
        first = 1 if (i % 2 == 0) else 2
        w, d, da, _ = simulate_pvp_duel(b1, b2, random.Random(pair_seed), first_actor=first, human_reaction=human_reaction, shared_iframe=shared_iframe)
        if w == 1:
            wins_1 += 1.0
        elif w == 0:
            wins_1 += 0.5
        total_dur += d
        total_after += da

        # Espelho antitético com a mesma seed de reação e papéis/ordem invertidos -> simetria matemática exata
        w2, d2, da2, _ = simulate_pvp_duel(b2, b1, random.Random(pair_seed), first_actor=first, human_reaction=human_reaction, shared_iframe=shared_iframe)
        if w2 == 2:
            wins_1 += 1.0
        elif w2 == 0:
            wins_1 += 0.5
        total_dur += d2
        total_after += da2

    return 100.0 * wins_1 / total_n, total_dur / total_n, total_after / total_n


def main() -> None:
    out_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "DOCUMENTACAO_IA")
    os.makedirs(out_dir, exist_ok=True)
    tiers = [50, 100, 200, 400]
    clan_keys = list(CLANS.keys())

    # 3 builds por clã (2.5.4): Atual, Dano, Defesa
    CLAN_VARIANTS: Dict[str, Dict[str, Tuple[float, float, float, float, float]]] = {
        "sem_cla": {
            "Atual":  (0.20, 0.35, 0.15, 0.15, 0.15),
            "Dano":   (0.10, 0.60, 0.10, 0.10, 0.10),
            "Defesa": (0.50, 0.20, 0.15, 0.10, 0.05),
        },
        "uchiha": {
            "Atual":  (0.15, 0.10, 0.15, 0.25, 0.35),
            "Dano":   (0.10, 0.10, 0.10, 0.25, 0.45),
            "Defesa": (0.40, 0.10, 0.20, 0.20, 0.10),
        },
        "hyuga": {
            "Atual":  (0.20, 0.40, 0.15, 0.25, 0.00),
            "Dano":   (0.10, 0.55, 0.10, 0.25, 0.00),
            "Defesa": (0.45, 0.20, 0.15, 0.20, 0.00),
        },
        "uzumaki": {
            "Atual":  (0.35, 0.15, 0.05, 0.30, 0.15),
            "Dano":   (0.15, 0.25, 0.05, 0.35, 0.20),
            "Defesa": (0.55, 0.10, 0.05, 0.25, 0.05),
        },
        "senju": {
            "Atual":  (0.35, 0.25, 0.10, 0.15, 0.15),
            "Dano":   (0.15, 0.45, 0.10, 0.15, 0.15),
            "Defesa": (0.50, 0.15, 0.10, 0.15, 0.10),
        },
    }

    # ==========================================================================
    # 1) 2.5.6 + 2.5.2 (Builds genéricas e Antes vs Depois i-frames)
    # ==========================================================================
    build_profiles = [
        ("100% TAI", (0.0, 1.0, 0.0, 0.0, 0.0)),
        ("100% NIN", (0.0, 0.0, 0.0, 0.0, 1.0)),
        ("NIN/ESP (70/30)", (0.0, 0.0, 0.0, 0.30, 0.70)),
        ("Híbrida (25/25/15/15/20)", (0.25, 0.25, 0.15, 0.15, 0.20)),
        ("100% VIT", (1.0, 0.0, 0.0, 0.0, 0.0)),
    ]

    build_rows = []
    iframe_diff_rows = []
    worst_ttk_rows = []
    builds_by_tier: Dict[int, Dict[str, BuildStats]] = {}

    for tier in tiers:
        builds_by_tier[tier] = {}
        for bname, w in build_profiles:
            builds_by_tier[tier][bname] = build_from_allocation(bname, "sem_cla", allocate_by_weights(tier, w), unlock_trees=True)

        hyb = builds_by_tier[tier]["Híbrida (25/25/15/15/20)"]
        hyb_hp = hyb.max_hp
        _, hyb_mirror_dur, hyb_mirror_after = simulate_symmetric_pair(hyb, hyb, seed_base=900 + tier, half_duels=150)

        for bname, _ in build_profiles:
            b = builds_by_tier[tier][bname]
            dps_new = simulate_build_dps(b, shared_iframe=True)
            dps_old = simulate_build_dps(b, shared_iframe=False)
            nin_b_new, nin_s_new = simulate_ninjutsu_only_sustained(b, shared_iframe=True)
            nin_b_old, nin_s_old = simulate_ninjutsu_only_sustained(b, shared_iframe=False)

            pct_fist_hyb = 100.0 * b.melee_hit_fist / hyb_hp
            pct_sword_hyb = 100.0 * b.melee_hit_sword / hyb_hp
            pct_jutsu_hyb = 100.0 * b.max_single_jutsu_dmg / hyb_hp

            build_rows.append({
                "tier_pts": tier,
                "tp_gasto": total_tp_for_points(tier),
                "build": bname,
                "vit_tai_agi_esp_nin": f"{b.eff_vit}/{b.eff_tai}/{b.eff_agi}/{b.eff_esp}/{b.eff_nin}",
                "hp_max": round(b.max_hp, 1),
                "hyb_hp_ref": round(hyb_hp, 1),
                "melee_punho": round(b.melee_hit_fist, 1),
                "punho_pct_hyb": round(pct_fist_hyb, 1),
                "espada_pct_hyb": round(pct_sword_hyb, 1),
                "maior_jutsu": b.max_single_jutsu_label,
                "maior_jutsu_dmg": round(b.max_single_jutsu_dmg, 1),
                "jutsu_pct_hyb": round(pct_jutsu_hyb, 1),
                "dps_rajada_5s": round(dps_new["burst_dps_5s"], 1),
                "dps_sust_120s": round(dps_new["sustained_dps_120s"], 1),
                "so_nin_rajada_5s": round(nin_b_new, 1),
                "so_nin_sust_120s": round(nin_s_new, 1),
                "ttk_espelho_hyb_s": round(hyb_mirror_dur, 2),
            })

            if abs(dps_new["burst_dps_5s"] - dps_old["burst_dps_5s"]) > 0.05 or abs(nin_s_new - nin_s_old) > 0.05:
                iframe_diff_rows.append({
                    "tier_pts": tier,
                    "build": bname,
                    "rajada_antes": round(dps_old["burst_dps_5s"], 1),
                    "rajada_depois": round(dps_new["burst_dps_5s"], 1),
                    "sust_antes": round(dps_old["sustained_dps_120s"], 1),
                    "sust_depois": round(dps_new["sustained_dps_120s"], 1),
                    "nin_sust_antes": round(nin_s_old, 1),
                    "nin_sust_depois": round(nin_s_new, 1),
                })

        # Pior caso TTK entre TODAS as builds (5 genéricas + 15 de clã = 20 builds na faixa)
        all_tier_builds: List[BuildStats] = [builds_by_tier[tier][n] for n, _ in build_profiles]
        for ck in clan_keys:
            for vname, weights in CLAN_VARIANTS[ck].items():
                all_tier_builds.append(
                    build_from_allocation(f"{CLANS[ck]['name']} ({vname})", ck, allocate_by_weights(tier, weights), unlock_trees=True)
                )

        # Avaliação rápida para achar o par mais letal (maior burst / menor HP) + confirmação simulada top-8
        scored_pairs = []
        for ba in all_tier_builds:
            for bb in all_tier_builds:
                d_est = simulate_build_dps(ba, duration=15.0, window_burst=5.0, shared_iframe=True)["burst_dps_5s"]
                eff_est = max(0.1, d_est * bb.dmg_red_mult * (1.0 - bb.dodge_base))
                theo_ttk = bb.max_hp / eff_est
                scored_pairs.append((theo_ttk, ba, bb))
        scored_pairs.sort(key=lambda x: x[0])

        min_total_t = 999.0
        min_after_t = 999.0
        worst_total_pair = ""
        worst_after_pair = ""
        for _, ba, bb in scored_pairs[:12]:
            _, d_tot, d_aft = simulate_symmetric_pair(ba, bb, seed_base=5000 + tier, half_duels=50)
            if d_tot < min_total_t:
                min_total_t = d_tot
                worst_total_pair = f"{ba.name} vs {bb.name}"
            if d_aft < min_after_t:
                min_after_t = d_aft
                worst_after_pair = f"{ba.name} vs {bb.name}"

        worst_ttk_rows.append({
            "tier_pts": tier,
            "hyb_hp": round(hyb_hp, 1),
            "hyb_espelho_total_s": round(hyb_mirror_dur, 2),
            "hyb_espelho_apos_1hit_s": round(hyb_mirror_after, 2),
            "pior_caso_total_s": round(min_total_t, 2),
            "pior_caso_apos_1hit_s": round(min_after_t, 2),
            "par_pior_caso": worst_after_pair,
        })

    # ==========================================================================
    # 2) 2.5.1 + 2.5.4: Matriz Simétrica (Atual, Melhor e Pior por clã)
    # ==========================================================================
    pvp_rows = []
    sym_matrices: Dict[int, Dict[Tuple[str, str], Tuple[float, float]]] = {}
    variant_summary_rows = []
    best_build_matrices: Dict[int, Dict[Tuple[str, str], Tuple[float, float]]] = {}

    for tier in tiers:
        # Constrói as 3 variantes para cada clã
        clan_var_builds: Dict[str, Dict[str, BuildStats]] = {}
        for ck in clan_keys:
            clan_var_builds[ck] = {
                vn: build_from_allocation(f"{CLANS[ck]['name']} ({vn})", ck, allocate_by_weights(tier, w), unlock_trees=True)
                for vn, w in CLAN_VARIANTS[ck].items()
            }

        # Matriz simétrica padrão (build Atual x Atual)
        sym_matrices[tier] = {}
        for i, c1 in enumerate(clan_keys):
            for j in range(i, len(clan_keys)):
                c2 = clan_keys[j]
                b1 = clan_var_builds[c1]["Atual"]
                b2 = clan_var_builds[c2]["Atual"]
                if c1 == c2:
                    wr, dur, _ = simulate_symmetric_pair(b1, b2, seed_base=10000 + tier * 100 + i * 10 + j, half_duels=200)
                    sym_matrices[tier][(c1, c2)] = (wr, dur)
                else:
                    wr, dur, _ = simulate_symmetric_pair(b1, b2, seed_base=10000 + tier * 100 + i * 10 + j, half_duels=200)
                    sym_matrices[tier][(c1, c2)] = (wr, dur)
                    sym_matrices[tier][(c2, c1)] = (100.0 - wr, dur)

                pvp_rows.append({
                    "cenario": "Simetrica_Atual",
                    "faixa_pts": tier,
                    "cla_a": CLANS[c1]["name"],
                    "cla_b": CLANS[c2]["name"],
                    "win_rate_a_pct": round(sym_matrices[tier][(c1, c2)][0], 1),
                    "duracao_media_s": round(dur, 2),
                })
                if c1 != c2:
                    pvp_rows.append({
                        "cenario": "Simetrica_Atual",
                        "faixa_pts": tier,
                        "cla_a": CLANS[c2]["name"],
                        "cla_b": CLANS[c1]["name"],
                        "win_rate_a_pct": round(sym_matrices[tier][(c2, c1)][0], 1),
                        "duracao_media_s": round(dur, 2),
                    })

        # Avaliação das 3 builds por clã contra todas as 3 builds dos outros 4 clãs
        best_var_for_clan: Dict[str, str] = {}
        for ck in clan_keys:
            var_scores = []
            for vname, b_self in clan_var_builds[ck].items():
                wrs = []
                for other_ck in clan_keys:
                    if other_ck == ck:
                        continue
                    for o_vn, b_opp in clan_var_builds[other_ck].items():
                        wr, _, _ = simulate_symmetric_pair(
                            b_self, b_opp,
                            seed_base=20000 + tier * 50 + hash((ck, vname, other_ck, o_vn)) % 10000,
                            half_duels=60
                        )
                        wrs.append(wr)
                avg_wr = sum(wrs) / len(wrs)
                var_scores.append((avg_wr, vname, b_self))

            var_scores.sort(key=lambda x: x[0], reverse=True)
            best_wr, best_vn, best_b = var_scores[0]
            worst_wr, worst_vn, worst_b = var_scores[-1]
            atual_wr = next(x[0] for x in var_scores if x[1] == "Atual")
            best_var_for_clan[ck] = best_vn

            variant_summary_rows.append({
                "tier_pts": tier,
                "cla": CLANS[ck]["name"],
                "atual_wr": round(atual_wr, 1),
                "melhor_build": best_vn,
                "melhor_stats": f"{best_b.eff_vit}/{best_b.eff_tai}/{best_b.eff_agi}/{best_b.eff_esp}/{best_b.eff_nin}",
                "melhor_wr": round(best_wr, 1),
                "pior_build": worst_vn,
                "pior_stats": f"{worst_b.eff_vit}/{worst_b.eff_tai}/{worst_b.eff_agi}/{worst_b.eff_esp}/{worst_b.eff_nin}",
                "pior_wr": round(worst_wr, 1),
                "spread_pp": round(best_wr - worst_wr, 1),
            })

        # Matriz simétrica usando a MELHOR build de cada clã (para eliminar viés de escolha ruim)
        best_build_matrices[tier] = {}
        for i, c1 in enumerate(clan_keys):
            for j in range(i, len(clan_keys)):
                c2 = clan_keys[j]
                b1 = clan_var_builds[c1][best_var_for_clan[c1]]
                b2 = clan_var_builds[c2][best_var_for_clan[c2]]
                wr, dur, _ = simulate_symmetric_pair(b1, b2, seed_base=30000 + tier * 100 + i * 10 + j, half_duels=150)
                best_build_matrices[tier][(c1, c2)] = (wr, dur)
                if c1 != c2:
                    best_build_matrices[tier][(c2, c1)] = (100.0 - wr, dur)

    # ==========================================================================
    # 3) 2.5.5: Decomposição / Ablação do Senju (200 e 400 pts)
    # ==========================================================================
    senju_ablation_rows = []
    for tier in [200, 400]:
        opponents = {
            ck: build_from_allocation(CLANS[ck]["name"], ck, allocate_by_weights(tier, CLAN_VARIANTS[ck]["Atual"]), unlock_trees=True)
            for ck in clan_keys if ck != "senju"
        }
        senju_alloc = allocate_by_weights(tier, CLAN_VARIANTS["senju"]["Atual"])
        configs = [
            ("Senju Completo (Baseline)", dict()),
            ("- Sem Resistance I (-20% dano 5s)", dict(enable_senju_res1=False)),
            ("- Sem Regen II (+0.8 HP/s por 5s)", dict(enable_senju_regen2=False)),
            ("- Sem Cura Instantânea (6 + 0.3*NIN)", dict(enable_senju_heal=False)),
            ("- Sem Redução Passiva (-5% Ashura)", dict(ignore_senju_passive_red=True)),
            ("- Sem HP Extra de Clã (+20 HP)", dict(ignore_clan_hp_bonus=True)),
            ("- Sem Skill Vitalidade Senju (completa)", dict(enable_senju_res1=False, enable_senju_regen2=False, enable_senju_heal=False)),
            ("- Sem TODAS as vantagens exclusivas Senju", dict(enable_senju_res1=False, enable_senju_regen2=False, enable_senju_heal=False, ignore_senju_passive_red=True, ignore_clan_hp_bonus=True)),
        ]

        baseline_wr: Optional[float] = None
        for label, kwargs in configs:
            s_build = build_from_allocation("Senju", "senju", senju_alloc, unlock_trees=True, **kwargs)
            wrs = []
            durs = []
            for ock, ob in opponents.items():
                wr, dur, _ = simulate_symmetric_pair(s_build, ob, seed_base=40000 + tier * 10 + clan_keys.index(ock), half_duels=300)
                wrs.append(wr)
                durs.append(dur)
            avg_wr = sum(wrs) / len(wrs)
            avg_dur = sum(durs) / len(durs)
            if baseline_wr is None:
                baseline_wr = avg_wr
            delta = avg_wr - baseline_wr
            senju_ablation_rows.append({
                "tier_pts": tier,
                "hp_senju": round(s_build.max_hp, 1),
                "config": label,
                "wr_vs_4_clas": round(avg_wr, 1),
                "delta_pp": round(delta, 1),
                "dur_media_s": round(avg_dur, 2),
                "wr_sem_cla": round(wrs[0], 1),
                "wr_uchiha": round(wrs[1], 1),
                "wr_hyuga": round(wrs[2], 1),
                "wr_uzumaki": round(wrs[3], 1),
            })

    # ==========================================================================
    # 4) 2.5.3: Log Segundo a Segundo de 3 Duelos
    # ==========================================================================
    duel_specs = [
        ("Duelo 1: Uchiha × Uzumaki (100 pts)", 100, "uchiha", "uzumaki", 101),
        ("Duelo 2: Hyuga × Senju (100 pts)", 100, "hyuga", "senju", 202),
        ("Duelo 3: Senju × Hyuga (400 pts)", 400, "senju", "hyuga", 303),
    ]
    duel_logs_rendered = []
    for title, tier, c1, c2, dseed in duel_specs:
        b1 = build_from_allocation(CLANS[c1]["name"], c1, allocate_by_weights(tier, CLAN_VARIANTS[c1]["Atual"]), unlock_trees=True)
        b2 = build_from_allocation(CLANS[c2]["name"], c2, allocate_by_weights(tier, CLAN_VARIANTS[c2]["Atual"]), unlock_trees=True)
        rng_d = random.Random(dseed)
        winner, dur, dur_after, ev_logs = simulate_pvp_duel(b1, b2, rng_d, first_actor=1, human_reaction=True, shared_iframe=True, capture_log=True)
        duel_logs_rendered.append((title, b1, b2, winner, dur, dur_after, ev_logs))

    # ==========================================================================
    # Salvar CSVs
    # ==========================================================================
    with open(os.path.join(out_dir, "simulacao_builds.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(build_rows[0].keys()))
        w.writeheader()
        w.writerows(build_rows)

    with open(os.path.join(out_dir, "simulacao_pvp_clas.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(pvp_rows[0].keys()))
        w.writeheader()
        w.writerows(pvp_rows)

    # ==========================================================================
    # Gerar DOCUMENTACAO_IA/06_SIMULACAO_FASE2.md atualizado (Fase 2.5 completa)
    # ==========================================================================
    md: List[str] = [
        "# Relatório de Simulação de Balanceamento — Fase 2.5 (Corrigida)",
        "",
        "> Gerado automaticamente por [`scripts/simulate_balance.py`](../scripts/simulate_balance.py) usando **exatamente as constantes atuais do mod** (sem iniciar a Fase 3).",
        "> CSVs brutos: [`simulacao_builds.csv`](./simulacao_builds.csv) e [`simulacao_pvp_clas.csv`](./simulacao_pvp_clas.csv).",
        "",
        "## Premissas Corrigidas (Fase 2.5)",
        "1. **Iniciativa Simétrica 50/50 + Reação Humana (`2.5.1`):** Cada duelo sorteia quem age primeiro (50/50) e é espelhado com ordens invertidas (`WR(A,B) + WR(B,A) = 100%`, espelho `50.0%`). Cada lutador tem atraso de reação humano aleatório de **`0.20s` a `0.50s`** no início da luta e entre decisões ativas (`[V]` / `[C]` / cura / Kawarimi). **WR Geral** = média contra os outros **4 clãs** (sem o espelho).",
        "2. **I-Frames Unificados de `10 ticks` (`0.50s`) (`2.5.2`):** Conforme `LivingEntity.hurt` no Forge `1.16.5` (e `EntityNPCInterface`), **todo dano** (soco, Furacão, Bola de Fogo, Flor da Fênix, Bala de Água, Correntes e fogo residual) passa pela mesma janela `invulnerableTime > 10`. Dentro de `0.50s`: dano bruto `<= lastHurt` é **ignorado**; dano bruto maior aplica apenas `dano - lastHurt` (**máximo, não soma**). Nenhum jutsu do mod zera `invulnerableTime`.",
        "3. **Flor da Fênix em alvo único (`2.5.2`):** Os 5 projéteis chegam na mesma janela de `0.50s` com mesmo dano (`3.8 * nin_mult`), então apenas **1 projétil** fere um único alvo (`4` são descartados pelos i-frames).",
        "4. **Katon residual:** `Bola de Fogo` soma `3.0` fixos e `Flor da Fênix` soma `2.0` fixos em ticks de `1.0s` (`DamageSource.ON_FIRE`, ignoram resistência e também respeitam i-frames).",
        "5. **Rasengan:** Dano **FÍSICO** (`(10.0 + 0.4*ESP) * nin_mult`) somado ao golpe melee.",
        "",
        "---",
        "",
        "## Parte 2.5.2 — Impacto da Correção de i-Frames (Antes vs Depois)",
        "",
        "| Faixa | Build | Rajada 5s (Antes → Depois) | Sust. 120s (Antes → Depois) | Só Jutsu Sust. (Antes → Depois) |",
        "| ---: | :--- | ---: | ---: | ---: |",
    ]
    for r in iframe_diff_rows:
        md.append(
            f"| {r['tier_pts']} | {r['build']} | {r['rajada_antes']} → **{r['rajada_depois']}** | "
            f"{r['sust_antes']} → **{r['sust_depois']}** | {r['nin_sust_antes']} → **{r['nin_sust_depois']}** |"
        )

    md.extend([
        "",
        "---",
        "",
        "## Parte 2.5.6 — Tabela de Builds + % da Vida da Híbrida + TTK Espelho e Pior Caso",
        "",
        "| Pontos | Build | Stats (V/T/A/E/N) | HP Máx (Ref Híb.) | Golpe Punho (% HP Híb.) | Espada % HP Híb. | Maior Jutsu Isolado | Jutsu (% HP Híb.) | DPS Rajada 5s | DPS Sust. 120s | Só Jutsu (Raj. / Sust.) |",
        "| ---: | :--- | :--- | ---: | ---: | ---: | :--- | ---: | ---: | ---: | ---: |",
    ])
    for r in build_rows:
        md.append(
            f"| {r['tier_pts']} | {r['build']} | `{r['vit_tai_agi_esp_nin']}` | "
            f"{r['hp_max']} ({r['hyb_hp_ref']}) | {r['melee_punho']} (**{r['punho_pct_hyb']}%**) | {r['espada_pct_hyb']}% | "
            f"{r['maior_jutsu']} ({r['maior_jutsu_dmg']}) | **{r['jutsu_pct_hyb']}%** | "
            f"{r['dps_rajada_5s']} | **{r['dps_sust_120s']}** | {r['so_nin_rajada_5s']} / {r['so_nin_sust_120s']} |"
        )

    md.extend([
        "",
        "### TTK no Espelho (`Híbrida × Híbrida`) vs TTK no Pior Caso da Faixa",
        "",
        "| Pontos | HP Híbrida | TTK Espelho Híbrida (Total / Após 1º Golpe) | Pior Caso Real (Total / Após 1º Golpe) | Par que produziu o Pior Caso |",
        "| ---: | ---: | ---: | ---: | :--- |",
    ])
    for w in worst_ttk_rows:
        md.append(
            f"| {w['tier_pts']} | {w['hyb_hp']} | **{w['hyb_espelho_total_s']}s** / {w['hyb_espelho_apos_1hit_s']}s | "
            f"**{w['pior_caso_total_s']}s** / {w['pior_caso_apos_1hit_s']}s | {w['par_pior_caso']} |"
        )

    md.extend([
        "",
        "---",
        "",
        "## Parte 2.5.1 — Matriz PvP 1v1 Simétrica (Build Atual, WR Geral sem Espelho)",
        "",
    ])
    for tier in tiers:
        md.append(f"### Faixa: {tier} Pontos Base (400 duelos simétricos/par)")
        md.append("")
        md.append("| Clã A \\ Clã B | " + " | ".join(CLANS[c]["name"] for c in clan_keys) + " | **WR Geral (4 clãs)** |")
        md.append("| :--- | " + " | ".join("---:" for _ in clan_keys) + " | ---: |")
        for c1 in clan_keys:
            cells = []
            non_mirror = []
            for c2 in clan_keys:
                wr, dur = sym_matrices[tier][(c1, c2)]
                cells.append(f"{wr:.1f}% ({dur:.1f}s)")
                if c1 != c2:
                    non_mirror.append(wr)
            avg_wr = sum(non_mirror) / len(non_mirror)
            md.append(f"| **{CLANS[c1]['name']}** | " + " | ".join(cells) + f" | **{avg_wr:.1f}%** |")
        md.append("")

    md.extend([
        "---",
        "",
        "## Parte 2.5.4 — Comparação de 3 Builds por Clã (Atual, Dano e Defesa)",
        "",
        "| Faixa | Clã | WR Build Atual | Melhor Build (Stats) | WR Melhor | Pior Build (Stats) | WR Pior | Amplitude |",
        "| ---: | :--- | ---: | :--- | ---: | :--- | ---: | ---: |",
    ])
    for vr in variant_summary_rows:
        md.append(
            f"| {vr['tier_pts']} | **{vr['cla']}** | {vr['atual_wr']}% | {vr['melhor_build']} (`{vr['melhor_stats']}`) | **{vr['melhor_wr']}%** | "
            f"{vr['pior_build']} (`{vr['pior_stats']}`) | {vr['pior_wr']}% | {vr['spread_pp']} p.p. |"
        )

    md.extend(["", "### Matriz Simétrica com a Melhor Build de Cada Clã (100 e 200 pts)", ""])
    for tier in [100, 200]:
        md.append(f"#### Faixa {tier} pts (Melhor Build × Melhor Build)")
        md.append("")
        md.append("| Clã A \\ Clã B | " + " | ".join(CLANS[c]["name"] for c in clan_keys) + " | **WR Geral** |")
        md.append("| :--- | " + " | ".join("---:" for _ in clan_keys) + " | ---: |")
        for c1 in clan_keys:
            cells = []
            non_mirror = []
            for c2 in clan_keys:
                wr, dur = best_build_matrices[tier][(c1, c2)]
                cells.append(f"{wr:.1f}% ({dur:.1f}s)")
                if c1 != c2:
                    non_mirror.append(wr)
            md.append(f"| **{CLANS[c1]['name']}** | " + " | ".join(cells) + f" | **{sum(non_mirror)/len(non_mirror):.1f}%** |")
        md.append("")

    md.extend([
        "---",
        "",
        "## Parte 2.5.5 — Decomposição da Vantagem do Senju (200 e 400 pts)",
        "",
        "| Faixa | HP Senju | Configuração Testada | WR Geral (vs 4 clãs) | Δ WR (p.p.) | Dur. Média | vs Sem Clã | vs Uchiha | vs Hyuga | vs Uzumaki |",
        "| ---: | ---: | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ])
    for sr in senju_ablation_rows:
        md.append(
            f"| {sr['tier_pts']} | {sr['hp_senju']} | {sr['config']} | **{sr['wr_vs_4_clas']}%** | {sr['delta_pp']:+.1f} | {sr['dur_media_s']}s | "
            f"{sr['wr_sem_cla']}% | {sr['wr_uchiha']}% | {sr['wr_hyuga']}% | {sr['wr_uzumaki']}% |"
        )

    md.extend(["", "---", "", "## Parte 2.5.3 — Log Detalhado dos 3 Duelos", ""])
    for title, b1, b2, winner, dur, dur_after, ev_logs in duel_logs_rendered:
        w_name = b1.name if winner == 1 else (b2.name if winner == 2 else "Empate")
        md.extend([
            f"### {title}",
            f"- **{b1.name}:** `{b1.eff_vit}/{b1.eff_tai}/{b1.eff_agi}/{b1.eff_esp}/{b1.eff_nin}` | HP `{b1.max_hp:.1f}` | CK `{b1.max_chakra:.0f}` | Melee `{b1.melee_hit_fist:.1f}` | NIN `{b1.nin_mult_base:.3f}x`",
            f"- **{b2.name}:** `{b2.eff_vit}/{b2.eff_tai}/{b2.eff_agi}/{b2.eff_esp}/{b2.eff_nin}` | HP `{b2.max_hp:.1f}` | CK `{b2.max_chakra:.0f}` | Melee `{b2.melee_hit_fist:.1f}` | NIN `{b2.nin_mult_base:.3f}x`",
            f"- **Resultado:** Vencedor **{w_name}** | Duração total: **{dur:.2f}s** | Após 1º golpe: **{dur_after:.2f}s**",
            "",
            "| Tempo | Ator | Ação / Evento | Dano / Efeito | HP A | HP B | CK A | CK B |",
            "| ---: | :--- | :--- | :--- | ---: | ---: | ---: | ---: |",
        ])
        for ev in ev_logs:
            md.append(f"| {ev['t']} | {ev['ator']} | {ev['acao']} | {ev['dano']} | {ev['hp_a']} | {ev['hp_b']} | {ev['ck_a']} | {ev['ck_b']} |")
        md.append("")

    md_path = os.path.join(out_dir, "06_SIMULACAO_FASE2.md")
    with open(md_path, "w", encoding="utf-8") as f:
        f.write("\n".join(md))

    print("Simulação Fase 2.5 concluída com sucesso!")
    print("Gerados:", md_path)


if __name__ == "__main__":
    main()
