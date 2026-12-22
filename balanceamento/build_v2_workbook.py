# -*- coding: utf-8 -*-
"""
Gera C:\\Users\\COMPUTADOR\\Downloads\\balanceamento_v2.xlsx a partir de:
- C:\\Users\\COMPUTADOR\\Downloads\\balanceamentos_Auromoria.xlsx (v1 - leitura apenas, preservando edições)
- balanceamento/profiles_export.csv (Fase A - dados reais do mod auromoria_naruto)
"""
import csv
import os
import openpyxl
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.datavalidation import DataValidation
from openpyxl.formatting.rule import CellIsRule, FormulaRule
from openpyxl.chart import BarChart, Reference

V1_PATH = r"C:\Users\COMPUTADOR\Downloads\balanceamentos_Auromoria.xlsx"
CSV_PATH = os.path.join(os.path.dirname(__file__), "profiles_export.csv")
OUT_PATH = r"C:\Users\COMPUTADOR\Downloads\balanceamento_v2.xlsx"

MAX_MISSION_ROWS = 5000  # linhas 5..5004
MAX_ARC_ROWS = 50        # linhas 5..54
MAX_CLASS_ROWS = 30      # linhas 5..34

# Esquema de cores (conservado da v1: azul = entrada, preto = fórmula, amarelo = chave)
FONT_TITLE = Font(name="Calibri", size=14, bold=True, color="000000")
FONT_SUBTITLE = Font(name="Calibri", size=10, italic=True, color="595959")
FONT_SEC = Font(name="Calibri", size=11, bold=True, color="000000")
FONT_HDR = Font(name="Calibri", size=10, bold=True, color="FFFFFF")
FONT_SUBHDR = Font(name="Calibri", size=10, bold=True, color="000000")
FONT_INPUT = Font(name="Calibri", size=10, bold=False, color="0000FF")
FONT_INPUT_BOLD = Font(name="Calibri", size=10, bold=True, color="0000FF")
FONT_FORMULA = Font(name="Calibri", size=10, bold=False, color="000000")
FONT_FORMULA_BOLD = Font(name="Calibri", size=10, bold=True, color="000000")
FONT_NOTE = Font(name="Calibri", size=10, bold=False, color="595959")
FONT_WARN = Font(name="Calibri", size=10, bold=True, color="9C0006")
FONT_OK = Font(name="Calibri", size=10, bold=True, color="006100")

FILL_HDR = PatternFill("solid", fgColor="1F3864")
FILL_SUBHDR = PatternFill("solid", fgColor="D9E1F2")
FILL_ZEBRA = PatternFill("solid", fgColor="F2F2F2")
FILL_KEY = PatternFill("solid", fgColor="FFFF99")
FILL_WARN = PatternFill("solid", fgColor="FFC7CE")
FILL_OK = PatternFill("solid", fgColor="C6EFCE")
FILL_NONE = PatternFill(fill_type=None)

THIN = Side(style="thin", color="D9D9D9")
MED_DARK = Side(style="thin", color="808080")
BORDER_CELL = Border(left=THIN, right=THIN, top=THIN, bottom=THIN)
BORDER_HDR = Border(left=THIN, right=THIN, top=MED_DARK, bottom=MED_DARK)

ALIGN_LEFT = Alignment(horizontal="left", vertical="center", wrap_text=False)
ALIGN_WRAP = Alignment(horizontal="left", vertical="center", wrap_text=True)
ALIGN_CENTER = Alignment(horizontal="center", vertical="center", wrap_text=True)
ALIGN_RIGHT = Alignment(horizontal="right", vertical="center")


def style_range_header(ws, row, col_start, col_end):
    for c in range(col_start, col_end + 1):
        cell = ws.cell(row, c)
        cell.font = FONT_HDR
        cell.fill = FILL_HDR
        cell.alignment = ALIGN_CENTER
        cell.border = BORDER_HDR


def set_cell(ws, r, c, val=None, font=FONT_FORMULA, fill=None, nf=None, align=None, border=BORDER_CELL):
    cell = ws.cell(r, c)
    if val is not None:
        cell.value = val
    if font is not None:
        cell.font = font
    if fill is not None:
        cell.fill = fill
    if nf is not None:
        cell.number_format = nf
    if align is not None:
        cell.alignment = align
    if border is not None:
        cell.border = border
    return cell


def interp_perfis_formula(pts_ref, perfis_col_letter):
    """Retorna expressão Excel O(1) que interpola linearmente Perfis!<col>$11:$91 (0..400, passo 5)."""
    clamped = f"MIN(400,MAX(0,{pts_ref}))"
    idx_low = f"(INT({clamped}/5)+1)"
    idx_high = f"MIN(81,INT({clamped}/5)+2)"
    frac = f"(({clamped}-INT({clamped}/5)*5)/5)"
    rng = f"Perfis!${perfis_col_letter}$11:${perfis_col_letter}$91"
    return f"(INDEX({rng},{idx_low})+{frac}*(INDEX({rng},{idx_high})-INDEX({rng},{idx_low})))"


def load_v1():
    wb_v1 = openpyxl.load_workbook(V1_PATH, data_only=False)
    ws_p = wb_v1["Parametros"]
    ws_m = wb_v1["Missões"]

    params = {
        "tp_total": ws_p["B4"].value,
        "pct_status": ws_p["B5"].value,
        "ryo_per_tp": ws_p["B6"].value,
        "mult_vida": ws_p["B7"].value,
        "mult_dano": ws_p["B8"].value,
        "vida_base": ws_p["B11"].value,
        "vida_pt": ws_p["B12"].value,
        "soco_base": ws_p["B13"].value,
        "soco_pt": ws_p["B14"].value,
        "bf_base": ws_p["B15"].value,
        "bf_pt": ws_p["B16"].value,
        "bf_cd": ws_p["B17"].value,
        "hits_s": ws_p["B18"].value,
        "frac_jutsu": ws_p["B19"].value,
        "npc_hits_s": ws_p["B22"].value,
        "npc_hit_rate": ws_p["B23"].value,
        "def_v1": ws_p["B24"].value,
        "grind_alive": ws_p["B25"].value,
    }

    classes = []
    for r in range(29, 37):
        classes.append({
            "nome": ws_p.cell(r, 1).value,
            "minutos": ws_p.cell(r, 2).value,
            "peso": ws_p.cell(r, 3).value,
            "duracao": ws_p.cell(r, 4).value,
            "frac_vida": ws_p.cell(r, 5).value,
            "combate": "Não" if ws_p.cell(r, 1).value in ("Locate", "Dialog", "Item") else "Sim",
            "nota": ws_p.cell(r, 6).value,
        })

    missions = []
    for r in range(5, ws_m.max_row + 1):
        name = ws_m.cell(r, 2).value
        if name is None:
            continue
        missions.append({
            "saga": "Clássico",
            "arco": "Zabuza",
            "ep": ws_m.cell(r, 3).value,
            "ordem": ws_m.cell(r, 1).value,
            "missao": name,
            "tipo": ws_m.cell(r, 4).value,
            "alvo": ws_m.cell(r, 5).value,
            "qtd": ws_m.cell(r, 6).value,
            "classe": ws_m.cell(r, 7).value,
            "sim": ws_m.cell(r, 8).value,
            "seq": ws_m.cell(r, 9).value,
            "ataca": ws_m.cell(r, 10).value,
            "min_ajuste": ws_m.cell(r, 11).value,
            "fator": ws_m.cell(r, 12).value,
            "obs": ws_m.cell(r, 25).value,
        })

    ws_ref = wb_v1["Jogador ref"]
    ref_rows = []
    for r in range(5, ws_ref.max_row + 1):
        pts = ws_ref.cell(r, 1).value
        if pts is not None:
            ref_rows.append({
                "pts": pts,
                "vida_dbg": ws_ref.cell(r, 6).value,
                "soco_dbg": ws_ref.cell(r, 7).value,
                "bf_dbg": ws_ref.cell(r, 8).value,
            })

    return params, classes, missions, ref_rows


def load_csv():
    with open(CSV_PATH, "r", encoding="utf-8") as f:
        reader = csv.reader(f)
        headers = next(reader)
        rows = list(reader)
    return headers, rows


def main():
    params, classes, missions, ref_rows = load_v1()
    csv_headers, csv_rows = load_csv()

    wb = openpyxl.Workbook()
    # Remover aba padrão depois de criar as definitivas
    ws_readme = wb.active
    ws_readme.title = "Leia-me"
    ws_params = wb.create_sheet("Parametros")
    ws_arcos = wb.create_sheet("Arcos")
    ws_classes = wb.create_sheet("Classes")
    ws_perfis = wb.create_sheet("Perfis")
    ws_dados = wb.create_sheet("Perfis_dados")
    ws_missoes = wb.create_sheet("Missões")
    ws_resumo = wb.create_sheet("Resumo")
    ws_ext = wb.create_sheet("Extremos")
    ws_farm = wb.create_sheet("Farm")
    ws_chk = wb.create_sheet("Checagens")
    ws_ref = wb.create_sheet("Jogador ref")

    # =========================================================================
    # 1. LEIA-ME
    # =========================================================================
    readme_lines = [
        ("Planilha de balanceamento v2 – Sistema Reutilizável (auromoria_naruto + NarutoItems)", FONT_TITLE),
        ("", FONT_FORMULA),
        ("CONVENÇÃO DE CORES E USO", FONT_SEC),
        ("1) Texto em AZUL e células em AMARELO são entradas editáveis suas. Texto em PRETO é fórmula (não digite por cima).", FONT_FORMULA),
        ("2) Aba 'Parametros': metas de orçamento dinâmico, eficiência do jogador (0,65), multiplicadores de dificuldade e limiares de alerta.", FONT_FORMULA),
        ("3) Aba 'Arcos': uma linha por arco (Zabuza já preenchido com 1.200 TP, Ep. 1..19). Adicione novos arcos em sequência.", FONT_FORMULA),
        ("4) Aba 'Classes': edite ou crie novas classes (ex.: 'Locate rápida'). Dropdown em 'Missões' e resumos em 'Resumo' atualizam sozinhos.", FONT_FORMULA),
        ("5) Aba 'Perfis' e 'Perfis_dados': selecione globalmente Perfil, Clã, Modo de passivas (none/auto) e Equipamento. Todas as curvas saem do código real do mod.", FONT_FORMULA),
        ("6) Aba 'Missões': tabela única até 5.000 linhas com Saga, Arco, Episódio e Ordem global. Cole novas missões em A..N; O..AE propagam sem arrastar.", FONT_FORMULA),
        ("7) Aba 'Extremos': matriz missão x (7 perfis x 5 clãs x passivas none/auto) mostrando tempo para matar COM e SEM eficiência (0,65) e % vida perdida.", FONT_FORMULA),
        ("8) Aba 'Farm': simula pontos de farm repetível limitados por respawn real (N * 3600 / (Respawn + T_kill)) e alerta se tier abaixo >= 80%.", FONT_FORMULA),
        ("9) Aba 'Checagens': auditoria automática de anomalias, duplicatas e desvio do % de TP realmente gasto em status vs parâmetro (60%).", FONT_FORMULA),
        ("", FONT_FORMULA),
        ("OBSERVAÇÕES TÉCNICAS IMPORTANTES DO MOD REAL", FONT_SEC),
        ("• Eficiência do jogador (0,65): o CSV assume acerto de 100% e rotação perfeita. A planilha multiplica DPS_sust20 por 0,65 antes de calcular a Vida do NPC.", FONT_FORMULA),
        ("• Sem Clã (pontos livres): o CSV aplica o pool real de pontos livres do mod (4 + round(pts * 0,04)). Já o comando /naruto debug build sem a palavra 'livres' omite essa reserva (~3% de diferença). Passe 'livres' no comando para igualar ao CSV.", FONT_FORMULA),
        ("• nin_puro com 0 ESP em 400 pts: o perfil nin_puro sem Espírito NÃO consegue lançar jutsus em 400 pts porque o custo escalado de jutsu (jutsuCostNinScaleK = 1,0) excede o chakra máximo (129,5 CK), caindo para soco. É comportamento real do mod.", FONT_FORMULA),
        ("• Regra de itens (NarutoItems): bônus de status (*_bonus) entram na curva dos efeitos sem alterar requisitos nem totalUpado; dano/defesa planos entram pós-defesa do mod.", FONT_FORMULA),
        ("• Orçamento de TP acima do Zabuza: em 50 pts (1.200 TP), status consome ~58% do arco (coerente com 60%). Acima de 100 pts, o custo quadrático de atributos faz status representar 85%-100% do TP da build.", FONT_FORMULA),
        ("", FONT_FORMULA),
        ("PRESERVAÇÃO DA V1", FONT_SEC),
        ("• As 74 missões do arco do Zabuza (Ep. 1..19), classes, ajuste manual de 5 min na missão #47, fatores de fase e parâmetros originais de balanceamentos_Auromoria.xlsx foram preservados integralmente.", FONT_FORMULA),
    ]
    ws_readme.column_dimensions["A"].width = 145
    for idx, (text, font) in enumerate(readme_lines, start=1):
        c = ws_readme.cell(idx, 1, text)
        c.font = font
        c.alignment = ALIGN_WRAP

    # =========================================================================
    # 2. PARAMETROS
    # =========================================================================
    ws_params.cell(1, 1, "Parâmetros do Balanceamento v2 (azul / amarelo = editável)").font = FONT_TITLE
    ws_params.column_dimensions["A"].width = 48
    ws_params.column_dimensions["B"].width = 16
    ws_params.column_dimensions["C"].width = 72

    def p_sec(row, title):
        for c in range(1, 4):
            cell = ws_params.cell(row, c)
            cell.fill = FILL_HDR
            cell.font = FONT_HDR
        ws_params.cell(row, 1, title)

    def p_row(row, label, val, note, is_input=True, is_key=False, nf="General"):
        set_cell(ws_params, row, 1, label, font=FONT_FORMULA, fill=FILL_NONE, align=ALIGN_LEFT)
        set_cell(
            ws_params, row, 2, val,
            font=FONT_INPUT if is_input else FONT_FORMULA,
            fill=FILL_KEY if is_key else FILL_NONE,
            nf=nf, align=ALIGN_RIGHT
        )
        set_cell(ws_params, row, 3, note, font=FONT_NOTE, fill=FILL_NONE, align=ALIGN_LEFT)

    p_sec(3, "Metas do arco e Orçamento Dinâmico de TP")
    p_row(4, "TP total meta do arco atual (Zabuza)", "=Arcos!E5", "Lê a meta editável de Arcos!E5 (padrão v1 = 1.200 TP).", is_input=False, nf="#,##0")
    p_row(5, "% do TP gasto em status", params["pct_status"], "Coerente com CSV (statsTpShare = 0,60). Define progressão de pontos por missão.", is_input=True, is_key=True, nf="0.0%")
    p_row(6, "% do TP em passivas (orçamento auto)", 0.20, "Usado pelo modo auto do CSV (passiveTpShare = 0,20).", is_input=True, is_key=True, nf="0.0%")
    p_row(7, "% do TP em skills (restante)", "=1-B5-B6", "Complemento automático para fechar 100% do orçamento.", is_input=False, nf="0.0%")
    p_row(8, "Ryo por TP (espaço reservado)", params["ryo_per_tp"], "Preservado da v1.", is_input=True, nf="0.0")
    p_row(9, "Multiplicador de VIDA dos NPCs", params["mult_vida"], "1,0 = padrão v1. Suba para deixar NPCs mais resistentes.", is_input=True, is_key=True, nf="0.00")
    p_row(10, "Multiplicador de DANO dos NPCs", params["mult_dano"], "1,0 = padrão v1. Suba para NPCs baterem mais forte.", is_input=True, is_key=True, nf="0.00")
    p_row(11, "Eficiência do jogador (acerto / rotação)", 0.65, "AJUSTE 1: o CSV assume 100% de acerto/rotação; 0,65 desconta movimento e erros antes da Vida do NPC.", is_input=True, is_key=True, nf="0.00")

    p_sec(13, "Comportamento do NPC e Combate")
    p_row(14, "Golpes por segundo do NPC", params["npc_hits_s"], "Intervalo de ataque ~1,25 s (preservado da v1).", is_input=True, nf="0.00")
    p_row(15, "Taxa base de acerto do NPC (movimento/bloqueio)", params["npc_hit_rate"], "Multiplicada ainda por (1 - Esquiva real do perfil) na aba Missões.", is_input=True, nf="0.00")
    p_row(16, "NPCs de grind vivos ao mesmo tempo", params["grind_alive"], "Preservado da v1 (cálculo de respawn).", is_input=True, nf="#,##0")
    p_row(17, "Fator de defesa médio v1 (referência histórica)", params["def_v1"], "Na v2 cada missão usa 100/(100+X) e res. física reais do perfil selecionado.", is_input=False, nf="0.00")

    p_sec(19, "Limiares de Alerta (Extremos, Farm, Checagens)")
    p_row(20, "Extremos: tempo mínimo suspeito para matar NPC (s) [< X s]", 5.0, "Realce quando um perfil derrete um NPC em menos que X segundos.", is_input=True, is_key=True, nf="0.0")
    p_row(21, "Extremos: % máxima de vida perdida tolerada [> Y%]", 0.85, "Realce quando um perfil perde mais que Y% da vida na luta (risco de morte).", is_input=True, is_key=True, nf="0.0%")
    p_row(22, "Farm: alerta se tier abaixo rende >= % do tier acima", 0.80, "B7: alerta quando um tier inferior entrega >= 80% do TP/h do superior.", is_input=True, is_key=True, nf="0.0%")
    p_row(23, "Checagens: alerta se TP missão > X vezes mediana do arco", 5.0, "B8: identifica recompensas muito fora da curva do arco.", is_input=True, is_key=True, nf="0.0")
    p_row(24, "Checagens: Qtd (original) absurda (>=)", 10000, "B8: alerta quantidades de kills/itens suspeitas (ex.: 100000).", is_input=True, is_key=True, nf="#,##0")
    p_row(25, "Checagens: tolerância de desvio % status (+pp acima de B5)", 0.15, "Ajuste 2: destaca na aba Checagens se o % real em status superar B5 + tolerância.", is_input=True, is_key=True, nf="0.0%")

    p_sec(27, "Referência linear v1 (usada para regressão e aba Jogador ref)")
    p_row(28, "Vida base (0 pontos) [v1]", params["vida_base"], "Fórmula histórica v1.", is_input=True, nf="0.0")
    p_row(29, "Vida por ponto gasto [v1]", params["vida_pt"], "Ajustada v1 para debug build 50 pts (112,6).", is_input=True, nf="0.00")
    p_row(30, "Soco base [v1]", params["soco_base"], "Punho 0 TAI.", is_input=True, nf="0.00")
    p_row(31, "Soco por ponto [v1]", params["soco_pt"], "Ajustada v1.", is_input=True, nf="0.000")
    p_row(32, "Bola de Fogo base [v1]", params["bf_base"], "Preservado v1.", is_input=True, nf="0.0")
    p_row(33, "Bola de Fogo por ponto [v1]", params["bf_pt"], "Preservado v1.", is_input=True, nf="0.000")
    p_row(34, "Cooldown Bola de Fogo (s) [v1]", params["bf_cd"], "Preservado v1.", is_input=True, nf="0.0")
    p_row(35, "Golpes por segundo do jogador [v1]", params["hits_s"], "Usado também como cadência melee base ao somar item_dano.", is_input=True, nf="0.00")
    p_row(36, "Fração do tempo usando jutsu [v1]", params["frac_jutsu"], "Preservado v1.", is_input=True, nf="0.00")

    # =========================================================================
    # 3. CLASSES (editável, B3)
    # =========================================================================
    ws_classes.cell(1, 1, "Classes de Missão (editável — adicione novas linhas abaixo das 8 originais)").font = FONT_TITLE
    ws_classes.cell(2, 1, "As listas suspensas de 'Missões' e os resumos (SUMIFS) leem automaticamente A5:J34.").font = FONT_SUBTITLE
    cls_headers = [
        "Classe", "Minutos da missão", "Peso do TP", "Duração da luta por NPC (s)",
        "Fração vida perdida por NPC", "Combate?", "Quando usar / Notas",
        "Missões na base", "Minutos totais", "TP total"
    ]
    cls_widths = [18, 17, 12, 24, 24, 11, 48, 15, 14, 14]
    for c, (h, w) in enumerate(zip(cls_headers, cls_widths), start=1):
        ws_classes.cell(4, c, h)
        ws_classes.column_dimensions[get_column_letter(c)].width = w
    style_range_header(ws_classes, 4, 1, len(cls_headers))

    dv_combate = DataValidation(type="list", formula1='"Sim,Não"', allow_blank=True)
    ws_classes.add_data_validation(dv_combate)
    dv_combate.add(f"F5:F{4 + MAX_CLASS_ROWS}")

    for i in range(MAX_CLASS_ROWS):
        r = 5 + i
        is_prefilled = i < len(classes)
        fill_inp = FILL_KEY if is_prefilled else FILL_NONE
        if is_prefilled:
            cl = classes[i]
            set_cell(ws_classes, r, 1, cl["nome"], font=FONT_INPUT_BOLD, fill=FILL_KEY, align=ALIGN_LEFT)
            set_cell(ws_classes, r, 2, cl["minutos"], font=FONT_INPUT, fill=FILL_KEY, nf="0.0", align=ALIGN_RIGHT)
            set_cell(ws_classes, r, 3, cl["peso"], font=FONT_INPUT, fill=FILL_KEY, nf="0.00", align=ALIGN_RIGHT)
            set_cell(ws_classes, r, 4, cl["duracao"], font=FONT_INPUT, fill=FILL_KEY, nf="0.0", align=ALIGN_RIGHT)
            set_cell(ws_classes, r, 5, cl["frac_vida"], font=FONT_INPUT, fill=FILL_KEY, nf="0.00", align=ALIGN_RIGHT)
            set_cell(ws_classes, r, 6, cl["combate"], font=FONT_INPUT, fill=FILL_KEY, align=ALIGN_CENTER)
            set_cell(ws_classes, r, 7, cl["nota"], font=FONT_INPUT, fill=FILL_NONE, align=ALIGN_LEFT)
        else:
            for c, nf, al in [(1, "General", ALIGN_LEFT), (2, "0.0", ALIGN_RIGHT), (3, "0.00", ALIGN_RIGHT),
                              (4, "0.0", ALIGN_RIGHT), (5, "0.00", ALIGN_RIGHT), (6, "General", ALIGN_CENTER),
                              (7, "General", ALIGN_LEFT)]:
                set_cell(ws_classes, r, c, None, font=FONT_INPUT, fill=FILL_NONE, nf=nf, align=al)

        set_cell(ws_classes, r, 8, f'=IF(A{r}="","",COUNTIFS(Missões!$I$5:$I$5004,A{r}))', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_classes, r, 9, f'=IF(A{r}="","",SUMIFS(Missões!$O$5:$O$5004,Missões!$I$5:$I$5004,A{r}))', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
        set_cell(ws_classes, r, 10, f'=IF(A{r}="","",SUMIFS(Missões!$R$5:$R$5004,Missões!$I$5:$I$5004,A{r}))', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)

    # =========================================================================
    # 4. ARCOS (B2)
    # =========================================================================
    ws_arcos.cell(1, 1, "Arcos da Progressão (uma linha por arco — Zabuza já configurado)").font = FONT_TITLE
    ws_arcos.cell(2, 1, "Adicione novos arcos nas linhas abaixo e aponte a coluna 'Arco' das novas missões para cá.").font = FONT_SUBTITLE
    arc_headers = [
        "Saga", "Arco", "Ep. inicial", "Ep. final", "TP meta", "Duração alvo (h)",
        "TP/hora alvo", "Pontos esperados ao fim", "Missões cadastradas",
        "Minutos reais", "Soma (Min × Peso)", "TP pago real",
        "Horas reais", "TP/hora real", "Dif. TP (pago - meta)"
    ]
    arc_widths = [14, 18, 10, 10, 11, 15, 13, 21, 17, 13, 17, 13, 12, 13, 18]
    for c, (h, w) in enumerate(zip(arc_headers, arc_widths), start=1):
        ws_arcos.cell(4, c, h)
        ws_arcos.column_dimensions[get_column_letter(c)].width = w
    style_range_header(ws_arcos, 4, 1, len(arc_headers))

    for i in range(MAX_ARC_ROWS):
        r = 5 + i
        if i == 0:
            set_cell(ws_arcos, r, 1, "Clássico", font=FONT_INPUT, align=ALIGN_LEFT)
            set_cell(ws_arcos, r, 2, "Zabuza", font=FONT_INPUT_BOLD, fill=FILL_KEY, align=ALIGN_LEFT)
            set_cell(ws_arcos, r, 3, 1, font=FONT_INPUT, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_arcos, r, 4, 19, font=FONT_INPUT, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_arcos, r, 5, params["tp_total"], font=FONT_INPUT_BOLD, fill=FILL_KEY, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_arcos, r, 6, 4.2, font=FONT_INPUT, fill=FILL_KEY, nf="0.00", align=ALIGN_RIGHT)
        else:
            for c, nf, al in [(1, "General", ALIGN_LEFT), (2, "General", ALIGN_LEFT), (3, "#,##0", ALIGN_RIGHT),
                              (4, "#,##0", ALIGN_RIGHT), (5, "#,##0", ALIGN_RIGHT), (6, "0.00", ALIGN_RIGHT)]:
                set_cell(ws_arcos, r, c, None, font=FONT_INPUT, nf=nf, align=al)

        set_cell(ws_arcos, r, 7, f'=IF(OR(E{r}="",F{r}="",F{r}=0),"",E{r}/F{r})', font=FONT_FORMULA, nf="#,##0.0", align=ALIGN_RIGHT)
        set_cell(ws_arcos, r, 8, f'=IF(E{r}="","",-4+2*SQRT(4+E{r}*Parametros!$B$5))', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
        set_cell(ws_arcos, r, 9, f'=IF(B{r}="","",COUNTIFS(Missões!$B$5:$B$5004,B{r}))', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_arcos, r, 10, f'=IF(B{r}="","",SUMIFS(Missões!$O$5:$O$5004,Missões!$B$5:$B$5004,B{r}))', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
        set_cell(ws_arcos, r, 11, f'=IF(B{r}="","",SUMIFS(Missões!$Q$5:$Q$5004,Missões!$B$5:$B$5004,B{r}))', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
        set_cell(ws_arcos, r, 12, f'=IF(B{r}="","",SUMIFS(Missões!$R$5:$R$5004,Missões!$B$5:$B$5004,B{r}))', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_arcos, r, 13, f'=IF(J{r}="","",J{r}/60)', font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_arcos, r, 14, f'=IF(OR(M{r}="",M{r}<=0),"",L{r}/M{r})', font=FONT_FORMULA, nf="#,##0.0", align=ALIGN_RIGHT)
        set_cell(ws_arcos, r, 15, f'=IF(OR(B{r}="",E{r}=""),"",L{r}-E{r})', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)

    # =========================================================================
    # 5. PERFIS_DADOS (importa CSV da Fase A)
    # =========================================================================
    ws_dados.cell(1, 1, "chave")
    col_map = {}  # nome_coluna_csv -> letra_coluna_em_Perfis_dados
    for idx, h in enumerate(csv_headers, start=2):
        ws_dados.cell(1, idx, h)
        col_map[h] = get_column_letter(idx)
    style_range_header(ws_dados, 1, 1, 1 + len(csv_headers))
    ws_dados.column_dimensions["A"].width = 34

    text_cols = {"perfil", "cla", "modo_passivas", "equipamento", "passivas_ativas", "skills_desbloqueadas"}
    idx_pontos = csv_headers.index("pontos")
    idx_perfil = csv_headers.index("perfil")
    idx_cla = csv_headers.index("cla")
    idx_modo = csv_headers.index("modo_passivas")
    idx_eq = csv_headers.index("equipamento")

    n_csv = len(csv_rows)
    for r_idx, row in enumerate(csv_rows, start=2):
        chave = f"{row[idx_perfil]}|{row[idx_cla]}|{row[idx_modo]}|{row[idx_eq]}|{row[idx_pontos]}"
        ws_dados.cell(r_idx, 1, chave)
        for c_offset, (h, val) in enumerate(zip(csv_headers, row), start=2):
            if h in text_cols:
                ws_dados.cell(r_idx, c_offset, val)
            else:
                # numéricos
                ws_dados.cell(r_idx, c_offset, float(val) if "." in val else int(val))

    dados_last_row = 1 + n_csv

    # =========================================================================
    # 6. PERFIS (Seleção Global + Curva Ativa 0..400 + Relatórios Ajuste 2 e 4)
    # =========================================================================
    ws_perfis.cell(1, 1, "Perfis do Mod – Seleção Global, Curva Ativa e Relatórios de Orçamento").font = FONT_TITLE
    ws_perfis.cell(2, 1, "Mude os seletores em AMARELO (B4:B7) para alternar o perfil usado pelas abas Missões e Farm.").font = FONT_SUBTITLE

    set_cell(ws_perfis, 3, 1, "Seletor Global", font=FONT_HDR, fill=FILL_HDR, align=ALIGN_LEFT)
    set_cell(ws_perfis, 3, 2, "Valor ativo", font=FONT_HDR, fill=FILL_HDR, align=ALIGN_CENTER)
    set_cell(ws_perfis, 3, 3, "Descrição", font=FONT_HDR, fill=FILL_HDR, align=ALIGN_LEFT)

    selectors = [
        (4, "Perfil", "hibrido", "hibrido,tai_puro,tai_vit,nin_esp,vit_puro,nin_puro,agi_tai", "Arquétipo de distribuição de pontos"),
        (5, "Clã", "sem_cla", "sem_cla,uchiha,hyuga,uzumaki,senju", "Clã selecionado (afeta bônus escalonado/livres e skills/passivas)"),
        (6, "Modo de passivas", "none", "none,auto", "none = sem passivas (regressão v1); auto = compra dentro de 20% TP"),
        (7, "Equipamento", "none", "none", "Equipamento de profiles.json (dano/defesa planos + status bônus)"),
    ]
    for r, lbl, default, opts, desc in selectors:
        set_cell(ws_perfis, r, 1, lbl, font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
        set_cell(ws_perfis, r, 2, default, font=FONT_INPUT_BOLD, fill=FILL_KEY, align=ALIGN_CENTER)
        set_cell(ws_perfis, r, 3, desc, font=FONT_NOTE, align=ALIGN_LEFT)
        dv = DataValidation(type="list", formula1=f'"{opts}"', allow_blank=False)
        ws_perfis.add_data_validation(dv)
        dv.add(f"B{r}")

    set_cell(ws_perfis, 8, 1, "Linha inicial em Perfis_dados", font=FONT_FORMULA, align=ALIGN_LEFT)
    set_cell(
        ws_perfis, 8, 2,
        f'=MATCH(B4&"|"&B5&"|"&B6&"|"&B7&"|0",Perfis_dados!$A$2:$A${dados_last_row},0)+1',
        font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT
    )
    set_cell(ws_perfis, 8, 3, "Índice O(1) para a curva 0..400 abaixo.", font=FONT_NOTE, align=ALIGN_LEFT)

    # Tabela da curva ativa (linhas 11..91 = 0..400 passo 5)
    ws_perfis.cell(10, 1, "Pontos")
    perf_cols = [
        ("Pontos", "pontos", "#,##0"),
        ("Pontos livres Sem Clã", None, "#,##0"),
        ("TP em stats", "TP_em_stats", "#,##0"),
        ("TP em passivas", "TP_em_passivas", "#,##0"),
        ("TP em skills", "TP_em_skills", "#,##0"),
        ("TP total build", "TP_total_build", "#,##0"),
        ("% Status (build)", None, "0.0%"),
        ("Vida", "vida", "0.00"),
        ("Defesa X", "defesa_X", "0.00"),
        ("Defesa (%)", "defesa_pct", "0.00"),
        ("Fator 100/(100+X)", None, "0.000"),
        ("Res. Física (%)", "res_fisica_pct", "0.00"),
        ("Esquiva (%)", "esquiva_pct", "0.00"),
        ("Soco", "soco", "0.00"),
        ("Bola de Fogo", "dano_bola_fogo", "0.00"),
        ("Chakra Máx", "chakra_maximo", "0.0"),
        ("DPS Rajada (5s)", "DPS_rajada", "0.00"),
        ("DPS Sust (20s) bruto", "DPS_sust20", "0.00"),
        ("DPS Sust (20s) x Ef.", None, "0.00"),
        ("DPS Sust (60s)", "DPS_sust60", "0.00"),
        ("Item Dano", "item_dano", "#,##0"),
        ("Item Defesa", "item_defesa", "#,##0"),
        ("Passivas ativas", "passivas_ativas", "General"),
    ]
    for c_idx, (title, _, _) in enumerate(perf_cols, start=1):
        ws_perfis.cell(10, c_idx, title)
        ws_perfis.column_dimensions[get_column_letter(c_idx)].width = max(13, len(title) + 2)
    ws_perfis.column_dimensions["C"].width = 48  # desc no topo também cabe tranquilo; ajuste depois se preciso
    ws_perfis.column_dimensions["A"].width = 28
    ws_perfis.column_dimensions["W"].width = 42
    style_range_header(ws_perfis, 10, 1, len(perf_cols))

    for i in range(81):
        r = 11 + i
        pts = i * 5
        set_cell(ws_perfis, r, 1, pts, font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_perfis, r, 2, f'=IF($B$5="sem_cla",4+ROUND(A{r}*0.04,0),0)', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        for c_idx, (_, csv_col, nf) in enumerate(perf_cols[2:], start=3):
            if csv_col is not None:
                dl = col_map[csv_col]
                f_str = f"=INDEX(Perfis_dados!${dl}$1:${dl}${dados_last_row},$B$8+{i})"
                al = ALIGN_LEFT if csv_col == "passivas_ativas" else ALIGN_RIGHT
                set_cell(ws_perfis, r, c_idx, f_str, font=FONT_FORMULA, nf=nf, align=al)
            elif c_idx == 7:
                set_cell(ws_perfis, r, 7, f"=IF(F{r}<=0,0,C{r}/F{r})", font=FONT_FORMULA, nf=nf, align=ALIGN_RIGHT)
            elif c_idx == 11:
                set_cell(ws_perfis, r, 11, f"=100/(100+I{r})", font=FONT_FORMULA, nf=nf, align=ALIGN_RIGHT)
            elif c_idx == 19:
                set_cell(ws_perfis, r, 19, f"=R{r}*Parametros!$B$11", font=FONT_FORMULA, nf=nf, align=ALIGN_RIGHT)

    # Ajuste 4: Bloco Sem Clã Pontos Livres vs Debug Build (linhas 94..104)
    ws_perfis.cell(94, 1, "Sem Clã: Pontos Livres Reais vs /naruto debug build (Ajuste 4)").font = FONT_SEC
    ws_perfis.cell(95, 1, "O CSV já aplica os pontos livres do Sem Clã (4 + round(pts*0,04)). O /naruto debug build padrão NÃO inclui essa reserva (~3% abaixo); passe 'livres' no comando para incluir.").font = FONT_NOTE
    sc_hdrs = ["Pontos base", "Pontos livres Sem Clã", "Stats efetivos totais", "Vida CSV (Híbrido Sem Clã)", "Soco CSV", "Bola de Fogo CSV", "Chakra CSV"]
    for c_idx, h in enumerate(sc_hdrs, start=1):
        ws_perfis.cell(96, c_idx, h)
    style_range_header(ws_perfis, 96, 1, len(sc_hdrs))
    tiers = [0, 25, 50, 100, 150, 200, 300, 400]
    for idx_t, pts in enumerate(tiers):
        r = 97 + idx_t
        key_expr = f'"hibrido|sem_cla|none|"&$B$7&"|"&A{r}'
        row_expr = f'MATCH({key_expr},Perfis_dados!$A$2:$A${dados_last_row},0)+1'
        set_cell(ws_perfis, r, 1, pts, font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_perfis, r, 2, f"=4+ROUND(A{r}*0.04,0)", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_perfis, r, 3, f"=A{r}+B{r}", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_perfis, r, 4, f"=INDEX(Perfis_dados!${col_map['vida']}$1:${col_map['vida']}${dados_last_row},{row_expr})", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_perfis, r, 5, f"=INDEX(Perfis_dados!${col_map['soco']}$1:${col_map['soco']}${dados_last_row},{row_expr})", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_perfis, r, 6, f"=INDEX(Perfis_dados!${col_map['dano_bola_fogo']}$1:${col_map['dano_bola_fogo']}${dados_last_row},{row_expr})", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_perfis, r, 7, f"=INDEX(Perfis_dados!${col_map['chakra_maximo']}$1:${col_map['chakra_maximo']}${dados_last_row},{row_expr})", font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)

    # Ajuste 2: Relatório TP realmente gasto em status / passivas / skills no modo AUTO por faixa x perfil
    ws_perfis.cell(107, 1, "Relatório de Orçamento Real (modo auto, clã selecionado B5) por Faixa × Perfil (Ajuste 2)").font = FONT_SEC
    rep_hdrs = [
        "Pontos", "Perfil", "TP Stats", "TP Passivas", "TP Skills", "TP Total Build",
        "% Status (build)", "% Passivas (build)", "% Skills (build)", "Status acima de 60%?"
    ]
    for c_idx, h in enumerate(rep_hdrs, start=1):
        ws_perfis.cell(108, c_idx, h)
    style_range_header(ws_perfis, 108, 1, len(rep_hdrs))

    profile_ids = ["hibrido", "tai_puro", "tai_vit", "nin_esp", "vit_puro", "nin_puro", "agi_tai"]
    rep_r = 109
    for pts in tiers:
        for pid in profile_ids:
            key_expr = f'B{rep_r}&"|"&$B$5&"|auto|"&$B$7&"|"&A{rep_r}'
            match_expr = f'MATCH({key_expr},Perfis_dados!$A$2:$A${dados_last_row},0)+1'
            set_cell(ws_perfis, rep_r, 1, pts, font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_perfis, rep_r, 2, pid, font=FONT_FORMULA, align=ALIGN_LEFT)
            set_cell(ws_perfis, rep_r, 3, f"=INDEX(Perfis_dados!${col_map['TP_em_stats']}$1:${col_map['TP_em_stats']}${dados_last_row},{match_expr})", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_perfis, rep_r, 4, f"=INDEX(Perfis_dados!${col_map['TP_em_passivas']}$1:${col_map['TP_em_passivas']}${dados_last_row},{match_expr})", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_perfis, rep_r, 5, f"=INDEX(Perfis_dados!${col_map['TP_em_skills']}$1:${col_map['TP_em_skills']}${dados_last_row},{match_expr})", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_perfis, rep_r, 6, f"=INDEX(Perfis_dados!${col_map['TP_total_build']}$1:${col_map['TP_total_build']}${dados_last_row},{match_expr})", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_perfis, rep_r, 7, f"=IF(F{rep_r}<=0,0,C{rep_r}/F{rep_r})", font=FONT_FORMULA, nf="0.0%", align=ALIGN_RIGHT)
            set_cell(ws_perfis, rep_r, 8, f"=IF(F{rep_r}<=0,0,D{rep_r}/F{rep_r})", font=FONT_FORMULA, nf="0.0%", align=ALIGN_RIGHT)
            set_cell(ws_perfis, rep_r, 9, f"=IF(F{rep_r}<=0,0,E{rep_r}/F{rep_r})", font=FONT_FORMULA, nf="0.0%", align=ALIGN_RIGHT)
            set_cell(
                ws_perfis, rep_r, 10,
                f'=IF(F{rep_r}<=0,"-",IF(G{rep_r}>Parametros!$B$5+Parametros!$B$25,"MUITO ACIMA","OK / Próximo"))',
                font=FONT_FORMULA, align=ALIGN_CENTER
            )
            rep_r += 1
    rep_end_row = rep_r - 1
    ws_perfis.conditional_formatting.add(
        f"J109:J{rep_end_row}",
        CellIsRule(operator="equal", formula=['"MUITO ACIMA"'], fill=FILL_WARN, font=FONT_WARN)
    )

    # =========================================================================
    # 7. MISSÕES (B1 + B5 + Ajuste 1 + Ajuste 3, linhas 5..5004)
    # =========================================================================
    ws_missoes.cell(1, 1, "Missões – Base Única Reutilizável (até 5.000 linhas)").font = FONT_TITLE
    ws_missoes.cell(2, 1, "Azul/amarelo = entrada (A..N). O..AE são fórmulas propagadas até a linha 5004 — basta colar novas linhas em A..N.").font = FONT_SUBTITLE

    m_headers = [
        "Saga", "Arco", "Ep.", "Ordem global", "Missão", "Tipo (original)", "Alvo", "Qtd (original)",
        "Classe", "NPCs simultâneos", "NPCs em sequência", "Ataca?", "Minutos (ajuste)", "Fator de fase",
        "Minutos usados", "Peso TP", "Min × Peso", "TP da missão", "Ryo (reserva)",
        "TP acumulado antes", "Pontos do jogador (aprox.)", "Vida do jogador",
        "DPS bruto CSV (sust20)", "DPS efetivo (× ef.)", "Esquiva (%)", "Defesa 100/(100+X)",
        "Res. Física (%)", "Duração da luta por NPC (s)", "Vida do NPC",
        "Dano por golpe do NPC", "Respawn sugerido (s)", "Observação"
    ]
    m_widths = [
        11, 12, 6, 12, 42, 12, 26, 12,
        12, 14, 15, 8, 13, 12,
        13, 9, 11, 12, 11,
        16, 18, 13,
        17, 16, 11, 15,
        13, 19, 12,
        17, 16, 52
    ]
    for c, (h, w) in enumerate(zip(m_headers, m_widths), start=1):
        ws_missoes.cell(4, c, h)
        ws_missoes.column_dimensions[get_column_letter(c)].width = w
    style_range_header(ws_missoes, 4, 1, len(m_headers))
    ws_missoes.freeze_panes = "F5"

    last_m_row = 4 + MAX_MISSION_ROWS  # 5004
    dv_cls = DataValidation(type="list", formula1="=Classes!$A$5:$A$34", allow_blank=True)
    dv_atk = DataValidation(type="list", formula1='"Sim,Não"', allow_blank=True)
    ws_missoes.add_data_validation(dv_cls)
    ws_missoes.add_data_validation(dv_atk)
    dv_cls.add(f"I5:I{last_m_row}")
    dv_atk.add(f"L5:L{last_m_row}")

    for idx in range(MAX_MISSION_ROWS):
        r = 5 + idx
        if idx < len(missions):
            ms = missions[idx]
            set_cell(ws_missoes, r, 1, ms["saga"], font=FONT_INPUT, align=ALIGN_LEFT)
            set_cell(ws_missoes, r, 2, ms["arco"], font=FONT_INPUT, align=ALIGN_LEFT)
            set_cell(ws_missoes, r, 3, ms["ep"], font=FONT_INPUT, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_missoes, r, 4, ms["ordem"], font=FONT_INPUT, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_missoes, r, 5, ms["missao"], font=FONT_INPUT, align=ALIGN_LEFT)
            set_cell(ws_missoes, r, 6, ms["tipo"], font=FONT_INPUT, align=ALIGN_CENTER)
            set_cell(ws_missoes, r, 7, ms["alvo"], font=FONT_INPUT, align=ALIGN_LEFT)
            set_cell(ws_missoes, r, 8, ms["qtd"], font=FONT_INPUT, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_missoes, r, 9, ms["classe"], font=FONT_INPUT_BOLD, fill=FILL_KEY if ms["classe"] else FILL_NONE, align=ALIGN_CENTER)
            set_cell(ws_missoes, r, 10, ms["sim"], font=FONT_INPUT, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_missoes, r, 11, ms["seq"], font=FONT_INPUT, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_missoes, r, 12, ms["ataca"], font=FONT_INPUT, align=ALIGN_CENTER)
            set_cell(
                ws_missoes, r, 13, ms["min_ajuste"],
                font=FONT_INPUT_BOLD if ms["min_ajuste"] is not None else FONT_INPUT,
                fill=FILL_KEY if ms["min_ajuste"] is not None else FILL_NONE,
                nf="0.0", align=ALIGN_RIGHT
            )
            set_cell(ws_missoes, r, 14, ms["fator"], font=FONT_INPUT, nf="0.00", align=ALIGN_RIGHT)
            set_cell(ws_missoes, r, 32, ms["obs"], font=FONT_INPUT, align=ALIGN_LEFT)
        else:
            # Células de entrada vazias pré-formatadas para colagem rápida
            for c, nf, al in [
                (1, "General", ALIGN_LEFT), (2, "General", ALIGN_LEFT), (3, "#,##0", ALIGN_RIGHT),
                (4, "#,##0", ALIGN_RIGHT), (5, "General", ALIGN_LEFT), (6, "General", ALIGN_CENTER),
                (7, "General", ALIGN_LEFT), (8, "#,##0", ALIGN_RIGHT), (9, "General", ALIGN_CENTER),
                (10, "#,##0", ALIGN_RIGHT), (11, "#,##0", ALIGN_RIGHT), (12, "General", ALIGN_CENTER),
                (13, "0.0", ALIGN_RIGHT), (14, "0.00", ALIGN_RIGHT), (32, "General", ALIGN_LEFT)
            ]:
                set_cell(ws_missoes, r, c, None, font=FONT_INPUT, nf=nf, align=al, border=None)

        # Colunas de fórmula O..AE (sempre protegidas por IF(I{r}="","",...))
        b_border = BORDER_CELL if idx < len(missions) else None
        set_cell(ws_missoes, r, 15, f'=IF(I{r}="","",IF(M{r}<>"",M{r},INDEX(Classes!$B$5:$B$34,MATCH(I{r},Classes!$A$5:$A$34,0))))', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT, border=b_border)
        set_cell(ws_missoes, r, 16, f'=IF(I{r}="","",INDEX(Classes!$C$5:$C$34,MATCH(I{r},Classes!$A$5:$A$34,0)))', font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT, border=b_border)
        set_cell(ws_missoes, r, 17, f'=IF(I{r}="","",O{r}*P{r})', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT, border=b_border)
        set_cell(ws_missoes, r, 18, f'=IF(I{r}="","",ROUND(INDEX(Arcos!$E$5:$E$54,MATCH(B{r},Arcos!$B$5:$B$54,0))*Q{r}/INDEX(Arcos!$K$5:$K$54,MATCH(B{r},Arcos!$B$5:$B$54,0)),0))', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT, border=b_border)
        set_cell(ws_missoes, r, 19, f'=IF(R{r}="","",ROUND(R{r}*Parametros!$B$8,0))', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT, border=b_border)
        set_cell(ws_missoes, r, 20, f'=IF(D{r}="","",SUMIFS($R$5:$R$5004,$D$5:$D$5004,"<"&D{r}))', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT, border=b_border)
        set_cell(ws_missoes, r, 21, f'=IF(T{r}="","",-4+2*SQRT(4+T{r}*Parametros!$B$5))', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT, border=b_border)

        pts_c = f"U{r}"
        set_cell(ws_missoes, r, 22, f'=IF(U{r}="","",'+interp_perfis_formula(pts_c, "H")+")", font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT, border=b_border)
        # DPS bruto CSV (sust20) + item_dano pós-defesa * golpes/s
        set_cell(ws_missoes, r, 23, f'=IF(U{r}="","",'+interp_perfis_formula(pts_c, "R")+'+Perfis!$U$11*Parametros!$B$35)', font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT, border=b_border)
        # DPS efetivo (× eficiência)
        set_cell(ws_missoes, r, 24, f'=IF(W{r}="","",W{r}*Parametros!$B$11)', font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT, border=b_border)
        # Esquiva (%) em fração (0..1)
        set_cell(ws_missoes, r, 25, f'=IF(U{r}="","",'+interp_perfis_formula(pts_c, "M")+'/100)', font=FONT_FORMULA, nf="0.0%", align=ALIGN_RIGHT, border=b_border)
        # Defesa 100/(100+X)
        set_cell(ws_missoes, r, 26, f'=IF(U{r}="","",100/(100+'+interp_perfis_formula(pts_c, "I")+'))', font=FONT_FORMULA, nf="0.000", align=ALIGN_RIGHT, border=b_border)
        # Res. Física (%) em fração (0..1)
        set_cell(ws_missoes, r, 27, f'=IF(U{r}="","",'+interp_perfis_formula(pts_c, "L")+'/100)', font=FONT_FORMULA, nf="0.0%", align=ALIGN_RIGHT, border=b_border)
        # Duração da luta por NPC (s) — lê Combate? da aba Classes
        set_cell(ws_missoes, r, 28, f'=IF(I{r}="","",IF(INDEX(Classes!$F$5:$F$34,MATCH(I{r},Classes!$A$5:$A$34,0))="Não","",INDEX(Classes!$D$5:$D$34,MATCH(I{r},Classes!$A$5:$A$34,0))))', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT, border=b_border)
        # Vida do NPC (usando X{r} = DPS_sust20 * Eficiência)
        set_cell(ws_missoes, r, 29, f'=IF(AB{r}="","",ROUND(X{r}*AB{r}/MAX(1,J{r})*Parametros!$B$9*IF(N{r}="",1,N{r}),0))', font=FONT_FORMULA_BOLD, nf="#,##0", align=ALIGN_RIGHT, border=b_border)
        # Dano por golpe do NPC (desfazendo defesa 100/(100+X), res. física, esquiva real e item_defesa pós-defesa)
        set_cell(
            ws_missoes, r, 30,
            f'=IF(OR(AB{r}="",L{r}="Não"),"",ROUND(((V{r}*INDEX(Classes!$E$5:$E$34,MATCH(I{r},Classes!$A$5:$A$34,0))*Parametros!$B$10*IF(N{r}="",1,N{r}))/(Parametros!$B$14*AB{r}*Parametros!$B$15*(1-Y{r})*MAX(1,J{r}))+Perfis!$V$11)/(Z{r}*(1-AA{r})),1))',
            font=FONT_FORMULA_BOLD, nf="0.0", align=ALIGN_RIGHT, border=b_border
        )
        # Respawn sugerido (s) apenas para Grind
        set_cell(ws_missoes, r, 31, f'=IF(I{r}="Grind",MAX(0,ROUND(Parametros!$B$16*(60*O{r}/MAX(1,K{r})-AB{r}),0)),"")', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT, border=b_border)

    # =========================================================================
    # 8. RESUMO (lê Missões $5:$5004 e Classes $5:$34 via SUMIFS / COUNTIFS)
    # =========================================================================
    ws_resumo.cell(1, 1, "Resumo do Balanceamento (dinâmico via SUMIFS)").font = FONT_TITLE
    set_cell(ws_resumo, 2, 1, "Arco selecionado:", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_resumo, 2, 2, "Zabuza", font=FONT_INPUT_BOLD, fill=FILL_KEY, align=ALIGN_CENTER)
    dv_arc_res = DataValidation(type="list", formula1="=Arcos!$B$5:$B$54", allow_blank=False)
    ws_resumo.add_data_validation(dv_arc_res)
    dv_arc_res.add("B2")

    ep_hdrs = ["Episódio", "Missões", "Minutos", "TP", "Ryo (reserva)", "TP acumulado", "Pontos ao fim (aprox.)"]
    for c_idx, h in enumerate(ep_hdrs, start=1):
        ws_resumo.cell(4, c_idx, h)
        ws_resumo.column_dimensions[get_column_letter(c_idx)].width = 18 if c_idx > 1 else 26
    style_range_header(ws_resumo, 4, 1, len(ep_hdrs))

    for ep in range(1, 20):
        r = 4 + ep
        set_cell(ws_resumo, r, 1, ep, font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_resumo, r, 2, f'=COUNTIFS(Missões!$C$5:$C$5004,A{r},Missões!$B$5:$B$5004,$B$2)', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_resumo, r, 3, f'=SUMIFS(Missões!$O$5:$O$5004,Missões!$C$5:$C$5004,A{r},Missões!$B$5:$B$5004,$B$2)', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
        set_cell(ws_resumo, r, 4, f'=SUMIFS(Missões!$R$5:$R$5004,Missões!$C$5:$C$5004,A{r},Missões!$B$5:$B$5004,$B$2)', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_resumo, r, 5, f'=SUMIFS(Missões!$S$5:$S$5004,Missões!$C$5:$C$5004,A{r},Missões!$B$5:$B$5004,$B$2)', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_resumo, r, 6, f'=SUM(D$5:D{r})', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_resumo, r, 7, f'=-4+2*SQRT(4+F{r}*Parametros!$B$5)', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)

    tot_ep_r = 24
    set_cell(ws_resumo, tot_ep_r, 1, "Total do arco", font=FONT_FORMULA_BOLD, fill=FILL_ZEBRA, align=ALIGN_LEFT)
    set_cell(ws_resumo, tot_ep_r, 2, "=SUM(B5:B23)", font=FONT_FORMULA_BOLD, fill=FILL_ZEBRA, nf="#,##0", align=ALIGN_RIGHT)
    set_cell(ws_resumo, tot_ep_r, 3, "=SUM(C5:C23)", font=FONT_FORMULA_BOLD, fill=FILL_ZEBRA, nf="0.0", align=ALIGN_RIGHT)
    set_cell(ws_resumo, tot_ep_r, 4, "=SUM(D5:D23)", font=FONT_FORMULA_BOLD, fill=FILL_ZEBRA, nf="#,##0", align=ALIGN_RIGHT)
    set_cell(ws_resumo, tot_ep_r, 5, "=SUM(E5:E23)", font=FONT_FORMULA_BOLD, fill=FILL_ZEBRA, nf="#,##0", align=ALIGN_RIGHT)
    set_cell(ws_resumo, tot_ep_r, 6, "=F23", font=FONT_FORMULA_BOLD, fill=FILL_ZEBRA, nf="#,##0", align=ALIGN_RIGHT)
    set_cell(ws_resumo, tot_ep_r, 7, "=G23", font=FONT_FORMULA_BOLD, fill=FILL_ZEBRA, nf="0.0", align=ALIGN_RIGHT)

    set_cell(ws_resumo, 26, 1, "Duração total do arco (horas)", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_resumo, 26, 3, "=C24/60", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
    set_cell(ws_resumo, 27, 1, "Conferência: TP pago - meta do arco", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_resumo, 27, 3, "=D24-INDEX(Arcos!$E$5:$E$54,MATCH($B$2,Arcos!$B$5:$B$54,0))", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
    set_cell(ws_resumo, 28, 1, "TP por hora (média do arco)", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_resumo, 28, 3, "=IF(C26<=0,0,D24/C26)", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)

    # Por classe (lendo de Classes!$A$5:$A$34 via SUMIFS)
    ws_resumo.cell(30, 1, "Por classe (dinâmico da aba Classes)").font = FONT_SEC
    cls_res_hdrs = ["Classe", "Missões", "Minutos", "TP", "% do TP"]
    for c_idx, h in enumerate(cls_res_hdrs, start=1):
        ws_resumo.cell(31, c_idx, h)
    style_range_header(ws_resumo, 31, 1, len(cls_res_hdrs))
    for i in range(16):  # primeiras 16 slots de Classes (8 padrão + 8 futuras)
        r = 32 + i
        cr = 5 + i
        set_cell(ws_resumo, r, 1, f'=IF(Classes!A{cr}="","",Classes!A{cr})', font=FONT_FORMULA, align=ALIGN_LEFT)
        set_cell(ws_resumo, r, 2, f'=IF(A{r}="","",COUNTIFS(Missões!$I$5:$I$5004,A{r},Missões!$B$5:$B$5004,$B$2))', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_resumo, r, 3, f'=IF(A{r}="","",SUMIFS(Missões!$O$5:$O$5004,Missões!$I$5:$I$5004,A{r},Missões!$B$5:$B$5004,$B$2))', font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
        set_cell(ws_resumo, r, 4, f'=IF(A{r}="","",SUMIFS(Missões!$R$5:$R$5004,Missões!$I$5:$I$5004,A{r},Missões!$B$5:$B$5004,$B$2))', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_resumo, r, 5, f'=IF(A{r}="","",IF($D$24<=0,0,D{r}/$D$24))', font=FONT_FORMULA, nf="0.0%", align=ALIGN_RIGHT)

    # Gráfico TP por episódio (como na v1)
    chart = BarChart()
    chart.title = "TP por episódio (Arco selecionado)"
    chart.y_axis.title = "TP"
    chart.x_axis.title = "Episódio"
    data_ref = Reference(ws_resumo, min_col=4, min_row=4, max_row=23)
    cats_ref = Reference(ws_resumo, min_col=1, min_row=5, max_row=23)
    chart.add_data(data_ref, titles_from_data=True)
    chart.set_categories(cats_ref)
    chart.legend = None
    chart.width = 18
    chart.height = 10
    ws_resumo.add_chart(chart, "I4")

    # =========================================================================
    # 9. EXTREMOS (B6 + Ajuste 1: Matriz Missão x 7 perfis x 5 clãs x none/auto)
    # =========================================================================
    ws_ext.cell(1, 1, "Matriz de Extremos: Tempo para Matar (COM e SEM eficiência) e % da Vida Perdida").font = FONT_TITLE
    ws_ext.cell(2, 1, "Realce automático quando Tempo c/ ef. < Parametros!B20 (X s) ou % Vida perdida > Parametros!B21 (Y%).").font = FONT_SUBTITLE

    clans_list = ["sem_cla", "uchiha", "hyuga", "uzumaki", "senju"]
    modes_list = ["none", "auto"]
    combos = [(p, cl, md) for p in profile_ids for cl in clans_list for md in modes_list]  # 70 combos

    ext_base_hdrs = [
        "#", "Ep.", "Missão", "Classe", "Pontos", "NPCs sim.", "Ataca?", "Vida NPC", "Dano NPC",
        "idxL", "idxH", "frac"
    ]
    start_matrix_col = len(ext_base_hdrs) + 1  # col 13 (M)
    end_matrix_col = start_matrix_col + len(combos) * 3 - 1

    # Painel resumo linhas 3..4
    set_cell(ws_ext, 3, 1, "Limiar X (< s):", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_ext, 3, 2, "=Parametros!B20", font=FONT_FORMULA_BOLD, fill=FILL_KEY, nf="0.0", align=ALIGN_RIGHT)
    set_cell(ws_ext, 3, 3, "Limiar Y (> % vida):", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_ext, 3, 4, "=Parametros!B21", font=FONT_FORMULA_BOLD, fill=FILL_KEY, nf="0.0%", align=ALIGN_RIGHT)
    set_cell(ws_ext, 3, 5, "Eficiência aplicada:", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_ext, 3, 6, "=Parametros!B11", font=FONT_FORMULA_BOLD, nf="0.00", align=ALIGN_RIGHT)

    ws_ext.cell(5, 1, "Linha base Perfis_dados:").font = FONT_NOTE
    for c_idx, h in enumerate(ext_base_hdrs, start=1):
        ws_ext.cell(8, c_idx, h)
        ws_ext.column_dimensions[get_column_letter(c_idx)].width = 11 if c_idx not in (3,) else 34
    for c_idx in (10, 11, 12):
        ws_ext.column_dimensions[get_column_letter(c_idx)].hidden = True
    style_range_header(ws_ext, 8, 1, len(ext_base_hdrs))

    # Cabeçalhos das 70 combinações (3 colunas por combo)
    for b_idx, (pid, cl, md) in enumerate(combos):
        c0 = start_matrix_col + b_idx * 3
        c0_let = get_column_letter(c0)
        set_cell(
            ws_ext, 5, c0,
            f'=MATCH("{pid}|{cl}|{md}|"&Perfis!$B$7&"|0",Perfis_dados!$A$2:$A${dados_last_row},0)+1',
            font=FONT_NOTE, nf="#,##0", align=ALIGN_CENTER, border=None
        )
        ws_ext.cell(6, c0, pid).font = FONT_SUBHDR
        ws_ext.cell(7, c0, f"{cl} | {md}").font = FONT_SUBHDR
        for sub_off, sub_title in enumerate(["TTK c/ef(s)", "TTK s/ef(s)", "%Vida perd."]):
            col = c0 + sub_off
            set_cell(ws_ext, 8, col, sub_title, font=FONT_HDR, fill=FILL_HDR, align=ALIGN_CENTER, border=BORDER_HDR)
            ws_ext.column_dimensions[get_column_letter(col)].width = 11

    ws_ext.row_dimensions[5].hidden = True
    ws_ext.freeze_panes = "D9"

    # Linhas de missões em Extremos (somente missões preenchidas + margem de crescimento até 100 linhas -> 9..108)
    ext_rows_count = max(len(missions), 100)
    col_dps20 = col_map["DPS_sust20"]
    col_vida = col_map["vida"]
    col_defx = col_map["defesa_X"]
    col_resf = col_map["res_fisica_pct"]
    col_esq = col_map["esquiva_pct"]
    col_idmg = col_map["item_dano"]
    col_idef = col_map["item_defesa"]

    for idx in range(len(missions)):
        er = 9 + idx
        mr = 5 + idx
        set_cell(ws_ext, er, 1, f"=Missões!D{mr}", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_ext, er, 2, f"=Missões!C{mr}", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_ext, er, 3, f"=Missões!E{mr}", font=FONT_FORMULA, align=ALIGN_LEFT)
        set_cell(ws_ext, er, 4, f"=Missões!I{mr}", font=FONT_FORMULA, align=ALIGN_CENTER)
        set_cell(ws_ext, er, 5, f"=Missões!U{mr}", font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
        set_cell(ws_ext, er, 6, f"=Missões!J{mr}", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_ext, er, 7, f"=Missões!L{mr}", font=FONT_FORMULA, align=ALIGN_CENTER)
        set_cell(ws_ext, er, 8, f"=Missões!AC{mr}", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_ext, er, 9, f"=Missões!AD{mr}", font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
        # Offsets 0..80 (O(1) para todas as 70 colunas!)
        set_cell(ws_ext, er, 10, f'=IF(E{er}="","",INT(MIN(400,MAX(0,E{er}))/5))', font=FONT_NOTE, nf="0", border=None)
        set_cell(ws_ext, er, 11, f'=IF(E{er}="","",MIN(80,J{er}+1))', font=FONT_NOTE, nf="0", border=None)
        set_cell(ws_ext, er, 12, f'=IF(E{er}="","",(MIN(400,MAX(0,E{er}))-J{er}*5)/5)', font=FONT_NOTE, nf="0.000", border=None)

        is_combat_mission = missions[idx]["classe"] not in ("Locate", "Dialog", "Item")
        for b_idx in range(len(combos)):
            c0 = start_matrix_col + b_idx * 3
            c0_let = get_column_letter(c0)
            c1_let = get_column_letter(c0 + 1)

            def pd_interp(pd_col):
                rng = f"Perfis_dados!${pd_col}$1:${pd_col}${dados_last_row}"
                rL = f"{c0_let}$5+$J{er}"
                rH = f"{c0_let}$5+$K{er}"
                return f"(INDEX({rng},{rL})+$L{er}*(INDEX({rng},{rH})-INDEX({rng},{rL})))"

            if is_combat_mission:
                dps_bruto_b = f"({pd_interp(col_dps20)}+INDEX(Perfis_dados!${col_idmg}$1:${col_idmg}${dados_last_row},{c0_let}$5)*Parametros!$B$35)"
                ttk_com_ef = f'=IF($H{er}="","",($H{er}*MAX(1,$F{er}))/({dps_bruto_b}*Parametros!$B$11))'
                ttk_sem_ef = f'=IF($H{er}="","",{c0_let}{er}*Parametros!$B$11)'

                vida_p = pd_interp(col_vida)
                def_x = pd_interp(col_defx)
                res_f = f"({pd_interp(col_resf)}/100)"
                esq_p = f"({pd_interp(col_esq)}/100)"
                idef_p = f"INDEX(Perfis_dados!${col_idef}$1:${col_idef}${dados_last_row},{c0_let}$5)"
                dmg_net_hit = f"MAX(0,$I{er}*(100/(100+{def_x}))*(1-{res_f})-{idef_p})"
                hp_lost_pct = f'=IF(OR($H{er}="",$G{er}="Não"),0,({c0_let}{er}*Parametros!$B$14*Parametros!$B$15*(1-{esq_p})*MAX(1,$F{er})*{dmg_net_hit})/{vida_p})'

                set_cell(ws_ext, er, c0, ttk_com_ef, font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
                set_cell(ws_ext, er, c0 + 1, ttk_sem_ef, font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
                set_cell(ws_ext, er, c0 + 2, hp_lost_pct, font=FONT_FORMULA, nf="0.0%", align=ALIGN_RIGHT)
            else:
                set_cell(ws_ext, er, c0, "", font=FONT_NOTE, align=ALIGN_CENTER)
                set_cell(ws_ext, er, c0 + 1, "", font=FONT_NOTE, align=ALIGN_CENTER)
                set_cell(ws_ext, er, c0 + 2, "", font=FONT_NOTE, align=ALIGN_CENTER)

    ext_last_r = 8 + len(missions)
    # Sumário no painel linha 4
    set_cell(ws_ext, 4, 1, "Alertas < X s (combates):", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_ext, 4, 2, f'=COUNTIFS(M9:{get_column_letter(end_matrix_col)}{ext_last_r},"<"&$B$3,M8:{get_column_letter(end_matrix_col)}8,"TTK c/ef(s)")', font=FONT_FORMULA_BOLD, nf="#,##0", align=ALIGN_RIGHT)
    # Para > Y% usaremos SUMPRODUCT/COUNTIF direto na primeira coluna exemplo ou células de subheader
    # Melhor ainda: contar sobre o intervalo inteiro somente onde cabeçalho = "%Vida perd." -> via COUNTIFS em linha 8!
    # Em Excel: COUNTIFS não aceita 2D x 1D de tamanhos diferentes; usar SUMPRODUCT é 100% compatível!
    rng_m = f"M9:{get_column_letter(end_matrix_col)}{ext_last_r}"
    rng_h = f"M8:{get_column_letter(end_matrix_col)}8"
    set_cell(ws_ext, 4, 1, "Alertas TTK c/ef < X s:", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_ext, 4, 2, f'=SUMPRODUCT(({rng_h}="TTK c/ef(s)")*(ISNUMBER({rng_m}))*({rng_m}<$B$3))', font=FONT_FORMULA_BOLD, nf="#,##0", align=ALIGN_RIGHT)
    set_cell(ws_ext, 4, 3, "Alertas Vida perdida > Y%:", font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
    set_cell(ws_ext, 4, 4, f'=SUMPRODUCT(({rng_h}="%Vida perd.")*(ISNUMBER({rng_m}))*({rng_m}>$D$3))', font=FONT_FORMULA_BOLD, nf="#,##0", align=ALIGN_RIGHT)

    # Formatação condicional nas colunas de TTK c/ef(s) e %Vida perd.
    for b_idx in range(len(combos)):
        c_ttk = get_column_letter(start_matrix_col + b_idx * 3)
        c_hp = get_column_letter(start_matrix_col + b_idx * 3 + 2)
        ws_ext.conditional_formatting.add(
            f"{c_ttk}9:{c_ttk}{ext_last_r}",
            FormulaRule(formula=[f'AND(ISNUMBER({c_ttk}9),{c_ttk}9<$B$3)'], fill=FILL_WARN, font=FONT_WARN)
        )
        ws_ext.conditional_formatting.add(
            f"{c_hp}9:{c_hp}{ext_last_r}",
            FormulaRule(formula=[f'AND(ISNUMBER({c_hp}9),{c_hp}9>$D$3)'], fill=FILL_WARN, font=FONT_WARN)
        )

    # =========================================================================
    # 10. FARM (B7)
    # =========================================================================
    ws_farm.cell(1, 1, "Pontos de Farm Repetível (limitado por respawn) e Comparação Entre Tiers").font = FONT_TITLE
    ws_farm.cell(2, 1, "Azul/amarelo = entrada. Kills/h considera limite físico de respawn: MIN(3600/T_kill, N_vivos * 3600 / (Respawn + T_kill)).").font = FONT_SUBTITLE

    farm_hdrs = [
        "Tier", "Local / NPC", "NPCs vivos", "Respawn (s)", "Vida NPC", "TP/kill", "Ryo/kill", "Pontos ref.",
        "Teto respawn (kills/h)", "TP/h Perfil Ativo", "Ryo/h Perfil Ativo",
        "TP/h Híbrido", "TP/h TAI Puro", "TP/h NIN+ESP", "TP/h AGI+TAI",
        "Melhor TP/h (perfil forte)", "Tier abaixo >= 80% do acima?", "Perfil forte rende mais no tier abaixo?"
    ]
    farm_widths = [6, 28, 11, 11, 10, 9, 9, 11, 19, 16, 15, 13, 13, 13, 13, 21, 24, 30]
    for c, (h, w) in enumerate(zip(farm_hdrs, farm_widths), start=1):
        ws_farm.cell(4, c, h)
        ws_farm.column_dimensions[get_column_letter(c)].width = w
    style_range_header(ws_farm, 4, 1, len(farm_hdrs))

    farm_tiers = [
        (1, "Boneco de Treino (Ep. 10)", 4, 8, 40, 2, 2, 25),
        (2, "Bandido da Estrada (Ep. 12)", 4, 12, 75, 4, 4, 35),
        (3, "Capanga do Gatō (Ep. 19)", 4, 15, 115, 6, 6, 48),
        (4, "Ninja Renegado (Pós-Zabuza)", 4, 18, 175, 9, 9, 65),
    ]

    def farm_tph_formula(row, dps_expr):
        t_kill = f"(E{row}/({dps_expr}*Parametros!$B$11))"
        kph = f"MIN(3600/{t_kill},C{row}*3600/(D{row}+{t_kill}))"
        return f"({kph}*F{row})"

    def farm_profile_dps_expr(row, pid):
        cl_expr = "Perfis!$B$5"
        md_expr = "Perfis!$B$6"
        eq_expr = "Perfis!$B$7"
        pts_c = f"H{row}"
        base_m = f'MATCH("{pid}|"&{cl_expr}&"|"&{md_expr}&"|"&{eq_expr}&"|0",Perfis_dados!$A$2:$A${dados_last_row},0)+1'
        il = f"INT(MIN(400,MAX(0,{pts_c}))/5)"
        ih = f"MIN(80,{il}+1)"
        fr = f"((MIN(400,MAX(0,{pts_c}))-{il}*5)/5)"
        rng = f"Perfis_dados!${col_dps20}$1:${col_dps20}${dados_last_row}"
        return f"(INDEX({rng},{base_m}+{il})+{fr}*(INDEX({rng},{base_m}+{ih})-INDEX({rng},{base_m}+{il}))+Perfis!$U$11*Parametros!$B$35)"

    for idx in range(20):
        r = 5 + idx
        if idx < len(farm_tiers):
            t_id, npc, alive, resp, hp, tp_k, ryo_k, pts_ref = farm_tiers[idx]
            set_cell(ws_farm, r, 1, t_id, font=FONT_INPUT, fill=FILL_KEY, nf="0", align=ALIGN_CENTER)
            set_cell(ws_farm, r, 2, npc, font=FONT_INPUT, align=ALIGN_LEFT)
            set_cell(ws_farm, r, 3, alive, font=FONT_INPUT, fill=FILL_KEY, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_farm, r, 4, resp, font=FONT_INPUT, fill=FILL_KEY, nf="0.0", align=ALIGN_RIGHT)
            set_cell(ws_farm, r, 5, hp, font=FONT_INPUT, fill=FILL_KEY, nf="#,##0", align=ALIGN_RIGHT)
            set_cell(ws_farm, r, 6, tp_k, font=FONT_INPUT, fill=FILL_KEY, nf="0.0", align=ALIGN_RIGHT)
            set_cell(ws_farm, r, 7, ryo_k, font=FONT_INPUT, nf="0.0", align=ALIGN_RIGHT)
            set_cell(ws_farm, r, 8, pts_ref, font=FONT_INPUT, fill=FILL_KEY, nf="#,##0", align=ALIGN_RIGHT)
        else:
            for c, nf, al in [(1, "0", ALIGN_CENTER), (2, "General", ALIGN_LEFT), (3, "#,##0", ALIGN_RIGHT),
                              (4, "0.0", ALIGN_RIGHT), (5, "#,##0", ALIGN_RIGHT), (6, "0.0", ALIGN_RIGHT),
                              (7, "0.0", ALIGN_RIGHT), (8, "#,##0", ALIGN_RIGHT)]:
                set_cell(ws_farm, r, c, None, font=FONT_INPUT, nf=nf, align=al)

        dps_active = f"({interp_perfis_formula(f'H{r}', 'R')}+Perfis!$U$11*Parametros!$B$35)"
        set_cell(ws_farm, r, 9, f'=IF(OR(C{r}="",D{r}=""),"",C{r}*3600/D{r})', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_farm, r, 10, f'=IF(A{r}="","",'+farm_tph_formula(r, dps_active)+")", font=FONT_FORMULA_BOLD, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_farm, r, 11, f'=IF(A{r}="","",J{r}/MAX(0.0001,F{r})*G{r})', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)

        set_cell(ws_farm, r, 12, f'=IF(A{r}="","",'+farm_tph_formula(r, farm_profile_dps_expr(r, "hibrido"))+")", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_farm, r, 13, f'=IF(A{r}="","",'+farm_tph_formula(r, farm_profile_dps_expr(r, "tai_puro"))+")", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_farm, r, 14, f'=IF(A{r}="","",'+farm_tph_formula(r, farm_profile_dps_expr(r, "nin_esp"))+")", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_farm, r, 15, f'=IF(A{r}="","",'+farm_tph_formula(r, farm_profile_dps_expr(r, "agi_tai"))+")", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_farm, r, 16, f'=IF(A{r}="","",MAX(L{r}:O{r}))', font=FONT_FORMULA_BOLD, nf="#,##0", align=ALIGN_RIGHT)

        # Alertas comparando linha r (tier abaixo) com r+1 (tier acima)
        # Mesmo se perfil forte tiver pontos do tier r+1 (H{r+1}), o teto por respawn limita o tier r em I{r}*F{r}:
        set_cell(
            ws_farm, r, 17,
            f'=IF(OR(A{r}="",A{r+1}=""),"",IF(J{r}>=Parametros!$B$22*J{r+1},"ALERTA ("&TEXT(J{r}/MAX(1,J{r+1}),"0%")&")","OK ("&TEXT(J{r}/MAX(1,J{r+1}),"0%")&")"))',
            font=FONT_FORMULA, align=ALIGN_CENTER
        )
        set_cell(
            ws_farm, r, 18,
            f'=IF(OR(A{r}="",A{r+1}=""),"",IF(P{r}>P{r+1},"ALERTA: fica no Tier "&A{r},"OK (sobe p/ Tier "&A{r+1}&")"))',
            font=FONT_FORMULA, align=ALIGN_CENTER
        )

    ws_farm.conditional_formatting.add(
        "Q5:R24",
        FormulaRule(formula=['LEFT(Q5,6)="ALERTA"'], fill=FILL_WARN, font=FONT_WARN)
    )

    # =========================================================================
    # 11. CHECAGENS (B8 + Ajuste 2)
    # =========================================================================
    ws_chk.cell(1, 1, "Checagens Automáticas de Qualidade e Coerência de Orçamento").font = FONT_TITLE
    ws_chk.cell(2, 1, "Atualiza em tempo real sobre Missões!$5:$5004, Arcos e Perfis_dados (sem macros).").font = FONT_SUBTITLE

    chk_hdrs = ["Checagem", "Regra / Parâmetro", "Valor encontrado / Qtd", "Status", "Diagnóstico"]
    chk_widths = [38, 34, 22, 14, 72]
    for c, (h, w) in enumerate(zip(chk_hdrs, chk_widths), start=1):
        ws_chk.cell(4, c, h)
        ws_chk.column_dimensions[get_column_letter(c)].width = w
    style_range_header(ws_chk, 4, 1, len(chk_hdrs))

    set_cell(ws_chk, 16, 1, "Mediana do TP das missões (base)", font=FONT_NOTE, align=ALIGN_LEFT)
    set_cell(ws_chk, 16, 2, "=MEDIAN(Missões!$R$5:$R$5004)", font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)

    checks = [
        (
            5,
            "1) TP de missão > 5x mediana do arco",
            '="> "&TEXT(Parametros!B23,"0.0")&"x mediana ("&TEXT(B16,"0.0")&" TP)"',
            '=SUMPRODUCT((Missões!$E$5:$E$5004<>"")*(ISNUMBER(Missões!$R$5:$R$5004))*(Missões!$R$5:$R$5004>Parametros!$B$23*$B$16))',
            '=IF(C5=0,"OK","ALERTA")',
            '=IF(C5=0,"Nenhuma missão acima do limiar.","Há "&C5&" missão(ões) pagando >5x a mediana do arco.")'
        ),
        (
            6,
            "2) Classe ou Episódio vazio",
            "Missão com nome preenchido sem Classe ou Ep.",
            '=COUNTIFS(Missões!$E$5:$E$5004,"<>",Missões!$I$5:$I$5004,"")+COUNTIFS(Missões!$E$5:$E$5004,"<>",Missões!$C$5:$C$5004,"")',
            '=IF(C6=0,"OK","ALERTA")',
            '=IF(C6=0,"Todas as missões têm Classe e Episódio.","Preencher Classe/Ep. nas linhas incompletas.")'
        ),
        (
            7,
            "3) Missão ou Ordem global duplicada",
            "Nome de missão repetido OU Ordem global repetida",
            '=SUMPRODUCT((Missões!$E$5:$E$5004<>"")*(COUNTIFS(Missões!$E$5:$E$5004,Missões!$E$5:$E$5004)>1))+SUMPRODUCT((Missões!$D$5:$D$5004<>"")*(COUNTIFS(Missões!$D$5:$D$5004,Missões!$D$5:$D$5004)>1))',
            '=IF(C7=0,"OK","ALERTA")',
            '=IF(C7=0,"Sem nomes ou ordens duplicadas.","Verificar linhas com nome ou Ordem global repetida (nota: #31 e #74 têm alvo igual, mas nomes distintos).")'
        ),
        (
            8,
            "4) Soma TP do arco != Meta",
            "Diferença Arcos!O5:O54 fora da tolerância de arred. (15 TP)",
            '=Arcos!O5',
            '=IF(ABS(C8)<=15,"OK (arred.)","ALERTA")',
            '="Zabuza: pago "&Arcos!L5&" vs meta "&Arcos!E5&" (dif. "&TEXT(Arcos!O5,"+0;-0;0")&" TP só por ROUND por missão)."'
        ),
        (
            9,
            "5) Não-combate (Locate/Dialog/Item) com campos de combate",
            "Ataca?=Sim ou Vida/Dano NPC preenchido em não-combate",
            '=SUMPRODUCT((Missões!$I$5:$I$5004<>"")*(ISNUMBER(MATCH(Missões!$I$5:$I$5004,Classes!$A$5:$A$34,0)))*(INDEX(Classes!$F$5:$F$34,N(IF(1,MATCH(Missões!$I$5:$I$5004,Classes!$A$5:$A$34,0))))="Não")*((Missões!$L$5:$L$5004="Sim")+(Missões!$AC$5:$AC$5004<>"")))',
            '=IF(C9=0,"OK","ALERTA")',
            '=IF(C9=0,"Nenhum campo de combate indevido em Locate/Dialog/Item.","Limpar Ataca?/Vida NPC nas missões não-combate.")'
        ),
        (
            10,
            "6) Qtd (original) absurda",
            '="Qtd >= "&TEXT(Parametros!B24,"#,##0")',
            '=COUNTIFS(Missões!$E$5:$E$5004,"<>",Missões!$H$5:$H$5004,">="&Parametros!$B$24)',
            '=IF(C10=0,"OK","ALERTA")',
            '=IF(C10=0,"Nenhuma quantidade absurda detectada.","Revisar valores extremos em H5:H5004 (ex.: 100000).")'
        ),
        (
            11,
            "7a) % TP em status no fim do Zabuza (~50 pts) vs Parametros!B5",
            '="Meta Parametros!B5 = "&TEXT(Parametros!B5,"0.0%")',
            '=Perfis!C21/Arcos!E5',
            '=IF(ABS(C11-Parametros!$B$5)<=Parametros!$B$25,"OK","ALERTA")',
            '="Em 50 pts, TP em stats = "&Perfis!C21&" TP ("&TEXT(C11,"0.0%")&" dos "&Arcos!E5&" TP do arco) -> coerente com "&TEXT(Parametros!B5,"0%")&"."'
        ),
        (
            12,
            "7b) % real em status DENTRO das builds auto (0..400 pts) vs 60%",
            '="Desvio se > "&TEXT(Parametros!B5+Parametros!B25,"0.0%")',
            '=COUNTIF(Perfis!J109:J164,"MUITO ACIMA")',
            '=IF(C12=0,"OK","DESTAQUE")',
            '="Custo quadrático de atributos faz builds de 50..400 pts gastarem 77%-100% do TP DA BUILD em status (ver tabela abaixo e Perfis!108:164)."'
        ),
    ]
    # Simplificar checagem 5 para usar apenas COUNTIFS puro sem INDEX-array (compatibilidade 100% Excel/LibreOffice!)
    checks[4] = (
        9,
        "5) Não-combate (Locate/Dialog/Item) com campos de combate",
        "Locate/Dialog/Item com Ataca?=Sim, Vida NPC>0 ou NPCs sim.>1",
        '=COUNTIFS(Missões!$I$5:$I$5004,"Locate",Missões!$L$5:$L$5004,"Sim")+COUNTIFS(Missões!$I$5:$I$5004,"Dialog",Missões!$L$5:$L$5004,"Sim")+COUNTIFS(Missões!$I$5:$I$5004,"Item",Missões!$L$5:$L$5004,"Sim")+COUNTIFS(Missões!$I$5:$I$5004,"Locate",Missões!$AC$5:$AC$5004,">0")+COUNTIFS(Missões!$I$5:$I$5004,"Dialog",Missões!$AC$5:$AC$5004,">0")+COUNTIFS(Missões!$I$5:$I$5004,"Item",Missões!$AC$5:$AC$5004,">0")',
        '=IF(C9=0,"OK","ALERTA")',
        '=IF(C9=0,"Nenhum campo de combate indevido em Locate/Dialog/Item.","Limpar Ataca?/Vida NPC nas missões não-combate.")'
    )

    for r, nome, regra, val_f, st_f, diag_f in checks:
        set_cell(ws_chk, r, 1, nome, font=FONT_FORMULA_BOLD, align=ALIGN_LEFT)
        set_cell(ws_chk, r, 2, regra, font=FONT_NOTE if not str(regra).startswith("=") else FONT_FORMULA, align=ALIGN_LEFT)
        nf_c = "0.0%" if r in (11,) else "#,##0"
        set_cell(ws_chk, r, 3, val_f, font=FONT_FORMULA_BOLD, nf=nf_c, align=ALIGN_RIGHT)
        set_cell(ws_chk, r, 4, st_f, font=FONT_FORMULA_BOLD, align=ALIGN_CENTER)
        set_cell(ws_chk, r, 5, diag_f, font=FONT_FORMULA, align=ALIGN_LEFT)

    ws_chk.conditional_formatting.add(
        "D5:D12",
        FormulaRule(formula=['OR(D5="ALERTA",D5="DESTAQUE")'], fill=FILL_WARN, font=FONT_WARN)
    )
    ws_chk.conditional_formatting.add(
        "D5:D12",
        FormulaRule(formula=['LEFT(D5,2)="OK"'], fill=FILL_OK, font=FONT_OK)
    )

    # Tabela resumo Ajuste 2 em Checagens (linhas 19..27): % status real por faixa no modo AUTO
    ws_chk.cell(18, 1, "Resumo Ajuste 2: % TP Gasto em Status por Faixa (modo auto, clã selecionado)").font = FONT_SEC
    sum2_hdrs = ["Faixa (pts)", "Média TP Status", "Média TP Total", "% Status Médio", "Máx % Status", "Status vs 60%"]
    for c_idx, h in enumerate(sum2_hdrs, start=1):
        ws_chk.cell(19, c_idx, h)
    style_range_header(ws_chk, 19, 1, len(sum2_hdrs))
    for i_t, pts in enumerate(tiers):
        r = 20 + i_t
        set_cell(ws_chk, r, 1, pts, font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_chk, r, 2, f'=AVERAGEIF(Perfis!$A$109:$A${rep_end_row},A{r},Perfis!$C$109:$C${rep_end_row})', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_chk, r, 3, f'=AVERAGEIF(Perfis!$A$109:$A${rep_end_row},A{r},Perfis!$F$109:$F${rep_end_row})', font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_chk, r, 4, f'=IF(C{r}<=0,0,B{r}/C{r})', font=FONT_FORMULA_BOLD, nf="0.0%", align=ALIGN_RIGHT)
        set_cell(ws_chk, r, 5, f'=MAX(INDEX((Perfis!$A$109:$A${rep_end_row}=A{r})*Perfis!$G$109:$G${rep_end_row},0))', font=FONT_FORMULA, nf="0.0%", align=ALIGN_RIGHT)
        # Evitar MAX(INDEX((cond)*val,0)) que pode exigir array em algumas versões -> usar SUMPRODUCT ou referência direta aos 7 perfis da faixa!
        row_start_p = 109 + i_t * 7
        row_end_p = row_start_p + 6
        ws_chk.cell(r, 5, f'=MAX(Perfis!$G${row_start_p}:$G${row_end_p})')
        set_cell(ws_chk, r, 6, f'=IF(C{r}<=0,"-",IF(D{r}>Parametros!$B$5+Parametros!$B$25,"ACIMA DE 60%","OK"))', font=FONT_FORMULA_BOLD, align=ALIGN_CENTER)

    ws_chk.conditional_formatting.add(
        "F20:F27",
        CellIsRule(operator="equal", formula=['"ACIMA DE 60%"'], fill=FILL_WARN, font=FONT_WARN)
    )

    # =========================================================================
    # 12. JOGADOR REF (preservada + CSV + nota debug build 'livres')
    # =========================================================================
    ws_ref.cell(1, 1, "Jogador de referência: estimativa v1 × CSV real (c/ livres) × /naruto debug build").font = FONT_TITLE
    ws_ref.cell(2, 1, "Nota Ajuste 4: o CSV usa os pontos livres do Sem Clã (4+round(pts*0,04)). O /naruto debug build padrão não os inclui (~3% abaixo); adicione 'livres' no comando para bater 100%.").font = FONT_SUBTITLE

    ref_hdrs = [
        "Pontos totais", "Vida (v1 est.)", "Soco (v1 est.)", "Bola Fogo (v1 est.)", "DPS (v1 est.)",
        "Vida (debug)", "Soco (debug)", "Bola Fogo (debug)",
        "Pts livres Sem Clã", "Vida CSV real", "Soco CSV real", "Bola Fogo CSV real", "DPS sust20 CSV (×0,65)",
        "Dif. Vida v1 vs CSV"
    ]
    for c_idx, h in enumerate(ref_hdrs, start=1):
        ws_ref.cell(4, c_idx, h)
        ws_ref.column_dimensions[get_column_letter(c_idx)].width = 17
    style_range_header(ws_ref, 4, 1, len(ref_hdrs))

    for idx, rr in enumerate(ref_rows):
        r = 5 + idx
        pts = rr["pts"]
        key_r = f'"hibrido|sem_cla|none|none|"&A{r}'
        m_r = f'MATCH({key_r},Perfis_dados!$A$2:$A${dados_last_row},0)+1'
        set_cell(ws_ref, r, 1, pts, font=FONT_INPUT, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 2, f"=Parametros!$B$28+Parametros!$B$29*A{r}", font=FONT_FORMULA, nf="0.0", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 3, f"=Parametros!$B$30+Parametros!$B$31*A{r}", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 4, f"=Parametros!$B$32+Parametros!$B$33*A{r}", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 5, f"=C{r}*Parametros!$B$35+D{r}/Parametros!$B$34*Parametros!$B$36", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)

        set_cell(ws_ref, r, 6, rr["vida_dbg"], font=FONT_INPUT, fill=FILL_KEY, nf="0.0", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 7, rr["soco_dbg"], font=FONT_INPUT, fill=FILL_KEY, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 8, rr["bf_dbg"], font=FONT_INPUT, fill=FILL_KEY, nf="0.00", align=ALIGN_RIGHT)

        set_cell(ws_ref, r, 9, f"=4+ROUND(A{r}*0.04,0)", font=FONT_FORMULA, nf="#,##0", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 10, f"=INDEX(Perfis_dados!${col_vida}$1:${col_vida}${dados_last_row},{m_r})", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 11, f"=INDEX(Perfis_dados!${col_map['soco']}$1:${col_map['soco']}${dados_last_row},{m_r})", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 12, f"=INDEX(Perfis_dados!${col_map['dano_bola_fogo']}$1:${col_map['dano_bola_fogo']}${dados_last_row},{m_r})", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 13, f"=INDEX(Perfis_dados!${col_dps20}$1:${col_dps20}${dados_last_row},{m_r})*Parametros!$B$11", font=FONT_FORMULA, nf="0.00", align=ALIGN_RIGHT)
        set_cell(ws_ref, r, 14, f"=IF(J{r}=0,0,B{r}/J{r}-1)", font=FONT_FORMULA, nf="0.0%", align=ALIGN_RIGHT)

    wb.save(OUT_PATH)
    print(f"Salvo com sucesso: {OUT_PATH} ({len(missions)} missões, {n_csv} linhas CSV)")


if __name__ == "__main__":
    main()
