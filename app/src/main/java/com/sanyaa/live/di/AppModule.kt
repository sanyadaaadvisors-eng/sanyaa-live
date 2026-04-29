package com.sanyaa.live.di

import com.sanyaa.live.data.repository.CartRepository
import com.sanyaa.live.data.repository.ProductRepository
import com.sanyaa.live.data.repository.WishlistRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideProductRepository(): ProductRepository = ProductRepository()

    @Provides
    @Singleton
    fun provideCartRepository(): CartRepository = CartRepository()

    @Provides
    @Singleton
    fun provideWishlistRepository(): WishlistRepository = WishlistRepository()
}
