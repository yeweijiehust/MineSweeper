package com.example.minesweeper.domain.usecase

import com.example.minesweeper.domain.model.AppLanguage
import com.example.minesweeper.domain.repository.UserRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageUseCasesTest {

    @Test
    fun `change language invokes repository`() = runTest {
        val repository = mockk<UserRepository>(relaxed = true)
        val useCase = ChangeLanguageUseCase(repository)

        useCase(AppLanguage.SPANISH)

        coVerify(exactly = 1) { repository.setLanguage(AppLanguage.SPANISH) }
    }

    @Test
    fun `observe language returns flow from repository`() = runTest {
        val repository = mockk<UserRepository>()
        every { repository.language } returns flowOf(AppLanguage.CHINESE)

        val useCase = ObserveLanguageUseCase(repository)
        val language = useCase().first()

        assertEquals(AppLanguage.CHINESE, language)
    }
}