package com.bubbleshooter.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.concurrent.TimeUnit

const val MAX_LIVES = 5
const val LIFE_REFILL_MS = 15L * 60L * 1000L // 15 minutes per life
const val MAX_FREE_COINS_PER_DAY = 5

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelNumber: Int,
    val stars: Int = 0,
    val highScore: Int = 0,
    val completed: Boolean = false,
    val consecutiveFails: Int = 0
)

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val highestUnlockedLevel: Int = 1,
    val coins: Int = 350,
    val gems: Int = 20,
    val lives: Int = MAX_LIVES,
    val lastLifeRefillMs: Long = 0L,
    val unlimitedLivesUntilMs: Long = 0L,
    val bombCount: Int = 3,
    val rainbowCount: Int = 3,
    val fireballCount: Int = 3,
    val lightningCount: Int = 2,
    val undoCount: Int = 3,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val languageCode: String = "en",
    val tutorialCompleted: Boolean = false,
    val streakDay: Int = 0,
    val lastDailyClaimDay: Long = -1L,
    val lastFreeSpinDay: Long = -1L,
    val freeCoinsTodayCount: Int = 0,
    val freeCoinsDay: Long = -1L,
    val starterPackClaimed: Boolean = false,
    val adsRemoved: Boolean = false,
    val dailyChallengeDoneDay: Long = -1L,
    val selectedThemeId: String = "AUTO",
    val selectedBubbleSkinId: String = "AUTO",
    val selectedCannonId: String = "AUTO",
    val unlockedCosmeticsCsv: String = "AUTO,MARBLED,JEWEL,COSMIC_GOLD,WINGED_WOOD",
    val missionsDay: Long = -1L,
    val dailyPoppedCount: Int = 0,
    val dailyCombosCount: Int = 0,
    val dailyPetsRescuedCount: Int = 0,
    val dailyLevelsWonCount: Int = 0,
    val dailyPowerupsUsedCount: Int = 0,
    val claimedMissionsCsv: String = "",
    val flashOfferEndsMs: Long = 0L,
    val privacyAccepted: Boolean = false
)

data class MissionProgress(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val current: Int,
    val target: Int,
    val rewardCoins: Int,
    val rewardGems: Int,
    val claimed: Boolean
) {
    val completed: Boolean get() = current >= target
}

data class PlayerProgressSnapshot(
    val highestUnlockedLevel: Int = 1,
    val coins: Int = 350,
    val gems: Int = 20,
    val lives: Int = MAX_LIVES,
    val lastLifeRefillMs: Long = 0L,
    val unlimitedLivesUntilMs: Long = 0L,
    val bombCount: Int = 3,
    val rainbowCount: Int = 3,
    val fireballCount: Int = 3,
    val lightningCount: Int = 2,
    val undoCount: Int = 3,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val languageCode: String = "en",
    val tutorialCompleted: Boolean = false,
    val streakDay: Int = 0,
    val lastDailyClaimDay: Long = -1L,
    val lastFreeSpinDay: Long = -1L,
    val freeCoinsTodayCount: Int = 0,
    val freeCoinsDay: Long = -1L,
    val starterPackClaimed: Boolean = false,
    val adsRemoved: Boolean = false,
    val dailyChallengeDoneDay: Long = -1L,
    val selectedThemeId: String = "AUTO",
    val selectedBubbleSkinId: String = "AUTO",
    val selectedCannonId: String = "AUTO",
    val unlockedCosmetics: Set<String> = setOf("AUTO", "MARBLED", "JEWEL", "COSMIC_GOLD", "WINGED_WOOD"),
    val dailyMissions: List<MissionProgress> = emptyList(),
    val flashOfferEndsMs: Long = 0L,
    val privacyAccepted: Boolean = false,
    val isLoaded: Boolean = false,
    val levelRecords: Map<Int, LevelProgressEntity> = emptyMap()
) {
    val totalStars: Int
        get() = levelRecords.values.sumOf { it.stars }

    val totalScore: Int
        get() = levelRecords.values.sumOf { it.highScore }

    fun currentEpochDay(nowMs: Long = System.currentTimeMillis()): Long =
        TimeUnit.MILLISECONDS.toDays(nowMs)

    fun isUnlimitedLivesActive(nowMs: Long = System.currentTimeMillis()): Boolean =
        unlimitedLivesUntilMs > nowMs

    fun effectiveLives(nowMs: Long = System.currentTimeMillis()): Int {
        if (isUnlimitedLivesActive(nowMs)) return MAX_LIVES
        if (lives >= MAX_LIVES || lastLifeRefillMs <= 0L) return lives.coerceIn(0, MAX_LIVES)
        val elapsed = (nowMs - lastLifeRefillMs).coerceAtLeast(0L)
        val gained = (elapsed / LIFE_REFILL_MS).toInt()
        return (lives + gained).coerceAtMost(MAX_LIVES)
    }

    fun nextLifeCountdownSec(nowMs: Long = System.currentTimeMillis()): Long {
        if (isUnlimitedLivesActive(nowMs)) {
            return ((unlimitedLivesUntilMs - nowMs) / 1000L).coerceAtLeast(0L)
        }
        val curLives = effectiveLives(nowMs)
        if (curLives >= MAX_LIVES || lastLifeRefillMs <= 0L) return 0L
        val elapsed = (nowMs - lastLifeRefillMs).coerceAtLeast(0L)
        val remMs = LIFE_REFILL_MS - (elapsed % LIFE_REFILL_MS)
        return (remMs / 1000L).coerceAtLeast(1L)
    }

    fun canClaimDailyReward(nowMs: Long = System.currentTimeMillis()): Boolean =
        lastDailyClaimDay < currentEpochDay(nowMs)

    fun canFreeSpinToday(nowMs: Long = System.currentTimeMillis()): Boolean =
        lastFreeSpinDay < currentEpochDay(nowMs)

    fun freeCoinsUsedToday(nowMs: Long = System.currentTimeMillis()): Int =
        if (freeCoinsDay == currentEpochDay(nowMs)) freeCoinsTodayCount else 0

    fun isDailyChallengeCompletedToday(nowMs: Long = System.currentTimeMillis()): Boolean =
        dailyChallengeDoneDay == currentEpochDay(nowMs)

    val unclaimedMissionsCount: Int
        get() = dailyMissions.count { it.completed && !it.claimed }
}

@Dao
interface GameProgressDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    fun observeAllLevels(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelNumber = :levelNumber")
    suspend fun getLevelOnce(levelNumber: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevel(level: LevelProgressEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearAllLevels()

    @Query("DELETE FROM player_profile")
    suspend fun clearProfile()
}

@Database(
    entities = [LevelProgressEntity::class, PlayerProfileEntity::class],
    version = 3,
    exportSchema = false
)
abstract class BubbleShooterDatabase : RoomDatabase() {
    abstract fun gameProgressDao(): GameProgressDao

    companion object {
        @Volatile
        private var INSTANCE: BubbleShooterDatabase? = null

        fun getInstance(context: Context): BubbleShooterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BubbleShooterDatabase::class.java,
                    "bubble_shooter_progress.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

enum class BoosterInventoryType {
    BOMB,
    RAINBOW,
    FIREBALL,
    LIGHTNING,
    UNDO
}

class GameProgressRepository(private val dao: GameProgressDao) {

    val progressFlow: Flow<PlayerProgressSnapshot> = combine(
        dao.observeProfile(),
        dao.observeAllLevels()
    ) { profile, levels ->
        val p = profile ?: PlayerProfileEntity()
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val sameMissionDay = p.missionsDay == today
        val claimedSet = if (sameMissionDay) {
            p.claimedMissionsCsv.split(",").filter { it.isNotBlank() }.toSet()
        } else {
            emptySet()
        }
        val missions = listOf(
            MissionProgress(
                id = "pop_50",
                titleEn = "Pop 50 Bubbles",
                titleUr = "50 ببلز پھوڑیں",
                current = if (sameMissionDay) p.dailyPoppedCount else 0,
                target = 50,
                rewardCoins = 80,
                rewardGems = 2,
                claimed = "pop_50" in claimedSet
            ),
            MissionProgress(
                id = "combo_3",
                titleEn = "Trigger 3 Combos",
                titleUr = "3 کومبوز بنائیں",
                current = if (sameMissionDay) p.dailyCombosCount else 0,
                target = 3,
                rewardCoins = 100,
                rewardGems = 3,
                claimed = "combo_3" in claimedSet
            ),
            MissionProgress(
                id = "win_2",
                titleEn = "Win 2 Levels",
                titleUr = "2 لیولز جیتیں",
                current = if (sameMissionDay) p.dailyLevelsWonCount else 0,
                target = 2,
                rewardCoins = 120,
                rewardGems = 4,
                claimed = "win_2" in claimedSet
            ),
            MissionProgress(
                id = "rescue_3",
                titleEn = "Rescue 3 Star Pets",
                titleUr = "3 اسٹار پیٹس بچائیں",
                current = if (sameMissionDay) p.dailyPetsRescuedCount else 0,
                target = 3,
                rewardCoins = 110,
                rewardGems = 3,
                claimed = "rescue_3" in claimedSet
            ),
            MissionProgress(
                id = "power_2",
                titleEn = "Use 2 Power-Ups",
                titleUr = "2 پاور اپس استعمال کریں",
                current = if (sameMissionDay) p.dailyPowerupsUsedCount else 0,
                target = 2,
                rewardCoins = 90,
                rewardGems = 2,
                claimed = "power_2" in claimedSet
            )
        )

        PlayerProgressSnapshot(
            highestUnlockedLevel = p.highestUnlockedLevel.coerceIn(1, 120),
            coins = p.coins.coerceAtLeast(0),
            gems = p.gems.coerceAtLeast(0),
            lives = p.lives.coerceIn(0, MAX_LIVES),
            lastLifeRefillMs = p.lastLifeRefillMs,
            unlimitedLivesUntilMs = p.unlimitedLivesUntilMs,
            bombCount = p.bombCount.coerceAtLeast(0),
            rainbowCount = p.rainbowCount.coerceAtLeast(0),
            fireballCount = p.fireballCount.coerceAtLeast(0),
            lightningCount = p.lightningCount.coerceAtLeast(0),
            undoCount = p.undoCount.coerceAtLeast(0),
            soundEnabled = p.soundEnabled,
            musicEnabled = p.musicEnabled,
            vibrationEnabled = p.vibrationEnabled,
            languageCode = p.languageCode,
            tutorialCompleted = p.tutorialCompleted,
            streakDay = p.streakDay.coerceIn(0, 7),
            lastDailyClaimDay = p.lastDailyClaimDay,
            lastFreeSpinDay = p.lastFreeSpinDay,
            freeCoinsTodayCount = p.freeCoinsTodayCount,
            freeCoinsDay = p.freeCoinsDay,
            starterPackClaimed = p.starterPackClaimed,
            adsRemoved = p.adsRemoved,
            dailyChallengeDoneDay = p.dailyChallengeDoneDay,
            selectedThemeId = p.selectedThemeId,
            selectedBubbleSkinId = p.selectedBubbleSkinId,
            selectedCannonId = p.selectedCannonId,
            unlockedCosmetics = p.unlockedCosmeticsCsv.split(",").filter { it.isNotBlank() }.toSet(),
            dailyMissions = missions,
            flashOfferEndsMs = p.flashOfferEndsMs,
            privacyAccepted = p.privacyAccepted,
            isLoaded = true,
            levelRecords = levels.associateBy { it.levelNumber }
        )
    }

    suspend fun ensureInitialized() {
        val existing = dao.getProfileOnce()
        val now = System.currentTimeMillis()
        if (existing == null) {
            dao.upsertProfile(
                PlayerProfileEntity(
                    flashOfferEndsMs = now + 2L * 60L * 60L * 1000L
                )
            )
        } else {
            // Refresh flash offer if expired and sync refilled lives
            var updated = syncLivesOnProfile(existing, now)
            if (updated.flashOfferEndsMs <= now) {
                updated = updated.copy(flashOfferEndsMs = now + 2L * 60L * 60L * 1000L)
            }
            if (updated != existing) {
                dao.upsertProfile(updated)
            }
        }
    }

    private fun syncLivesOnProfile(p: PlayerProfileEntity, now: Long): PlayerProfileEntity {
        if (p.lives >= MAX_LIVES || p.lastLifeRefillMs <= 0L) return p
        val elapsed = (now - p.lastLifeRefillMs).coerceAtLeast(0L)
        val gained = (elapsed / LIFE_REFILL_MS).toInt()
        if (gained <= 0) return p
        val newLives = (p.lives + gained).coerceAtMost(MAX_LIVES)
        val newRefill = if (newLives >= MAX_LIVES) 0L else p.lastLifeRefillMs + gained * LIFE_REFILL_MS
        return p.copy(lives = newLives, lastLifeRefillMs = newRefill)
    }

    suspend fun syncLivesTimer() {
        val p = dao.getProfileOnce() ?: return
        val now = System.currentTimeMillis()
        val synced = syncLivesOnProfile(p, now)
        if (synced != p) dao.upsertProfile(synced)
    }

    suspend fun consumeLifeOnLoss(): Boolean {
        val now = System.currentTimeMillis()
        val p = syncLivesOnProfile(dao.getProfileOnce() ?: PlayerProfileEntity(), now)
        if (p.unlimitedLivesUntilMs > now) return true
        if (p.lives <= 0) return false
        val newLives = (p.lives - 1).coerceAtLeast(0)
        val refillStart = if (p.lastLifeRefillMs <= 0L) now else p.lastLifeRefillMs
        dao.upsertProfile(p.copy(lives = newLives, lastLifeRefillMs = refillStart))
        return true
    }

    suspend fun recordLevelFailure(levelNumber: Int) {
        val existing = dao.getLevelOnce(levelNumber)
        dao.upsertLevel(
            (existing ?: LevelProgressEntity(levelNumber = levelNumber)).copy(
                consecutiveFails = ((existing?.consecutiveFails ?: 0) + 1).coerceAtMost(10)
            )
        )
        consumeLifeOnLoss()
    }

    suspend fun recordLevelVictory(
        levelNumber: Int,
        score: Int,
        starsEarned: Int,
        isDailyChallenge: Boolean
    ): Pair<Int, Int> {
        val now = System.currentTimeMillis()
        val today = TimeUnit.MILLISECONDS.toDays(now)
        val p = syncLivesOnProfile(dao.getProfileOnce() ?: PlayerProfileEntity(), now)

        val rewardCoins: Int
        val rewardGems: Int
        if (isDailyChallenge) {
            rewardCoins = 220
            rewardGems = 8
            dao.upsertProfile(
                addMissionProgress(p, today, levelsWon = 1).copy(
                    coins = p.coins + rewardCoins,
                    gems = p.gems + rewardGems,
                    dailyChallengeDoneDay = today
                )
            )
            return rewardCoins to rewardGems
        }

        val existingLevel = dao.getLevelOnce(levelNumber)
        val firstClear = existingLevel == null || !existingLevel.completed
        val bestStars = maxOf(existingLevel?.stars ?: 0, starsEarned.coerceIn(1, 3))
        val bestScore = maxOf(existingLevel?.highScore ?: 0, score)

        dao.upsertLevel(
            LevelProgressEntity(
                levelNumber = levelNumber,
                stars = bestStars,
                highScore = bestScore,
                completed = true,
                consecutiveFails = 0
            )
        )

        rewardCoins = (if (firstClear) 60 else 25) + starsEarned * 20
        rewardGems = if (firstClear && levelNumber % 5 == 0) 5 else if (starsEarned == 3 && firstClear) 2 else 0
        val nextUnlocked = (levelNumber + 1).coerceAtMost(120)
        val bonusBooster = if (firstClear && levelNumber % 3 == 0) 1 else 0

        val withMission = addMissionProgress(p, today, levelsWon = 1)
        dao.upsertProfile(
            withMission.copy(
                highestUnlockedLevel = maxOf(p.highestUnlockedLevel, nextUnlocked),
                coins = p.coins + rewardCoins,
                gems = p.gems + rewardGems,
                bombCount = (p.bombCount + bonusBooster).coerceAtMost(99),
                rainbowCount = (p.rainbowCount + bonusBooster).coerceAtMost(99)
            )
        )
        return rewardCoins to rewardGems
    }

    suspend fun trackGameplayStats(popped: Int = 0, combos: Int = 0, petsRescued: Int = 0, powerupsUsed: Int = 0) {
        if (popped == 0 && combos == 0 && petsRescued == 0 && powerupsUsed == 0) return
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(addMissionProgress(p, today, popped, combos, petsRescued, 0, powerupsUsed))
    }

    private fun addMissionProgress(
        p: PlayerProfileEntity,
        today: Long,
        popped: Int = 0,
        combos: Int = 0,
        pets: Int = 0,
        levelsWon: Int = 0,
        powerups: Int = 0
    ): PlayerProfileEntity {
        val base = if (p.missionsDay == today) {
            p
        } else {
            p.copy(
                missionsDay = today,
                dailyPoppedCount = 0,
                dailyCombosCount = 0,
                dailyPetsRescuedCount = 0,
                dailyLevelsWonCount = 0,
                dailyPowerupsUsedCount = 0,
                claimedMissionsCsv = ""
            )
        }
        return base.copy(
            dailyPoppedCount = base.dailyPoppedCount + popped,
            dailyCombosCount = base.dailyCombosCount + combos,
            dailyPetsRescuedCount = base.dailyPetsRescuedCount + pets,
            dailyLevelsWonCount = base.dailyLevelsWonCount + levelsWon,
            dailyPowerupsUsedCount = base.dailyPowerupsUsedCount + powerups
        )
    }

    suspend fun claimMission(missionId: String, rewardCoins: Int, rewardGems: Int): Boolean {
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.missionsDay != today) return false
        val claimed = p.claimedMissionsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        if (missionId in claimed) return false
        claimed.add(missionId)
        dao.upsertProfile(
            p.copy(
                coins = p.coins + rewardCoins,
                gems = p.gems + rewardGems,
                claimedMissionsCsv = claimed.joinToString(",")
            )
        )
        return true
    }

    suspend fun consumeBooster(type: BoosterInventoryType) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val updated = when (type) {
            BoosterInventoryType.BOMB -> p.copy(bombCount = (p.bombCount - 1).coerceAtLeast(0))
            BoosterInventoryType.RAINBOW -> p.copy(rainbowCount = (p.rainbowCount - 1).coerceAtLeast(0))
            BoosterInventoryType.FIREBALL -> p.copy(fireballCount = (p.fireballCount - 1).coerceAtLeast(0))
            BoosterInventoryType.LIGHTNING -> p.copy(lightningCount = (p.lightningCount - 1).coerceAtLeast(0))
            BoosterInventoryType.UNDO -> p.copy(undoCount = (p.undoCount - 1).coerceAtLeast(0))
        }
        dao.upsertProfile(updated)
    }

    suspend fun spendCoins(amount: Int): Boolean {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.coins < amount) return false
        dao.upsertProfile(p.copy(coins = p.coins - amount))
        return true
    }

    suspend fun spendGems(amount: Int): Boolean {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.gems < amount) return false
        dao.upsertProfile(p.copy(gems = p.gems - amount))
        return true
    }

    suspend fun buyBoosterWithCoins(type: BoosterInventoryType, quantity: Int, coinCost: Int): Boolean {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.coins < coinCost) return false
        val updated = when (type) {
            BoosterInventoryType.BOMB -> p.copy(coins = p.coins - coinCost, bombCount = (p.bombCount + quantity).coerceAtMost(99))
            BoosterInventoryType.RAINBOW -> p.copy(coins = p.coins - coinCost, rainbowCount = (p.rainbowCount + quantity).coerceAtMost(99))
            BoosterInventoryType.FIREBALL -> p.copy(coins = p.coins - coinCost, fireballCount = (p.fireballCount + quantity).coerceAtMost(99))
            BoosterInventoryType.LIGHTNING -> p.copy(coins = p.coins - coinCost, lightningCount = (p.lightningCount + quantity).coerceAtMost(99))
            BoosterInventoryType.UNDO -> p.copy(coins = p.coins - coinCost, undoCount = (p.undoCount + quantity).coerceAtMost(99))
        }
        dao.upsertProfile(updated)
        return true
    }

    suspend fun refillLivesWithCoins(coinCost: Int): Boolean {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.coins < coinCost) return false
        dao.upsertProfile(p.copy(coins = p.coins - coinCost, lives = MAX_LIVES, lastLifeRefillMs = 0L))
        return true
    }

    suspend fun buyUnlimitedLivesWithGems(minutes: Int, gemCost: Int): Boolean {
        val now = System.currentTimeMillis()
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.gems < gemCost) return false
        val base = maxOf(now, p.unlimitedLivesUntilMs)
        dao.upsertProfile(
            p.copy(
                gems = p.gems - gemCost,
                lives = MAX_LIVES,
                lastLifeRefillMs = 0L,
                unlimitedLivesUntilMs = base + minutes * 60L * 1000L
            )
        )
        return true
    }

    suspend fun grantShopBundle(
        coinsAdded: Int = 0,
        gemsAdded: Int = 0,
        bombsAdded: Int = 0,
        rainbowsAdded: Int = 0,
        fireballsAdded: Int = 0,
        lightningsAdded: Int = 0,
        unlimitedMinutes: Int = 0,
        markStarterClaimed: Boolean = false,
        markAdsRemoved: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val newUnlimited = if (unlimitedMinutes > 0) {
            maxOf(now, p.unlimitedLivesUntilMs) + unlimitedMinutes * 60L * 1000L
        } else {
            p.unlimitedLivesUntilMs
        }
        dao.upsertProfile(
            p.copy(
                coins = p.coins + coinsAdded,
                gems = p.gems + gemsAdded,
                bombCount = (p.bombCount + bombsAdded).coerceAtMost(99),
                rainbowCount = (p.rainbowCount + rainbowsAdded).coerceAtMost(99),
                fireballCount = (p.fireballCount + fireballsAdded).coerceAtMost(99),
                lightningCount = (p.lightningCount + lightningsAdded).coerceAtMost(99),
                lives = if (unlimitedMinutes > 0) MAX_LIVES else p.lives,
                unlimitedLivesUntilMs = newUnlimited,
                starterPackClaimed = p.starterPackClaimed || markStarterClaimed,
                adsRemoved = p.adsRemoved || markAdsRemoved
            )
        )
    }

    suspend fun spendGemsAndGrantBundle(
        gemCost: Int,
        coinsAdded: Int = 0,
        bombsAdded: Int = 0,
        rainbowsAdded: Int = 0,
        fireballsAdded: Int = 0,
        lightningsAdded: Int = 0,
        unlimitedMinutes: Int = 0,
        markAdsRemoved: Boolean = false
    ): Boolean {
        val now = System.currentTimeMillis()
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.gems < gemCost) return false
        val newUnlimited = if (unlimitedMinutes > 0) {
            maxOf(now, p.unlimitedLivesUntilMs) + unlimitedMinutes * 60L * 1000L
        } else {
            p.unlimitedLivesUntilMs
        }
        dao.upsertProfile(
            p.copy(
                gems = p.gems - gemCost,
                coins = p.coins + coinsAdded,
                bombCount = (p.bombCount + bombsAdded).coerceAtMost(99),
                rainbowCount = (p.rainbowCount + rainbowsAdded).coerceAtMost(99),
                fireballCount = (p.fireballCount + fireballsAdded).coerceAtMost(99),
                lightningCount = (p.lightningCount + lightningsAdded).coerceAtMost(99),
                lives = if (unlimitedMinutes > 0) MAX_LIVES else p.lives,
                unlimitedLivesUntilMs = newUnlimited,
                adsRemoved = p.adsRemoved || markAdsRemoved
            )
        )
        return true
    }

    suspend fun claimFreeRewardCoins(amount: Int = 50): Boolean {
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val used = if (p.freeCoinsDay == today) p.freeCoinsTodayCount else 0
        if (used >= MAX_FREE_COINS_PER_DAY) return false
        dao.upsertProfile(
            p.copy(
                coins = p.coins + amount,
                freeCoinsDay = today,
                freeCoinsTodayCount = used + 1
            )
        )
        return true
    }

    suspend fun claimDailyLoginStreak(): Pair<Int, Int>? {
        val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (p.lastDailyClaimDay >= today) return null
        val nextDay = if (p.lastDailyClaimDay == today - 1L) {
            (p.streakDay % 7) + 1
        } else {
            1
        }
        val (rewardCoins, rewardGems, bonusBooster) = when (nextDay) {
            1 -> Triple(100, 0, 0)
            2 -> Triple(150, 2, 0)
            3 -> Triple(200, 3, 1)
            4 -> Triple(250, 5, 0)
            5 -> Triple(300, 6, 1)
            6 -> Triple(400, 8, 1)
            else -> Triple(500, 15, 2)
        }
        dao.upsertProfile(
            p.copy(
                coins = p.coins + rewardCoins,
                gems = p.gems + rewardGems,
                bombCount = (p.bombCount + bonusBooster).coerceAtMost(99),
                rainbowCount = (p.rainbowCount + bonusBooster).coerceAtMost(99),
                streakDay = nextDay,
                lastDailyClaimDay = today
            )
        )
        return rewardCoins to rewardGems
    }

    suspend fun recordSpinResult(
        usedFreeSpin: Boolean,
        gemCost: Int,
        coinsWon: Int = 0,
        gemsWon: Int = 0,
        boosterWon: BoosterInventoryType? = null,
        unlimitedMinutes: Int = 0
    ): Boolean {
        val now = System.currentTimeMillis()
        val today = TimeUnit.MILLISECONDS.toDays(now)
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (!usedFreeSpin && p.gems < gemCost) return false
        var updated = p.copy(
            gems = (p.gems - (if (usedFreeSpin) 0 else gemCost)) + gemsWon,
            coins = p.coins + coinsWon,
            lastFreeSpinDay = if (usedFreeSpin) today else p.lastFreeSpinDay,
            unlimitedLivesUntilMs = if (unlimitedMinutes > 0) {
                maxOf(now, p.unlimitedLivesUntilMs) + unlimitedMinutes * 60L * 1000L
            } else {
                p.unlimitedLivesUntilMs
            }
        )
        updated = when (boosterWon) {
            BoosterInventoryType.BOMB -> updated.copy(bombCount = (updated.bombCount + 1).coerceAtMost(99))
            BoosterInventoryType.RAINBOW -> updated.copy(rainbowCount = (updated.rainbowCount + 1).coerceAtMost(99))
            BoosterInventoryType.FIREBALL -> updated.copy(fireballCount = (updated.fireballCount + 1).coerceAtMost(99))
            BoosterInventoryType.LIGHTNING -> updated.copy(lightningCount = (updated.lightningCount + 1).coerceAtMost(99))
            BoosterInventoryType.UNDO -> updated.copy(undoCount = (updated.undoCount + 1).coerceAtMost(99))
            null -> updated
        }
        dao.upsertProfile(updated)
        return true
    }

    suspend fun unlockOrEquipCosmetic(category: String, itemId: String, coinCost: Int): Boolean {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        val unlocked = p.unlockedCosmeticsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
        var newCoins = p.coins
        if (itemId !in unlocked) {
            if (newCoins < coinCost) return false
            newCoins -= coinCost
            unlocked.add(itemId)
        }
        val updated = when (category) {
            "THEME" -> p.copy(coins = newCoins, unlockedCosmeticsCsv = unlocked.joinToString(","), selectedThemeId = itemId)
            "SKIN" -> p.copy(coins = newCoins, unlockedCosmeticsCsv = unlocked.joinToString(","), selectedBubbleSkinId = itemId)
            "CANNON" -> p.copy(coins = newCoins, unlockedCosmeticsCsv = unlocked.joinToString(","), selectedCannonId = itemId)
            else -> p
        }
        dao.upsertProfile(updated)
        return true
    }

    suspend fun markTutorialCompleted() {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        if (!p.tutorialCompleted) dao.upsertProfile(p.copy(tutorialCompleted = true))
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(soundEnabled = enabled))
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(musicEnabled = enabled))
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(vibrationEnabled = enabled))
    }

    suspend fun setLanguage(code: String) {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(p.copy(languageCode = code))
    }

    suspend fun acceptPrivacyPolicy() {
        val p = dao.getProfileOnce() ?: PlayerProfileEntity(
            flashOfferEndsMs = System.currentTimeMillis() + 2L * 60L * 60L * 1000L
        )
        if (!p.privacyAccepted) {
            dao.upsertProfile(p.copy(privacyAccepted = true))
        }
    }

    suspend fun deleteAllUserData() {
        dao.clearAllLevels()
        dao.clearProfile()
        dao.upsertProfile(
            PlayerProfileEntity(
                languageCode = "en",
                privacyAccepted = true,
                flashOfferEndsMs = System.currentTimeMillis() + 2L * 60L * 60L * 1000L
            )
        )
    }
}
