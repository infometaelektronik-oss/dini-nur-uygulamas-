package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NurApplication
import com.example.data.content.JuzStartInfo
import com.example.data.local.FamilyHatimJuzEntity
import com.example.data.local.FastingLogEntity
import com.example.data.local.HatimDayEntity
import com.example.data.local.HatimPlanEntity
import com.example.data.local.KazaHistoryEntity
import com.example.data.local.KazaNamazEntity
import com.example.data.local.MemorizedItemEntity
import com.example.data.local.RamadanJuzDayEntity
import com.example.data.local.ZikirHistoryEntity
import com.example.domain.HijriCalendarEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.min

data class ZikirPreset(
    val title: String,
    val arabic: String,
    val target: Int
)

@OptIn(ExperimentalCoroutinesApi::class)
class WorshipViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NurApplication
    private val dao = app.database.nurDao()
    private val settingsRepo = app.settingsRepository
    private val quranRepo = app.quranRepository

    val zikirPresets = listOf(
        ZikirPreset("Sübhânallâh", "سُبْحَانَ اللَّهِ", 33),
        ZikirPreset("Elhamdülillâh", "الْحَمْدُ لِلَّهِ", 33),
        ZikirPreset("Allâhu Ekber", "اللَّهُ أَكْبَرُ", 33),
        ZikirPreset("Lâ ilâhe illallâh", "لَا إِلَهَ إِلَّا اللَّهُ", 99),
        ZikirPreset("Estağfirullâh", "أَسْتَغْفِرُ اللَّهَ", 100),
        ZikirPreset("Salavât-ı Şerîfe", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", 100)
    )

    val kazaList: StateFlow<List<KazaNamazEntity>> = dao.observeKazaNamaz()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val kazaHistory: StateFlow<List<KazaHistoryEntity>> = dao.observeKazaHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hatimPlans: StateFlow<List<HatimPlanEntity>> = dao.observeHatimPlans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeHatimDays: StateFlow<List<HatimDayEntity>> = hatimPlans
        .map { plans -> plans.firstOrNull { it.isActive } ?: plans.firstOrNull() }
        .flatMapLatest { active ->
            if (active != null) dao.observeHatimDays(active.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val familyHatimJuzList: StateFlow<List<FamilyHatimJuzEntity>> = dao.observeFamilyHatim()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fastingLogs: StateFlow<List<FastingLogEntity>> = dao.observeFastingLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val zikirHistory: StateFlow<List<ZikirHistoryEntity>> = dao.observeZikirHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memorizedKeys: StateFlow<Set<String>> = dao.observeMemorizedItems()
        .map { list -> list.filter { it.memorized }.map { it.itemKey }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val ramadanJuzDays: StateFlow<List<RamadanJuzDayEntity>> = dao.observeRamadanJuzDays()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _juzStarts = MutableStateFlow<List<JuzStartInfo>>(emptyList())
    val juzStarts: StateFlow<List<JuzStartInfo>> = _juzStarts.asStateFlow()

    val settings = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.data.preferences.UserSettings())

    init {
        viewModelScope.launch {
            if (dao.getKazaNamazOnce().isEmpty()) {
                dao.upsertKazaList(defaultKazaRows())
            }
            if (dao.getFamilyHatimOnce().isEmpty()) {
                dao.upsertFamilyJuzList((1..30).map { FamilyHatimJuzEntity(juzNumber = it) })
            }
            if (dao.getRamadanJuzDaysOnce().isEmpty()) {
                dao.upsertRamadanJuzDays((1..30).map { RamadanJuzDayEntity(dayNumber = it) })
            }
            _juzStarts.value = quranRepo.getAllJuzStarts()
        }
    }

    private fun defaultKazaRows(): List<KazaNamazEntity> = listOf(
        KazaNamazEntity("SABAH", "Sabah", 0, 0, 0),
        KazaNamazEntity("OGLE", "Öğle", 0, 0, 1),
        KazaNamazEntity("IKINDI", "İkindi", 0, 0, 2),
        KazaNamazEntity("AKSAM", "Akşam", 0, 0, 3),
        KazaNamazEntity("YATSI", "Yatsı", 0, 0, 4),
        KazaNamazEntity("VITIR", "Vitir", 0, 0, 5)
    )

    // Kaza Namazı Actions
    fun addKazaDays(days: Int) {
        if (days <= 0) return
        viewModelScope.launch {
            val current = dao.getKazaNamazOnce().ifEmpty { defaultKazaRows() }
            val updated = current.map { it.copy(remainingCount = it.remainingCount + days) }
            dao.upsertKazaList(updated)
        }
    }

    fun setKazaCountForVakit(vakitKey: String, count: Int) {
        viewModelScope.launch {
            val current = dao.getKazaNamazOnce().firstOrNull { it.vakitKey == vakitKey } ?: return@launch
            dao.upsertKaza(current.copy(remainingCount = count.coerceAtLeast(0)))
        }
    }

    fun completeOneKaza(vakitKey: String) {
        viewModelScope.launch {
            val current = dao.getKazaNamazOnce().firstOrNull { it.vakitKey == vakitKey } ?: return@launch
            if (current.remainingCount > 0) {
                dao.upsertKaza(
                    current.copy(
                        remainingCount = current.remainingCount - 1,
                        completedCount = current.completedCount + 1
                    )
                )
                dao.insertKazaHistory(KazaHistoryEntity(vakitKey = vakitKey, delta = 1))
            }
        }
    }

    // Hatim Takibi Actions
    fun createHatimPlan(title: String, totalDays: Int) {
        val safeDays = totalDays.coerceIn(1, 365)
        viewModelScope.launch {
            dao.deactivateActiveHatims()
            val todayEpoch = Calendar.getInstance().let { c ->
                (c.timeInMillis + c.timeZone.getOffset(c.timeInMillis)) / TimeUnit.DAYS.toMillis(1)
            }
            val planId = dao.insertHatimPlan(
                HatimPlanEntity(
                    title = title.ifBlank { "$safeDays Günlük Hatim" },
                    totalDays = safeDays,
                    startEpochDay = todayEpoch,
                    isActive = true,
                    isCompleted = false
                )
            )
            val totalPages = 604
            val daysList = mutableListOf<HatimDayEntity>()
            var currentPage = 1
            for (d in 1..safeDays) {
                val targetEnd = ceil(d * totalPages.toDouble() / safeDays).toInt().coerceIn(currentPage, totalPages)
                val startJuz = (((currentPage - 1) / 20) + 1).coerceIn(1, 30)
                val endJuz = (((targetEnd - 1) / 20) + 1).coerceIn(startJuz, 30)
                daysList.add(
                    HatimDayEntity(
                        planId = planId,
                        dayNumber = d,
                        startPage = currentPage,
                        endPage = targetEnd,
                        startJuz = startJuz,
                        endJuz = endJuz
                    )
                )
                currentPage = (targetEnd + 1).coerceAtMost(totalPages)
            }
            dao.insertHatimDays(daysList)
        }
    }

    fun toggleHatimDay(day: HatimDayEntity) {
        viewModelScope.launch {
            val newDone = !day.isDone
            dao.updateHatimDayDone(day.id, newDone, if (newDone) System.currentTimeMillis() else null)
            val remaining = dao.countRemainingHatimDays(day.planId)
            if (remaining == 0) {
                dao.updateHatimCompletion(day.planId, completed = true, active = false, completedAt = System.currentTimeMillis())
            } else {
                dao.updateHatimCompletion(day.planId, completed = false, active = true, completedAt = null)
            }
        }
    }

    // Aile Hatim Sofrası Actions
    fun updateFamilyJuz(juzNumber: Int, assigneeName: String, status: String) {
        viewModelScope.launch {
            dao.upsertFamilyJuz(
                FamilyHatimJuzEntity(
                    juzNumber = juzNumber,
                    assigneeName = assigneeName.trim(),
                    status = status,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun resetFamilyHatim() {
        viewModelScope.launch {
            dao.upsertFamilyJuzList((1..30).map { FamilyHatimJuzEntity(juzNumber = it) })
        }
    }

    fun buildFamilyShareText(list: List<FamilyHatimJuzEntity>): String {
        val doneCount = list.count { it.status == "OKUNDU" }
        val readingCount = list.count { it.status == "OKUNUYOR" }
        val sb = StringBuilder()
        sb.appendLine("Aile Hatim Sofrası Durumu ($doneCount/30 Tamamlandı, $readingCount Okunuyor)")
        sb.appendLine("--------------------------------")
        list.sortedBy { it.juzNumber }.forEach { item ->
            val who = item.assigneeName.ifBlank { "Atanmadı" }
            val statusLabel = when (item.status) {
                "OKUNDU" -> "Okundu"
                "OKUNUYOR" -> "Okunuyor"
                else -> "Bekliyor"
            }
            sb.appendLine("${item.juzNumber}. Cüz: $who ($statusLabel)")
        }
        return sb.toString()
    }

    // Oruç & Ramazan Actions
    fun logFastingDay(epochDay: Long, type: String, note: String = "") {
        viewModelScope.launch {
            dao.upsertFastingLog(FastingLogEntity(epochDay = epochDay, type = type, note = note))
        }
    }

    fun removeFastingLog(epochDay: Long) {
        viewModelScope.launch { dao.deleteFastingByDay(epochDay) }
    }

    fun adjustRamadanKazaDebt(delta: Int) {
        viewModelScope.launch {
            val current = settings.value.ramadanKazaDebtCount
            settingsRepo.updateRamadanKazaDebt((current + delta).coerceAtLeast(0))
        }
    }

    // Zikirmatik Actions
    fun incrementZikir(isTesbihatMode: Boolean, onTargetReached: () -> Unit) {
        viewModelScope.launch {
            val s = settings.value
            val nextCount = s.zikirCurrentCount + 1
            val nextTotal = s.zikirTotalCount + 1
            val target = s.zikirTargetCount.coerceAtLeast(1)

            if (nextCount >= target) {
                onTargetReached()
                val preset = zikirPresets.getOrElse(s.zikirPresetIndex) { zikirPresets.first() }
                dao.insertZikirHistory(
                    ZikirHistoryEntity(
                        title = preset.title,
                        targetCount = target,
                        completedCount = nextCount
                    )
                )
                if (isTesbihatMode && s.zikirPresetIndex in 0..1) {
                    settingsRepo.updateZikirState(
                        presetIndex = s.zikirPresetIndex + 1,
                        currentCount = 0,
                        targetCount = 33,
                        totalCount = nextTotal
                    )
                } else {
                    settingsRepo.updateZikirState(currentCount = 0, totalCount = nextTotal)
                }
            } else {
                settingsRepo.updateZikirState(currentCount = nextCount, totalCount = nextTotal)
            }
        }
    }

    fun selectZikirPreset(index: Int) {
        viewModelScope.launch {
            val preset = zikirPresets.getOrElse(index) { zikirPresets.first() }
            settingsRepo.updateZikirState(
                presetIndex = index,
                currentCount = 0,
                targetCount = preset.target
            )
        }
    }

    fun setZikirTarget(target: Int) {
        viewModelScope.launch {
            settingsRepo.updateZikirState(targetCount = min(target.coerceAtLeast(1), 10000))
        }
    }

    fun resetZikirCounter() {
        viewModelScope.launch {
            settingsRepo.updateZikirState(currentCount = 0)
        }
    }

    fun setZikirVibration(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.updateZikirState(vibration = enabled) }
    }

    fun startNamazTesbihatFlow() {
        viewModelScope.launch {
            settingsRepo.updateZikirState(presetIndex = 0, currentCount = 0, targetCount = 33)
        }
    }

    // Ezber Durumu
    fun toggleMemorized(itemKey: String, current: Boolean) {
        viewModelScope.launch {
            dao.upsertMemorizedItem(MemorizedItemEntity(itemKey = itemKey, memorized = !current))
        }
    }

    // Ramazan Cüz Takvimi (30 Günde 30 Cüz)
    fun toggleRamadanJuzDay(dayNumber: Int) {
        viewModelScope.launch {
            val currentList = dao.getRamadanJuzDaysOnce().ifEmpty {
                val init = (1..30).map { RamadanJuzDayEntity(dayNumber = it) }
                dao.upsertRamadanJuzDays(init)
                init
            }
            val target = currentList.firstOrNull { it.dayNumber == dayNumber } ?: return@launch
            val newDone = !target.isDone
            val now = System.currentTimeMillis()
            dao.updateRamadanJuzDone(dayNumber, newDone, if (newDone) now else null)

            val updated = dao.getRamadanJuzDaysOnce()
            val allDone = updated.size == 30 && updated.all { it.isDone }
            val s = settings.value
            if (allDone && s.ramadanJuzCompletedHatimPlanId == null) {
                val autoWindow = HijriCalendarEngine.currentRamadanWindow()
                val startEpoch = autoWindow?.startEpochDay
                    ?: s.ramadanJuzManualStartEpochDay
                    ?: HijriCalendarEngine.calendarToLocalEpochDay(Calendar.getInstance())
                val title = if (autoWindow != null) {
                    "Ramazan ${autoWindow.hijriYear} Cüz Hatmi (30 Cüz)"
                } else {
                    "Ramazan Cüz Takvimi Hatmi (30 Cüz)"
                }
                val planId = dao.insertHatimPlan(
                    HatimPlanEntity(
                        title = title,
                        totalDays = 30,
                        startEpochDay = startEpoch,
                        isActive = false,
                        isCompleted = true,
                        completedAt = now
                    )
                )
                val totalPages = 604
                val daysList = mutableListOf<HatimDayEntity>()
                var currentPage = 1
                for (d in 1..30) {
                    val targetEnd = ceil(d * totalPages.toDouble() / 30).toInt().coerceIn(currentPage, totalPages)
                    daysList.add(
                        HatimDayEntity(
                            planId = planId,
                            dayNumber = d,
                            startPage = currentPage,
                            endPage = targetEnd,
                            startJuz = d,
                            endJuz = d,
                            isDone = true,
                            doneAt = now
                        )
                    )
                    currentPage = (targetEnd + 1).coerceAtMost(totalPages)
                }
                dao.insertHatimDays(daysList)
                settingsRepo.updateRamadanJuzCompletedHatimPlanId(planId)
            }
        }
    }

    fun setRamadanManualStartDate(epochDay: Long?) {
        viewModelScope.launch {
            settingsRepo.updateRamadanJuzManualStart(epochDay)
        }
    }

    fun resetRamadanJuzPlan() {
        viewModelScope.launch {
            dao.upsertRamadanJuzDays((1..30).map { RamadanJuzDayEntity(dayNumber = it) })
            settingsRepo.updateRamadanJuzCompletedHatimPlanId(null)
        }
    }

    fun syncRamadanToFamilyHatim(copyCompletionStatus: Boolean) {
        viewModelScope.launch {
            if (!copyCompletionStatus) return@launch
            val ramadanDays = dao.getRamadanJuzDaysOnce().associateBy { it.dayNumber }
            val existingFamily = dao.getFamilyHatimOnce().ifEmpty {
                (1..30).map { FamilyHatimJuzEntity(juzNumber = it) }
            }.associateBy { it.juzNumber }
            val now = System.currentTimeMillis()
            val merged = (1..30).map { juz ->
                val fam = existingFamily[juz] ?: FamilyHatimJuzEntity(juzNumber = juz)
                val rDay = ramadanDays[juz]
                val newStatus = if (rDay?.isDone == true) "OKUNDU" else if (fam.status == "OKUNDU") "BEKLIYOR" else fam.status
                fam.copy(status = newStatus, updatedAt = now)
            }
            dao.upsertFamilyJuzList(merged)
        }
    }
}
