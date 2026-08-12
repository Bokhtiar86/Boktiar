package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.BroadcastDao
import com.example.data.entity.BroadcastListEntity
import com.example.data.entity.CampaignEntity
import com.example.data.entity.CampaignLogEntity
import com.example.data.entity.ContactEntity
import com.example.data.entity.MessageTemplateEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BroadcastListEntity::class,
        ContactEntity::class,
        CampaignEntity::class,
        CampaignLogEntity::class,
        MessageTemplateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun broadcastDao(): BroadcastDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "broadcast_database"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database.broadcastDao())
                    }
                }
            }

            suspend fun populateDatabase(dao: BroadcastDao) {
                // Pre-populate Broadcast Lists
                val list1Id = dao.insertList(
                    BroadcastListEntity(
                        name = "VIP Customers (গ্রাহক তালিকা)",
                        description = "Special clients for broadcast offers and updates",
                        colorHex = "#2196F3"
                    )
                )

                val list2Id = dao.insertList(
                    BroadcastListEntity(
                        name = "Staff & Team (স্টাফ গ্রুপ)",
                        description = "Internal announcements and media notices",
                        colorHex = "#4CAF50"
                    )
                )

                val list3Id = dao.insertList(
                    BroadcastListEntity(
                        name = "Students & Trainees",
                        description = "Course schedule and lecture audio notes",
                        colorHex = "#9C27B0"
                    )
                )

                // Pre-populate Contacts
                dao.insertContacts(
                    listOf(
                        ContactEntity(listId = list1Id, name = "Rahim Ahmed", phoneNumber = "+8801711223344", email = "rahim@example.com"),
                        ContactEntity(listId = list1Id, name = "Sultana Begum", phoneNumber = "+8801819876543", email = "sultana@example.com"),
                        ContactEntity(listId = list1Id, name = "Tanvir Hasan", phoneNumber = "+8801912345678", email = "tanvir@example.com"),
                        ContactEntity(listId = list2Id, name = "Karim Hossain", phoneNumber = "+8801700112233", email = "karim@company.com"),
                        ContactEntity(listId = list2Id, name = "Nusrat Jahan", phoneNumber = "+8801688776655", email = "nusrat@company.com"),
                        ContactEntity(listId = list3Id, name = "Arif Chowdhury", phoneNumber = "+8801555667788", email = "arif@edu.bd")
                    )
                )

                // Pre-populate Message Templates
                dao.insertTemplate(
                    MessageTemplateEntity(
                        title = "General Announcement (সাধারণ নোটিশ)",
                        content = "Dear {name}, Assalamu Alaikum! We have an important update regarding our upcoming program. Please check details.",
                        category = "Notice"
                    )
                )
                dao.insertTemplate(
                    MessageTemplateEntity(
                        title = "Discount Offer (অফার মেসেজ)",
                        content = "Hello {name}! Enjoy 20% discount on your next service. Valid until weekend. Reply YES to confirm.",
                        category = "Marketing"
                    )
                )
                dao.insertTemplate(
                    MessageTemplateEntity(
                        title = "Audio/Video Notice (অডিও নোটিশ)",
                        content = "Dear {name}, please listen to the attached audio announcement / watch video message carefully.",
                        category = "Media"
                    )
                )
            }
        }
    }
}
