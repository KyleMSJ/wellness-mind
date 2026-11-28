# Wellness Mind (TCC)
App Android em Kotlin + Jetpack Compose, MVVM, Hilt, Room (fonte de verdade).
Firebase Auth só para identidade. SEM Firestore no MVP. Prazo: março/2027.
Leia docs/ARQUITETURA.md antes de qualquer mudança estrutural.

## Regras de escopo
O app NÃO diagnostica, NÃO prevê transtornos, NÃO afirma eficácia clínica,
NÃO usa wearables/sensores/localização, NÃO tem profissionais de saúde,
NÃO usa IA generativa. Textos da UI: tom neutro + aviso de que é ferramenta
de organização pessoal, não serviço de saúde.

## Como trabalhar
- Eu sou dev mobile júnior: explique cada mudança e o porquê, em tom informal.
- Antes de mexer em código: mostre o plano e espere meu OK.
- Mudanças pequenas, um assunto por vez. Não misture atualização de versões com features.
- Nunca diga que algo está pronto sem build ou teste que comprove.
- Registre decisões em docs/DECISOES.md.

## Comandos
- Build: ./gradlew assembleDebug
- Testes unitários: ./gradlew testDebugUnitTest
- Testes instrumentados (precisam de emulador, eu rodo): ./gradlew connectedDebugAndroidTest