package ru.strebkov.fincalc.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.reactivex.Scheduler
import io.reactivex.schedulers.Schedulers
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.strebkov.fincalc.data.local.RateDao
import ru.strebkov.fincalc.data.local.RateDatabase
import ru.strebkov.fincalc.data.remote.CbrApi
import ru.strebkov.fincalc.data.repo.RateRepository
import ru.strebkov.fincalc.data.repo.RateRepositoryImpl
import ru.strebkov.fincalc.domain.LoanCalculator
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ComputationScheduler

@Module
@InstallIn(SingletonComponent::class)
object RxModule {
    @Provides
    @ComputationScheduler
    fun computation(): Scheduler = Schedulers.computation()
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val TIMEOUT_SECONDS = 15L

    @Provides
    @Singleton
    fun okHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    @Provides
    @Singleton
    fun cbrApi(client: OkHttpClient): CbrApi = Retrofit.Builder()
        .baseUrl("https://www.cbr-xml-daily.ru/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(CbrApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun db(@ApplicationContext ctx: Context): RateDatabase =
        Room.databaseBuilder(ctx, RateDatabase::class.java, "fincalc.db").build()

    @Provides
    fun rateDao(db: RateDatabase): RateDao = db.rateDao()

    @Provides
    @IoDispatcher
    fun io(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    fun loanCalculator(): LoanCalculator = LoanCalculator()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun rateRepository(impl: RateRepositoryImpl): RateRepository
}
