package com.example.minesweeper.di

import com.example.minesweeper.domain.repository.EconomyRepository
import com.example.minesweeper.domain.repository.GameRepository
import com.example.minesweeper.domain.repository.InventoryRepository
import com.example.minesweeper.domain.repository.LeaderboardRepository
import com.example.minesweeper.domain.repository.UserRepository
import com.example.minesweeper.domain.usecase.ChangeLanguageUseCase
import com.example.minesweeper.domain.usecase.CheckGameStatusUseCase
import com.example.minesweeper.domain.usecase.ConsumeItemUseCase
import com.example.minesweeper.domain.usecase.DailyCheckInUseCase
import com.example.minesweeper.domain.usecase.GenerateBoardUseCase
import com.example.minesweeper.domain.usecase.GetGameRecordsUseCase
import com.example.minesweeper.domain.usecase.GetLeaderboardUseCase
import com.example.minesweeper.domain.usecase.LoginUseCase
import com.example.minesweeper.domain.usecase.LogoutUseCase
import com.example.minesweeper.domain.usecase.ObserveCoinsUseCase
import com.example.minesweeper.domain.usecase.ObserveCurrentUserUseCase
import com.example.minesweeper.domain.usecase.ObserveInventoryUseCase
import com.example.minesweeper.domain.usecase.ObserveLanguageUseCase
import com.example.minesweeper.domain.usecase.PurchaseItemUseCase
import com.example.minesweeper.domain.usecase.RegisterUseCase
import com.example.minesweeper.domain.usecase.RevealCellUseCase
import com.example.minesweeper.domain.usecase.SaveGameRecordUseCase
import com.example.minesweeper.domain.usecase.SubmitLeaderboardScoreUseCase
import com.example.minesweeper.domain.usecase.SyncUserDataUseCase
import com.example.minesweeper.domain.usecase.ToggleFlagUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
object DomainModule {

    @Provides
    @ViewModelScoped
    fun provideGenerateBoardUseCase(): GenerateBoardUseCase = GenerateBoardUseCase()

    @Provides
    @ViewModelScoped
    fun provideRevealCellUseCase(): RevealCellUseCase = RevealCellUseCase()

    @Provides
    @ViewModelScoped
    fun provideToggleFlagUseCase(): ToggleFlagUseCase = ToggleFlagUseCase()

    @Provides
    @ViewModelScoped
    fun provideCheckGameStatusUseCase(): CheckGameStatusUseCase = CheckGameStatusUseCase()

    @Provides
    @ViewModelScoped
    fun provideSaveGameRecordUseCase(repository: GameRepository): SaveGameRecordUseCase = SaveGameRecordUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideGetGameRecordsUseCase(repository: GameRepository): GetGameRecordsUseCase = GetGameRecordsUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideGetLeaderboardUseCase(repository: LeaderboardRepository): GetLeaderboardUseCase = GetLeaderboardUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideLoginUseCase(repository: UserRepository): LoginUseCase = LoginUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideRegisterUseCase(repository: UserRepository): RegisterUseCase = RegisterUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideLogoutUseCase(repository: UserRepository): LogoutUseCase = LogoutUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideObserveCurrentUserUseCase(repository: UserRepository): ObserveCurrentUserUseCase = ObserveCurrentUserUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideDailyCheckInUseCase(repository: EconomyRepository): DailyCheckInUseCase = DailyCheckInUseCase(repository)

    @Provides
    @ViewModelScoped
    fun providePurchaseItemUseCase(
        economyRepository: EconomyRepository,
        inventoryRepository: InventoryRepository
    ): PurchaseItemUseCase = PurchaseItemUseCase(economyRepository, inventoryRepository)

    @Provides
    @ViewModelScoped
    fun provideObserveCoinsUseCase(repository: EconomyRepository): ObserveCoinsUseCase = ObserveCoinsUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideObserveInventoryUseCase(repository: InventoryRepository): ObserveInventoryUseCase = ObserveInventoryUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideConsumeItemUseCase(repository: InventoryRepository): ConsumeItemUseCase = ConsumeItemUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideSyncUserDataUseCase(
        economyRepository: EconomyRepository,
        inventoryRepository: InventoryRepository
    ): SyncUserDataUseCase = SyncUserDataUseCase(economyRepository, inventoryRepository)

    @Provides
    @ViewModelScoped
    fun provideChangeLanguageUseCase(repository: UserRepository): ChangeLanguageUseCase = ChangeLanguageUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideObserveLanguageUseCase(repository: UserRepository): ObserveLanguageUseCase = ObserveLanguageUseCase(repository)

    @Provides
    @ViewModelScoped
    fun provideSubmitLeaderboardScoreUseCase(repository: LeaderboardRepository): SubmitLeaderboardScoreUseCase = SubmitLeaderboardScoreUseCase(repository)
}