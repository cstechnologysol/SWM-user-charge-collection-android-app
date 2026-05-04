package com.pos.data.di

import android.content.Context
import android.content.Context.MODE_PRIVATE
import androidx.room.Room
import com.pos.data.db.AppDatabase
import com.pos.data.network.ApiService
import com.pos.data.network.ServerConnection
import com.pos.ui.contextutils.printer.MyPrinter
import com.pos.ui.contextutils.tts.TTSHelper
import com.pos.utils.AppData
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {


    @Provides
    @Singleton
    fun apiService(@ApplicationContext context: Context): ApiService =
        ServerConnection(context).buildConnection(ApiService::class.java)

    @Provides
    @Singleton
    fun provideMyPrinter(@ApplicationContext context: Context) = MyPrinter(context)

    @Provides
    @Singleton
    fun provideTTSHelper(@ApplicationContext context: Context) = TTSHelper(context)

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context) = Room.databaseBuilder(
        context,
        AppDatabase::class.java, AppData.DB_NAME
    ).build()

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context) =
        context.getSharedPreferences(context.packageName, MODE_PRIVATE)

}