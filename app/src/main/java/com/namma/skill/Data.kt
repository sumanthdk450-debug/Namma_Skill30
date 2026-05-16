package com.namma.skill

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseName: String,
    val tradeCategory: String,
    val duration: String,
    val durationMonths: Int,
    val startDate: Long,
    val endDate: Long,
    val registrationDeadline: Long,
    val eligibility: String,
    val hasJobGuarantee: Boolean,
    val jobGuaranteeDetails: String?,
    val centerName: String,
    val centerAddress: String,
    val centerLatitude: Double,
    val centerLongitude: Double,
    val district: String,
    val courseDescription: String,
    val seatsAvailable: Int,
    val totalSeats: Int,
    val certificationOffered: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "skill_centers")
data class SkillCenter(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val centerName: String,
    val centerType: String,
    val address: String,
    val district: String,
    val state: String,
    val pincode: String,
    val latitude: Double,
    val longitude: Double,
    val contactNumber: String,
    val email: String,
    val website: String?,
    val tradesOffered: String,
    val facilities: String,
    val isVerified: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "applications")
data class Application(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: Long,
    val courseName: String,
    val centerName: String,
    val applicantName: String,
    val applicantAge: Int,
    val applicantGender: String,
    val applicantEducation: String,
    val applicantPhone: String,
    val applicantEmail: String,
    val applicantAddress: String,
    val applicationStatus: String,
    val applicationDate: Long = System.currentTimeMillis(),
    val candidateSummary: String,
    val notes: String?
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Long = 1,
    val fullName: String,
    val age: Int,
    val gender: String,
    val phoneNumber: String,
    val email: String,
    val address: String,
    val district: String,
    val state: String,
    val pincode: String,
    val education: String,
    val hasAadhaar: Boolean,
    val hasBankAccount: Boolean,
    val preferredTrades: String,
    val preferredDuration: String,
    val profilePicturePath: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_trades")
data class FavoriteTrade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tradeName: String,
    val enableNotifications: Boolean = true,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "success_stories")
data class SuccessStory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val age: Int,
    val village: String,
    val district: String,
    val courseTaken: String,
    val tradeCategory: String,
    val centerName: String,
    val completionYear: Int,
    val currentJobTitle: String,
    val companyName: String,
    val monthlySalary: String?,
    val storyText: String,
    val quote: String?,
    val photoPath: String?,
    val videoPath: String?,
    val isVerified: Boolean = true,
    val likes: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses WHERE isActive = 1 ORDER BY startDate ASC")
    fun getAllActiveCoursesFlow(): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE isActive = 1 ORDER BY startDate ASC")
    suspend fun getAllActiveCourses(): List<Course>

    @Query("SELECT * FROM courses WHERE id = :courseId")
    suspend fun getCourseById(courseId: Long): Course?

    @Query("SELECT * FROM courses WHERE tradeCategory = :trade AND isActive = 1 ORDER BY startDate ASC")
    suspend fun getCoursesByTrade(trade: String): List<Course>

    @Query("""
        SELECT * FROM courses
        WHERE isActive = 1
        AND (:trade IS NULL OR tradeCategory = :trade)
        AND (:jobGuarantee IS NULL OR hasJobGuarantee = :jobGuarantee)
        AND (:durationType IS NULL OR
            (:durationType = 'Short-term' AND durationMonths < 6) OR
            (:durationType = 'Long-term' AND durationMonths >= 6))
        AND (:query = '' OR courseName LIKE '%' || :query || '%' OR tradeCategory LIKE '%' || :query || '%' OR centerName LIKE '%' || :query || '%')
        ORDER BY startDate ASC
    """)
    suspend fun getFilteredCourses(trade: String?, jobGuarantee: Boolean?, durationType: String?, query: String): List<Course>

    @Query("SELECT COUNT(*) FROM courses WHERE isActive = 1")
    suspend fun getActiveCourseCount(): Int

    @Query("SELECT * FROM courses WHERE tradeCategory = :trade AND createdAt >= :since")
    suspend fun getNewCoursesForTrade(trade: String, since: Long): List<Course>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<Course>)

    @Update suspend fun updateCourse(course: Course)
    @Delete suspend fun deleteCourse(course: Course)
}

@Dao
interface SkillCenterDao {
    @Query("SELECT * FROM skill_centers WHERE isVerified = 1 ORDER BY centerName")
    fun getAllCentersFlow(): Flow<List<SkillCenter>>

    @Query("SELECT * FROM skill_centers WHERE isVerified = 1 ORDER BY centerName")
    suspend fun getAllCenters(): List<SkillCenter>

    @Query("SELECT * FROM skill_centers WHERE id = :centerId")
    suspend fun getCenterById(centerId: Long): SkillCenter?

    @Query("SELECT * FROM skill_centers WHERE district = :district")
    suspend fun getCentersByDistrict(district: String): List<SkillCenter>

    @Query("SELECT * FROM skill_centers WHERE centerName LIKE '%' || :query || '%' OR address LIKE '%' || :query || '%' OR district LIKE '%' || :query || '%' OR tradesOffered LIKE '%' || :query || '%'")
    suspend fun searchCenters(query: String): List<SkillCenter>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCenters(centers: List<SkillCenter>)
}

@Dao
interface ApplicationDao {
    @Query("SELECT * FROM applications ORDER BY applicationDate DESC")
    fun getAllApplicationsFlow(): Flow<List<Application>>

    @Query("SELECT * FROM applications WHERE applicationStatus = :status ORDER BY applicationDate DESC")
    fun getApplicationsByStatus(status: String): Flow<List<Application>>

    @Query("SELECT * FROM applications WHERE id = :id")
    suspend fun getApplicationById(id: Long): Application?

    @Query("SELECT EXISTS(SELECT 1 FROM applications WHERE courseId = :courseId)")
    suspend fun hasAppliedForCourse(courseId: Long): Boolean

    @Query("SELECT COUNT(*) FROM applications")
    suspend fun getApplicationCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: Application): Long

    @Update suspend fun updateApplication(application: Application)
    @Delete suspend fun deleteApplication(application: Application)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfile)
}

@Dao
interface FavoriteTradeDao {
    @Query("SELECT * FROM favorite_trades ORDER BY addedAt DESC")
    fun getAllFavoriteTradesFlow(): Flow<List<FavoriteTrade>>

    @Query("SELECT * FROM favorite_trades WHERE enableNotifications = 1")
    suspend fun getTradesWithNotificationsEnabled(): List<FavoriteTrade>

    @Query("SELECT COUNT(*) FROM favorite_trades")
    suspend fun getFavoriteCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteTrade(trade: FavoriteTrade)

    @Delete suspend fun deleteFavoriteTrade(trade: FavoriteTrade)

    @Query("UPDATE favorite_trades SET enableNotifications = :enabled WHERE id = :tradeId")
    suspend fun updateNotificationStatus(tradeId: Long, enabled: Boolean)
}

@Dao
interface SuccessStoryDao {
    @Query("SELECT * FROM success_stories WHERE isVerified = 1 ORDER BY createdAt DESC")
    fun getAllSuccessStoriesFlow(): Flow<List<SuccessStory>>

    @Query("SELECT * FROM success_stories WHERE tradeCategory = :trade AND isVerified = 1 ORDER BY createdAt DESC")
    suspend fun getStoriesByTrade(trade: String): List<SuccessStory>

    @Query("SELECT * FROM success_stories WHERE id = :storyId")
    suspend fun getStoryById(storyId: Long): SuccessStory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuccessStories(stories: List<SuccessStory>)

    @Query("UPDATE success_stories SET likes = likes + 1 WHERE id = :storyId")
    suspend fun incrementLikes(storyId: Long)
}

@Database(
    entities = [Course::class, SkillCenter::class, Application::class, UserProfile::class, FavoriteTrade::class, SuccessStory::class],
    version = 1,
    exportSchema = false
)
abstract class NammaSkillDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun skillCenterDao(): SkillCenterDao
    abstract fun applicationDao(): ApplicationDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun favoriteTradeDao(): FavoriteTradeDao
    abstract fun successStoryDao(): SuccessStoryDao

    companion object {
        fun create(context: Context): NammaSkillDatabase =
            Room.databaseBuilder(context, NammaSkillDatabase::class.java, "namma_skill.db").build()
    }
}

fun sampleDate(month: Int, day: Int): Long = LocalDate.of(2026, month, day)
    .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

object SeedData {
    val centers = listOf(
        SkillCenter(1, "Government ITI Tumakuru", "Government", "BH Road, Tumakuru", "Tumakuru", "Karnataka", "572102", 13.3422, 77.1010, "0816-2251122", "iti.tumakuru@gov.in", null, "Electrician,Welding,Mobile Repair", "Workshop, hostel, placement desk"),
        SkillCenter(2, "Namma Kaushalya Kendra", "Private Partnership", "Kalkunte Main Road", "Tumakuru", "Karnataka", "572104", 13.2820, 77.1880, "9876543210", "hello@nammakaushalya.org", null, "Sewing,Coding,Beautician", "Computer lab, sewing lab, counselling"),
        SkillCenter(3, "District Skill Hub Sira", "Government", "Sira Bus Stand Road", "Tumakuru", "Karnataka", "572137", 13.7415, 76.9043, "08135-276200", "skillhub.sira@gov.in", null, "Plumbing,Carpentry,Two-Wheeler Mechanic", "Tool room, smart classroom")
    )

    val courses = listOf(
        Course(1, "Industrial Electrician Training", "Electrician", "Short-term", 3, sampleDate(6, 10), sampleDate(9, 10), sampleDate(6, 3), "Age 18-35, 10th pass preferred", true, "Placement assistance with local industries. Expected salary Rs. 12000-18000/month.", "Government ITI Tumakuru", "BH Road, Tumakuru - 572102", 13.3422, 77.1010, "Tumakuru", "Hands-on wiring, motor basics, panel safety, and maintenance training for entry-level electrical jobs.", 15, 30, "NCVT Skill Certificate"),
        Course(2, "Smartphone Repair Technician", "Mobile Repair", "Short-term", 2, sampleDate(6, 25), sampleDate(8, 25), sampleDate(6, 18), "Age 16-40, basic reading and numeracy", true, "Interview support with repair shops and service centers.", "Government ITI Tumakuru", "BH Road, Tumakuru - 572102", 13.3422, 77.1010, "Tumakuru", "Repair displays, batteries, charging ports, diagnostics, customer handling, and small business basics.", 10, 25, "Skill India Certificate"),
        Course(3, "Garment Making and Tailoring", "Sewing", "Short-term", 4, sampleDate(7, 2), sampleDate(11, 2), sampleDate(6, 24), "Open to youth and women, 8th pass preferred", false, null, "Namma Kaushalya Kendra", "Kalkunte Main Road", 13.2820, 77.1880, "Tumakuru", "Pattern cutting, machine stitching, alterations, boutique basics, and self-employment planning.", 22, 30, "State Skill Certificate"),
        Course(4, "Mobile App Development Basics", "Coding", "Long-term", 6, sampleDate(7, 15), sampleDate(1, 15), sampleDate(7, 5), "Age 18-30, PUC or ITI preferred", true, "Internship interviews for high-performing candidates.", "Namma Kaushalya Kendra", "Kalkunte Main Road", 13.2820, 77.1880, "Tumakuru", "Kotlin basics, UI design, databases, project building, and interview preparation.", 18, 24, "NSDC Digital Skills Certificate"),
        Course(5, "Arc and MIG Welding", "Welding", "Short-term", 3, sampleDate(8, 1), sampleDate(11, 1), sampleDate(7, 22), "Age 18-40, medically fit", true, "Partner fabrication units hire certified trainees.", "Government ITI Tumakuru", "BH Road, Tumakuru - 572102", 13.3422, 77.1010, "Tumakuru", "Welding safety, arc welding, MIG basics, joints, inspection, and shop-floor practice.", 12, 20, "ITI Trade Certificate"),
        Course(6, "Residential Plumbing", "Plumbing", "Short-term", 2, sampleDate(8, 12), sampleDate(10, 12), sampleDate(8, 4), "Age 18-45", false, null, "District Skill Hub Sira", "Sira Bus Stand Road", 13.7415, 76.9043, "Tumakuru", "Pipe fitting, leak repair, bathroom fixtures, water tanks, and customer service for local work.", 16, 25, "Skill Hub Certificate")
    )

    val stories = listOf(
        SuccessStory(1, "Ramesh Kumar", 24, "Kalkunte", "Tumakuru", "Industrial Electrician Training", "Electrician", "Government ITI Tumakuru", 2025, "Maintenance Electrician", "ABC Industries", "Rs. 18,000/month", "Ramesh joined the electrician batch after two years of daily wage work. The workshop practice helped him clear a plant interview and he now supports his family with steady income.", "This course gave me confidence and a regular job.", null, null, likes = 125),
        SuccessStory(2, "Meena S", 22, "Sira", "Tumakuru", "Garment Making and Tailoring", "Sewing", "Namma Kaushalya Kendra", 2025, "Boutique Owner", "Meena Designs", "Rs. 20,000/month", "Meena started with one sewing machine and now takes blouse and uniform orders from nearby villages.", "I learned a skill that I can run from my own village.", null, null, likes = 98),
        SuccessStory(3, "Farhan Pasha", 21, "Tumakuru", "Tumakuru", "Smartphone Repair Technician", "Mobile Repair", "Government ITI Tumakuru", 2024, "Repair Technician", "City Mobile Care", "Rs. 16,500/month", "Farhan turned his interest in phones into a reliable job after practical repair training.", "Now people come to me to fix the devices I used to only watch online.", null, null, likes = 74)
    )
}
