package com.mydailybudget.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mydailybudget.data.local.dao.BudgetDao
import com.mydailybudget.data.local.dao.CategoryDao
import com.mydailybudget.data.local.dao.TransactionDao
import com.mydailybudget.data.local.entity.BudgetEntity
import com.mydailybudget.data.local.entity.CategoryEntity
import com.mydailybudget.data.local.entity.TransactionEntity
import com.mydailybudget.domain.model.TransactionType

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
}

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, BudgetEntity::class],
    version = 5,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS budgets (" +
                    "categoryId INTEGER NOT NULL PRIMARY KEY, " +
                    "monthlyAmount REAL NOT NULL, " +
                    "createdAt INTEGER NOT NULL)"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mydailybudget.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(PrepopulateCallback())
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }

    private class PrepopulateCallback : Callback() {
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            val cursor = db.query("SELECT COUNT(*) FROM categories")
            cursor.moveToFirst()
            val count = cursor.getInt(0)
            cursor.close()
            if (count == 0) {
                insertDefaults(db)
            }
        }

        private fun insertDefaults(db: SupportSQLiteDatabase) {
            val now = System.currentTimeMillis()

            val expenseCategories = listOf(
                Triple("Renta", "home", "#9C27B0"),
                Triple("Despensa", "shopping_cart", "#4CAF50"),
                Triple("Gasolina", "directions_car", "#2196F3"),
                Triple("Agua", "water_drop", "#00BCD4"),
                Triple("Luz", "bolt", "#FFC107"),
                Triple("Internet", "wifi", "#3F51B5"),
                Triple("Comida", "restaurant", "#FF9800"),
                Triple("Entretenimiento", "star", "#E91E63")
            )

            val incomeCategories = listOf(
                Triple("Nómina", "account_balance_wallet", "#00C853"),
                Triple("Freelance", "laptop", "#00BFA5")
            )

            expenseCategories.forEach { (name, icon, color) ->
                db.execSQL(
                    "INSERT INTO categories (name, iconName, colorHex, type, isDefault, createdAt) VALUES (?, ?, ?, 'EXPENSE', 1, ?)",
                    arrayOf<Any>(name, icon, color, now)
                )
            }

            incomeCategories.forEach { (name, icon, color) ->
                db.execSQL(
                    "INSERT INTO categories (name, iconName, colorHex, type, isDefault, createdAt) VALUES (?, ?, ?, 'INCOME', 1, ?)",
                    arrayOf<Any>(name, icon, color, now)
                )
            }
        }
    }
}
