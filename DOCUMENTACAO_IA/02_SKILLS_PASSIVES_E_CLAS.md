# 3. Funcionamento das Skills, Passive Tree e Clãs

---

## 3.1 Sistema de Clãs (`ClanType`)

A escolha do clã é feita uma única vez pelo jogador na tela `ClanSelectionScreen` (acessada via botão `"Escolher Clã"` no menu `K`) e gravada com `hasChosenClan = true`. Admins podem alterar ou liberar nova escolha via `/naruto clan set` ou `/naruto clan reset`.

| ID | Nome de Exibição | Mult. TP / Árvore | Proporção de Bônus Escalonado (`4 + 4% * baseTotal`) | Pool `50 / 100 / 200 / 400` |
| :--- | :--- | :--- | :--- | :--- |
| `sem_cla` | Ninja Comum (Sem Clã) | `1.25x` (+25%) / **`-20% TP` universal** | **Livre** (alocado manualmente pelo jogador no `[K]`) | `6 / 8 / 12 / 20` |
| `uchiha` | Uchiha | `1.00x` | `0% VIT, 15% TAI, 25% AGI, 20% ESP, 40% NIN` | `6 / 8 / 12 / 20` |
| `hyuga` | Hyuga | `1.00x` | `10% VIT, 35% TAI, 15% AGI, 40% ESP, 0% NIN` | `6 / 8 / 12 / 20` |
| `uzumaki` | Uzumaki | `1.00x` | `50% VIT, 10% TAI, 0% AGI, 40% ESP, 0% NIN` | `6 / 8 / 12 / 20` |
| `senju` | Senju | `1.00x` | `35% VIT, 15% TAI, 10% AGI, 15% ESP, 25% NIN` | `6 / 8 / 12 / 20` |

**Observações importantes:**
- O pool de bônus é `clanStatBonusBase + round(totalAllocatedStats * clanStatBonusPercent)` (padrão `4 + 4%`), configurável em `NarutoConfig`.
- Bônus de clã (e os pontos livres do `Sem Clã`) são somados ao valor base em `getEffectiveStat(stat)` e **não** aumentam o custo em TP dos status.
- No `NinjaMenuScreen` (`[K]`), membros `Sem Clã` têm o botão alternador `Modo: TP / Modo: Bônus` para investir seus pontos livres nos atributos desejados.
- `Sem Clã` recebe `-20% TP` em nós universais (`requiredClan == null`); os TP efetivamente pagos ficam gravados em `PaidSkillTp` / `PaidPassiveTp` para reembolso exato 1:1 (zero exploit em resets/trocas de clã).
- Os requisitos de status das árvores (`SkillNode` e `PassiveNode`) verificam `getEffectiveStat(stat)` (base + bônus).

---

## 3.2 Regra de Visibilidade Exclusiva por Clã nas Duas Árvores

Em **ambas** as árvores (`Skill Tree` e `Passive Tree` em `NinjaMenuScreen`):
- Nós com `requiredClan == null` são universais (visíveis e liberáveis por todos).
- Nós com `requiredClan != null` só são desenhados, detectados pelo mouse e selecionáveis para jogadores cujo `data.getClan() == node.getRequiredClan()`.
- Caso um admin mude o clã do jogador após ele já ter comprado técnicas/passivas do clã anterior via `/naruto clan set` ou `/naruto clan reset`:
  - `switchClanAndRefundIncompatible` remove automaticamente de `unlockedPassives` e `unlockedSkills` todo nó cujo `requiredClan != null && requiredClan != novoCla`, **devolvendo o TP** desses nós ao jogador.
  - Desativa imediatamente `sharinganActive` (se sair de Uchiha) e `byakuganActive` (se sair de Hyuga), reaplica atributos e sincroniza com o cliente.
  - Se `selectedSkillId` ficar inválido ou incompatível com o novo clã, a seleção é limpa (`""`).

---

## 3.3 Funcionamento da Passive Tree (`PassiveRegistry`)

### Regras de Desbloqueio (`PassiveNode#canUnlock`)
Um nó passivo só pode ser comprado (`purchasePassive` via `UnlockPassivePacket`) se **todas** as condições forem verdadeiras no servidor:
1. O jogador ainda não possui o nó (`!data.hasPassive(id)`).
2. `data.getTpPoints() >= tpCost`.
3. O nó pai já foi desbloqueado (`parentId == null || data.hasPassive(parentId)`).
4. O clã corresponde (`requiredClan == null || data.getClan() == requiredClan`).
5. Todos os status efetivos mínimos foram atingidos (`data.getEffectiveStat(stat) >= req`).

### Catálogo Completo de Passivas (46 nós: 22 universais + 24 de clã)

| ID | Nome | Pai | Clã | Req. Status | Custo TP | Efeito Real no Código |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `moldagem_basica` | Moldagem Básica de Chakra | — (Raiz) | Todos | Nenhum | `5` (`4` Sem Clã) | `+25` Chakra Máx., `+10%` vel. ao carregar chakra |
| `controle_refinado` | Controle Refinado | `moldagem_basica` | Todos | `ESP >= 10` | `15` (`12`) | `+1.2` Chakra/s passivo, `-10%` custo de chakra |
| `concentracao_shinobi` | Concentração Shinobi | `controle_refinado` | Todos | `ESP >= 25` | `30` (`24`) | `+35%` vel. ao carregar chakra |
| `reserva_profunda` | Reserva Profunda | `concentracao_shinobi` | Todos | `ESP >= 45` | `55` (`44`) | `+15%` Chakra Máximo |
| `retorno_chakra` | Retorno de Chakra | `reserva_profunda` | Todos | `ESP >= 50` | `140` (`112`) | Com chakra `< 25%`, regeneração passiva `+30%` |
| `veu_chakra_elemental` | Véu de Chakra Elemental | `controle_refinado` | Todos | `ESP >= 30` | `100` (`80`) | `+8%` resistência a `Katon`, `Suiton`, `Fūton`, `Doton` e `Raiton` |
| `mente_calma` | Mente Calma | `controle_refinado` | Todos | `ESP >= 35`, `VIT >= 20` | `120` (`96`) | `-25%` duração de efeitos negativos (poções nocivas, fogo, Fraqueza, Supressão, lentidão, Tenketsu) |
| `respiracao_controlada` | Respiração Controlada | `moldagem_basica` | Todos | `ESP >= 20` | `50` (`40`) | Respira debaixo d'água e `-30%` custo de Caminhar na Água / Escalar Paredes |
| `passo_silencioso` | Passo Silencioso | `moldagem_basica` | Todos | `AGI >= 10` | `15` (`12`) | `-35%` dano de queda (`0.65F`), `+5%` vel. movimento |
| `reflexo_anbu` | Reflexos da ANBU | `passo_silencioso` | Todos | `AGI >= 25` | `35` (`28`) | `+4%` chance de esquiva (soma com AGI até teto `35%`) |
| `contra_golpe` | Contra-golpe | `reflexo_anbu` | Todos | `AGI >= 35`, `TAI >= 20` | `150` (`120`) | Após esquivar, próximo golpe melee em `3s` causa `+15%` de dano |
| `corpo_calejado` | Corpo Calejado | `moldagem_basica` | Todos | `VIT >= 10` | `15` (`12`) | `+5%` Vida Máxima, `+12.0` Defesa X (`100/(100+X)`) |
| `pele_de_pedra` | Pele de Pedra | `corpo_calejado` | Todos | `VIT >= 40` | `100` (`80`) | `+4%` resistência `Físico` |
| `regeneracao_celular` | Vigor Shinobi | `corpo_calejado` | Todos | `VIT >= 35` | `55` (`44`) | Regenera `+0.5%` da Vida Máxima a cada `40 ticks` (2s) se `foodLevel >= 6` |
| `instinto_sobrevivencia` | Instinto de Sobrevivência | `regeneracao_celular` | Todos | `VIT >= 60` | `180` (`144`) | Com vida `< 30%`: `-10%` dano recebido por `5s`, `CD 60s` |
| `forca_explosiva` | Impacto do Punho Forte | `corpo_calejado` | Todos | `TAI >= 20` | `30` (`24`) | `+10%` dano corpo a corpo direto |
| `pressao_constante` | Pressão Constante | `forca_explosiva` | Todos | `TAI >= 45` | `160` (`128`) | Golpes seguidos no mesmo alvo em `3s`: `+2%` por golpe, máx. `+10%` |
| `golpe_decisivo` | Golpe Decisivo | `pressao_constante` | Todos | `TAI >= 60` | `200` (`160`) | `+10%` dano melee contra alvos com `< 35%` de vida |
| `selo_rapido` | Selos de Mão Ágeis | `moldagem_basica` | Todos | `NIN >= 15` | `20` (`16`) | `+12%` multiplicador de Ninjutsu |
| `maestria_elemental` | Maestria Elemental | `selo_rapido` | Todos | `NIN >= 35` | `45` (`36`) | `+18%` multiplicador de Ninjutsu, `-10%` custo de chakra |
| `foco_elemental` | Foco Elemental | `maestria_elemental` | Todos | `NIN >= 40` | `120` (`96`) | `+6%` dano de todos os jutsus elementais (5 elementos) |
| `fluxo_chakra_arma` | Fluxo de Chakra em Armas | `selo_rapido` | Todos | `TAI >= 15`, `ESP >= 20` | `35` (`28`) | `+8%` dano corpo a corpo, `+6%` multiplicador de Ninjutsu |
| `uchiha_olho_perspicaz` | Instinto Uchiha | `selo_rapido` | `UCHIHA` | `NIN >= 16` | `35` | `+6%` multiplicador de Ninjutsu, `+2%` chance de esquiva |
| `uchiha_olhos_leem` | Olhos que Leem | `uchiha_olho_perspicaz` | `UCHIHA` | `AGI >= 25`, `NIN >= 30` | `90` | `+6%` esquiva contra projéteis e jutsus |
| `uchiha_chakra_fogo` | Chakra do Fogo | `uchiha_olho_perspicaz` | `UCHIHA` | `NIN >= 45` | `120` | `-15%` custo de chakra e `+8%` dano de `Katon` |
| `uchiha_afinidade_fogo_raio` | Afinidade de Fogo e Raio | `uchiha_chakra_fogo` | `UCHIHA` | `NIN >= 50` | `130` | `+10%` dano `Raiton`, `+10%` resistência a `Katon` e `Raiton` |
| `uchiha_eficiencia_sharingan` | Eficiência Sharingan | `uchiha_olho_perspicaz` | `UCHIHA` | `ESP >= 40` | `100` | `-25%` custo de manutenção do Sharingan |
| `uchiha_sangue_desperto` | Sangue Desperto | `selo_rapido` | `UCHIHA` | `NIN >= 60`, `VIT >= 15` | `200` | Com vida `< 35%`: `+12% ninMult` por `6s` (`CD 90s`) |
| `hyuga_fluxo_tenketsu` | Fluxo dos Tenketsu | `controle_refinado` | `HYUGA` | `ESP >= 14` | `35` | `+10%` dano corpo a corpo, `-10%` custo de chakra |
| `hyuga_precisao_cirurgica` | Precisão Cirúrgica | `hyuga_fluxo_tenketsu` | `HYUGA` | `TAI >= 35` | `130` | `+8%` dano melee contra alvos com `< 40%` do chakra |
| `hyuga_marca_tenketsu` | Marca de Tenketsu | `hyuga_precisao_cirurgica` | `HYUGA` | `TAI >= 45` | `160` | Alvos atingidos por Palma de Selamento recebem `+6%` dano físico do Hyuga por `5s` |
| `hyuga_postura_gentil` | Postura Gentil | `hyuga_fluxo_tenketsu` | `HYUGA` | `AGI >= 25`, `TAI >= 30` | `130` | Com Byakugan ativo, `+8%` esquiva contra melee |
| `hyuga_chakra_refinado` | Chakra Refinado Hyuga | `hyuga_fluxo_tenketsu` | `HYUGA` | `ESP >= 40` | `110` | `+10%` chakra máximo e `+0.8/s` de regeneração passiva |
| `hyuga_avanco_gentil` | Avanço Gentil | `hyuga_fluxo_tenketsu` | `HYUGA` | `AGI >= 20` | `90` | Ao sofrer dano de projétil/jutsu à distância: `+20%` velocidade por `2s` (`CD 6s`) |
| `uzumaki_lacos_vitais` | Linhagem Vital Uzumaki | `corpo_calejado` | `UZUMAKI` | `VIT >= 15` | `35` | `+20%` Chakra Máximo, `+7.5%` Vida Máxima |
| `uzumaki_chakra_denso` | Chakra Denso | `uzumaki_lacos_vitais` | `UZUMAKI` | `ESP >= 40`, `VIT >= 25` | `110` | `+10%` Chakra Máximo, `+20%` regeneração passiva de chakra |
| `uzumaki_selos_aprimorados` | Selos Aprimorados | `uzumaki_chakra_denso` | `UZUMAKI` | `ESP >= 45` | `130` | `+20%` duração dos seus efeitos de controle |
| `uzumaki_mestre_selos` | Mestre dos Selos | `uzumaki_selos_aprimorados` | `UZUMAKI` | `ESP >= 50` | `140` | `-15%` cooldown nas skills de controle |
| `uzumaki_vontade_inabalavel` | Vontade Inabalável | `uzumaki_lacos_vitais` | `UZUMAKI` | `VIT >= 35` | `120` | `-50%` repulsão recebida, `+4%` resistência `Físico` |
| `uzumaki_longa_jornada` | Longa Jornada | `uzumaki_vontade_inabalavel` | `UZUMAKI` | `VIT >= 50` | `170` | Após `10s` em combate, `+1%` redução de dano a cada `5s`, máx. `6%` |
| `senju_heranca_ashura` | Herança Corporal Senju | `corpo_calejado` | `SENJU` | `VIT >= 15` | `35` | `+4%` Vida Máxima, `+7.0` Defesa X (`100/(100+X)`) |
| `senju_fibra_madeira` | Fibra de Madeira | `senju_heranca_ashura` | `SENJU` | `VIT >= 35` | `110` | `+6%` resistência `Físico` |
| `senju_raizes_profundas` | Raízes Profundas | `senju_fibra_madeira` | `SENJU` | `VIT >= 40` | `110` | `-40%` repulsão recebida, `+15%` raio das skills de área (teto `+1.5m`) |
| `senju_seiva_vital` | Seiva Vital | `senju_heranca_ashura` | `SENJU` | `VIT >= 30`, `NIN >= 20` | `100` | `+20%` cura recebida (teto `+8.0 HP` por cura) |
| `senju_harmonia_natural` | Harmonia Natural | `senju_seiva_vital` | `SENJU` | `VIT >= 25` | `90` | Fora de combate por `5s`: `+1%` vida/s (teto `5 HP/s`) e `+3%` chakra/s (teto `25 CK/s`) |
| `senju_mente_serena` | Mente Serena | `senju_harmonia_natural` | `SENJU` | `ESP >= 30`, `VIT >= 30` | `120` | `+25%` duração positivos, `-20%` negativos (teto somado com `Mente Calma`: `50%`) |

---

## 3.4 Funcionamento da Skill Tree (`SkillRegistry` e `SkillExecutor`)

### Tipos de Skill (`SkillNode.Kind`)
1. `CHAKRA_CONTROL`: Ativadas automaticamente pelas condições físicas do jogador enquanto houver chakra `>= 1.0F`; não são equipáveis na barra de jutsu selecionado.
2. `ACTIVE`: Selecionáveis por clique na Skill Tree ou teclas `R` (próximo) / `Z` ou `Shift+R` (anterior). Disparadas com `V`.
3. `TOGGLE`: Dōjutsus (`Sharingan` e `Byakugan`) ativáveis/desativáveis apenas manualmente pela tecla `G` (consomem chakra inicial na ativação + drenam chakra a cada 10 ticks enquanto houver reserva, e **nunca desativam automaticamente**).

### Controles no Cliente
- `K`: Abre/fecha `NinjaMenuScreen`.
- `C`: Segura para carregar chakra.
- `R`: Seleciona próximo jutsu (`Shift + R` volta ao anterior).
- `Z`: Seleciona jutsu anterior.
- `V`: Executa o jutsu selecionado.
- `G`: Ativa/Desativa o Dōjutsu do clã (`Sharingan` / `Byakugan`).

### Catálogo Completo de Skills (42 nós: 18 universais + 24 de clã)

| ID | Nome | Tipo | Pai | Clã | Req. Status | Custo TP | Chakra Base | Cooldown |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `andar_agua` | Caminhar na Água | `CHAKRA_CONTROL` | — (Raiz) | Todos | `ESP >= 8` | `10` (`8`) | `0.6` / 10 ticks (`1.2/s`) | `0s` |
| `andar_parede` | Escalar Paredes | `CHAKRA_CONTROL` | `andar_agua` | Todos | `ESP >= 15`, `AGI >= 10` | `20` (`16`) | `0.75` / 10 ticks (`1.5/s`) | `0s` |
| `kawarimi` | Jutsu de Substituição | `ACTIVE` | `andar_agua` | Todos | `AGI >= 10`, `ESP >= 10` | `15` (`12`) | `25` | `280 ticks` (`14s`) |
| `shunshin` | Shunshin | `ACTIVE` | — (Raiz) | Todos | `AGI >= 30`, `ESP >= 20` | `130` (`104`) | `22` | `200 ticks` (`10s`) |
| `kai` | Kai (Liberação) | `ACTIVE` | — (Raiz) | Todos | `ESP >= 40`, `NIN >= 20` | `150` (`120`) | `28` | `560 ticks` (`28s`) |
| `futon_lamina_vento` | Fūton: Lâmina de Vento | `ACTIVE` | — (Raiz) | Todos | `NIN >= 15`, `ESP >= 12` | `60` (`48`) | `16` | `48 ticks` (`2.4s`) |
| `futon_grande_avanco` | Fūton: Grande Avanço | `ACTIVE` | — (Raiz) | Todos | `NIN >= 30`, `ESP >= 25` | `110` (`88`) | `22` | `180 ticks` (`9s`) |
| `doton_armadura_pedra` | Doton: Armadura de Pedra | `ACTIVE` | — (Raiz) | Todos | `ESP >= 30`, `VIT >= 25` | `110` (`88`) | `30` | `320 ticks` (`16s`) |
| `doton_tremor` | Doton: Tremor | `ACTIVE` | — (Raiz) | Todos | `NIN >= 35`, `ESP >= 30` | `110` (`88`) | `26` | `140 ticks` (`7s`) |
| `raiton_descarga_estatica` | Raiton: Descarga Estática | `ACTIVE` | — (Raiz) | Todos | `NIN >= 25`, `AGI >= 15` | `90` (`72`) | `21` | `64 ticks` (`3.2s`) |
| `raiton_lanca_relampago` | Raiton: Lança de Relâmpago | `ACTIVE` | — (Raiz) | Todos | `NIN >= 80`, `ESP >= 50` | `350` (`280`) | `48` | `160 ticks` (`8s`) |
| `katon_bola_fogo` | Katon: Bola de Fogo | `ACTIVE` | — (Raiz) | Todos | `NIN >= 10` | `25` (`20`) | `18` | `54 ticks` (`2.7s`) |
| `katon_flor_fenix` | Katon: Flor da Fênix | `ACTIVE` | `katon_bola_fogo` | Todos | `NIN >= 28` | `45` (`36`) | `24` | `68 ticks` (`3.4s`) |
| `suiton_bala_agua` | Suiton: Bala de Água | `ACTIVE` | — (Raiz) | Todos | `NIN >= 10`, `ESP >= 10` | `25` (`20`) | `16` | `48 ticks` (`2.4s`) |
| `suiton_dragao_agua` | Suiton: Dragão de Água | `ACTIVE` | `suiton_bala_agua` | Todos | `NIN >= 70`, `ESP >= 45` | `300` (`240`) | `44` | `140 ticks` (`7s`) |
| `taijutsu_shuriken` | Tiro de Shuriken | `ACTIVE` | — (Raiz) | Todos | `TAI >= 15`, `AGI >= 10` | `50` (`40`) | `10` | `44 ticks` (`2.2s`) |
| `taijutsu_furacao` | Furacão da Folha | `ACTIVE` | — (Raiz) | Todos | `TAI >= 16`, `AGI >= 10` | `30` (`24`) | `22` | `110 ticks` (`5.5s`) |
| `rasengan` | Rasengan | `ACTIVE` | `andar_parede` | Todos | `NIN >= 28`, `ESP >= 25` | `60` (`48`) | `36` | `160 ticks` (`8s`) |
| `uchiha_sharingan` | Sharingan (1 Tomoe) | `TOGGLE` | — (Raiz) | `UCHIHA` | `NIN >= 14`, `ESP >= 10` | `50` | `24` ativ. + `1.2/s` (contínuo via `[G]`) | `60 ticks` (`3s`) |
| `uchiha_sharingan_2` | Sharingan (2 Tomoe) | `CHAKRA_CONTROL` | `uchiha_sharingan` | `UCHIHA` | `NIN >= 60`, `ESP >= 45` | `250` | `+0.5/s` manutenção (Sharingans) | Passiva c/ Sharingan |
| `uchiha_genjutsu_ilusao` | Genjutsu: Ilusão Sombria | `ACTIVE` | `uchiha_sharingan` | `UCHIHA` | `NIN >= 50`, `ESP >= 40` | `220` | `30` (exige Sharingan, alvo <= 12m) | `400 ticks` (`20s`) |
| `uchiha_espelho_chakra` | Espelho de Chakra | `ACTIVE` | `uchiha_sharingan` | `UCHIHA` | `NIN >= 40`, `AGI >= 30` | `200` | `28` (exige Sharingan, 2.5s) | `320 ticks` (`16s`) |
| `katon_dragao_fogo` | Katon: Dragão de Fogo | `ACTIVE` | `katon_flor_fenix` | `UCHIHA` | `NIN >= 55`, `ESP >= 40` | `300` | `37` | `110 ticks` (`5.5s`) |
| `uchiha_chidori` | Raiton: Chidori | `ACTIVE` | — (Raiz) | `UCHIHA` | `NIN >= 70`, `AGI >= 40` | `380` | `40` | `180 ticks` (`9s`) |
| `hyuga_byakugan` | Byakugan | `TOGGLE` | — (Raiz) | `HYUGA` | `TAI >= 14`, `ESP >= 12` | `50` | `16` ativ. + `1.0/s` | `60 ticks` (`3s`) |
| `hyuga_palma_selamento` | Palma de Selamento | `ACTIVE` | `hyuga_byakugan` | `HYUGA` | `TAI >= 30`, `ESP >= 30` | `150` | `20` (exige Byakugan) | `240 ticks` (`12s`) |
| `hyuga_64_palmas` | Hakke Rokujūyon Shō (64 Palmas) | `ACTIVE` | `hyuga_palma_selamento` | `HYUGA` | `TAI >= 70`, `ESP >= 60` | `380` | `45` (exige Byakugan) | `360 ticks` (`18s`) |
| `hyuga_kaiten` | Kaiten | `ACTIVE` | — (Raiz) | `HYUGA` | `ESP >= 45`, `AGI >= 25` | `250` | `35` | `440 ticks` (`22s`) |
| `hyuga_palma_vacuo` | Hakke Kūshō (Palma de Vácuo) | `ACTIVE` | — (Raiz) | `HYUGA` | `TAI >= 25`, `ESP >= 25` | `100` | `16` | `100 ticks` (`5s`) |
| `hyuga_visao_total` | Byakugan: Visão Total | `ACTIVE` | `hyuga_byakugan` | `HYUGA` | `ESP >= 35` | `90` | `25` | `600 ticks` (`30s`) |
| `uzumaki_correntes` | Correntes Adamantinas | `ACTIVE` | — (Raiz) | `UZUMAKI` | `VIT >= 12`, `ESP >= 10` | `50` | `28` | `160 ticks` (`8s`) |
| `uzumaki_ancoragem` | Correntes: Ancoragem | `ACTIVE` | `uzumaki_correntes` | `UZUMAKI` | `ESP >= 45`, `VIT >= 30` | `200` | `28` | `280 ticks` (`14s`) |
| `uzumaki_selo_contencao` | Fūinjutsu: Selo de Contenção | `ACTIVE` | — (Raiz) | `UZUMAKI` | `ESP >= 40`, `NIN >= 25` | `180` | `30` | `320 ticks` (`16s`) |
| `uzumaki_selo_absorcao` | Selo de Absorção | `ACTIVE` | — (Raiz) | `UZUMAKI` | `ESP >= 35`, `VIT >= 30` | `150` | `20` | `400 ticks` (`20s`) |
| `uzumaki_rasengan_gigante` | Rasengan Gigante | `ACTIVE` | — (Raiz) | `UZUMAKI` | `NIN >= 60`, `ESP >= 70` | `420` | `60` | `300 ticks` (`15s`) |
| `uzumaki_folego` | Fôlego Uzumaki | `ACTIVE` | — (Raiz) | `UZUMAKI` | `VIT >= 40`, `ESP >= 40` | `200` | `0` | `900 ticks` (`45s`) |
| `senju_vitalidade_floresta` | Vitalidade Senju | `ACTIVE` | — (Raiz) | `SENJU` | `VIT >= 12`, `NIN >= 10` | `50` | `18 + 2.0%` CK Máx. | `300 ticks` (`15s`) |
| `senju_modo_ashura` | Modo Ashura (Alternável) | `ACTIVE` | `senju_vitalidade_floresta` | `SENJU` | `VIT >= 70`, `NIN >= 50` | `420` | `20` ativ. + `3.0/s` | `60 ticks` (`3s`) |
| `senju_mokuton_raizes` | Mokuton: Raízes Prisioneiras | `ACTIVE` | — (Raiz) | `SENJU` | `NIN >= 45`, `VIT >= 35` | `220` | `32` | `320 ticks` (`16s`) |
| `senju_mokuton_escudo` | Mokuton: Escudo de Madeira | `ACTIVE` | — (Raiz) | `SENJU` | `VIT >= 40`, `NIN >= 25` | `190` | `30` | `360 ticks` (`18s`) |
| `senju_mokuton_lanca` | Mokuton: Lança de Madeira | `ACTIVE` | — (Raiz) | `SENJU` | `NIN >= 30`, `VIT >= 25` | `130` | `22` | `70 ticks` (`3.5s`) |
| `senju_mokuton_floresta` | Mokuton: Surgimento da Floresta | `ACTIVE` | — (Raiz) | `SENJU` | `VIT >= 60`, `NIN >= 45` | `360` | `50` | `480 ticks` (`24s`) |

> **Nota sobre custo efetivo de Chakra:** Todo consumo feito via `data.consumeChakra(baseCost)` (skills ativas, ativação/manutenção de modos e controle de chakra) é multiplicado por `getChakraCostMultiplier()` (reduzível até `-30%` com passivas atuais, cap mínimo `0.40x`).
