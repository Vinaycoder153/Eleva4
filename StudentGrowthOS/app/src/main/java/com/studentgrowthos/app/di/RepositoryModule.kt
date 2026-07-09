package com.studentgrowthos.app.di

import com.studentgrowthos.app.data.repository.*
import com.studentgrowthos.app.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
    @Binds abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository
    @Binds abstract fun bindAttendanceRepository(impl: AttendanceRepositoryImpl): AttendanceRepository
    @Binds abstract fun bindHabitRepository(impl: HabitRepositoryImpl): HabitRepository
    @Binds abstract fun bindDsaRepository(impl: DsaRepositoryImpl): DsaRepository
    @Binds abstract fun bindAiRepository(impl: AiRepositoryImpl): AiRepository
}
