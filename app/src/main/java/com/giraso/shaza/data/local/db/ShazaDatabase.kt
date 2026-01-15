package com.giraso.shaza.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.giraso.shaza.data.local.dao.ClientDao
import com.giraso.shaza.data.local.dao.GarmentDao
import com.giraso.shaza.data.local.dao.RentalDao
import com.giraso.shaza.data.local.entity.ClientEntity
import com.giraso.shaza.data.local.entity.GarmentEntity
import com.giraso.shaza.data.local.entity.RentalEntity
import com.giraso.shaza.data.local.entity.RentalItemEntity

@Database(
    entities = [
        GarmentEntity::class,
        ClientEntity::class,
        RentalEntity::class,
        RentalItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ShazaDatabase : RoomDatabase() {
    abstract fun garmentDao(): GarmentDao
    abstract fun clientDao(): ClientDao
    abstract fun rentalDao(): RentalDao

    companion object {
        const val DATABASE_NAME = "shaza_db"
    }
}
