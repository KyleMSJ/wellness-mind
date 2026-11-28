# Wellness Mind: Arquitetura, Modelo de Dados e Estrutura de Pastas

**Status:** desenho aprovado em linhas gerais, antes de qualquer código. Baseado nos arquivos do projeto enviados em 21/11/2026 (recorte do repositório; ver seção 11).
**Prazo oficial de entrega:** março de 2027.

## 1. Decisões confirmadas (23/11/2026)

| # | Decisão |
|---|---|
| 1 | **Firestore fica fora do MVP.** Foco em MVP funcional e offline-first. |
| 2 | **Dados sociodemográficos entram** (a princípio). Campos exatos ainda a fechar (seção 10). |
| 3 | **Google Calendar fora do escopo.** RF09 deixa de ser requisito desta versão. |
| 4 | **Login Google continua** no MVP (Firebase Auth + Credential Manager). |
| 5 | **Gamificação (RF08) é extra**, fora do MVP. |
| 6 | **Prazo:** até março de 2027. |
| 7 | Firebase Auth permanece **somente como identidade**. Dados do usuário ficam em Room. |
| 8 | Rotina e hábito fundidos na entidade `Habit`. |

Fora do escopo (inalterado): profissionais de saúde, consultórios, wearables, geolocalização, diagnóstico/triagem, IA generativa.

## 2. Diagnóstico do código atual

| Achado | Consequência | Ação |
|---|---|---|
| `FirestoreService.saveUserData` grava `password.hashCode()` e o login valida por ele | `hashCode()` não é hash criptográfico; é senha praticamente exposta e a validação é redundante (o Firebase Auth já valida) | **Crítico.** Remover campo `password`, `validatePassword`, `updateUserPassword`. Apagar dados de teste existentes. |
| `SignIn` navega para `HOME_SCREEN`, não registrado no `appGraph` | Crash ao logar | Criar Home (Dashboard) e registrar |
| `MainActivity` importa `com.google.firebase.BuildConfig` e chama `useEmulator` a cada `onCreate` | BuildConfig errado; `useEmulator` falha na recriação; `127.0.0.1` não alcança o PC em aparelho físico | Mover para módulo Hilt, chamar uma vez, usar `BuildConfig` do app (`buildFeatures.buildConfig = true`) e `10.0.2.2` no emulador. Como o Firestore sai do MVP, manter emulador apenas para Auth. |
| `AccountServiceImpl` depende de `FirestoreService` | Autenticação acoplada ao banco | Desacoplar |
| Nenhum `@Provides` de `FirebaseFirestore` visível | Grafo Hilt pode não compilar | Verificar; criar `FirebaseModule` (só Auth no MVP) |
| `LoginWithGoogle` com `onGetCredentialResponse = { /*TODO*/ }` | Login Google não conclui | `GoogleIdTokenCredential` → `GoogleAuthProvider.getCredential` → `signInWithCredential` |
| `EditScreen` sem `package`, sem botão salvar, sem persistência; `toIntOrNull() ?: 0` | Dados não salvos; campos viram 0 ao apagar | Mover para `presentation/ui/edit`, `UiState` com texto + validação, persistir em Room |
| `Scaffold` aninhado | Padding duplicado | Um Scaffold por nível |
| `ServiceModule` em `domain/model/module` | Local errado | Mover para `di/` |
| Hilt 2.44 no catálogo vs 2.51.1 fixo; `debugImplementation` de Firebase com versões fixas | Conflito de versões | Centralizar no catálogo, usar só o BOM |
| kapt, Compose BOM 2024.04, lifecycle 2.6.1, compileSdk 34 | Defasados | Sprint 0: atualizar e migrar para KSP |
| `allowBackup=true` com regras vazias | Banco Room iria para backup automático do Google | Excluir o banco do backup ou desativar |
| Textos como "cuidar da sua saúde mental pode ser simples e transformador" | Sugere eficácia | Reescrever em tom neutro + aviso de ferramenta de organização |
| `google-services.json` versionado | Chave de API não é segredo, mas precisa de restrição | Restringir por pacote/SHA no console |
| Só testes de exemplo | Sem cobertura | Ver seção 8 |

**Preservar:** `WelnessMindAppState`, rotas por constante, `WelnessAppViewModel`, tema/cores, pacote `ifsp.project.welnessmind` (ligado ao Firebase e ao SHA).

## 3. Arquitetura (MVVM + Compose + Hilt)

```
┌────────────────────────── presentation (Compose) ───────────────────────────┐
│ Screen(@Composable) ─collectAsStateWithLifecycle→ UiState (sealed)           │
│        └── eventos (onClick, onChange) ──────────→ ViewModel                 │
│ Sem regra de negócio na tela; estados: Loading | Empty | Content | Error     │
└───────────────────────────────┬──────────────────────────────────────────────┘
┌────────────────────────── ViewModel (@HiltViewModel) ────────────────────────┐
│ StateFlow<UiState> via stateIn; chama UseCases; mapeia erros → texto (res)   │
└───────────────────────────────┬──────────────────────────────────────────────┘
┌────────────────────────── domain (Kotlin puro) ──────────────────────────────┐
│ model/   usecase/   rules/ (FeedbackEngine)   repository/ (interfaces)       │
└───────────────────────────────┬──────────────────────────────────────────────┘
                                │ implementado por
┌────────────────────────── data ──────────────────────────────────────────────┐
│ repository/ (impl) ─ mapper ─▶ local/ Room (DAOs)   ◀── FONTE DE VERDADE     │
│                              ├▶ local/ DataStore (preferências)               │
│                              ├▶ remote/ FirebaseAuth (somente identidade)     │
│                              └▶ export/ JSON/CSV                              │
└──────────────────────────────────────────────────────────────────────────────┘
Transversais: di/ (Hilt) · notification/ (WorkManager) · core/ (Clock, Dispatchers)
```

Regras:
- Room expõe `Flow`; escritas são `suspend`.
- Entity ≠ modelo de domínio (mappers em `data/mapper`).
- UseCase só onde há regra: `ComputeReport`, `EvaluateFeedback`, `GetEisenhowerMatrix`, `CompleteHabit`, `ExportUserData`, `DeleteAllUserData`. O resto é CRUD direto no repositório.
- `Clock` e `DispatcherProvider` injetados, para testar relatórios e regras.
- `launchCatching` passa a atualizar o `UiState` de erro (hoje só faz `Log.d`).

## 4. Modelo de dados Room (versão 1)

Conversores: `LocalDate`↔epoch day, `LocalTime`↔minutos, `Instant`↔millis, enums↔`String`. `exportSchema = true`; sem `fallbackToDestructiveMigration`; migrações testadas com `MigrationTestHelper`. IDs em UUID (`String`). Todas as tabelas de domínio têm `ownerUid` (UID do Firebase Auth) e `updatedAt`.

| Entidade | Campos | Restrições |
|---|---|---|
| `UserProfile` | `ownerUid` (PK), `displayName`, dados sociodemográficos (`birthDate?` ou `ageRange?`, `occupation?`, `educationLevel?`, outros a definir), baseline autorrelatado (`avgSleepHours?`, `avgStudyHours?`, `avgWorkHours?`, `exercises?`), `consentAcceptedAt`, `createdAt`, `updatedAt` | Corresponde à `EditScreen`. Baseline separado do `DailyLog`. |
| `DailyLog` | `id`, `ownerUid`, `date`, `sleepMinutes?`, `workStudyMinutes?`, `physicalActivityMinutes?`, `socialMinutes?`, `leisureMinutes?`, `note?`, `createdAt`, `updatedAt` | UNIQUE(`ownerUid`,`date`). Nuláveis: "não registrei" ≠ 0. |
| `Task` | `id`, `ownerUid`, `title`, `description?`, `isUrgent`, `isImportant`, `dueDate?`, `status`, `completedAt?`, `createdAt`, `updatedAt` | Quadrante **derivado** de urgente/importante. |
| `PomodoroSession` | `id`, `ownerUid`, `taskId?`, `type`, `startedAt`, `plannedSeconds`, `actualSeconds`, `completed` | FK `taskId`→Task `SET_NULL`; índices em `taskId`, `startedAt`. |
| `Habit` | `id`, `ownerUid`, `name`, `category`, `frequencyType`, `daysMask`, `targetPerWeek?`, `archived`, `createdAt`, `updatedAt` | Arquivar preserva histórico. Categorias: exercício, mindfulness, desconexão digital, sono, outro. |
| `HabitCompletion` | `id`, `habitId`, `date`, `completedAt` | FK CASCADE; UNIQUE(`habitId`,`date`). |
| `HabitReminder` | `id`, `habitId`, `timeOfDay`, `daysMask`, `enabled` | FK CASCADE. Reagendar após reboot. |
| `OverloadAssessment` | `id`, `ownerUid`, `date`, `item1..item5` (1–5), `totalScore`, `createdAt` | Ver risco R3. |
| `DismissedFeedback` *(opcional)* | `ownerUid`, `ruleId`, `periodStart`, `dismissedAt` | PK composta. |

Relações: `Habit 1─N HabitCompletion/HabitReminder`; `Task 0..1─N PomodoroSession`.

**DataStore:** aviso aceito, onboarding concluído, configuração do Pomodoro, notificações globais.

**Exportar/excluir:** exportar = serializar as tabelas do `ownerUid` em JSON/CSV. Excluir = apagar linhas do `ownerUid` e a conta Auth, com confirmação. (Sem Firestore no MVP, não há exclusão remota de documentos.)

## 5. Regras de feedback (`domain/rules`)

```kotlin
interface FeedbackRule { val id: String; fun evaluate(ctx: PeriodContext): Feedback? }
data class Feedback(val ruleId: String, @StringRes val message: Int, val args: List<Any>, val evidence: String)
```

Regras iniciais: `LowSleepRule`, `WorkLeisureImbalanceRule`, `NoPhysicalActivityRule`, `HabitStreakRule`, `HighOverloadScoreRule`. Consideram só dias **com registro** e mostram a evidência ("com base em 3 dias registrados"). Limiares são decisões de produto e precisam de referência no TCC. Linguagem neutra, sem termos clínicos.

## 6. Estrutura de pastas

`[existe]` = já no repositório · `[mover]` · `[novo]`

```
app/src/main/java/ifsp/project/welnessmind/
├── WelnessHiltApp.kt                [existe]
├── MainActivity.kt                  [existe; remover useEmulator daqui]
├── AppRoutes.kt / AppErrors.kt      [existe]
├── WelnessMindApp.kt                [existe]
├── WelnessMindAppState.kt           [existe]
├── di/                              [novo]
│   ├── ServiceModule.kt             [mover de domain/model/module]
│   ├── FirebaseModule.kt            (Auth; emulador só em debug)
│   ├── DatabaseModule.kt            (Room + DAOs)
│   └── CoreModule.kt                (Clock, Dispatchers, DataStore)
├── core/                            [novo] UiState, AppError, DispatcherProvider, extensões
├── domain/
│   ├── model/                       User [existe] + DailyLog, Task, Quadrant, Habit, ...
│   ├── repository/                  AccountService [existe] + demais interfaces
│   ├── usecase/                     [novo]
│   └── rules/                       [novo] FeedbackEngine + regras
├── data/
│   ├── local/
│   │   ├── db/                      AppDatabase, Converters, entity/, dao/, relation/
│   │   └── prefs/                   SettingsDataStore
│   ├── remote/                      [FirestoreService: remover do MVP]
│   ├── repository/                  AccountServiceImpl [existe; desacoplar] + novos
│   ├── mapper/  export/             [novo]
├── notification/                    [novo] canais, ReminderScheduler, Worker, BootReceiver
└── presentation/
    ├── theme/                       [existe]
    ├── components/                  [novo] DisclaimerBanner, EmptyState, ErrorState,
    │                                LoadingView, ValidatedTextField, SimpleBarChart
    └── ui/
        ├── FirstScreen / ConditionalScreen   [existe]
        ├── WelnessAppViewModel.kt            [existe; expor erro no UiState]
        ├── sign_in/ sign_up/ recovery/       [existe]
        ├── edit/ (perfil/baseline)           [existe; corrigir package]
        └── home/ dailylog/ tasks/ pomodoro/ habits/ reports/ assessment/ settings/   [novo]
app/schemas/                         [novo] schemas Room versionados
app/src/test/                        ViewModels, repositórios (fakes), regras, UseCases
app/src/androidTest/                 DAOs + migrações, fluxos de UI (Compose test)
README.md · docs/ARQUITETURA.md · docs/CRITERIOS_ACEITE.md · docs/PENDENCIAS.md
```

## 7. Navegação e telas

```
Nav raiz (startDestination por estado: sem login → auth; logado sem perfil → onboarding; senão → main)
├── Grafo "auth":       First → Conditional → SignIn / SignUp / Recovery (+ Login Google)
├── Grafo "onboarding": aviso + consentimento → perfil/baseline (EditScreen)
└── Grafo "main" (BottomBar): Início (Dashboard) · Tarefas (matriz 2×2) · Hábitos · Relatórios
        ↳ a partir do Início: Registro diário · Pomodoro · Escala de sobrecarga · Configurações
          (exportar, excluir dados, sair, sobre/aviso)
```

O aviso "ferramenta de organização pessoal e autocuidado, não é um serviço de saúde nem substitui acompanhamento profissional" fica fixo no Dashboard e em Configurações, e aparece no consentimento do onboarding. Gráficos: `Canvas` próprio de barras (sem dependência) ou Vico.

## 8. Dependências e testes (Sprint 0)

- **Atualizar:** AGP, Gradle, Kotlin, Compose BOM, lifecycle, activity-compose, navigation, `compileSdk`/`targetSdk` para o estável atual; registrar versões no README.
- **kapt → KSP** (Hilt e Room).
- **Adicionar:** Room (runtime, ktx, compiler, testing), DataStore, WorkManager + `hilt-work`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`, `material-icons-extended`.
- **Testes:** `kotlinx-coroutines-test`, Turbine, MockK (ou fakes), `hilt-android-testing`, `ui-test-junit4`.
- **Limpeza:** remover `debugImplementation` de Firebase com versão fixa; consolidar o catálogo; `buildConfig = true`; remover Firestore das dependências se não for usado.

## 9. Riscos técnicos

- **R1. Lembretes:** `POST_NOTIFICATIONS` (Android 13+) e restrições de fabricantes. WorkManager (horário aproximado) e documentar a limitação.
- **R2. Pomodoro em segundo plano:** guardar `endTimestamp`, não contar ticks; notificar ao fim.
- **R3. Escala de sobrecarga:** escala própria não é validada. Adotar/citar escala publicada, ou descrever como instrumento exploratório de autopercepção, sem alegar validade.
- **R4. LGPD:** dados de rotina e sociodemográficos são sensíveis na prática. Consentimento, minimização, exportação/exclusão e backup automático do Android desativado para o banco.
- **R5. Segurança:** remover o armazenamento de senha (seção 2); restringir a chave de API no console; revisar as regras do Firestore existente no console (mesmo fora do MVP, o banco continua ativo no projeto).
- **R6. Toolchain:** a atualização pode quebrar o build antes de qualquer feature; por isso a Sprint 0 é só isso.
- **R7. Prazo (março/2027):** ~14 semanas úteis. Itens de corte, em ordem: relatório mensal, gráficos elaborados, `DismissedFeedback`, exportação CSV.

## 10. Pendências de decisão

1. **Campos sociodemográficos exatos:** `birthDate` ou faixa etária; escolaridade; renda/estado civil entram ou não (minimização LGPD: só o que o TCC realmente analisa).
2. **Escala de sobrecarga:** usar escala publicada ou propor itens para validar com a orientação.
3. **Gráficos:** `Canvas` próprio ou Vico.
4. **Referências** para os limiares das regras de feedback.

## 11. Sprints (março/2027)

| Sprint | Conteúdo |
|---|---|
| 0 | Toolchain + KSP; correções críticas (senha no Firestore, `HOME_SCREEN`, emulador, módulo Firebase); Room v1 com schema |
| 1 | Navegação em grafos, onboarding com consentimento, perfil em Room, login Google concluído |
| 2 | Registro diário (Room/DAO/testes) |
| 3 | Tarefas (Eisenhower) + Pomodoro |
| 4 | Hábitos + lembretes |
| 5 | Dashboard, relatórios, escala de sobrecarga |
| 6 | Regras de feedback, exportar/excluir dados |
| 7 | Testes de UI, README, critérios de aceite, pendências, polimento |
| Extra | Gamificação (medalhas), se sobrar prazo |

## 12. Limite deste desenho

Foi feito a partir de um recorte do repositório. Não foram vistos `RecoveryScreen`/`RecoveryViewModel`, `res/drawable` (logo, ícones de olho), `AndroidManifest` completo com permissões e telas pós-login. Ao anexar o repositório atual, revisar este documento.
