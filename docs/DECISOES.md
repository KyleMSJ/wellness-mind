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
