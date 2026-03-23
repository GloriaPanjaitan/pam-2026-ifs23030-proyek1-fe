package org.delcom.blog.module

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.delcom.blog.network.BlogAppContainer
import org.delcom.blog.network.BlogRepository
import org.delcom.blog.prefs.AuthTokenPref
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideBlogAppContainer(): BlogAppContainer {
        return BlogAppContainer()
    }

    @Provides
    @Singleton
    fun provideBlogRepository(container: BlogAppContainer): BlogRepository {
        return container.repository
    }

    @Provides
    @Singleton
    fun provideAuthTokenPref(@ApplicationContext context: Context): AuthTokenPref {
        return AuthTokenPref(context)
    }
}