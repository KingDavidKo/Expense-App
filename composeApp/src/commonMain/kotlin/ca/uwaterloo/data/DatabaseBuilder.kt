package ca.uwaterloo.data

import androidx.room.RoomDatabase

expect fun getDatabaseBuilder() : RoomDatabase.Builder<AppDatabase>

fun getRoomDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase {
    return builder.setDriver(androidx.sqlite.driver.bundled.BundledSQLiteDriver()).build()
}
