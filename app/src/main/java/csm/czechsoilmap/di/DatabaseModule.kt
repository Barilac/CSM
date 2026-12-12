package csm.czechsoilmap.di

import android.content.Context
import androidx.room.Room
import csm.czechsoilmap.data.local.AppDatabase
import csm.czechsoilmap.data.local.dao.FieldPhotoDao
import csm.czechsoilmap.data.local.dao.FieldRecordDao
import csm.czechsoilmap.data.local.dao.TransectTrackDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "csm_field_database.db"
        ).fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideFieldRecordDao(database: AppDatabase): FieldRecordDao {
        return database.fieldRecordDao()
    }

    @Provides
    fun provideTransectTrackDao(database: AppDatabase): TransectTrackDao {
        return database.transectTrackDao()
    }

    @Provides
    fun provideFieldPhotoDao(database: AppDatabase): FieldPhotoDao {
        return database.fieldPhotoDao()
    }
}
