package com.auromoria.naruto.core.skill;

import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.NinjaStat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SkillRegistry {
    public static final String ANDAR_AGUA = "andar_agua";
    public static final String ANDAR_PAREDE = "andar_parede";
    public static final String KAWARIMI = "kawarimi";
    public static final String KATON_BOLA_FOGO = "katon_bola_fogo";
    public static final String KATON_FLOR_FENIX = "katon_flor_fenix";
    public static final String KATON_DRAGAO_FOGO = "katon_dragao_fogo";
    public static final String SUITON_BALA_AGUA = "suiton_bala_agua";
    public static final String SUITON_DRAGAO_AGUA = "suiton_dragao_agua";
    public static final String FUTON_LAMINA_VENTO = "futon_lamina_vento";
    public static final String FUTON_GRANDE_AVANCO = "futon_grande_avanco";
    public static final String DOTON_ARMADURA_PEDRA = "doton_armadura_pedra";
    public static final String DOTON_TREMOR = "doton_tremor";
    public static final String RAITON_DESCARGA_ESTATICA = "raiton_descarga_estatica";
    public static final String RAITON_LANCA_RELAMPAGO = "raiton_lanca_relampago";
    public static final String SHUNSHIN = "shunshin";
    public static final String KAI = "kai";
    public static final String TAIJUTSU_SHURIKEN = "taijutsu_shuriken";
    public static final String TAIJUTSU_FURACAO = "taijutsu_furacao";
    public static final String RASENGAN = "rasengan";
    public static final String UCHIHA_SHARINGAN = "uchiha_sharingan";
    public static final String UCHIHA_SHARINGAN_2 = "uchiha_sharingan_2";
    public static final String UCHIHA_GENJUTSU_ILUSAO = "uchiha_genjutsu_ilusao";
    public static final String UCHIHA_ESPELHO_CHAKRA = "uchiha_espelho_chakra";
    public static final String UCHIHA_CHIDORI = "uchiha_chidori";
    public static final String HYUGA_BYAKUGAN = "hyuga_byakugan";
    public static final String HYUGA_PALMA_SELAMENTO = "hyuga_palma_selamento";
    public static final String HYUGA_64_PALMAS = "hyuga_64_palmas";
    public static final String HYUGA_KAITEN = "hyuga_kaiten";
    public static final String HYUGA_PALMA_VACUO = "hyuga_palma_vacuo";
    public static final String HYUGA_VISAO_TOTAL = "hyuga_visao_total";
    public static final String UZUMAKI_CORRENTES = "uzumaki_correntes";
    public static final String UZUMAKI_SELO_CONTENCAO = "uzumaki_selo_contencao";
    public static final String UZUMAKI_ANCORAGEM = "uzumaki_ancoragem";
    public static final String UZUMAKI_SELO_ABSORCAO = "uzumaki_selo_absorcao";
    public static final String UZUMAKI_RASENGAN_GIGANTE = "uzumaki_rasengan_gigante";
    public static final String UZUMAKI_FOLEGO = "uzumaki_folego";
    public static final String SENJU_VITALIDADE_FLORESTA = "senju_vitalidade_floresta";
    public static final String SENJU_MOKUTON_RAIZES = "senju_mokuton_raizes";
    public static final String SENJU_MOKUTON_ESCUDO = "senju_mokuton_escudo";
    public static final String SENJU_MOKUTON_LANCA = "senju_mokuton_lanca";
    public static final String SENJU_MOKUTON_FLORESTA = "senju_mokuton_floresta";
    public static final String SENJU_MODO_ASHURA = "senju_modo_ashura";

    private static final Map<String, SkillNode> NODES = new LinkedHashMap<>();

    static {
        // Centro: Controle de Chakra & Academia
        register(
            ANDAR_AGUA,
            "Caminhar na Água",
            "Concentra um fluxo contínuo de chakra na sola dos pés para se manter sobre a água.",
            "Permite andar/correr sobre a água (Shift para mergulhar). Custo: 1.2 Chakra/s.",
            "AG",
            SkillNode.Kind.CHAKRA_CONTROL,
            10, 0.0F, 0,
            null, null,
            reqs(NinjaStat.ESPIRITO, 8),
            168, 52,
            0xFF5BC0EB
        );

        register(
            ANDAR_PAREDE,
            "Escalar Paredes",
            "Treinamento clássico de controle fino para fixar os pés em superfícies verticais.",
            "Escale paredes olhando/andando contra blocos sólidos. Custo: 1.5 Chakra/s.",
            "EP",
            SkillNode.Kind.CHAKRA_CONTROL,
            20, 0.0F, 0,
            ANDAR_AGUA, null,
            reqs(NinjaStat.ESPIRITO, 15, NinjaStat.AGILIDADE, 10),
            168, 20,
            0xFF64DFDF
        );

        register(
            KAWARIMI,
            "Jutsu de Substituição",
            "Troca seu corpo de lugar em um piscar de olhos deixando uma nuvem de fumaça.",
            "Teleporte tático + 1.5s de Invisibilidade e Velocidade II.",
            "KW",
            SkillNode.Kind.ACTIVE,
            15, 25.0F, 280,
            ANDAR_AGUA, null,
            reqs(NinjaStat.AGILIDADE, 10, NinjaStat.ESPIRITO, 10),
            120, 20,
            0xFFD4A373
        );

        register(
            SHUNSHIN,
            "Shunshin",
            "Movimento instantâneo de alta velocidade que deixa um rastro no ar.",
            "Avança 8 blocos; próximo golpe melee em 2s causa +15% de dano (CD 10s, CK 22).",
            "SN",
            SkillNode.Kind.ACTIVE,
            130, 22.0F, 200,
            null, null,
            reqs(NinjaStat.AGILIDADE, 30, NinjaStat.ESPIRITO, 20),
            120, 52,
            0xFF9BF6FF
        );

        register(
            KAI,
            "Kai (Liberação)",
            "Interrompe perturbações no fluxo de chakra e dissipa efeitos negativos.",
            "Remove efeitos negativos e concede 2s de imunidade a novos debuffs (CD 28s, CK 28).",
            "KA",
            SkillNode.Kind.ACTIVE,
            150, 28.0F, 560,
            null, null,
            reqs(NinjaStat.ESPIRITO, 40, NinjaStat.NINJUTSU, 20),
            216, 52,
            0xFFFFE066
        );

        // Ramo Esquerdo: Elementos (Fūton, Suiton, Katon)
        register(
            FUTON_LAMINA_VENTO,
            "Fūton: Lâmina de Vento",
            "Condensa chakra de vento em uma lâmina fina que corta o ar em alta velocidade.",
            "Projétil fino 2x mais rápido que Bola de Fogo, área pequena, 5.2x NIN (CD 2.4s, CK 16).",
            "LV",
            SkillNode.Kind.ACTIVE,
            60, 16.0F, 48,
            null, null,
            reqs(NinjaStat.NINJUTSU, 15, NinjaStat.ESPIRITO, 12),
            72, 20,
            0xFFA8F9D8
        );

        register(
            FUTON_GRANDE_AVANCO,
            "Fūton: Grande Avanço",
            "Libera uma violenta rajada frontal de vento que empurra todos os inimigos no cone.",
            "Cone de 5 blocos: 3.0x NIN + empurra 4 blocos (CD 9s, CK 22).",
            "GA",
            SkillNode.Kind.ACTIVE,
            110, 22.0F, 180,
            null, null,
            reqs(NinjaStat.NINJUTSU, 30, NinjaStat.ESPIRITO, 25),
            24, 20,
            0xFF72EFDD
        );

        register(
            SUITON_BALA_AGUA,
            "Suiton: Bala de Água",
            "Dispara água altamente comprimida com impacto pesado e efeito de lentidão.",
            "Projétil de água com knockback, Lentidão II (1.5s) e apaga fogo em você.",
            "BA",
            SkillNode.Kind.ACTIVE,
            25, 16.0F, 48,
            null, null,
            reqs(NinjaStat.NINJUTSU, 10, NinjaStat.ESPIRITO, 10),
            72, 52,
            0xFF3A86FF
        );

        register(
            SUITON_DRAGAO_AGUA,
            "Suiton: Dragão de Água",
            "Manifesta um grande jato aquático em forma de dragão que esmaga o alvo.",
            "Jato grande: 10.5x NIN, Lentidão -25% por 2s (CD 7s, CK 44).",
            "DA",
            SkillNode.Kind.ACTIVE,
            300, 44.0F, 140,
            SUITON_BALA_AGUA, null,
            reqs(NinjaStat.NINJUTSU, 70, NinjaStat.ESPIRITO, 45),
            24, 52,
            0xFF0077B6
        );

        register(
            KATON_BOLA_FOGO,
            "Katon: Bola de Fogo",
            "Técnica clássica do Estilo Fogo que expele uma grande esfera flamejante.",
            "Projétil explosivo sem quebrar blocos. Dano escala com Ninjutsu.",
            "BF",
            SkillNode.Kind.ACTIVE,
            25, 18.0F, 54,
            null, null,
            reqs(NinjaStat.NINJUTSU, 10),
            72, 84,
            0xFFFF6B35
        );

        register(
            KATON_FLOR_FENIX,
            "Katon: Flor da Fênix",
            "Dispara múltiplas bolas de fogo velozes em leque para pressionar alvos ágeis.",
            "Rajada de 5 projéteis rápidos anti-esquiva (1 acerto forte/alvo). Escala com NIN.",
            "FF",
            SkillNode.Kind.ACTIVE,
            45, 24.0F, 68,
            KATON_BOLA_FOGO, null,
            reqs(NinjaStat.NINJUTSU, 28),
            24, 84,
            0xFFE63946
        );

        // Ramo Direito: Raiton, Doton, Taijutsu & Rasengan
        register(
            RASENGAN,
            "Rasengan",
            "Esfera de chakra em rotação extrema criada pelo Quarto Hokage.",
            "Prepara o Rasengan por 6s; próximo golpe soma impacto linear de ESP + NIN.",
            "RS",
            SkillNode.Kind.ACTIVE,
            60, 36.0F, 160,
            ANDAR_PAREDE, null,
            reqs(NinjaStat.NINJUTSU, 28, NinjaStat.ESPIRITO, 25),
            216, 20,
            0xFF4CC9F0
        );

        register(
            RAITON_DESCARGA_ESTATICA,
            "Raiton: Descarga Estática",
            "Dispara um arco elétrico instantâneo que paralisa brevemente os músculos.",
            "Raio instantâneo 7 blocos: 6.8x NIN, -15% velocidade por 1s (CD 3.2s, CK 21).",
            "DE",
            SkillNode.Kind.ACTIVE,
            90, 21.0F, 64,
            null, null,
            reqs(NinjaStat.NINJUTSU, 25, NinjaStat.AGILIDADE, 15),
            264, 20,
            0xFFFFD166
        );

        register(
            RAITON_LANCA_RELAMPAGO,
            "Raiton: Lança de Relâmpago",
            "Condensa relâmpago puro em uma lança de alta penetração.",
            "Projétil perfurante que atravessa múltiplos alvos: 13x NIN (CD 8s, CK 48).",
            "LR",
            SkillNode.Kind.ACTIVE,
            350, 48.0F, 160,
            null, null,
            reqs(NinjaStat.NINJUTSU, 80, NinjaStat.ESPIRITO, 50),
            312, 20,
            0xFFFDF0D5
        );

        register(
            TAIJUTSU_SHURIKEN,
            "Tiro de Shuriken",
            "Arremessa shuriken com precisão cinética guiada por Taijutsu.",
            "Projétil físico (20 blocos): (4.5 + 0.12*TAI) x meleeMult (CD 2.2s, CK 10).",
            "TS",
            SkillNode.Kind.ACTIVE,
            50, 10.0F, 44,
            null, null,
            reqs(NinjaStat.TAIJUTSU, 15, NinjaStat.AGILIDADE, 10),
            264, 52,
            0xFFC8D5B9
        );

        register(
            TAIJUTSU_FURACAO,
            "Furacão da Folha",
            "Chute giratório de alta velocidade que atinge todos os inimigos ao redor.",
            "Golpe em área (3.5 blocos) escalado com Taijutsu + empurrão.",
            "FL",
            SkillNode.Kind.ACTIVE,
            30, 22.0F, 110,
            null, null,
            reqs(NinjaStat.TAIJUTSU, 16, NinjaStat.AGILIDADE, 10),
            312, 52,
            0xFF80ED99
        );

        register(
            DOTON_ARMADURA_PEDRA,
            "Doton: Armadura de Pedra",
            "Envolve o corpo em uma crosta rochosa altamente resistente.",
            "5s: -20% dano recebido, -15% vel., +10% res. Físico (CD 16s, CK 30).",
            "AP",
            SkillNode.Kind.ACTIVE,
            110, 30.0F, 320,
            null, null,
            reqs(NinjaStat.ESPIRITO, 30, NinjaStat.VITALIDADE, 25),
            264, 84,
            0xFF9C8966
        );

        register(
            DOTON_TREMOR,
            "Doton: Tremor",
            "Canaliza chakra de terra no solo para gerar ondas sísmicas ao redor.",
            "Raio 4 blocos (só no chão): 4.0x NIN + lentidão -25% por 2s (CD 7s, CK 26).",
            "TR",
            SkillNode.Kind.ACTIVE,
            110, 26.0F, 140,
            null, null,
            reqs(NinjaStat.NINJUTSU, 35, NinjaStat.ESPIRITO, 30),
            312, 84,
            0xFFB08968
        );

        // Ramo Inferior: Kekkei Genkai & Técnicas de Clã
        register(
            UCHIHA_SHARINGAN,
            "Sharingan (1 Tomoe)",
            "Dōjutsu lendário do Clã Uchiha capaz de prever movimentos e ampliar jutsus.",
            "Modo contínuo ([G] | 1.2 CK/s): 1.12x Ninjutsu, +6% Esquiva, +12% Vel. (não desativa só).",
            "SH",
            SkillNode.Kind.TOGGLE,
            50, 24.0F, 60,
            null, ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 14, NinjaStat.ESPIRITO, 10),
            120, 118,
            0xFFD90429
        );

        register(
            UCHIHA_SHARINGAN_2,
            "Sharingan (2 Tomoe)",
            "Amadurecimento do Sharingan com leitura avançada e maior fluxo de chakra.",
            "Evolução passiva do Sharingan ativo: +8% esquiva vs projéteis/jutsus, +0.10 ninMult, +0.5 CK/s.",
            "S2",
            SkillNode.Kind.CHAKRA_CONTROL,
            250, 0.0F, 0,
            UCHIHA_SHARINGAN, ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 60, NinjaStat.ESPIRITO, 45),
            72, 118,
            0xFFEF233C
        );

        register(
            UCHIHA_GENJUTSU_ILUSAO,
            "Genjutsu: Ilusão Sombria",
            "Captura o campo visual do alvo com o Sharingan e distorce seus sentidos.",
            "Requer Sharingan (até 12 blocos): Cegueira 1.5s + Lentidão 20% por 3s (imune 10s | CD 20s, CK 30).",
            "GI",
            SkillNode.Kind.ACTIVE,
            220, 30.0F, 400,
            UCHIHA_SHARINGAN, ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 50, NinjaStat.ESPIRITO, 40),
            168, 118,
            0xFF9D0208
        );

        register(
            UCHIHA_ESPELHO_CHAKRA,
            "Espelho de Chakra",
            "Reação instantânea com o Sharingan que devolve o impacto do oponente.",
            "Requer Sharingan (2.5s): anula o 1º golpe/projétil e devolve até 20% HP máx. dele (CD 16s, CK 28).",
            "EC",
            SkillNode.Kind.ACTIVE,
            200, 28.0F, 320,
            UCHIHA_SHARINGAN, ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 40, NinjaStat.AGILIDADE, 30),
            120, 84,
            0xFFFF4D6D
        );

        register(
            KATON_DRAGAO_FOGO,
            "Katon: Dragão de Fogo",
            "Expele uma serpente colossal de fogo concentrado sobre os inimigos.",
            "Grande jato de fogo: 11.5x NIN + 2s fogo (CD 5.5s, CK 37).",
            "DF",
            SkillNode.Kind.ACTIVE,
            300, 37.0F, 110,
            KATON_FLOR_FENIX, ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 55, NinjaStat.ESPIRITO, 40),
            24, 118,
            0xFFFF5400
        );

        register(
            UCHIHA_CHIDORI,
            "Raiton: Chidori",
            "Concentra mil pássaros de relâmpago na mão e investe em alta velocidade.",
            "Avança 6 blocos e acerta 12x NIN Raiton (CD 9s, CK 40).",
            "CH",
            SkillNode.Kind.ACTIVE,
            380, 40.0F, 180,
            null, ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 70, NinjaStat.AGILIDADE, 40),
            216, 118,
            0xFF48CAE4
        );

        register(
            UZUMAKI_CORRENTES,
            "Correntes Adamantinas",
            "Técnica de selamento exclusiva do Clã Uzumaki que manifesta correntes de chakra.",
            "Área 8.5 blocos: puxa alvos, dano ESP+NIN, Lentidão III, Fraqueza -22% e -24% NIN (4.5s).",
            "CA",
            SkillNode.Kind.ACTIVE,
            50, 28.0F, 160,
            null, ClanType.UZUMAKI,
            reqs(NinjaStat.VITALIDADE, 12, NinjaStat.ESPIRITO, 10),
            168, 118,
            0xFFF29F3D
        );

        register(
            UZUMAKI_ANCORAGEM,
            "Correntes: Ancoragem",
            "Prende correntes espectrais no alvo para impedir que se afaste da arena.",
            "Sem dano (4s): se afastar >7 blocos puxa 3 blocos de volta (CD 14s, CK 28).",
            "AN",
            SkillNode.Kind.ACTIVE,
            200, 28.0F, 280,
            UZUMAKI_CORRENTES, ClanType.UZUMAKI,
            reqs(NinjaStat.ESPIRITO, 45, NinjaStat.VITALIDADE, 30),
            120, 118,
            0xFFFFBE0B
        );

        register(
            UZUMAKI_SELO_CONTENCAO,
            "Fūinjutsu: Selo de Contenção",
            "Selo rápido que trava técnicas de deslocamento instantâneo do adversário.",
            "Até 8 blocos (4s): bloqueia Kawarimi/Shunshin/Chidori e -15% vel. (imune 10s | CD 16s, CK 30).",
            "SC",
            SkillNode.Kind.ACTIVE,
            180, 30.0F, 320,
            null, ClanType.UZUMAKI,
            reqs(NinjaStat.ESPIRITO, 40, NinjaStat.NINJUTSU, 25),
            216, 118,
            0xFFFB5607
        );

        register(
            UZUMAKI_SELO_ABSORCAO,
            "Selo de Absorção",
            "Contato selador que extrai parte das reservas espirituais do alvo.",
            "Toque (alcance 3): rouba 6% do CK máx. e devolve 50% do roubado (CD 20s, CK 20).",
            "SB",
            SkillNode.Kind.ACTIVE,
            150, 20.0F, 400,
            null, ClanType.UZUMAKI,
            reqs(NinjaStat.ESPIRITO, 35, NinjaStat.VITALIDADE, 30),
            264, 118,
            0xFFFF006E
        );

        register(
            UZUMAKI_RASENGAN_GIGANTE,
            "Rasengan Gigante",
            "Esfera colossal de chakra com impacto avassalador.",
            "Prepara por 6s; próximo golpe soma 1.5x o bônus do Rasengan e empurra 6 blocos (CD 15s, CK 60).",
            "RG",
            SkillNode.Kind.ACTIVE,
            420, 60.0F, 300,
            null, ClanType.UZUMAKI,
            reqs(NinjaStat.NINJUTSU, 60, NinjaStat.ESPIRITO, 70),
            168, 84,
            0xFF3A86FF
        );

        register(
            UZUMAKI_FOLEGO,
            "Fôlego Uzumaki",
            "Vitalidade e reservas inesgotáveis renovando corpo e chakra.",
            "Restaura 12% do CK máx. e 5% da Vida máx. em 4s (CD 45s, CK 0).",
            "FU",
            SkillNode.Kind.ACTIVE,
            200, 0.0F, 900,
            null, ClanType.UZUMAKI,
            reqs(NinjaStat.VITALIDADE, 40, NinjaStat.ESPIRITO, 40),
            216, 84,
            0xFF8AC926
        );

        register(
            SENJU_VITALIDADE_FLORESTA,
            "Vitalidade Senju",
            "Canaliza a força vital da linhagem Senju para recuperar ferimentos em batalha.",
            "Custo 18+2% CK: cura 7.2% (+até 2% NIN) HP + Regen proporcional (5s) e -9% Dano.",
            "VS",
            SkillNode.Kind.ACTIVE,
            50, 18.0F, 300,
            null, ClanType.SENJU,
            reqs(NinjaStat.VITALIDADE, 12, NinjaStat.NINJUTSU, 10),
            168, 118,
            0xFF52B788
        );

        register(
            SENJU_MODO_ASHURA,
            "Modo Ashura (Alternável)",
            "Postura defensiva ancestral que unifica vitalidade e resistência Senju.",
            "Alternável ([V] | 3.0 CK/s): +10% redução dano, +0.5% HP máx/s (c/ teto), -15% vel.",
            "MA",
            SkillNode.Kind.ACTIVE,
            420, 20.0F, 60,
            SENJU_VITALIDADE_FLORESTA, ClanType.SENJU,
            reqs(NinjaStat.VITALIDADE, 70, NinjaStat.NINJUTSU, 50),
            120, 118,
            0xFF2D6A4F
        );

        register(
            SENJU_MOKUTON_RAIZES,
            "Mokuton: Raízes Prisioneiras",
            "Brota raízes rígidas sob os pés do oponente para imobilizá-lo.",
            "Alvo até 8 blocos: imóvel 1.2s e -20% vel. por 2s (imune 8s | CD 16s, CK 32).",
            "MR",
            SkillNode.Kind.ACTIVE,
            220, 32.0F, 320,
            null, ClanType.SENJU,
            reqs(NinjaStat.NINJUTSU, 45, NinjaStat.VITALIDADE, 35),
            216, 118,
            0xFF40916C
        );

        register(
            SENJU_MOKUTON_ESCUDO,
            "Mokuton: Escudo de Madeira",
            "Ergue uma cúpula entrelaçada de madeira viva ao redor do corpo.",
            "Absorve até 15% da vida máx. (teto 45 HP) por 5s (CD 18s, CK 30).",
            "EM",
            SkillNode.Kind.ACTIVE,
            190, 30.0F, 360,
            null, ClanType.SENJU,
            reqs(NinjaStat.VITALIDADE, 40, NinjaStat.NINJUTSU, 25),
            264, 118,
            0xFF74C69D
        );

        register(
            SENJU_MOKUTON_LANCA,
            "Mokuton: Lança de Madeira",
            "Projeta uma estaca de madeira densa capaz de perfurar múltiplos alvos.",
            "Projétil perfurante físico: 7.5x NIN (CD 3.5s, CK 22).",
            "LM",
            SkillNode.Kind.ACTIVE,
            130, 22.0F, 70,
            null, ClanType.SENJU,
            reqs(NinjaStat.NINJUTSU, 30, NinjaStat.VITALIDADE, 25),
            168, 84,
            0xFF95D5B2
        );

        register(
            SENJU_MOKUTON_FLORESTA,
            "Mokuton: Surgimento da Floresta",
            "Desperta energia florestal no solo para desacelerar inimigos e regenerar o usuário.",
            "Raio 5 por 6s (só partículas): inimigos -25% vel., Senju +1% HP/s (c/ teto | CD 24s, CK 50).",
            "SF",
            SkillNode.Kind.ACTIVE,
            360, 50.0F, 480,
            null, ClanType.SENJU,
            reqs(NinjaStat.VITALIDADE, 60, NinjaStat.NINJUTSU, 45),
            216, 84,
            0xFF1B4332
        );

        register(
            HYUGA_BYAKUGAN,
            "Byakugan",
            "Dōjutsu do Clã Hyūga que enxerga os tenketsu e potencializa o Punho Gentil.",
            "Modo contínuo ([G] | 1.0 CK/s): +5% Melee, +0.46% HP alvo interno, dreno CK e Selamento Tenketsu.",
            "BY",
            SkillNode.Kind.TOGGLE,
            50, 16.0F, 60,
            null, ClanType.HYUGA,
            reqs(NinjaStat.TAIJUTSU, 14, NinjaStat.ESPIRITO, 12),
            264, 118,
            0xFFB8C7E8
        );

        register(
            HYUGA_PALMA_SELAMENTO,
            "Palma de Selamento",
            "Golpe preciso que fecha os tenketsu centrais do oponente.",
            "Exige Byakugan: remove 20% CK máx., bloqueia regen 2.5s (imune 10s depois | CD 12s, CK 20).",
            "PS",
            SkillNode.Kind.ACTIVE,
            150, 20.0F, 240,
            HYUGA_BYAKUGAN, ClanType.HYUGA,
            reqs(NinjaStat.TAIJUTSU, 30, NinjaStat.ESPIRITO, 30),
            216, 118,
            0xFF90E0EF
        );

        register(
            HYUGA_64_PALMAS,
            "Hakke Rokujūyon Shō (64 Palmas)",
            "Sequência veloz de palmas do Punho Gentil mantendo base fixa.",
            "Exige Byakugan (fica parado): 4 golpes em 2s (40% melee + 2% dreno CK cada | CD 18s, CK 45).",
            "64",
            SkillNode.Kind.ACTIVE,
            380, 45.0F, 360,
            HYUGA_PALMA_SELAMENTO, ClanType.HYUGA,
            reqs(NinjaStat.TAIJUTSU, 70, NinjaStat.ESPIRITO, 60),
            168, 118,
            0xFF48CAE4
        );

        register(
            HYUGA_KAITEN,
            "Kaiten",
            "Rotação defensiva expelindo chakra por todos os tenketsu do corpo.",
            "0.8s imune + empurra 3 blocos (raio 3). Depois 1.5s sem regen CK e -30% vel. (CD 22s, CK 35).",
            "KT",
            SkillNode.Kind.ACTIVE,
            250, 35.0F, 440,
            null, ClanType.HYUGA,
            reqs(NinjaStat.ESPIRITO, 45, NinjaStat.AGILIDADE, 25),
            216, 84,
            0xFFCAF0F8
        );

        register(
            HYUGA_PALMA_VACUO,
            "Hakke Kūshō (Palma de Vácuo)",
            "Dispara uma onda de vácuo comprimida com a palma da mão.",
            "Físico (alcance 6): (5.0 + 0.15xTAI) x meleeMult, empurra 2 blocos (CD 5s, CK 16).",
            "PV",
            SkillNode.Kind.ACTIVE,
            100, 16.0F, 100,
            null, ClanType.HYUGA,
            reqs(NinjaStat.TAIJUTSU, 25, NinjaStat.ESPIRITO, 25),
            168, 84,
            0xFFA9DEF9
        );

        register(
            HYUGA_VISAO_TOTAL,
            "Byakugan: Visão Total",
            "Amplia o alcance dos olhos brancos para detectar qualquer presença ao redor.",
            "Revela players/NPCs em raio 30 por 8s (inclusive Kawarimi/invisíveis | CD 30s, CK 25).",
            "VT",
            SkillNode.Kind.ACTIVE,
            90, 25.0F, 600,
            HYUGA_BYAKUGAN, ClanType.HYUGA,
            reqs(NinjaStat.ESPIRITO, 35),
            312, 118,
            0xFFE0FBFC
        );
    }

    private SkillRegistry() {
    }

    private static void register(
        String id,
        String name,
        String lore,
        String effect,
        String shortTag,
        SkillNode.Kind kind,
        int tpCost,
        float chakraCost,
        int cooldownTicks,
        String parentId,
        ClanType requiredClan,
        Map<NinjaStat, Integer> statReqs,
        int uiX,
        int uiY,
        int color
    ) {
        NODES.put(id, new SkillNode(
            id, name, lore, effect, shortTag, kind, tpCost, chakraCost, cooldownTicks,
            parentId, requiredClan, statReqs, uiX, uiY, color
        ));
    }

    private static Map<NinjaStat, Integer> reqs(NinjaStat s1, int v1) {
        Map<NinjaStat, Integer> map = new EnumMap<>(NinjaStat.class);
        map.put(s1, v1);
        return map;
    }

    private static Map<NinjaStat, Integer> reqs(NinjaStat s1, int v1, NinjaStat s2, int v2) {
        Map<NinjaStat, Integer> map = new EnumMap<>(NinjaStat.class);
        map.put(s1, v1);
        map.put(s2, v2);
        return map;
    }

    public static SkillNode get(String id) {
        return NODES.get(id);
    }

    public static float getEffectiveChakraCost(SkillNode node, com.auromoria.naruto.core.INinjaData data) {
        float base = getEffectiveChakraCost(node);
        if (node == null || base <= 0.0F) {
            return base;
        }
        if (data != null) {
            if (SENJU_VITALIDADE_FLORESTA.equals(node.getId())) {
                float pct = NarutoConfig.SPEC.isLoaded()
                    ? NarutoConfig.SENJU_VITALITY_COST_PCT_MAX_CHAKRA.get().floatValue()
                    : 0.020F;
                base = com.auromoria.naruto.core.NinjaFormulas.calculateSenjuVitalityCost(base, pct, data.getMaxChakra());
            }
            if (isKatonSkill(node.getId()) && data.hasPassive(com.auromoria.naruto.core.passive.PassiveRegistry.UCHIHA_CHAKRA_FOGO)) {
                float katonRedPct = NarutoConfig.SPEC.isLoaded()
                    ? NarutoConfig.UCHIHA_CHAKRA_FOGO_COST_REDUCTION_PERCENT.get().floatValue()
                    : 15.0F;
                base *= com.auromoria.naruto.core.NinjaFormulas.calculateKatonCostMultiplier(true, katonRedPct);
            }
            base = com.auromoria.naruto.core.NinjaFormulas.calculateScaledJutsuChakraCost(
                base,
                data.getNinjutsuMultiplier(),
                data.getJutsuCostNinScaleK()
            );
        }
        return base;
    }

    public static boolean isKatonSkill(String skillId) {
        return KATON_BOLA_FOGO.equals(skillId)
            || KATON_FLOR_FENIX.equals(skillId)
            || KATON_DRAGAO_FOGO.equals(skillId);
    }

    public static boolean isControlSkill(String skillId) {
        return UZUMAKI_CORRENTES.equals(skillId)
            || UZUMAKI_SELO_CONTENCAO.equals(skillId)
            || UZUMAKI_ANCORAGEM.equals(skillId)
            || UZUMAKI_SELO_ABSORCAO.equals(skillId)
            || SUITON_BALA_AGUA.equals(skillId)
            || SUITON_DRAGAO_AGUA.equals(skillId)
            || DOTON_TREMOR.equals(skillId)
            || RAITON_DESCARGA_ESTATICA.equals(skillId)
            || SENJU_MOKUTON_RAIZES.equals(skillId);
    }

    public static float getEffectiveChakraCost(SkillNode node) {
        if (node == null) {
            return 0.0F;
        }
        if (!NarutoConfig.SPEC.isLoaded()) {
            return node.getChakraCost();
        }
        switch (node.getId()) {
            case KATON_BOLA_FOGO: return NarutoConfig.FIREBALL_CHAKRA_COST.get().floatValue();
            case KATON_FLOR_FENIX: return NarutoConfig.PHOENIX_CHAKRA_COST.get().floatValue();
            case KATON_DRAGAO_FOGO: return NarutoConfig.FIRE_DRAGON_CHAKRA_COST.get().floatValue();
            case UCHIHA_GENJUTSU_ILUSAO: return NarutoConfig.GENJUTSU_ILUSAO_CHAKRA_COST.get().floatValue();
            case UCHIHA_ESPELHO_CHAKRA: return NarutoConfig.CHAKRA_MIRROR_CHAKRA_COST.get().floatValue();
            case UCHIHA_CHIDORI: return NarutoConfig.CHIDORI_CHAKRA_COST.get().floatValue();
            case SUITON_BALA_AGUA: return NarutoConfig.WATER_BALL_CHAKRA_COST.get().floatValue();
            case SUITON_DRAGAO_AGUA: return NarutoConfig.WATER_DRAGON_CHAKRA_COST.get().floatValue();
            case FUTON_LAMINA_VENTO: return NarutoConfig.WIND_BLADE_CHAKRA_COST.get().floatValue();
            case FUTON_GRANDE_AVANCO: return NarutoConfig.GREAT_BREAKTHROUGH_CHAKRA_COST.get().floatValue();
            case DOTON_ARMADURA_PEDRA: return NarutoConfig.STONE_ARMOR_CHAKRA_COST.get().floatValue();
            case DOTON_TREMOR: return NarutoConfig.EARTH_TREMOR_CHAKRA_COST.get().floatValue();
            case RAITON_DESCARGA_ESTATICA: return NarutoConfig.LIGHTNING_DISCHARGE_CHAKRA_COST.get().floatValue();
            case RAITON_LANCA_RELAMPAGO: return NarutoConfig.LIGHTNING_LANCE_CHAKRA_COST.get().floatValue();
            case SHUNSHIN: return NarutoConfig.SHUNSHIN_CHAKRA_COST.get().floatValue();
            case KAI: return NarutoConfig.KAI_CHAKRA_COST.get().floatValue();
            case TAIJUTSU_SHURIKEN: return NarutoConfig.SHURIKEN_CHAKRA_COST.get().floatValue();
            case TAIJUTSU_FURACAO: return NarutoConfig.LEAF_HURRICANE_CHAKRA_COST.get().floatValue();
            case RASENGAN: return NarutoConfig.RASENGAN_CHAKRA_COST.get().floatValue();
            case KAWARIMI: return NarutoConfig.KAWARIMI_CHAKRA_COST.get().floatValue();
            case UCHIHA_SHARINGAN: return NarutoConfig.SHARINGAN_CHAKRA_COST.get().floatValue();
            case HYUGA_BYAKUGAN: return NarutoConfig.BYAKUGAN_CHAKRA_COST.get().floatValue();
            case HYUGA_PALMA_SELAMENTO: return NarutoConfig.SEALING_PALM_CHAKRA_COST.get().floatValue();
            case HYUGA_64_PALMAS: return NarutoConfig.PALMAS_64_CHAKRA_COST.get().floatValue();
            case HYUGA_KAITEN: return NarutoConfig.KAITEN_CHAKRA_COST.get().floatValue();
            case HYUGA_PALMA_VACUO: return NarutoConfig.VACUUM_PALM_CHAKRA_COST.get().floatValue();
            case HYUGA_VISAO_TOTAL: return NarutoConfig.TOTAL_VISION_CHAKRA_COST.get().floatValue();
            case UZUMAKI_CORRENTES: return NarutoConfig.UZUMAKI_CHAINS_CHAKRA_COST.get().floatValue();
            case UZUMAKI_SELO_CONTENCAO: return NarutoConfig.UZUMAKI_SELO_CONTENCAO_CHAKRA_COST.get().floatValue();
            case UZUMAKI_ANCORAGEM: return NarutoConfig.UZUMAKI_ANCORAGEM_CHAKRA_COST.get().floatValue();
            case UZUMAKI_SELO_ABSORCAO: return NarutoConfig.UZUMAKI_SELO_ABSORCAO_CHAKRA_COST.get().floatValue();
            case UZUMAKI_RASENGAN_GIGANTE: return NarutoConfig.UZUMAKI_RASENGAN_GIGANTE_CHAKRA_COST.get().floatValue();
            case UZUMAKI_FOLEGO: return NarutoConfig.UZUMAKI_FOLEGO_CHAKRA_COST.get().floatValue();
            case SENJU_VITALIDADE_FLORESTA: return NarutoConfig.SENJU_VITALITY_CHAKRA_COST.get().floatValue();
            case SENJU_MOKUTON_RAIZES: return NarutoConfig.SENJU_MOKUTON_RAIZES_CHAKRA_COST.get().floatValue();
            case SENJU_MOKUTON_ESCUDO: return NarutoConfig.SENJU_MOKUTON_ESCUDO_CHAKRA_COST.get().floatValue();
            case SENJU_MOKUTON_LANCA: return NarutoConfig.SENJU_MOKUTON_LANCA_CHAKRA_COST.get().floatValue();
            case SENJU_MOKUTON_FLORESTA: return NarutoConfig.SENJU_MOKUTON_FLORESTA_CHAKRA_COST.get().floatValue();
            case SENJU_MODO_ASHURA: return NarutoConfig.SENJU_ASHURA_CHAKRA_COST.get().floatValue();
            default: return node.getChakraCost();
        }
    }

    public static int getEffectiveCooldownTicks(SkillNode node) {
        if (node == null) {
            return 0;
        }
        if (!NarutoConfig.SPEC.isLoaded()) {
            return node.getCooldownTicks();
        }
        double sec;
        switch (node.getId()) {
            case KATON_BOLA_FOGO: sec = NarutoConfig.FIREBALL_COOLDOWN_SEC.get(); break;
            case KATON_FLOR_FENIX: sec = NarutoConfig.PHOENIX_COOLDOWN_SEC.get(); break;
            case KATON_DRAGAO_FOGO: sec = NarutoConfig.FIRE_DRAGON_COOLDOWN_SEC.get(); break;
            case UCHIHA_GENJUTSU_ILUSAO: sec = NarutoConfig.GENJUTSU_ILUSAO_COOLDOWN_SEC.get(); break;
            case UCHIHA_ESPELHO_CHAKRA: sec = NarutoConfig.CHAKRA_MIRROR_COOLDOWN_SEC.get(); break;
            case UCHIHA_CHIDORI: sec = NarutoConfig.CHIDORI_COOLDOWN_SEC.get(); break;
            case SUITON_BALA_AGUA: sec = NarutoConfig.WATER_BALL_COOLDOWN_SEC.get(); break;
            case SUITON_DRAGAO_AGUA: sec = NarutoConfig.WATER_DRAGON_COOLDOWN_SEC.get(); break;
            case FUTON_LAMINA_VENTO: sec = NarutoConfig.WIND_BLADE_COOLDOWN_SEC.get(); break;
            case FUTON_GRANDE_AVANCO: sec = NarutoConfig.GREAT_BREAKTHROUGH_COOLDOWN_SEC.get(); break;
            case DOTON_ARMADURA_PEDRA: sec = NarutoConfig.STONE_ARMOR_COOLDOWN_SEC.get(); break;
            case DOTON_TREMOR: sec = NarutoConfig.EARTH_TREMOR_COOLDOWN_SEC.get(); break;
            case RAITON_DESCARGA_ESTATICA: sec = NarutoConfig.LIGHTNING_DISCHARGE_COOLDOWN_SEC.get(); break;
            case RAITON_LANCA_RELAMPAGO: sec = NarutoConfig.LIGHTNING_LANCE_COOLDOWN_SEC.get(); break;
            case SHUNSHIN: sec = NarutoConfig.SHUNSHIN_COOLDOWN_SEC.get(); break;
            case KAI: sec = NarutoConfig.KAI_COOLDOWN_SEC.get(); break;
            case TAIJUTSU_SHURIKEN: sec = NarutoConfig.SHURIKEN_COOLDOWN_SEC.get(); break;
            case TAIJUTSU_FURACAO: sec = NarutoConfig.LEAF_HURRICANE_COOLDOWN_SEC.get(); break;
            case RASENGAN: sec = NarutoConfig.RASENGAN_COOLDOWN_SEC.get(); break;
            case KAWARIMI: sec = NarutoConfig.KAWARIMI_COOLDOWN_SEC.get(); break;
            case UCHIHA_SHARINGAN: sec = NarutoConfig.SHARINGAN_COOLDOWN_SEC.get(); break;
            case HYUGA_BYAKUGAN: sec = NarutoConfig.BYAKUGAN_COOLDOWN_SEC.get(); break;
            case HYUGA_PALMA_SELAMENTO: sec = NarutoConfig.SEALING_PALM_COOLDOWN_SEC.get(); break;
            case HYUGA_64_PALMAS: sec = NarutoConfig.PALMAS_64_COOLDOWN_SEC.get(); break;
            case HYUGA_KAITEN: sec = NarutoConfig.KAITEN_COOLDOWN_SEC.get(); break;
            case HYUGA_PALMA_VACUO: sec = NarutoConfig.VACUUM_PALM_COOLDOWN_SEC.get(); break;
            case HYUGA_VISAO_TOTAL: sec = NarutoConfig.TOTAL_VISION_COOLDOWN_SEC.get(); break;
            case UZUMAKI_CORRENTES: sec = NarutoConfig.UZUMAKI_CHAINS_COOLDOWN_SEC.get(); break;
            case UZUMAKI_SELO_CONTENCAO: sec = NarutoConfig.UZUMAKI_SELO_CONTENCAO_COOLDOWN_SEC.get(); break;
            case UZUMAKI_ANCORAGEM: sec = NarutoConfig.UZUMAKI_ANCORAGEM_COOLDOWN_SEC.get(); break;
            case UZUMAKI_SELO_ABSORCAO: sec = NarutoConfig.UZUMAKI_SELO_ABSORCAO_COOLDOWN_SEC.get(); break;
            case UZUMAKI_RASENGAN_GIGANTE: sec = NarutoConfig.UZUMAKI_RASENGAN_GIGANTE_COOLDOWN_SEC.get(); break;
            case UZUMAKI_FOLEGO: sec = NarutoConfig.UZUMAKI_FOLEGO_COOLDOWN_SEC.get(); break;
            case SENJU_VITALIDADE_FLORESTA: sec = NarutoConfig.SENJU_VITALITY_COOLDOWN_SEC.get(); break;
            case SENJU_MOKUTON_RAIZES: sec = NarutoConfig.SENJU_MOKUTON_RAIZES_COOLDOWN_SEC.get(); break;
            case SENJU_MOKUTON_ESCUDO: sec = NarutoConfig.SENJU_MOKUTON_ESCUDO_COOLDOWN_SEC.get(); break;
            case SENJU_MOKUTON_LANCA: sec = NarutoConfig.SENJU_MOKUTON_LANCA_COOLDOWN_SEC.get(); break;
            case SENJU_MOKUTON_FLORESTA: sec = NarutoConfig.SENJU_MOKUTON_FLORESTA_COOLDOWN_SEC.get(); break;
            case SENJU_MODO_ASHURA: sec = NarutoConfig.SENJU_ASHURA_COOLDOWN_SEC.get(); break;
            default: return node.getCooldownTicks();
        }
        return Math.max(10, (int) Math.round(sec * 20.0D));
    }

    public static Collection<SkillNode> all() {
        return Collections.unmodifiableCollection(NODES.values());
    }

    public static List<SkillNode> allSelectable() {
        List<SkillNode> list = new ArrayList<>();
        for (SkillNode node : NODES.values()) {
            if (node.isSelectable()) {
                list.add(node);
            }
        }
        return list;
    }
}
