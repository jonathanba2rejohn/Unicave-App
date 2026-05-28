package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ------------------------------------------
// 📄 DATABASE ENTITIES
// ------------------------------------------

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val nickname: String = "",
    val matricNumber: String = "",
    val onboarded: Boolean = false,
    val steezeScore: Int = 100,
    val tokenBalance: Int = 50,
    val isPremium: Boolean = false,
    val bio: String = "Life inside UNICAVE",
    val department: String = "Computer Science",
    val isAgentConfigured: Boolean = false,
    val agentTaskSelection: String = "Auto-Sniper Thrift Deals", // Auto-Sniper, Study Matcher, Mixtape Scraper
    val languagePreference: String = "Nigerian Pidgin",
    val isCampusVendor: Boolean = false,
    val isFaceRegistered: Boolean = false,
    val encryptedFaceToken: String = "",
    val badgesHeldStr: String = "" // "Rizzard of Oz", "Rizz Queen", "Rizz King"
)

@Entity(tableName = "direct_messages")
data class DirectMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String,
    val recipient: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isSnap: Boolean = false,
    val snapType: String = "", // "photo", "video"
    val isOpened: Boolean = false,
    val isScreenshot: Boolean = false,
    val mediaSeed: Int = 0
)

@Entity(tableName = "feed_posts")
data class FeedPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val author: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val hypesCount: Int = 0,
    val repostsCount: Int = 0,
    val containsPoll: Boolean = false,
    val pollQuestion: String = "",
    val optA: String = "",
    val optB: String = "",
    val optAVotes: Int = 0,
    val optBVotes: Int = 0,
    val isRepost: Boolean = false,
    val originalAuthor: String? = null,
    val commentsJson: String = "[]", // JSON serialized string of FeedComment
    val hashtags: String = "" // Space-separated hashtags
)

data class FeedComment(
    val author: String,
    val commentText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val taggedUser: String? = null
)

@Entity(tableName = "thrift_items")
data class ThriftItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val price: Int,
    val category: String, // Steeze Fashion, Tech & Gear, Books, Hostel Essentials
    val desc: String,
    val venue: String, // Main Library Cafe, Chinedu Hostel Lounge, SUB Square, Wing B Cafeteria
    val seller: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "campus_notifications")
data class CampusNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val category: String = "General", // News letter, Aproko Hub, parties, kickback and hangouts, Educational seminar, Challenges daily/weekly or weekends
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_rooms")
data class StudyRoom(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val capacity: Int,
    val vibe: String,
    val membersJson: String = "[]" // list of strings
)

@Entity(tableName = "user_skills")
data class UserSkill(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val offered: String,
    val wanted: String,
    val contact: String,
    val user: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "group_chats")
data class GroupChat(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val creatorUsername: String, // First admin
    val membersCsv: String,     // Comma-separated usernames or matric numbers, e.g. "@me,@sodiq_codm"
    val adminsCsv: String,      // Comma-separated admin usernames, e.g. "@me"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "group_messages")
data class GroupMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val senderUsername: String,
    val senderMatric: String = "",
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

// ------------------------------------------
// ⚔️ ROOM DAOS
// ------------------------------------------

@Dao
interface UnicaveDao {
    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("SELECT * FROM direct_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<DirectMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: DirectMessage)

    @Update
    suspend fun updateMessage(message: DirectMessage)

    @Query("SELECT * FROM feed_posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<FeedPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: FeedPost)

    @Update
    suspend fun updatePost(post: FeedPost)

    @Query("SELECT * FROM thrift_items ORDER BY timestamp DESC")
    fun getAllThriftItems(): Flow<List<ThriftItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThriftItem(item: ThriftItem)

    @Query("DELETE FROM thrift_items WHERE id = :id")
    suspend fun deleteThriftItem(id: Int)

    @Query("SELECT * FROM campus_notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<CampusNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: CampusNotification)

    @Query("SELECT * FROM study_rooms ORDER BY name ASC")
    fun getAllStudyRooms(): Flow<List<StudyRoom>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyRoom(room: StudyRoom)

    @Query("SELECT * FROM user_skills ORDER BY timestamp DESC")
    fun getAllSkills(): Flow<List<UserSkill>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: UserSkill)

    @Query("SELECT * FROM group_chats ORDER BY timestamp DESC")
    fun getAllGroupChats(): Flow<List<GroupChat>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupChat(groupChat: GroupChat)

    @Update
    suspend fun updateGroupChat(groupChat: GroupChat)

    @Query("SELECT * FROM group_messages WHERE groupId = :groupId ORDER BY timestamp ASC")
    fun getGroupMessages(groupId: Int): Flow<List<GroupMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupMessage(message: GroupMessage)

    @Query("DELETE FROM group_chats WHERE id = :id")
    suspend fun deleteGroupChat(id: Int)
}

// ------------------------------------------
// 🗄️ DATABASE HOLDER
// ------------------------------------------

@Database(
    entities = [
        UserProfile::class,
        DirectMessage::class,
        FeedPost::class,
        ThriftItem::class,
        CampusNotification::class,
        StudyRoom::class,
        UserSkill::class,
        GroupChat::class,
        GroupMessage::class
    ],
    version = 2,
    exportSchema = false
)
abstract class UnicaveDatabase : RoomDatabase() {
    abstract fun dao(): UnicaveDao
}

// ------------------------------------------
// 🏛️ REPOSITORY IMPLEMENTATION
// ------------------------------------------

class UnicaveRepository(private val dao: UnicaveDao) {
    val userProfile: Flow<UserProfile?> = dao.getUserProfile()
    val allMessages: Flow<List<DirectMessage>> = dao.getAllMessages()
    val allPosts: Flow<List<FeedPost>> = dao.getAllPosts()
    val allThriftItems: Flow<List<ThriftItem>> = dao.getAllThriftItems()
    val allNotifications: Flow<List<CampusNotification>> = dao.getAllNotifications()
    val allStudyRooms: Flow<List<StudyRoom>> = dao.getAllStudyRooms()
    val allSkills: Flow<List<UserSkill>> = dao.getAllSkills()
    val allGroupChats: Flow<List<GroupChat>> = dao.getAllGroupChats()

    fun getGroupMessages(groupId: Int): Flow<List<GroupMessage>> {
        return dao.getGroupMessages(groupId)
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        dao.insertUserProfile(profile)
    }

    suspend fun updateMessage(message: DirectMessage) {
        dao.updateMessage(message)
    }

    suspend fun sendDirectMessage(recipient: String, content: String, isSnap: Boolean = false, snapType: String = "", mediaSeed: Int = 0) {
        val msg = DirectMessage(
            sender = "Me",
            recipient = recipient,
            content = content,
            isSnap = isSnap,
            snapType = snapType,
            mediaSeed = mediaSeed
        )
        dao.insertMessage(msg)
    }

    suspend fun createPost(content: String, question: String? = null, optA: String? = null, optB: String? = null, hashtags: String = "") {
        val post = FeedPost(
            author = "Me",
            content = content,
            containsPoll = question != null,
            pollQuestion = question ?: "",
            optA = optA ?: "",
            optB = optB ?: "",
            hashtags = hashtags
        )
        dao.insertPost(post)
    }

    suspend fun insertNotification(notification: CampusNotification) {
        dao.insertNotification(notification)
    }

    suspend fun createMarketItem(title: String, price: Int, category: String, desc: String, venue: String, seller: String) {
        val item = ThriftItem(
            title = title,
            price = price,
            category = category,
            desc = desc,
            venue = venue,
            seller = seller
        )
        dao.insertThriftItem(item)
    }

    suspend fun deleteMarketItem(id: Int) {
        dao.deleteThriftItem(id)
    }

    suspend fun createStudyRoom(name: String, cat: String, capacity: Int, vibe: String) {
        val room = StudyRoom(
            name = name,
            category = cat,
            capacity = capacity,
            vibe = vibe
        )
        dao.insertStudyRoom(room)
    }

    suspend fun createSkill(title: String, category: String, offered: String, wanted: String, contact: String, user: String) {
        val skill = UserSkill(
            title = title,
            category = category,
            offered = offered,
            wanted = wanted,
            contact = contact,
            user = user
        )
        dao.insertSkill(skill)
    }

    suspend fun updatePost(post: FeedPost) {
        dao.updatePost(post)
    }

    suspend fun insertPost(post: FeedPost) {
        dao.insertPost(post)
    }

    suspend fun createGroupChat(name: String, description: String, creator: String, members: List<String>): GroupChat {
        val membersStr = (members + creator).distinct().filter { it.isNotBlank() }.joinToString(",")
        val group = GroupChat(
            name = name,
            description = description,
            creatorUsername = creator,
            membersCsv = membersStr,
            adminsCsv = creator
        )
        dao.insertGroupChat(group)
        return group
    }

    suspend fun insertGroupChat(groupChat: GroupChat) {
        dao.insertGroupChat(groupChat)
    }

    suspend fun updateGroupChat(groupChat: GroupChat) {
        dao.updateGroupChat(groupChat)
    }

    suspend fun sendGroupMessage(groupId: Int, sender: String, content: String, matric: String = "") {
        val msg = GroupMessage(
            groupId = groupId,
            senderUsername = sender,
            senderMatric = matric,
            content = content
        )
        dao.insertGroupMessage(msg)
    }

    suspend fun deleteGroupChat(id: Int) {
        dao.deleteGroupChat(id)
    }
}
