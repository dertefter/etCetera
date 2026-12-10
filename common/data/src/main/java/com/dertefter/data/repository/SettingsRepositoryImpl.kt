package com.dertefter.data.repository

import com.dertefter.data.datasource.local.LocalDataSource
import kotlinx.coroutines.flow.Flow
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@Inject
class SettingsRepositoryImpl(
    private val localDataSource: LocalDataSource
) : SettingsRepository {

    override val animatedEmoji: Flow<Boolean> = localDataSource.animatedEmoji

    override suspend fun updateAnimatedEmoji(value: Boolean) {
        localDataSource.updateAnimatedEmoji(value)
    }

    override val skipOnBoarding: Flow<Boolean> = localDataSource.skipOnBoarding

    override suspend fun updateSkipOnBoarding(value: Boolean) {
        localDataSource.updateSkipOnBoarding(value)
    }

    override val darkTheme: Flow<Boolean?> = localDataSource.darkTheme

    override suspend fun updateDarkTheme(darkTheme: Boolean?) {
        localDataSource.updateDarkTheme(darkTheme)
    }

    override val postContained: Flow<Boolean> = localDataSource.postContained

    override suspend fun updatePostContained(value: Boolean) {
        localDataSource.updatePostContained(value)
    }

    override val postShowUsername: Flow<Boolean> = localDataSource.postShowUsername

    override suspend fun updatePostShowUsername(value: Boolean) {
        localDataSource.updatePostShowUsername(value)
    }

    override val postSwapDateAndUsername: Flow<Boolean> = localDataSource.postSwapDateAndUsername

    override suspend fun updatePostSwapDateAndUsername(value: Boolean) {
        localDataSource.updatePostSwapDateAndUsername(value)
    }

    override val navFloating: Flow<Boolean> = localDataSource.navFloating

    override suspend fun updateNavFloating(value: Boolean) {
        localDataSource.updateNavFloating(value)
    }

    override val navLabeled: Flow<Boolean> = localDataSource.navLabeled

    override suspend fun updateNavLabeled(value: Boolean) {
        localDataSource.updateNavLabeled(value)
    }

    override val navBlurred: Flow<Boolean> = localDataSource.navBlurred

    override suspend fun updateNavBlurred(value: Boolean) {
        localDataSource.updateNavBlurred(value)
    }

    override val appBarBlurred: Flow<Boolean> = localDataSource.appBarBlurred

    override suspend fun updateAppBarBlurred(value: Boolean) {
        localDataSource.updateAppBarBlurred(value)
    }

    override val appBarFaded: Flow<Boolean?> = localDataSource.appBarFaded

    override suspend fun updateAppBarFaded(value: Boolean?) {
        localDataSource.updateAppBarFaded(value)
    }
}
