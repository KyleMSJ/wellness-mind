# Registro de decisões

## 2026-11-28 — Senha fica só no Firebase Auth

**Decisão:** o app não grava senha, nem nada derivado dela, em banco nenhum (Firestore, Room, DataStore). Quem guarda e valida a senha é só o Firebase Auth.

**Por quê:**
- O código gravava `password.hashCode()` no Firestore. `hashCode()` não é hash criptográfico: tem 32 bits, colide fácil, não usa salt e é rápido de propósito. Na prática, a senha ficava exposta.
- A validação era redundante: `signInWithEmailAndPassword` já lança exceção se a senha estiver errada. O Firebase guarda a senha com scrypt e salt.
- Ter duas fontes de verdade quebrava o login: depois de "esqueci minha senha", o Auth tinha a senha nova e o Firestore guardava o hash antigo, e o login respondia "Senha incorreta" para sempre.

**O que mudou no código:** saíram `FirestoreService.validatePassword` e `updateUserPassword`, e o campo `password` saiu de `saveUserData`. `AccountServiceImpl` deixou de depender de `FirestoreService`.

**Pendência manual:** apagar o campo `password` dos documentos `users` que já existem (no console do Firebase e no emulador).

## 2026-12-06 — Emulador do Firebase opcional, desligado por padrão

**Decisão:** o app usa o Firebase real por padrão. O emulador só é usado no build de debug, quando a propriedade Gradle `wellness.firebaseEmulator=true` está ligada (em `~/.gradle/gradle.properties` ou via `-P`). O release nunca usa o emulador. A configuração fica no `FirebaseModule` (Hilt), e não na `MainActivity`.

**Por quê:**
- A `MainActivity` importava `com.google.firebase.BuildConfig`, o `BuildConfig` da biblioteca, cujo `DEBUG` é sempre `false`. O código do emulador nunca rodava, e o app já funcionava contra o Firebase real. Ligar o emulador por padrão quebraria esse fluxo.
- Com o emulador ligado, o login usa contas falsas e não testa o Firebase real nem o login com Google. Por isso ele é uma escolha explícita.
- `useEmulator` precisa rodar uma vez por processo, antes do primeiro uso. Na `onCreate` ele rodava de novo a cada recriação da Activity (ao girar a tela, por exemplo). Num provedor `@Singleton` do Hilt, ele roda uma vez só.
- `127.0.0.1` dentro do emulador do Android é o próprio emulador. O PC é `10.0.2.2`, que é o host padrão (configurável por `wellness.firebaseEmulatorHost`). Em aparelho físico, use `adb reverse tcp:9099 tcp:9099` com o host `127.0.0.1`.
- O Android 9+ bloqueia HTTP sem criptografia. Um `network_security_config` só de debug libera HTTP apenas para `10.0.2.2`, `127.0.0.1` e `localhost`.

**O que mudou no código:** o `FirebaseModule` fornece `FirebaseAuth` e `FirebaseFirestore` (com o emulador nos dois, quando ligado). O `AccountServiceImpl` recebe o `FirebaseAuth` por construtor, e não usa mais `Firebase.auth` estático. As constantes de host e porta saíram de `AppRoutes.kt`.

## 2026-12-11 — Campos do emulador no BuildConfig não são constantes

**Decisão:** no build de debug, `USE_FIREBASE_EMULATOR` e `FIREBASE_EMULATOR_HOST` são gerados como valores calculados em tempo de execução (`Boolean.parseBoolean(...)` e `String.valueOf(...)`), e não como constantes. É o mesmo truque que o AGP usa no `BuildConfig.DEBUG`.

**Por quê:**
- Um campo `static final` com valor literal é uma constante de compilação, e o Kotlin copia o valor para dentro de quem o usa. Com `false`, o `if (BuildConfig.USE_FIREBASE_EMULATOR)` do `FirebaseModule` virou código morto, e o compilador apagou o `useEmulator`.
- Ao trocar a propriedade para `true`, o Gradle regenerou o `BuildConfig`, mas a compilação incremental do Kotlin não recompilou o `FirebaseModule`. O APK continuou indo para o Firebase real, e só um `clean` resolvia. Isso foi confirmado com `javap` no `.class`.
- Com o valor calculado em tempo de execução, o `FirebaseModule` lê o campo do `BuildConfig` na hora, e trocar a flag não exige `clean`.

**Resultado (2026-12-13):** é essa mudança que faz o emulador funcionar. Com a flag ligada, uma conta cadastrada pelo app apareceu no Emulator UI (`localhost:4000/auth`) e não no console do Firebase real. Até então, o `FirebaseModule` compilado não tinha a chamada `useEmulator`, e o app sempre ia para o Firebase real. Depois desta mudança, foi preciso um `clean` uma única vez, para descartar o bytecode antigo; depois dele, trocar a flag não exige mais `clean`. Se o teste falhar de novo, primeiro confirme que o APK novo foi instalado: o `lastUpdateTime` em `adb shell dumpsys package ifsp.project.welnessmind` deve ter mudado.

**Cuidado relacionado:** o `~/.gradle/gradle.properties` deve ser salvo em UTF-8 **sem BOM**. O Notepad e o PowerShell (`Out-File`, `Set-Content -Encoding utf8`) gravam um BOM no início, e com ele o Gradle lê a primeira chave com lixo na frente e ignora a propriedade.

## 2026-12-21 — Erros de autenticação traduzidos pelo errorCode

**Decisão:** o `AccountServiceImpl` converte as exceções do Firebase em `AuthException(AuthError)`, usando o tipo da exceção e o `errorCode`. Os ViewModels escolhem o texto a partir do `AuthError`. No login, e-mail sem conta e senha errada mostram a mesma mensagem: "E-mail ou senha incorretos".

**Por quê:**
- O código procurava `ERROR_...` dentro de `e.message`, mas o Firebase entrega o código em `FirebaseAuthException.errorCode`.
- Mensagens diferentes para "usuário não existe" e "senha incorreta" revelam quais e-mails têm conta. Além disso, a proteção contra enumeração de e-mails do Firebase, quando ligada, devolve o mesmo erro nos dois casos.
- `AuthError` é Kotlin puro em `domain`, então a tela não depende do Firebase.

## 2026-12-23 — Textos das telas iniciais sem promessa de efeito na saúde

**Decisão:** a `FirstScreen` e a `ConditionalScreen` descrevem o que dá para fazer no app (organizar, registrar, consultar), e não o que ele causa na pessoa. A `FirstScreen` avisa que o app é uma ferramenta de organização pessoal, não um serviço de saúde. O parágrafo da `ConditionalScreen` foi mantido, trocando "transformador" por "prático".

**Por quê:**
- Frases como "reduzir o estresse" e "melhoram sua saúde mental" afirmam um efeito que o app não pode comprovar, o que contraria as regras de escopo.
- Os textos citam tarefas, hábitos e relatórios, que estão planejados. Se alguma dessas funções for cortada, o texto muda junto.

**Próximos passos (fora do MVP):** dicas personalizadas a partir da análise dos dados, talvez com um modelo treinado (não generativo). Ficam como trabalho futuro na defesa, por aumentarem a complexidade. Antes de implementar, conferir com as regras de escopo (sem diagnóstico nem previsão).

## 2026-12-23 — Home provisória e navegação separada da autenticação

**Decisão:** a rota `HOME_SCREEN` passa a ter uma tela provisória, com aviso e botão Sair. No login e no cadastro, o `try` cobre só a autenticação, e a navegação é tratada à parte (`navigateSafely`), com mensagem própria. Depois de entrar, cadastrar ou sair, a pilha de navegação é esvaziada (`clearAndNavigate`).

**Por quê:**
- Sem `composable(HOME_SCREEN)` no grafo, a navegação lançava exceção depois de um login certo, e o `catch` mostrava "Erro ao fazer login".
- Com a pilha antiga, o "voltar" de um usuário logado levava às telas de "Primeiro acesso / Já tenho cadastro".

**Consequência:** na Home e na tela de edição após o cadastro, o "voltar" fecha o app.

## 2026-12-23 — Login com Google segue o fluxo do login comum

**Decisão:** o login com Google autentica no Firebase Auth (`signInWithGoogle`) e vai para a `HOME_SCREEN`, com a mesma navegação e os mesmos erros (`AuthException`) do login por e-mail, inclusive no primeiro acesso. O botão usa `GetSignInWithGoogleOption`, feita para clique em botão, no lugar de `GetGoogleIdOption`. Fechar a janela do Google não mostra erro.

**Por quê:**
- A `EditScreen`, para onde vai o cadastro por e-mail, ainda não salva os dados e não tem saída. O nome já vem na conta Google. O primeiro acesso será tratado pelo onboarding ("logado sem perfil"), qualquer que seja a forma de entrar.
- O app não grava nada no Firestore para quem entra com Google.

**Limitação aceita no MVP:** o app não verifica e-mail. Pelo comportamento padrão do Firebase (ainda não testado neste projeto), se uma conta de e-mail e senha não verificada entrar com o Google usando o mesmo Gmail, a senha é removida. "Esqueceu sua senha?" permite criar outra.

## 2026-12-27 — Botão do Google também na tela de Login

**Decisão:** a `SignIn` mostra o mesmo botão `LoginWithGoogle` da `ConditionalScreen`.

**Por quê:** o "Sair" leva para a `SignIn`, e quem entrou com Google não tem senha para voltar por ali.
