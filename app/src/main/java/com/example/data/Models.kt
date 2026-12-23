package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MembershipTier(
    val displayName: String,
    val rank: Int,
    val priceLabel: String,
    val billingLabel: String,
    val levelLabel: String,
    val ctaLabel: String,
    val liveClassesPerWeek: Int,
    val isLifetimeRecorded: Boolean
) {
    BASIC(
        displayName = "BASIC",
        rank = 1,
        priceLabel = "₹499",
        billingLabel = "per month",
        levelLabel = "Beginner",
        ctaLabel = "SUBSCRIBE TO BASIC",
        liveClassesPerWeek = 0,
        isLifetimeRecorded = false
    ),
    STANDARD(
        displayName = "STANDARD",
        rank = 2,
        priceLabel = "₹999",
        billingLabel = "per month",
        levelLabel = "Beginner to Intermediate",
        ctaLabel = "SUBSCRIBE TO STANDARD",
        liveClassesPerWeek = 0,
        isLifetimeRecorded = false
    ),
    NOBEL(
        displayName = "NOBEL",
        rank = 3,
        priceLabel = "₹1,999",
        billingLabel = "per month",
        levelLabel = "Intermediate to Advanced",
        ctaLabel = "SUBSCRIBE TO NOBEL",
        liveClassesPerWeek = 2,
        isLifetimeRecorded = false
    ),
    SUPREME(
        displayName = "SUPREME",
        rank = 4,
        priceLabel = "₹9,999",
        billingLabel = "ONE-TIME",
        levelLabel = "Advanced to Professional",
        ctaLabel = "GET SUPREME LIFETIME",
        liveClassesPerWeek = 3,
        isLifetimeRecorded = true
    );

    fun canAccess(required: MembershipTier): Boolean = this.rank >= required.rank

    companion object {
        fun fromRaw(raw: String?): MembershipTier =
            entries.firstOrNull { it.name == raw } ?: BASIC
    }
}

enum class CourseCategory(val label: String) {
    ALL("All"),
    ACOUSTIC("Acoustic"),
    ELECTRIC("Electric"),
    LEAD("Lead"),
    THEORY("Theory")
}

enum class SkillLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    PRO("Pro");

    companion object {
        fun fromRaw(raw: String?): SkillLevel =
            entries.firstOrNull { it.name == raw } ?: BEGINNER
    }
}

data class MembershipPlan(
    val tier: MembershipTier,
    val tagline: String,
    val includesHeader: String?,
    val curriculum: List<String>,
    val benefits: List<String>,
    val liveAccessNote: String
)

data class LessonItem(
    val id: String,
    val title: String,
    val duration: String,
    val summary: String,
    val resourceLabel: String,
    val isPreview: Boolean = false
)

data class CourseModule(
    val id: String,
    val title: String,
    val lessons: List<LessonItem>
)

data class Course(
    val id: String,
    val title: String,
    val description: String,
    val category: CourseCategory,
    val difficulty: SkillLevel,
    val instructor: String,
    val requiredTier: MembershipTier,
    val durationLabel: String,
    val isAcousticArt: Boolean,
    val modules: List<CourseModule>,
    val published: Boolean = true,
    val isCustomAdmin: Boolean = false
) {
    val totalLessons: Int get() = modules.sumOf { it.lessons.size }
    val allLessons: List<LessonItem> get() = modules.flatMap { it.lessons }
}

data class LiveClassItem(
    val id: String,
    val title: String,
    val instructor: String,
    val category: String,
    val scheduledLabel: String,
    val durationMinutes: Int,
    val eligibleTier: MembershipTier,
    val maxSeats: Int,
    val bookedSeats: Int,
    val status: String = "SCHEDULED",
    val published: Boolean = true,
    val isCustomAdmin: Boolean = false
)

data class ChordDefinition(
    val name: String,
    val category: String,
    val frets: List<Int>,      // -1 mute, 0 open, >0 fret number (6 strings low E to high e)
    val fingers: List<Int>,    // 0 none, 1..4 finger
    val startFret: Int = 1,
    val barreFret: Int? = null,
    val instructions: String
)

data class PracticeSessionItem(
    val id: String,
    val focusArea: String,
    val durationSeconds: Int,
    val bpm: Int,
    val notes: String,
    val timestampLabel: String,
    val syncedToCloud: Boolean = false
)

data class PortfolioItem(
    val id: String,
    val title: String,
    val type: String,
    val duration: String,
    val description: String,
    val isElectric: Boolean
)

data class FaqItem(
    val question: String,
    val answer: String
)

data class CouponItem(
    val code: String,
    val discountLabel: String,
    val applicableTier: String,
    val status: String
)

data class DemoNotification(
    val id: String,
    val title: String,
    val message: String,
    val channel: String,
    val timeLabel: String
)

// Firestore DTOs (all defaults, @Keep, @IgnoreExtraProperties, @DocumentId, nullable Timestamp?)
@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val bio: String = "",
    val skillLevel: String = "BEGINNER",
    val practiceGoalMinutes: Long = 180L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val courseId: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PracticeSessionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val focusArea: String = "",
    val durationSeconds: Long = 0L,
    val bpm: Long = 90L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReservationDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val classId: String = "",
    val classTitle: String = "",
    val scheduledLabel: String = "",
    val status: String = "RESERVED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseDoc(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "ELECTRIC",
    val difficulty: String = "BEGINNER",
    val requiredTier: String = "BASIC",
    val durationLabel: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveClassDoc(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val title: String = "",
    val instructor: String = "",
    val scheduledLabel: String = "",
    val durationMinutes: Long = 60L,
    val eligibleTier: String = "NOBEL",
    val maxSeats: Long = 25L,
    val status: String = "SCHEDULED",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
