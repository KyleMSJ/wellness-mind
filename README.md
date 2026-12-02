<div align="center">

<img src="app/src/main/res/drawable/logo_transparent.png" alt="Logo do Wellness Mind" width="120" />

# Wellness Mind

**Aplicativo Android de organização pessoal para rotina, tarefas e hábitos.**

Trabalho de Conclusão de Curso — Instituto Federal de São Paulo (IFSP)

![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)
![Android](https://img.shields.io/badge/Android-11%2B%20(API%2030)-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase Auth](https://img.shields.io/badge/Firebase-Auth-FFCA28?logo=firebase&logoColor=black)

</div>

> [!IMPORTANT]
> O Wellness Mind é uma **ferramenta de organização pessoal e autocuidado**. Ele **não é um serviço de saúde**: não faz diagnóstico, não substitui acompanhamento profissional e não afirma eficácia clínica.

---

## Sumário

- [Sobre o projeto](#sobre-o-projeto)
- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Como executar](#como-executar)
- [Testes](#testes)
- [Roadmap](#roadmap)
- [Documentação](#documentação)
- [Autoria](#autoria)
- [Licença](#licença)

## Sobre o projeto

Muita gente sente que o dia a dia tem informação, tarefas e estímulos demais. O Wellness Mind ajuda a pessoa a **organizar a rotina e a observar os próprios hábitos**, com ferramentas simples: registro diário, priorização de tarefas, Pomodoro, acompanhamento de hábitos e relatórios do que ela mesma registrou.

Princípios do projeto:

- **Offline-first.** Os dados ficam no aparelho, em um banco local (Room). A conta Firebase serve só para identificar o usuário.
- **Privacidade.** O app pede só os dados de que precisa, pede consentimento e permite exportar ou apagar tudo (LGPD).
- **Linguagem neutra.** Os feedbacks descrevem o que foi registrado ("com base em 3 dias registrados") e não fazem afirmações clínicas.

**Fora do escopo:** diagnóstico ou triagem, previsão de transtornos, wearables e sensores, geolocalização, contato com profissionais de saúde e IA generativa.

## Funcionalidades

| Funcionalidade | Status |
|---|---|
| Telas de boas-vindas e apresentação | ✅ Implementado |
| Cadastro e login com e-mail e senha (Firebase Auth) | ✅ Implementado |
| Recuperação de senha por e-mail | ✅ Implementado |
| Login com Google (Credential Manager) | 🚧 Em andamento |
| Perfil e rotina de referência (sono, estudo, trabalho, exercício) | 🚧 Em andamento |
| Onboarding com aviso e consentimento | 📋 Planejado |
| Registro diário da rotina | 📋 Planejado |
| Tarefas com Matriz de Eisenhower (urgente × importante) | 📋 Planejado |
| Timer Pomodoro vinculado a tarefas | 📋 Planejado |
| Hábitos com lembretes | 📋 Planejado |
| Dashboard e relatórios semanais/mensais | 📋 Planejado |
| Escala de autopercepção de sobrecarga | 📋 Planejado |
| Feedbacks baseados em regras | 📋 Planejado |
| Exportar e excluir todos os dados | 📋 Planejado |
| Gamificação (medalhas) | 💡 Extra, se houver prazo |

<!--
## Capturas de tela
Adicione aqui imagens em docs/images/ quando as telas principais estiverem prontas, por exemplo:
| Boas-vindas | Login | Dashboard |
|---|---|---|
| <img src="docs/images/welcome.png" width="220" /> | <img src="docs/images/login.png" width="220" /> | <img src="docs/images/dashboard.png" width="220" /> |
-->

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | [Kotlin](https://kotlinlang.org/) 2.0 |
| Interface | [Jetpack Compose](https://developer.android.com/jetpack/compose) + Material 3 |
| Navegação | Navigation Compose |
| Arquitetura | MVVM + camadas `presentation` / `domain` / `data` |
| Injeção de dependência | [Hilt](https://dagger.dev/hilt/) |
| Assíncrono | Kotlin Coroutines + Flow / StateFlow |
| Autenticação | [Firebase Authentication](https://firebase.google.com/docs/auth) + Credential Manager (Google) |
| Persistência local | Room + DataStore *(planejado, Sprint 0)* |
| Lembretes | WorkManager *(planejado)* |
| Build | Gradle (Kotlin DSL) + catálogo de versões (`libs.versions.toml`) |

**Alvo:** `minSdk 30` (Android 11) · `compileSdk/targetSdk 34`

## Arquitetura

O app segue **MVVM** com separação em camadas. A tela (Compose) só desenha o estado e repassa os eventos. O ViewModel guarda o estado. O `domain` define regras e contratos (interfaces), e o `data` implementa esses contratos usando Room e Firebase.

```
presentation (Compose + ViewModel)
        │  observa StateFlow / envia eventos
        ▼
domain (modelos, interfaces de repositório, casos de uso, regras)
        │  implementado por
        ▼
data (Room — fonte de verdade · DataStore · Firebase Auth — só identidade)
```

As decisões completas (modelo de dados, navegação, riscos e plano de sprints) estão em [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md).

## Estrutura de pastas

```
app/src/main/java/ifsp/project/welnessmind/
├── MainActivity.kt, WelnessHiltApp.kt   # ponto de entrada e Application do Hilt
├── WelnessMindApp.kt                    # tema + NavHost (grafo de navegação)
├── WelnessMindAppState.kt, AppRoutes.kt # helpers de navegação e rotas
├── di/                                  # módulos Hilt
├── domain/                              # modelos e interfaces (Kotlin puro)
│   ├── model/
│   └── repository/
├── data/                                # implementações (Firebase, futuramente Room)
│   ├── remote/
│   └── repository/
└── presentation/
    ├── theme/                           # cores, tipografia, tema
    └── ui/                              # telas + ViewModels (sign_in, sign_up, recovery, edit…)
```

## Como executar

### Pré-requisitos

- [Android Studio](https://developer.android.com/studio) recente (com JDK 17 embutido)
- Um emulador ou aparelho com **Android 11 (API 30)** ou superior
- O arquivo `app/google-services.json` (veja [Configuração do Firebase](#configuração-do-firebase))

### Passo a passo

1. **Clone o repositório**
   ```bash
   git clone https://github.com/KyleMSJ/wellness-mind.git
   cd wellness-mind
   ```

2. **Rode o app.** Abra o projeto no Android Studio e clique em *Run*, ou gere o APK pela linha de comando:
   ```bash
   ./gradlew assembleDebug
   ```
   O APK fica em `app/build/outputs/apk/debug/`.

### Configuração do Firebase

O app usa um projeto Firebase próprio, configurado assim:

- **Authentication** ativado com dois provedores: *E-mail/senha* e *Google*.
- Um app Android registrado com o pacote `ifsp.project.welnessmind`.
- O SHA-1 da chave de assinatura cadastrado no app. O login com Google exige isso para confirmar que a requisição vem de um APK confiável.
- O `google-services.json` gerado pelo console fica em `app/google-services.json` e **não é versionado**. O plugin `com.google.gms.google-services` lê esse arquivo durante o build.
- Para desenvolvimento, o `firebase.json` define os emuladores locais do [Firebase CLI](https://firebase.google.com/docs/cli) (Auth na porta `9099`, com a UI ativada).

## Testes

```bash
# Testes unitários (JVM)
./gradlew testDebugUnitTest

# Testes instrumentados (precisam de emulador ou aparelho conectado)
./gradlew connectedDebugAndroidTest
```

A estratégia de testes planejada (ViewModels, regras de feedback, DAOs, migrações do Room e fluxos de UI) está descrita em [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md#8-dependências-e-testes-sprint-0).

## Roadmap

Entrega prevista: **março de 2027**.

- [ ] **Sprint 0:** atualização de toolchain (kapt → KSP), correções críticas, Room v1
- [ ] **Sprint 1:** navegação em grafos, onboarding com consentimento, perfil em Room, login Google
- [ ] **Sprint 2:** registro diário
- [ ] **Sprint 3:** tarefas (Matriz de Eisenhower) + Pomodoro
- [ ] **Sprint 4:** hábitos + lembretes
- [ ] **Sprint 5:** dashboard, relatórios e escala de sobrecarga
- [ ] **Sprint 6:** regras de feedback, exportar/excluir dados
- [ ] **Sprint 7:** testes de UI, documentação e polimento

## Documentação

- [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md): arquitetura, modelo de dados, navegação, riscos e sprints
- [`docs/DECISOES.md`](docs/DECISOES.md): registro de decisões técnicas

## Autoria

| Papel | Nome |
|---|---|
| Autor | Caio Marcelo — [@KyleMSJ](https://github.com/KyleMSJ) |
| Orientador(a) | A definir |
| Instituição | Instituto Federal de São Paulo (IFSP) — Câmpus Piracicaba · Engenharia da Computação |

## Licença

Este projeto ainda **não tem licença definida**. Todos os direitos são reservados aos autores até que uma licença seja escolhida.
