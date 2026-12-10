# inPel Hub: DESIGN.md

App aberto do inPel para o cidadão de Pelotas: **agenda de eventos abertos (B)**, **convites (G)** e **resultados devolvidos (D)**, mais ideias da cidade e um lado para organizações. Origem e decisão: `Relatorio_inPel_DKT.pdf` e `Tomada_de_Decisao_em_Design_inPel_Hub.pdf`.

Fonte de verdade visual: `inPel-Hub-conta.figcraft` (page "App inPel Hub", 390x844) e `inPel-Hub-telas/*.png`. Implementação: `inPel-Hub-android` (Kotlin, Compose sem Material). Specs por tela: `inPel-Hub-android/design/screens/*.txt`. Navegação do protótipo: `design/interactions.txt`.

## Público e tom

- Cidadão comum fora do meio da inovação, e quem já está dentro e quer chamar gente (critérios 1, 4, 5 do relatório).
- Texto curto, português do Brasil, frases diretas, sem jargão. Entrada gratuita, só com WhatsApp.
- Acessibilidade é pedido real do formulário (Três Vendas): alvos de toque de 44 a 56dp, contraste AA, opção de tamanho do texto.

## Tokens (extraídos de `ui/theme/Theme.kt` e das variáveis do figcraft)

### Cor

| Token | Hex | Uso |
|---|---|---|
| fundo | `#F7F7FB` | fundo de toda tela |
| superficie | `#FFFFFF` | cartões, campos |
| texto | `#111111` | texto principal |
| suave | `#4A4A57` | texto secundário |
| placeholder | `#6B6B78` | placeholder de campo |
| primaria | `#0000FE` | ação principal, links, foco |
| primaria-suave | `#E8E8FF` | avatar, selo de data, avisos |
| sobre-primaria | `#FFFFFF` | texto sobre primária |
| verde / suave / escuro | `#16B900` / `#E4F7DF` / `#0F5A00` | "Você vai", sucesso |
| rosa / suave | `#FF0188` / `#FFE3F1` | curtidas, oficina |
| laranja / suave | `#FEA000` / `#FFF0D4` | encontro, aba ativa |
| amarelo / suave | `#FED919` / `#FFF7CC` | em análise |
| borda-cartao | `#E6E6EE` | borda 1dp de cartão |
| borda-controle | `#70707F` | borda de chip, campo, toggle desligado |
| erro | `#B3261E` | erro de campo (hoje literal em `OrgFormParts.kt`) |
| tinta de aviso | `#8A4B00` | texto sobre amarelo/laranja suave |

### Tipografia

Poppins Bold (títulos, números) e Inter variável (corpo). Tamanho/linha em sp.

| Papel | Estilo |
|---|---|
| Título de tela | Poppins 28/32, tracking -1% |
| Título de onboarding | Poppins 32/38 (36/40 na boas-vindas) |
| Título de cartão | Poppins 20/26 |
| Seção | Poppins 16/24 ou 24/30 |
| Número em destaque | Poppins 26/30, 28/32 |
| Corpo | Inter Regular 16/24 |
| Corpo secundário | Inter Regular 14/20 |
| Botão e chip | Inter SemiBold 16/24 e 15/20 |
| Legenda | Inter SemiBold 13/16; selo de data com tracking +4% |

### Forma, espaço, sombra, movimento

- Raio: botão e campo 12; cartão 20; chip 22; selo de tipo 14; selo de data 8; avatar redondo.
- Espaço: escala 2, 4, 6, 8, 12, 16, 20, 24. Margem lateral de tela 16 (formulários 24). Gap entre cartões 16.
- Cartão: fundo superfície, borda 1dp `borda-cartao` por dentro, sombra dupla (2dp/y1 a 3,9% e 16dp/y6 a 5,1% de `texto`).
- Alvo mínimo 44dp (botão 52, barra superior 56, aba 74).
- Movimento: push 280ms, dissolve 150ms, controles 100 a 240ms, curva `EaseOutStrong` cubic-bezier(0.23, 1, 0.32, 1). Pressionar escala 0,97.
- Ícones: vetores 18 a 24dp em `res/drawable`, tingidos pelo chamador. Novos: `design/tools/msicon.py` (Material Symbols Rounded).

## Componentes (em `ui/components`)

AppBar, BackTopBar, TabBar (Agenda, Resultados, Ideias), FilterChip, ActionButton, CardContainer/DetailCard, DateBadge, TagPill, MetaRow, AgendaEventCard, AgendaToast (com Desfazer), IdeaCard e botões de curtir/comentar, LabeledField/PhoneEntry, CodeEntry, Org* (formulário, campo, código, painel, StatusTag, PhotoTile).

## Mapa de fluxos

```mermaid
flowchart LR
  W[00a Boas-vindas] --> H[00b Como funciona] --> P[00c Bairro e interesses] --> C[00d Criar conta] --> K[00e Código] --> A
  W --> S[00f Entrar] --> K
  W --> O[E1 Para organizações]
  A[01 Agenda] --> I[03 Convidar] --> R[04 Convite recebido]
  A --> Q[S1 Busca]
  A --> Res[05 Resultados] --> Dec[Decisões do encontro]
  A --> Id[08 Ideias] --> D[09 Ideia e comentários] --> Reg[Regras da comunidade]
  Id --> Pr[06 Propor] --> Se[07 Enviada]
  A --> Pf[10 Perfil] --> Ed[Bairro e interesses]
  Pf --> Tx[Tamanho do texto]
  O --> Cad[E2 a E3b cadastro] --> An[E4 Em análise] --> Pn[E5 Painel]
  Pn --> Hos[E6 a E8 Hospedar ou criar evento]
  Hos --> A
```

## Inventário de telas

Cada quadro do figcraft (58) com a rota Kotlin (`Screen`) e o gatilho do estado. Origem: `Screen.kt`, `InpelApp.kt` e os handlers em `ui/screens` (lidos, não executados). Os 4 destinos novos não têm quadro.

| Quadro | Rota / estado | Gatilho |
|---|---|---|
| 00a | Welcome | início sem `onboarded` |
| 00b, 00c | HowItWorks, Personalize | Começar, Continuar |
| 00d, 00e, 00f | CreateAccount, ConfirmCode, SignIn | Ver agenda, Receber código, Entrar |
| 01, 01b, 02, 02b | Agenda | estado `going` por evento (Quero ir, Desfazer) |
| E9, E9b | Agenda com `hosted=true` | busca ou card Hut8 |
| 03, 03b, E9c, E9c2 | Invite | Convidar; `03b`/`E9c2` após EditMessage salvar |
| EM1, EM2 | EditMessage | Editar |
| 04, E9d | InviteReceived | WhatsApp ou Copiar link |
| E9e, E9f, E9g | InviteSignIn, InviteCode, InviteCreateAccount | Quero ir no convite |
| S1, S1b | Search | lupa; `S1b` ao digitar |
| 05 | Results | aba Resultados |
| 06, 07 | ProposeIdea, IdeaSent | Propor, Enviar |
| 08, 08b, 08c | Ideas | aba Ideias; estado `likedIdea1/2` |
| 09, 09b, 09c, 09d | IdeaDetail | card ou Comentar; curtir, escrever, publicar |
| 10 | Profile | avatar |
| E1, E1b, E1c | OrgIntro, OrgSignIn, OrgSignInCode | Para organizações |
| E2, E2b, E3, E3p, E3q, E3b | OrgData (CNPJ inválido), OrgLink, OrgPhotos (vazio/com fotos), OrgSignupCode | cadastro |
| E4, E4b | OrgPending | Simular aprovação ou ajustes |
| E5, E5b | OrgPanel (`photosInReview`) | painel |
| E6, E6b, E7, E7b, E8, E8b | OrgIdeas, OrgIdeaDetail, OrgHostIdea, OrgCreateEvent, OrgEventSent | hospedar ou criar evento |
| E10, E11, E11b | OrgProfile, OrgEditProfile | perfil da organização |
| sem quadro | Decisions | "Ver as 5 decisões" (Results) |
| sem quadro | CommunityRules | "Regras" (IdeaDetail) |
| sem quadro | EditPreferences | Bairro, Interesses ou lápis (Profile) |
| sem quadro | TextSizeSetting | "Tamanho do texto" (Profile) |

Conferido no aparelho (Samsung SM-S731B, 5 dez 2026): Agenda, Resultados, as 4 telas novas, lápis do Perfil, detalhe da ideia do João, busca vazia e persistência do tamanho do texto. Os demais quadros foram mapeados só pela leitura do código.

Tamanho do texto: Grande = 1,0×, Normal = 0,9×, Muito grande = 1,1×. Com 1,2× o layout de altura fixa cortava chips e rótulos da aba, então o teto é 1,1× e os filtros da Agenda rolam na horizontal.

Lacunas: controles que o design desenha sem destino. Os quatro acima são os que levam a uma tela que faltava; o lápis do Perfil abre "Bairro e interesses" (edição de nome não existe). A ideia de João Pereira abre o mesmo detalhe parametrizado (comentários de exemplo próprios); a de Ana Lima segue sem detalhe. Os demais ficam como estão no design: "Compartilhar" e "⋯" da ideia, "Reenviar código", filtros de agenda e "Sair" da organização, que são ações e não telas.

## Estados obrigatórios por tela

Vazio, carregando, erro e sucesso quando houver dado ou envio. Já cobertos: CNPJ inválido (E2b), em análise com ajustes (E4b), busca sem resultado ("Nada encontrado para…"), toast com Desfazer. Telas novas seguem a regra.

## Suposições

- Eventos, locais e números são ilustrativos (como no relatório).
- Decisões do evento: só as decisões 1 a 3 vêm do quadro 05; as 4 e 5 são texto proposto por mim.
- Regras e tamanhos de texto são conteúdo proposto, a validar.
