# Documentação Técnica — Auromoria Naruto (`auromoria_naruto`)

Esta pasta contém a documentação técnica completa do mod **Auromoria Naruto** (`1.16.5`), estruturada especificamente para orientar agentes de IA e administradores responsáveis por **balanceamento, configuração de NPCs, economia de TP, comandos e operação em servidor Arclight**.

> **Princípio desta documentação:** Todo comportamento, fórmula, ID e limitação descrito aqui foi extraído diretamente do código-fonte atual do projeto (versão `0.1.0-1.16.5`). Sistemas não implementados estão explicitamente marcados como tal.

---

## Índice dos Documentos

| Arquivo | Tópicos Cobertos |
| :--- | :--- |
| [01_ARQUITETURA_E_ARQUIVOS.md](./01_ARQUITETURA_E_ARQUIVOS.md) | **1.** Arquitetura geral do mod<br>**2.** Localização e função de todos os arquivos |
| [02_SKILLS_PASSIVES_E_CLAS.md](./02_SKILLS_PASSIVES_E_CLAS.md) | **3.** Funcionamento da Skill Tree, Passive Tree e Clãs (todos os IDs, custos e requisitos) |
| [03_FORMULAS_DANO_DEFESA_E_PROGRESSAO.md](./03_FORMULAS_DANO_DEFESA_E_PROGRESSAO.md) | **4.** Fórmulas exatas de dano, defesa, atributos, chakra, progressão e sistema elemental |
| [04_RECOMPENSAS_ADMIN_E_SERVIDOR.md](./04_RECOMPENSAS_ADMIN_E_SERVIDOR.md) | **5.** Sistema de recompensas, experiência e drops<br>**6.** Dependências, comandos, config e integração com Arclight / Custom NPCs |
| [05_ESTADO_LIMITACOES_TESTES_E_GUIA_BALANCEAMENTO.md](./05_ESTADO_LIMITACOES_TESTES_E_GUIA_BALANCEAMENTO.md) | **7.** Sistemas implementados vs. incompletos<br>**8.** Limitações técnicas e problemas conhecidos<br>**9.** Como testar e validar alterações<br>**10.** Mapa de consulta rápida por tipo de balanceamento |
| [06_SIMULACAO_FASE2.md](./06_SIMULACAO_FASE2.md) | **Simulação Fase 2.5:** Comparação de builds (`50/100/200/400` pts, `% HP Híbrida`, TTK espelho/pior caso), correção de i-frames (`2.5.2`), matrizes PvP simétricas 50/50 + 3 builds/clã (`2.5.4`), ablação Senju (`2.5.5`) e logs de duelo (`2.5.3`) ([`simulacao_builds.csv`](./simulacao_builds.csv), [`simulacao_pvp_clas.csv`](./simulacao_pvp_clas.csv)) |
| [07_PROPOSTA_FASE3A.md](./07_PROPOSTA_FASE3A.md) | **Proposta Etapa 3A:** Comparação dos 3 caminhos de Vida × Dano, sensibilidade de distância/`p` e implementação no core ([`scripts/simulate_phase3a.py`](../scripts/simulate_phase3a.py)) |
| [08_AUDITORIA_3B_PARTE_B.md](./08_AUDITORIA_3B_PARTE_B.md) | **Auditoria 3B — Parte B:** Eficácia de builds (`TAI+VIT`, `NIN/ESP`, `Híbrida`), DPS 20s, papel anti-esquiva da `Flor da Fênix` e comparação com dano vanilla |
| [09_PROPOSTA_FASE3B_CLAS.md](./09_PROPOSTA_FASE3B_CLAS.md) | **Proposta 3B — Clãs (Simulação Controlada):** Avaliação em 3 alavancas (`2000` duelos/par) do escalonamento de clã, kits exclusivos e variantes |
| [10_DIAGNOSTICOS_3B.md](./10_DIAGNOSTICOS_3B.md) | **Diagnósticos 3B:** Ablação do Hyuga em `400 pts`, impacto do `sem_cla_tp_mult` e função objetiva `score` |
| [11_ULTIMA_SIMULACAO_CLAS_3A.md](./11_ULTIMA_SIMULACAO_CLAS_3A.md) | **Simulação Comparativa 3A:** Melhor Resposta em 4 builds para `Sem Clã` (`1,00x` vs `+12` pontos livres) antes da calibração unificada |

---

## Resumo Rápido do Projeto

- **Mod ID:** `auromoria_naruto`
- **Nome de exibição:** `Auromoria Naruto`
- **Versão do Mod:** `0.1.0-1.16.5`
- **Minecraft / Forge alvo:** `1.16.5` / `1.16.5-36.2.39` (compatível com `36.2.42`)
- **Mappings:** Mojang Official (`official`, `1.16.5`)
- **Servidor alvo:** `Arclight 1.16.5` (`1.0.25-7cf92be3`)
- **Mod parceiro obrigatório na proposta do servidor (dependência opcional no `mods.toml`):** `Custom NPCs` (`modId = customnpcs`, `libs/CustomNPCs-1.16.5-naruto.jar`)
- **Arquivo de configuração em runtime:** `config/auromoria_naruto-common.toml`
- **Testes unitários:** JUnit 5 (`5.9.3`, 15 testes) em `src/test/java/com/auromoria/naruto/core/NinjaFormulasTest.java` (`gradle test`)
- **Simulador CLI:** `scripts/simulate_phase3a.py` e `scripts/simulate_phase3b_clans.py` + comando in-game `/naruto debug build` (`BuildSimulator.java`)
