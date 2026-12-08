package ifsp.project.welnessmind.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ifsp.project.welnessmind.BuildConfig
import javax.inject.Singleton

// Portas definidas em firebase.json
private const val AUTH_EMULATOR_PORT = 9099
private const val FIRESTORE_EMULATOR_PORT = 8080

@Module // Indica que esta classe é um módulo Hilt
@InstallIn(SingletonComponent::class) // vive enquanto o processo do app viver
object FirebaseModule {

    // @Singleton: criado uma única vez por processo, então o useEmulator roda uma vez só,
    // antes de qualquer uso, e não roda de novo quando a Activity é recriada.
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth =
        FirebaseAuth.getInstance().apply {
            if (BuildConfig.USE_FIREBASE_EMULATOR) {
                useEmulator(BuildConfig.FIREBASE_EMULATOR_HOST, AUTH_EMULATOR_PORT)
            }
        }

    // Auth e Firestore andam juntos: um usuário do emulador não é aceito pelo Firestore real.
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance().apply {
            if (BuildConfig.USE_FIREBASE_EMULATOR) {
                useEmulator(BuildConfig.FIREBASE_EMULATOR_HOST, FIRESTORE_EMULATOR_PORT)
            }
        }
}
