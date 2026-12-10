<p align="center">
  <img src="docs/img/icone.png" alt="Ícone do inPel Hub" width="112">
</p>

<h1 align="center">inPel Hub</h1>

<p align="center">
  <strong>Uma porta de entrada para o ecossistema de inovação de Pelotas.</strong><br>
  Agenda aberta, convites e resultados devolvidos para quem está fora do meio da inovação.
</p>

<p align="center">
  <img alt="Projeto acadêmico" src="https://img.shields.io/badge/projeto-acad%C3%AAmico-0000FE?style=for-the-badge">
  <img alt="Android" src="https://img.shields.io/badge/Android-8.0%2B-16B900?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.3-FF0188?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-UI-FEA000?style=for-the-badge&logo=jetpackcompose&logoColor=white">
</p>

<p align="center">
  <img src="docs/img/hero.png" alt="Telas do inPel Hub: agenda, convite, resultados, ideias e perfil">
</p>

---

## 🎓 Projeto acadêmico

Este repositório é um **projeto acadêmico**, feito para a disciplina **Tomada de Decisão em Design (2026/2)**, na UFPel, por **Diego Ruas**.

A ideia nasceu de uma pergunta de pesquisa, foi trabalhada com o **canvas DKT** (oito etapas, modelo CoDe de Parolin, 2024) e terminou em um **protótipo funcional de aplicativo Android**. O que está aqui é a pesquisa, a decisão de design e a implementação do protótipo.

> **Aviso:** não é um produto oficial do ecossistema inPEL nem de nenhuma das organizações citadas. Os eventos, ideias, comentários e números do app são **dados de demonstração**. Os dados da empresa Hut8 foram tirados do site público <https://www.hut8.com.br/> apenas como exemplo de perfil de organização.

## 🧭 O problema

> **Como podemos fazer com que as pessoas se reconheçam como parte do ecossistema de inovação de Pelotas (inPEL)?**

O canvas DKT quebrou a pergunta em cinco subproblemas:

| # | Subproblema |
|---|---|
| 1 | A inovação é vista como grupo seleto e afasta a população |
| 2 | O cidadão quase não aparece nas fontes |
| 3 | A inovação não chega aos bairros |
| 4 | Faltam ações que envolvam todos os atores |
| 5 | Os objetivos dos atores são pouco claros |

## 💡 A decisão

Foram avaliadas **sete alternativas** contra **oito critérios**. Três formam a solução (**B + G + D**):

| Alternativa | O que o app faz |
|---|---|
| **B** · App ou canal aberto | Agenda e resultados visíveis para qualquer pessoa |
| **G** · Convites e eventos abertos | Cada pessoa convida quem é de fora, por WhatsApp ou compartilhando o convite |
| **D** · Escuta e devolutiva | Ouvir moradores e devolver o que cada encontro gerou |

Na matriz de decisão, **D e G somaram 11 de 16 pontos** e **B somou 10**.

## ✨ O que o app faz

### 1. Entrar é rápido: só com o WhatsApp

Entrada gratuita, sem barreira. A conta serve para confirmar presença e guardar encontros, ideias e curtidas.

<p align="center"><img src="docs/img/onboarding.png" alt="Boas-vindas, como funciona, bairro e interesses, criar conta"></p>

<p align="center"><sub>Boas-vindas · Como funciona · Bairro e interesses · Criar conta</sub></p>

### 2. A agenda aberta leva do convite ao resultado

Filtros por semana e por bairro, confirmação de presença com um toque, convite pronto para enviar no WhatsApp, copiar ou compartilhar, e a devolutiva de cada encontro.

> O link do convite (`inpelhub.app/...`) é de exemplo e o **QR code é apenas visual** no protótipo: ele não gera um código real.

<p align="center"><img src="docs/img/agenda.png" alt="Agenda aberta, você vai, convidar, convite recebido e resultados"></p>

<p align="center"><sub>Agenda aberta · Você vai · Convidar · Convite recebido · Resultados do encontro</sub></p>

### 3. As pessoas propõem, curtem e comentam ideias

As ideias mais votadas vão ao Board do inPEL. Há busca por eventos e ideias e um perfil que a própria pessoa edita (foto, nome, frase sobre você, bairro, interesses e tamanho do texto).

<p align="center"><img src="docs/img/ideias.png" alt="Propor ideia, ideias da cidade, comentários, busca e perfil"></p>

<p align="center"><sub>Propor uma ideia · Ideias da cidade · Ideia e comentários · Busca · Perfil</sub></p>

### 4. Organizações hospedam as ideias da cidade

Empresas, universidades e instituições se cadastram, passam por aprovação, escolhem uma ideia para hospedar e criam eventos que aparecem na agenda com o selo **“Organizado por”**.

<p align="center"><img src="docs/img/organizacoes.png" alt="Cadastro da organização, em análise, painel, escolher ideia e evento com selo"></p>

<p align="center"><sub>Cadastro da organização · Cadastro em análise · Painel · Escolher uma ideia · Evento com o selo “Organizado por”</sub></p>

## 🛠️ Tecnologias

| | |
|---|---|
| **Linguagem** | Kotlin 2.3 |
| **Interface** | Jetpack Compose (`ui` + `foundation`, sem Material) |
| **Android** | `minSdk` 26 (Android 8.0), `targetSdk` 36 |
| **Build** | Gradle 9.1 e Android Gradle Plugin 9.0, JDK 17 |
| **Tipografia** | Poppins (títulos) e Inter (corpo) |
| **Idioma** | Português do Brasil |

O app **não usa servidor**. Os dados de exemplo ficam no próprio aplicativo; perfil, bairro, interesses e tamanho do texto ficam salvos no aparelho.

## 🚀 Como rodar

Você precisa do **JDK 17**, do **Android SDK** (API 36) e de um aparelho ou emulador com Android 8.0 ou mais novo.

```bash
git clone git@github.com:pendiego/inPel-Hub.git
cd inPel-Hub/inPel-Hub-android

./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Também dá para abrir a pasta `inPel-Hub-android` no Android Studio e rodar o módulo `app`.

**Dica para testar:** em qualquer tela de código (cadastro de cidadão ou de organização), o código de demonstração é `123456`.

## 🗂️ Estrutura do repositório

```text
inPel-Hub/
├── inPel-Hub-android/        App Android (Kotlin + Compose)
│   ├── app/src/main/java/br/ufpel/inpel/hub/
│   │   ├── nav/              Estado do app e navegação
│   │   └── ui/               Telas, componentes e tema
│   └── design/               Especificação por tela e interações
├── inPel-Hub-telas/          Telas do protótipo (PNG)
├── inPel-Hub-conta.figcraft  Arquivo de design do protótipo
├── DESIGN.md                 Cores, tipografia e regras visuais
├── Relatorio_inPel_DKT.pdf   Relatório do canvas DKT
├── Tomada_de_Decisao_em_Design_inPel_Hub.pdf   Apresentação da decisão de design
└── docs/                     Imagens usadas neste README
```

## 🎨 Design

As cores, a tipografia e as regras de uso estão em [`DESIGN.md`](DESIGN.md).

<p align="center">
  <img alt="primária" src="https://img.shields.io/badge/-%230000FE-0000FE?style=flat-square&labelColor=0000FE">
  <img alt="verde" src="https://img.shields.io/badge/-%2316B900-16B900?style=flat-square&labelColor=16B900">
  <img alt="rosa" src="https://img.shields.io/badge/-%23FF0188-FF0188?style=flat-square&labelColor=FF0188">
  <img alt="laranja" src="https://img.shields.io/badge/-%23FEA000-FEA000?style=flat-square&labelColor=FEA000">
  <img alt="amarelo" src="https://img.shields.io/badge/-%23FED919-FED919?style=flat-square&labelColor=FED919">
  <img alt="fundo" src="https://img.shields.io/badge/-%23F7F7FB-F7F7FB?style=flat-square&labelColor=F7F7FB">
</p>

Acessibilidade foi um pedido real do formulário com moradores: alvos de toque de 44 a 56 dp, contraste AA e opção de tamanho do texto (Normal, Grande e Muito grande).

## 📚 Documentos do projeto

- [`Relatorio_inPel_DKT.pdf`](Relatorio_inPel_DKT.pdf): relatório do canvas DKT que originou o projeto.
- [`Tomada_de_Decisao_em_Design_inPel_Hub.pdf`](Tomada_de_Decisao_em_Design_inPel_Hub.pdf): apresentação com a matriz de decisão e o protótipo.
- [`DESIGN.md`](DESIGN.md): sistema visual do app.

## 📖 Referências

- FELIZOLA, Matheus Pereira Mattos et al. Como fortalecer conexões no ecossistema de inovação. *GV-Executivo*, v. 23, n. 4, e91308, 2024.
- PAROLIN, Guilherme. *Proposição de um modelo de decisão para a seleção de alternativas de design*. Tese (Doutorado em Design), UFRGS, Porto Alegre, 2024.
- BITTENCOURT, Bruno Anicet; FIGUEIRÓ, Paola Schmitt. A criação de valor compartilhado com base em um ecossistema de inovação. *Cadernos EBAPE.BR*, v. 17, n. 4, out./dez. 2019.

---

<p align="center">
  Projeto acadêmico · feito por <a href="https://github.com/pendiego">Diego Ruas</a>
</p>
