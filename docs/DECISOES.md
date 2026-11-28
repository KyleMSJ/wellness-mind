# Registro de decisões

## 2026-11-28 — Senha fica só no Firebase Auth

**Decisão:** o app não grava senha, nem nada derivado dela, em banco nenhum (Firestore, Room, DataStore). Quem guarda e valida a senha é só o Firebase Auth.

**Por quê:**
- O código gravava `password.hashCode()` no Firestore. `hashCode()` não é hash criptográfico: tem 32 bits, colide fácil, não usa salt e é rápido de propósito. Na prática, a senha ficava exposta.
- A validação era redundante: `signInWithEmailAndPassword` já lança exceção se a senha estiver errada. O Firebase guarda a senha com scrypt e salt.
- Ter duas fontes de verdade quebrava o login: depois de "esqueci minha senha", o Auth tinha a senha nova e o Firestore guardava o hash antigo, e o login respondia "Senha incorreta" para sempre.

**O que mudou no código:** saíram `FirestoreService.validatePassword` e `updateUserPassword`, e o campo `password` saiu de `saveUserData`. `AccountServiceImpl` deixou de depender de `FirestoreService`.

**Pendência manual:** apagar o campo `password` dos documentos `users` que já existem (no console do Firebase e no emulador).
