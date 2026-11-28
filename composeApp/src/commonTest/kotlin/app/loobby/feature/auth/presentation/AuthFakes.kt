package app.loobby.feature.auth.presentation

import app.loobby.core.analytics.AnalyticsTracker
import app.loobby.core.analytics.CrashReporter
import app.loobby.core.storage.StoredTokens
import app.loobby.feature.auth.data.model.AuthResponse
import app.loobby.feature.auth.data.model.UserMeResponse
import app.loobby.feature.auth.data.model.UserProfileResponse
import app.loobby.feature.auth.domain.model.AuthSession
import app.loobby.feature.auth.domain.repository.AuthRepository
import app.loobby.feature.auth.domain.usecase.ChangePasswordUseCase
import app.loobby.feature.auth.domain.usecase.DeleteAccountUseCase
import app.loobby.feature.auth.domain.usecase.ForgotPasswordUseCase
import app.loobby.feature.auth.domain.usecase.GetProfileUseCase
import app.loobby.feature.auth.domain.usecase.InitializeAnonymousUseCase
import app.loobby.feature.auth.domain.usecase.IsAnonymousUseCase
import app.loobby.feature.auth.domain.usecase.LoginUseCase
import app.loobby.feature.auth.domain.usecase.LoginWithGoogleUseCase
import app.loobby.feature.auth.domain.usecase.LogoutUseCase
import app.loobby.feature.auth.domain.usecase.RecoverAnonymousUseCase
import app.loobby.feature.auth.domain.usecase.RegisterUseCase
import app.loobby.feature.auth.domain.usecase.ResendVerificationUseCase
import app.loobby.feature.auth.domain.usecase.UpdateProfileUseCase
import app.loobby.feature.auth.domain.usecase.UploadAvatarUseCase
import app.loobby.feature.notifications.domain.repository.DeviceTokenRepository
import app.loobby.feature.notifications.domain.usecase.RegisterDeviceTokenUseCase
import app.loobby.feature.notifications.domain.usecase.UnregisterDeviceTokenUseCase
import app.loobby.feature.notifications.platform.PushPlatform
import app.loobby.feature.notifications.platform.PushTokenProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle

/*
 * Os fakes dos testes das ViewModels de conta: um anônimo que ainda não escolheu apelido,
 * e as duas ViewModels montadas em volta dele, com o perfil já carregado.
 */

/** A ProfileViewModel do [repository], no relógio do teste. */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun TestScope.profileViewModel(repository: AuthRepository): ProfileViewModel {
    val vm = ProfileViewModel(
        getProfileUseCase = GetProfileUseCase(repository),
        updateProfileUseCase = UpdateProfileUseCase(repository),
        uploadAvatarUseCase = UploadAvatarUseCase(repository),
        logoutUseCase = LogoutUseCase(repository),
        recoverAnonymousUseCase = RecoverAnonymousUseCase(repository),
        initializeAnonymousUseCase = InitializeAnonymousUseCase(repository),
        authRepository = repository,
        changePasswordUseCase = ChangePasswordUseCase(repository),
        deleteAccountUseCase = DeleteAccountUseCase(repository),
        unregisterDeviceTokenUseCase = UnregisterDeviceTokenUseCase(UnusedDeviceTokens),
        pushTokenProvider = UnusedPushTokens,
        analytics = AnalyticsTracker { },
        crashReporter = CrashReporter { },
        dispatcher = StandardTestDispatcher(testScheduler),
    )
    advanceUntilIdle()
    return vm
}

/** A AuthViewModel do [repository], no relógio do teste: é dela o perfil que o shell lê. */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun TestScope.authViewModel(repository: AuthRepository): AuthViewModel {
    val vm = AuthViewModel(
        initializeAnonymousUseCase = InitializeAnonymousUseCase(repository),
        isAnonymousUseCase = IsAnonymousUseCase(repository),
        loginUseCase = LoginUseCase(repository),
        loginWithGoogleUseCase = LoginWithGoogleUseCase(repository),
        registerUseCase = RegisterUseCase(repository),
        getProfileUseCase = GetProfileUseCase(repository),
        authRepository = repository,
        resendVerificationUseCase = ResendVerificationUseCase(repository),
        forgotPasswordUseCase = ForgotPasswordUseCase(repository),
        registerDeviceTokenUseCase = RegisterDeviceTokenUseCase(UnusedDeviceTokens),
        analytics = AnalyticsTracker { },
        crashReporter = CrashReporter { },
        dispatcher = StandardTestDispatcher(testScheduler),
    )
    advanceUntilIdle()
    return vm
}

/**
 * Fake Repository: o perfil de um anônimo que ainda não escolheu apelido. Como o de
 * verdade, avisa em [profileUpdates] cada perfil salvo.
 *
 * `savedDisplaynames` é o espião: o que chegou à API pelo `updateProfile`.
 */
internal class FakeProfileRepository(private val failUpdate: Boolean = false) : AuthRepository {

    private var profile = UserMeResponse(
        id = "u1",
        username = "user_abc123",
        displayname = "user_abc123",
        isAnonymous = true,
        roles = emptyList(),
    )

    private val saved = MutableSharedFlow<UserProfileResponse>(extraBufferCapacity = 8)

    val savedDisplaynames = mutableListOf<String?>()

    override val storedTokensFlow: Flow<StoredTokens?> = MutableStateFlow(null)

    override val sessionFlow: Flow<AuthSession?> = MutableStateFlow(null)

    override val profileUpdates: Flow<UserProfileResponse> = saved.asSharedFlow()

    override suspend fun initializeAnonymousIfNeeded(): AuthSession =
        AuthSession(userId = profile.id, username = profile.username, roles = profile.roles, isAnonymous = true)

    override suspend fun isAnonymous(): Boolean = profile.isAnonymous

    override suspend fun getProfile(): UserMeResponse = profile

    override suspend fun updateProfile(username: String?, displayname: String?): UserProfileResponse {
        if (failUpdate) error("500 Internal Server Error")
        savedDisplaynames += displayname
        profile = profile.copy(displayname = displayname ?: profile.displayname)
        return savedProfile()
    }

    override suspend fun uploadAvatar(imageBytes: ByteArray, fileName: String): UserProfileResponse {
        profile = profile.copy(avatarUrl = "https://cdn.test/avatars/$fileName")
        return savedProfile()
    }

    private fun savedProfile(): UserProfileResponse =
        UserProfileResponse(
            id = profile.id,
            username = profile.username,
            displayname = profile.displayname,
            avatarUrl = profile.avatarUrl,
        ).also { saved.tryEmit(it) }

    // ── Não usados nestes testes ───────────────────────────────────────────
    override suspend fun login(email: String, password: String): AuthResponse = notUsed()
    override suspend fun loginWithGoogle(idToken: String): AuthResponse = notUsed()
    override suspend fun register(email: String, password: String): AuthResponse = notUsed()
    override suspend fun currentUserId(): String? = notUsed()
    override suspend fun saveAnonymousToken(anonymousToken: String) = notUsed()
    override suspend fun getSavedAnonymousToken(): String? = notUsed()
    override suspend fun clearSavedAnonymousToken() = notUsed()
    override suspend fun logout() = notUsed()
    override suspend fun refreshIfPossible(): AuthSession? = notUsed()
    override suspend fun recoverAnonymous(anonymousToken: String): AuthSession = notUsed()
    override suspend fun resendVerification() = notUsed()
    override suspend fun forgotPassword(email: String) = notUsed()
    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ) = notUsed()
    override suspend fun deleteAccount(password: String) = notUsed()
}

internal object UnusedDeviceTokens : DeviceTokenRepository {
    override suspend fun registerCurrentToken(): String? = notUsed()
    override suspend fun unregister(token: String) = notUsed()
}

internal object UnusedPushTokens : PushTokenProvider {
    override val platform = PushPlatform.IOS
    override suspend fun getToken(): String? = notUsed()
}

private fun notUsed(): Nothing =
    throw NotImplementedError("Este método do Fake não foi usado por estes testes.")
