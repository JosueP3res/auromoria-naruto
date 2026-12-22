package com.auromoria.naruto.core.passive;

import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.NinjaStat;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class PassiveRegistry {
    public static final String MOLDAGEM_BASICA = "moldagem_basica";
    public static final String CONTROLE_REFINADO = "controle_refinado";
    public static final String CONCENTRACAO_SHINOBI = "concentracao_shinobi";
    public static final String RESERVA_PROFUNDA = "reserva_profunda";
    public static final String PASSO_SILENCIOSO = "passo_silencioso";
    public static final String REFLEXO_ANBU = "reflexo_anbu";
    public static final String CORPO_CALEJADO = "corpo_calejado";
    public static final String REGENERACAO_CELULAR = "regeneracao_celular";
    public static final String FORCA_EXPLOSIVA = "forca_explosiva";
    public static final String SELO_RAPIDO = "selo_rapido";
    public static final String MAESTRIA_ELEMENTAL = "maestria_elemental";
    public static final String FLUXO_CHAKRA_ARMA = "fluxo_chakra_arma";
    public static final String PELE_DE_PEDRA = "pele_de_pedra";
    public static final String VEU_CHAKRA_ELEMENTAL = "veu_chakra_elemental";
    public static final String FOCO_ELEMENTAL = "foco_elemental";
    public static final String RETORNO_CHAKRA = "retorno_chakra";
    public static final String INSTINTO_SOBREVIVENCIA = "instinto_sobrevivencia";
    public static final String CONTRA_GOLPE = "contra_golpe";
    public static final String GOLPE_DECISIVO = "golpe_decisivo";
    public static final String PRESSAO_CONSTANTE = "pressao_constante";
    public static final String MENTE_CALMA = "mente_calma";
    public static final String RESPIRACAO_CONTROLADA = "respiracao_controlada";

    // Passivas exclusivas de Clã (visíveis apenas para membros do respectivo clã)
    public static final String UCHIHA_OLHO_PERSPICAZ = "uchiha_olho_perspicaz";
    public static final String UCHIHA_OLHOS_LEEM = "uchiha_olhos_leem";
    public static final String UCHIHA_CHAKRA_FOGO = "uchiha_chakra_fogo";
    public static final String UCHIHA_AFINIDADE_FOGO_RAIO = "uchiha_afinidade_fogo_raio";
    public static final String UCHIHA_EFICIENCIA_SHARINGAN = "uchiha_eficiencia_sharingan";
    public static final String UCHIHA_SANGUE_DESPERTO = "uchiha_sangue_desperto";
    public static final String HYUGA_FLUXO_TENKETSU = "hyuga_fluxo_tenketsu";
    public static final String HYUGA_PRECISAO_CIRURGICA = "hyuga_precisao_cirurgica";
    public static final String HYUGA_POSTURA_GENTIL = "hyuga_postura_gentil";
    public static final String HYUGA_CHAKRA_REFINADO = "hyuga_chakra_refinado";
    public static final String HYUGA_AVANCO_GENTIL = "hyuga_avanco_gentil";
    public static final String HYUGA_MARCA_TENKETSU = "hyuga_marca_tenketsu";
    public static final String UZUMAKI_LACOS_VITAIS = "uzumaki_lacos_vitais";
    public static final String UZUMAKI_CHAKRA_DENSO = "uzumaki_chakra_denso";
    public static final String UZUMAKI_SELOS_APRIMORADOS = "uzumaki_selos_aprimorados";
    public static final String UZUMAKI_VONTADE_INABALAVEL = "uzumaki_vontade_inabalavel";
    public static final String UZUMAKI_LONGA_JORNADA = "uzumaki_longa_jornada";
    public static final String UZUMAKI_MESTRE_SELOS = "uzumaki_mestre_selos";
    public static final String SENJU_HERANCA_ASHURA = "senju_heranca_ashura";
    public static final String SENJU_FIBRA_MADEIRA = "senju_fibra_madeira";
    public static final String SENJU_SEIVA_VITAL = "senju_seiva_vital";
    public static final String SENJU_RAIZES_PROFUNDAS = "senju_raizes_profundas";
    public static final String SENJU_HARMONIA_NATURAL = "senju_harmonia_natural";
    public static final String SENJU_MENTE_SERENA = "senju_mente_serena";

    private static final Map<String, PassiveNode> NODES = new LinkedHashMap<>();

    static {
        register(
            MOLDAGEM_BASICA,
            "Moldagem Básica de Chakra",
            "Primeiro ensinamento da Academia: unir energia física e espiritual com estabilidade.",
            "+25 Chakra Máximo e +10% Velocidade ao Carregar Chakra",
            "MB",
            5,
            null,
            null,
            reqs(),
            168, 74,
            0xFF5BC0EB
        );

        // Ramo Esquerdo: Espírito, Controle e Resistência
        register(
            CONTROLE_REFINADO,
            "Controle Refinado",
            "Evita desperdício de chakra nos tenketsu e mantém um fluxo constante de recuperação.",
            "+1.2 Chakra/s passivo e -10% Custo de Chakra em Jutsus",
            "CR",
            15,
            MOLDAGEM_BASICA,
            null,
            reqs(NinjaStat.ESPIRITO, 10),
            120, 74,
            0xFF4EA8DE
        );
        register(
            CONCENTRACAO_SHINOBI,
            "Concentração Shinobi",
            "Canalização rápida como no treino de equilíbrio com folha na testa.",
            "+35% Velocidade ao Carregar Chakra",
            "CS",
            30,
            CONTROLE_REFINADO,
            null,
            reqs(NinjaStat.ESPIRITO, 25),
            72, 46,
            0xFF48BFE3
        );
        register(
            RESERVA_PROFUNDA,
            "Reserva Profunda",
            "Expande os caminhos de chakra para comportar grandes quantidades de energia.",
            "+15% Chakra Máximo",
            "RP",
            55,
            CONCENTRACAO_SHINOBI,
            null,
            reqs(NinjaStat.ESPIRITO, 45),
            24, 46,
            0xFF64DFDF
        );
        register(
            RETORNO_CHAKRA,
            "Retorno de Chakra",
            "Em momentos críticos, o fluxo espiritual residual acelera a recuperação interna.",
            "Com chakra abaixo de 25%, regeneração passiva +30%",
            "RT",
            140,
            RESERVA_PROFUNDA,
            null,
            reqs(NinjaStat.ESPIRITO, 50),
            24, 18,
            0xFF90E0EF
        );
        register(
            VEU_CHAKRA_ELEMENTAL,
            "Véu de Chakra Elemental",
            "Camada sutil de chakra que dispersa impactos dos cinco elementos naturais.",
            "+8% Resistência a Katon, Suiton, Fūton, Doton e Raiton",
            "VC",
            100,
            CONTROLE_REFINADO,
            null,
            reqs(NinjaStat.ESPIRITO, 30),
            72, 74,
            0xFF72EFDD
        );
        register(
            MENTE_CALMA,
            "Mente Calma",
            "Disciplina mental e equilíbrio corporal para encurtar penalidades adversas.",
            "-25% duração de efeitos negativos",
            "MC",
            120,
            CONTROLE_REFINADO,
            null,
            reqs(NinjaStat.ESPIRITO, 35, NinjaStat.VITALIDADE, 20),
            72, 102,
            0xFFBDB2FF
        );
        register(
            RESPIRACAO_CONTROLADA,
            "Respiração Controlada",
            "Regula o oxigênio e o gasto contínuo de chakra em terrenos hostis.",
            "Respira debaixo d'água e -30% custo de Caminhar na Água / Escalar Paredes",
            "RC",
            50,
            MOLDAGEM_BASICA,
            null,
            reqs(NinjaStat.ESPIRITO, 20),
            216, 18,
            0xFF56CFE1
        );

        // Ramo Superior: Agilidade e Contra-ataque
        register(
            PASSO_SILENCIOSO,
            "Passo Silencioso",
            "Amortece aterrissagens com chakra nos pés e torna os deslocamentos ágeis.",
            "-35% Dano de Queda e +5% Velocidade de Movimento",
            "PS",
            15,
            MOLDAGEM_BASICA,
            null,
            reqs(NinjaStat.AGILIDADE, 10),
            168, 46,
            0xFF80ED99
        );
        register(
            REFLEXO_ANBU,
            "Reflexos da ANBU",
            "Leitura instintiva de golpes e projéteis, permitindo desvios no último instante.",
            "+4% Chance de Esquiva contra ataques (teto 35%)",
            "RA",
            35,
            PASSO_SILENCIOSO,
            null,
            reqs(NinjaStat.AGILIDADE, 25),
            120, 18,
            0xFF57CC99
        );
        register(
            CONTRA_GOLPE,
            "Contra-golpe",
            "Converte uma esquiva limpa em abertura imediata de ataque.",
            "Depois de esquivar, o próximo golpe melee em 3s causa +15% de dano",
            "CG",
            150,
            REFLEXO_ANBU,
            null,
            reqs(NinjaStat.AGILIDADE, 35, NinjaStat.TAIJUTSU, 20),
            72, 18,
            0xFF38B000
        );

        // Ramo Inferior: Vitalidade e Taijutsu
        register(
            CORPO_CALEJADO,
            "Corpo Calejado",
            "Treinamento físico rigoroso para suportar impactos pesados em batalha.",
            "+5% Vida Máxima e +12 Defesa Corporal (100/(100+X))",
            "CC",
            15,
            MOLDAGEM_BASICA,
            null,
            reqs(NinjaStat.VITALIDADE, 10),
            168, 102,
            0xFFF29F3D
        );
        register(
            PELE_DE_PEDRA,
            "Pele de Pedra",
            "Fibras musculares densas capazes de absorver golpes físicos pesados.",
            "+4% Resistência Física",
            "PP",
            100,
            CORPO_CALEJADO,
            null,
            reqs(NinjaStat.VITALIDADE, 40),
            120, 130,
            0xFF9C8966
        );
        register(
            REGENERACAO_CELULAR,
            "Vigor Shinobi",
            "Recuperação corporal acelerada inspirada na resistência dos grandes clãs.",
            "Regenera +0.2% da Vida Máxima a cada 2s em combate ou exploração",
            "VS",
            55,
            CORPO_CALEJADO,
            null,
            reqs(NinjaStat.VITALIDADE, 35),
            120, 102,
            0xFFE76F51
        );
        register(
            INSTINTO_SOBREVIVENCIA,
            "Instinto de Sobrevivência",
            "Reflexo defensivo extremo quando a vida está por um fio.",
            "Com vida abaixo de 30%: -10% dano recebido por 5s (CD 60s)",
            "IS",
            180,
            REGENERACAO_CELULAR,
            null,
            reqs(NinjaStat.VITALIDADE, 60),
            72, 130,
            0xFFF77F00
        );
        register(
            FORCA_EXPLOSIVA,
            "Impacto do Punho Forte",
            "Libera chakra concentrado nos punhos no exato momento do golpe.",
            "+10% Dano Corpo a Corpo (punhos e armas)",
            "PF",
            30,
            CORPO_CALEJADO,
            null,
            reqs(NinjaStat.TAIJUTSU, 20),
            216, 102,
            0xFFE63946
        );
        register(
            PRESSAO_CONSTANTE,
            "Pressão Constante",
            "Sequência implacável de golpes que acelera o ritmo sobre o mesmo oponente.",
            "Golpes seguidos no mesmo alvo em 3s: +2% por golpe (máx. +10%)",
            "PC",
            160,
            FORCA_EXPLOSIVA,
            null,
            reqs(NinjaStat.TAIJUTSU, 45),
            264, 102,
            0xFFFF4D6D
        );
        register(
            GOLPE_DECISIVO,
            "Golpe Decisivo",
            "Finalização brutal contra inimigos já enfraquecidos em combate.",
            "+10% Dano melee contra alvos com menos de 35% de vida",
            "GD",
            200,
            PRESSAO_CONSTANTE,
            null,
            reqs(NinjaStat.TAIJUTSU, 60),
            312, 102,
            0xFFC9184A
        );

        // Ramo Direito: Ninjutsu e Fluxo
        register(
            SELO_RAPIDO,
            "Selos de Mão Ágeis",
            "Execução limpa e veloz dos selos elementais para ampliar a força dos jutsus.",
            "+12% Poder de Jutsu",
            "SR",
            20,
            MOLDAGEM_BASICA,
            null,
            reqs(NinjaStat.NINJUTSU, 15),
            216, 74,
            0xFFC77DFF
        );
        register(
            MAESTRIA_ELEMENTAL,
            "Maestria Elemental",
            "Domínio refinado da transformação da natureza do chakra.",
            "+18% Poder de Jutsu e -10% Custo de Chakra",
            "ME",
            45,
            SELO_RAPIDO,
            null,
            reqs(NinjaStat.NINJUTSU, 35),
            264, 74,
            0xFF9D4EDD
        );
        register(
            FOCO_ELEMENTAL,
            "Foco Elemental",
            "Amplificação concentrada da natureza elemental em cada técnica ofensiva.",
            "+6% Dano de todos os jutsus elementais (Katon, Suiton, Fūton, Doton, Raiton)",
            "FE",
            120,
            MAESTRIA_ELEMENTAL,
            null,
            reqs(NinjaStat.NINJUTSU, 40),
            312, 74,
            0xFFFF9E00
        );
        register(
            FLUXO_CHAKRA_ARMA,
            "Fluxo de Chakra em Armas",
            "Canaliza chakra na lâmina de kunais e espadas para cortes muito mais letais.",
            "+8% Dano com Armas/Corpo a Corpo e +6% Poder de Jutsu",
            "FA",
            35,
            SELO_RAPIDO,
            null,
            reqs(NinjaStat.TAIJUTSU, 15, NinjaStat.ESPIRITO, 20),
            264, 18,
            0xFFF5D061
        );

        // Passivas Exclusivas de Clã
        register(
            UCHIHA_OLHO_PERSPICAZ,
            "Instinto Uchiha",
            "Percepção aguçada de batalha herdada pela linhagem Uchiha.",
            "+6% Poder de Jutsu e +2% Chance de Esquiva",
            "IU",
            35,
            SELO_RAPIDO,
            ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 16),
            264, 130,
            0xFFE04848
        );
        register(
            UCHIHA_OLHOS_LEEM,
            "Olhos que Leem",
            "Leitura antecipada da trajetória de projéteis e selos inimigos.",
            "+6% Esquiva contra projéteis e jutsus",
            "OL",
            90,
            UCHIHA_OLHO_PERSPICAZ,
            ClanType.UCHIHA,
            reqs(NinjaStat.AGILIDADE, 25, NinjaStat.NINJUTSU, 30),
            216, 130,
            0xFFFF6B6B
        );
        register(
            UCHIHA_CHAKRA_FOGO,
            "Chakra do Fogo",
            "Domínio ancestral do clã sobre a natureza flamejante.",
            "-15% Custo de chakra e +8% Dano de Katon",
            "CF",
            120,
            UCHIHA_OLHO_PERSPICAZ,
            ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 45),
            216, 46,
            0xFFFF7B00
        );
        register(
            UCHIHA_AFINIDADE_FOGO_RAIO,
            "Afinidade de Fogo e Raio",
            "Sintonia avançada com as naturezas Katon e Raiton dos Uchiha.",
            "+10% Dano Raiton e +10% Resistência a Katon e Raiton",
            "FR",
            130,
            UCHIHA_CHAKRA_FOGO,
            ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 50),
            264, 46,
            0xFFFFC300
        );
        register(
            UCHIHA_EFICIENCIA_SHARINGAN,
            "Eficiência Sharingan",
            "Estabiliza os caminhos oculares para reduzir o desgaste contínuo.",
            "-25% Custo de manutenção do Sharingan",
            "ES",
            100,
            UCHIHA_OLHO_PERSPICAZ,
            ClanType.UCHIHA,
            reqs(NinjaStat.ESPIRITO, 40),
            312, 130,
            0xFFC1121F
        );
        register(
            UCHIHA_SANGUE_DESPERTO,
            "Sangue Desperto",
            "Quando encurralado, o chakra Uchiha entra em erupção súbita.",
            "Com vida abaixo de 35%: +12% ninMult por 6s (CD 90s)",
            "SD",
            200,
            SELO_RAPIDO,
            ClanType.UCHIHA,
            reqs(NinjaStat.NINJUTSU, 60, NinjaStat.VITALIDADE, 15),
            168, 130,
            0xFF9E0059
        );
        register(
            HYUGA_FLUXO_TENKETSU,
            "Fluxo dos Tenketsu",
            "Controle cirúrgico dos pontos de chakra típico da família Hyūga.",
            "+10% Dano Corpo a Corpo e -10% Custo de Chakra",
            "FT",
            35,
            CONTROLE_REFINADO,
            ClanType.HYUGA,
            reqs(NinjaStat.ESPIRITO, 14),
            168, 130,
            0xFFB8C7E8
        );
        register(
            HYUGA_PRECISAO_CIRURGICA,
            "Precisão Cirúrgica",
            "Explora aberturas deixadas quando o oponente já queimou boa parte de seu chakra.",
            "+8% Dano melee contra alvos com menos de 40% do chakra",
            "PC",
            130,
            HYUGA_FLUXO_TENKETSU,
            ClanType.HYUGA,
            reqs(NinjaStat.TAIJUTSU, 35),
            216, 130,
            0xFF90E0EF
        );
        register(
            HYUGA_MARCA_TENKETSU,
            "Marca de Tenketsu",
            "O golpe selador desestabiliza os pontos vitais, ampliando impactos físicos seguintes.",
            "Alvos atingidos pela Palma de Selamento recebem +6% dano físico do Hyuga por 5s",
            "MT",
            160,
            HYUGA_PRECISAO_CIRURGICA,
            ClanType.HYUGA,
            reqs(NinjaStat.TAIJUTSU, 45),
            264, 130,
            0xFF48CAE4
        );
        register(
            HYUGA_POSTURA_GENTIL,
            "Postura Gentil",
            "Base de equilíbrio fluido que desvia ataques diretos no limite.",
            "Com Byakugan ativo, +8% esquiva contra golpes melee",
            "PG",
            130,
            HYUGA_FLUXO_TENKETSU,
            ClanType.HYUGA,
            reqs(NinjaStat.AGILIDADE, 25, NinjaStat.TAIJUTSU, 30),
            216, 46,
            0xFFA9DEF9
        );
        register(
            HYUGA_CHAKRA_REFINADO,
            "Chakra Refinado Hyuga",
            "Fluxo purificado e constante pelos 361 tenketsu do clã.",
            "+10% Chakra Máximo e +0.8/s de regeneração passiva",
            "RH",
            110,
            HYUGA_FLUXO_TENKETSU,
            ClanType.HYUGA,
            reqs(NinjaStat.ESPIRITO, 40),
            120, 46,
            0xFFCAF0F8
        );
        register(
            HYUGA_AVANCO_GENTIL,
            "Avanço Gentil",
            "Reação imediata a ataques à distância para encurtar o espaço rapidamente.",
            "Ao receber dano de projétil/jutsu à distância: +20% velocidade por 2s (CD 6s)",
            "AG",
            90,
            HYUGA_FLUXO_TENKETSU,
            ClanType.HYUGA,
            reqs(NinjaStat.AGILIDADE, 20),
            312, 18,
            0xFFE0FBFC
        );
        register(
            UZUMAKI_LACOS_VITAIS,
            "Linhagem Vital Uzumaki",
            "Força vital extraordinária e reservas naturais imensas do Clã Uzumaki.",
            "+20% Chakra Máximo e +7.5% Vida Máxima",
            "LV",
            35,
            CORPO_CALEJADO,
            ClanType.UZUMAKI,
            reqs(NinjaStat.VITALIDADE, 15),
            168, 130,
            0xFFF29F3D
        );
        register(
            UZUMAKI_CHAKRA_DENSO,
            "Chakra Denso",
            "Eleva a densidade espiritual típica da linhagem Uzumaki.",
            "+10% Chakra Máximo e +20% regeneração passiva",
            "CD",
            110,
            UZUMAKI_LACOS_VITAIS,
            ClanType.UZUMAKI,
            reqs(NinjaStat.ESPIRITO, 40, NinjaStat.VITALIDADE, 25),
            120, 46,
            0xFFFFBE0B
        );
        register(
            UZUMAKI_SELOS_APRIMORADOS,
            "Selos Aprimorados",
            "Traçado preciso de Fūinjutsu que prolonga técnicas restritivas.",
            "+20% duração dos seus efeitos de controle",
            "SA",
            130,
            UZUMAKI_LACOS_VITAIS,
            ClanType.UZUMAKI,
            reqs(NinjaStat.ESPIRITO, 45),
            216, 46,
            0xFFFB5607
        );
        register(
            UZUMAKI_MESTRE_SELOS,
            "Mestre dos Selos",
            "Execução fluida dos selos ancestrais de Uzushio.",
            "-15% cooldown das skills de controle",
            "MS",
            140,
            UZUMAKI_SELOS_APRIMORADOS,
            ClanType.UZUMAKI,
            reqs(NinjaStat.ESPIRITO, 50),
            264, 46,
            0xFFFF006E
        );
        register(
            UZUMAKI_VONTADE_INABALAVEL,
            "Vontade Inabalável",
            "Firmeza corporal e determinação incapaz de ceder sob pressão.",
            "-50% repulsão e +4% Resistência Física",
            "VI",
            120,
            UZUMAKI_LACOS_VITAIS,
            ClanType.UZUMAKI,
            reqs(NinjaStat.VITALIDADE, 35),
            216, 130,
            0xFFFF9F1C
        );
        register(
            UZUMAKI_LONGA_JORNADA,
            "Longa Jornada",
            "Resistência crescente em lutas prolongadas, digna do clã Uzumaki.",
            "Após 10s em combate: +1% redução de dano a cada 5s (máx. 6%)",
            "LJ",
            170,
            UZUMAKI_VONTADE_INABALAVEL,
            ClanType.UZUMAKI,
            reqs(NinjaStat.VITALIDADE, 50),
            264, 130,
            0xFFE76F51
        );
        register(
            SENJU_HERANCA_ASHURA,
            "Herança Corporal Senju",
            "Vigor e resistência corporal lendários do Clã Senju.",
            "+4% Vida Máxima e +7.0 Defesa Corporal (100/(100+X))",
            "HS",
            35,
            CORPO_CALEJADO,
            ClanType.SENJU,
            reqs(NinjaStat.VITALIDADE, 15),
            168, 130,
            0xFF52B788
        );
        register(
            SENJU_FIBRA_MADEIRA,
            "Fibra de Madeira",
            "Tecidos corporais enrijecidos pela afinidade natural com o Mokuton.",
            "+6% Resistência Física",
            "FM",
            110,
            SENJU_HERANCA_ASHURA,
            ClanType.SENJU,
            reqs(NinjaStat.VITALIDADE, 35),
            216, 130,
            0xFF40916C
        );
        register(
            SENJU_RAIZES_PROFUNDAS,
            "Raízes Profundas",
            "Firmeza de tronco enraizado que amplia técnicas em área.",
            "-40% repulsão e +15% raio das skills de área (com teto)",
            "RP",
            110,
            SENJU_FIBRA_MADEIRA,
            ClanType.SENJU,
            reqs(NinjaStat.VITALIDADE, 40),
            264, 130,
            0xFF2D6A4F
        );
        register(
            SENJU_SEIVA_VITAL,
            "Seiva Vital",
            "Fluxo regenerativo abundante herdado da força vital Senju.",
            "+12% cura recebida (com teto por cura)",
            "SV",
            100,
            SENJU_HERANCA_ASHURA,
            ClanType.SENJU,
            reqs(NinjaStat.VITALIDADE, 30, NinjaStat.NINJUTSU, 20),
            120, 46,
            0xFF74C69D
        );
        register(
            SENJU_HARMONIA_NATURAL,
            "Harmonia Natural",
            "Em repouso, o corpo Senju absorve energia da natureza ao redor.",
            "Fora de combate por 5s: +0.4% vida/s e +3% chakra/s (com teto)",
            "HN",
            90,
            SENJU_SEIVA_VITAL,
            ClanType.SENJU,
            reqs(NinjaStat.VITALIDADE, 25),
            216, 46,
            0xFF95D5B2
        );
        register(
            SENJU_MENTE_SERENA,
            "Mente Serena",
            "Equilíbrio absoluto da mente que prolonga bênçãos e encurta maldições.",
            "+25% duração efeitos positivos, -20% negativos (teto somado 50%)",
            "MS",
            120,
            SENJU_HARMONIA_NATURAL,
            ClanType.SENJU,
            reqs(NinjaStat.ESPIRITO, 30, NinjaStat.VITALIDADE, 30),
            264, 46,
            0xFFB7E4C7
        );
    }

    private PassiveRegistry() {
    }

    private static void register(
        String id,
        String name,
        String lore,
        String effect,
        String shortTag,
        int tpCost,
        String parentId,
        ClanType requiredClan,
        Map<NinjaStat, Integer> statReqs,
        int uiX,
        int uiY,
        int color
    ) {
        NODES.put(id, new PassiveNode(id, name, lore, effect, shortTag, tpCost, parentId, requiredClan, statReqs, uiX, uiY, color));
    }

    private static Map<NinjaStat, Integer> reqs() {
        return Collections.emptyMap();
    }

    private static Map<NinjaStat, Integer> reqs(NinjaStat stat, int value) {
        Map<NinjaStat, Integer> map = new EnumMap<>(NinjaStat.class);
        map.put(stat, value);
        return map;
    }

    private static Map<NinjaStat, Integer> reqs(NinjaStat s1, int v1, NinjaStat s2, int v2) {
        Map<NinjaStat, Integer> map = new EnumMap<>(NinjaStat.class);
        map.put(s1, v1);
        map.put(s2, v2);
        return map;
    }

    public static PassiveNode get(String id) {
        return NODES.get(id);
    }

    public static Collection<PassiveNode> all() {
        return Collections.unmodifiableCollection(NODES.values());
    }
}
