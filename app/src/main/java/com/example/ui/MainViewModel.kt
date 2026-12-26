package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator.ExpressionEngine
import com.example.database.DailyStatsEntity
import com.example.database.HistoryEntity
import com.example.database.HridayDatabase
import com.example.repository.CalculatorRepository
import com.example.settings.AccentTheme
import com.example.settings.AppLanguage
import com.example.settings.SettingsRepository
import com.example.settings.ThemeMode
import com.example.settings.UserSettings
import com.example.tools.CalculatorTool
import com.example.tools.ToolCategory
import com.example.tools.ToolCatalog
import com.example.tools.ToolResult
import com.example.utils.NumberFormatter
import com.example.widget.QuickCalcWidgetProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val displayResult: String = "0",
    val errorText: String? = null,
    val memoryValue: Double = 0.0,
    val hasMemory: Boolean = false,
    val scientificExpanded: Boolean = false,
    val justEvaluated: Boolean = false,
    val scientificNotationForced: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HridayDatabase.getInstance(application)
    val repository = CalculatorRepository(
        historyDao = db.historyDao(),
        favoriteDao = db.favoriteDao(),
        statsDao = db.dailyStatsDao()
    )
    val settingsRepo = SettingsRepository(application)

    val settings: StateFlow<UserSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private val _calcState = MutableStateFlow(CalculatorUiState())
    val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    val historyItems: StateFlow<List<HistoryEntity>> = _historyQuery
        .flatMapLatest { repository.searchHistory(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentHistory: StateFlow<List<HistoryEntity>> = repository.recentHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val recentStats: StateFlow<List<DailyStatsEntity>> = repository.recentStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCalculations: StateFlow<Int> = repository.totalCalculations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalToolsUsed: StateFlow<Int> = repository.totalToolsUsed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todayCalculations: StateFlow<Int> = recentStats
        .combine(_calcState) { stats, _ ->
            val key = CalculatorRepository.todayKey()
            stats.firstOrNull { it.dateKey == key }?.calculationCount ?: 0
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _toolsQuery = MutableStateFlow("")
    val toolsQuery: StateFlow<String> = _toolsQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ToolCategory?>(null)
    val selectedCategory: StateFlow<ToolCategory?> = _selectedCategory.asStateFlow()

    private val _bdOnlyFilter = MutableStateFlow(false)
    val bdOnlyFilter: StateFlow<Boolean> = _bdOnlyFilter.asStateFlow()

    private val _favoritesOnlyFilter = MutableStateFlow(false)
    val favoritesOnlyFilter: StateFlow<Boolean> = _favoritesOnlyFilter.asStateFlow()

    val filteredTools: StateFlow<List<CalculatorTool>> = combine(
        _toolsQuery,
        _selectedCategory,
        _bdOnlyFilter,
        _favoritesOnlyFilter,
        favoriteIds
    ) { q, cat, bdOnly, favOnly, favs ->
        ToolCatalog.search(q, cat, bdOnly).let { list ->
            if (favOnly) list.filter { it.id in favs } else list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ToolCatalog.allTools)

    private var restoredInitial = false

    init {
        viewModelScope.launch {
            settingsRepo.settingsFlow.collect { s ->
                if (!restoredInitial) {
                    restoredInitial = true
                    _calcState.update {
                        it.copy(
                            scientificExpanded = s.scientificDefault,
                            displayResult = s.lastResult.ifBlank { "0" }
                        )
                    }
                    if (!s.appLockEnabled) {
                        _isUnlocked.value = true
                    }
                }
            }
        }
    }

    // ---- App Lock ----
    fun unlockWithPin(pin: String): Boolean {
        val s = settings.value
        val ok = settingsRepo.verifyPin(pin, s.pinHash, s.pinSalt)
        if (ok) _isUnlocked.value = true
        return ok
    }

    fun enableAppLock(pin: String) {
        viewModelScope.launch {
            settingsRepo.enableAppLock(pin)
            _isUnlocked.value = true
        }
    }

    fun disableAppLock() {
        viewModelScope.launch {
            settingsRepo.disableAppLock()
            _isUnlocked.value = true
        }
    }

    // ---- Basic & Scientific Calculator Actions ----
    fun appendToken(token: String) {
        _calcState.update { state ->
            val isOp = token in listOf("+", "−", "-", "×", "÷", "^")
            val baseExpr = if (state.justEvaluated) {
                if (isOp) state.displayResult.replace(",", "") else ""
            } else {
                state.expression
            }
            val next = if (token == "." && baseExpr.takeLastWhile { it.isDigit() || it == '.' }.contains('.')) {
                baseExpr
            } else {
                baseExpr + token
            }
            updatePreview(state.copy(expression = next, errorText = null, justEvaluated = false))
        }
    }

    fun insertPaste(text: String) {
        val cleaned = NumberFormatter.toEnglishDigits(text)
            .replace(",", "")
            .replace("৳", "")
            .filter { it.isDigit() || it in "+-×÷*/().^%eE" }
        if (cleaned.isNotEmpty()) {
            _calcState.update { state ->
                val base = if (state.justEvaluated) "" else state.expression
                updatePreview(state.copy(expression = base + cleaned, errorText = null, justEvaluated = false))
            }
        }
    }

    fun backspace() {
        _calcState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val funcs = listOf("asin(", "acos(", "atan(", "sinh(", "cosh(", "tanh(", "sin(", "cos(", "tan(", "sqrt(", "cbrt(", "log(", "ln(", "exp(", "abs(")
            val matched = funcs.firstOrNull { state.expression.endsWith(it) }
            val next = if (matched != null) {
                state.expression.dropLast(matched.length)
            } else {
                state.expression.dropLast(1)
            }
            updatePreview(state.copy(expression = next, errorText = null, justEvaluated = false))
        }
    }

    fun clearAll() {
        _calcState.update {
            it.copy(expression = "", previewResult = "", displayResult = "0", errorText = null, justEvaluated = false)
        }
    }

    fun toggleScientific(force: Boolean? = null) {
        _calcState.update { it.copy(scientificExpanded = force ?: !it.scientificExpanded) }
    }

    fun toggleAngleUnit() {
        viewModelScope.launch {
            val next = !settings.value.angleUnitDegrees
            settingsRepo.setAngleUnitDegrees(next)
            _calcState.update { updatePreview(it, angleDegOverride = next) }
        }
    }

    fun toggleScientificNotation() {
        _calcState.update { state ->
            val forced = !state.scientificNotationForced
            val currentVal = ExpressionEngine.evaluate(
                state.expression.ifBlank { state.displayResult },
                settings.value.angleUnitDegrees
            )
            val formatted = if (currentVal is ExpressionEngine.EvalResult.Success) {
                NumberFormatter.formatNumber(
                    currentVal.value,
                    precision = settings.value.decimalPrecision,
                    useBengali = false,
                    forceScientific = forced
                )
            } else state.displayResult
            state.copy(scientificNotationForced = forced, displayResult = formatted)
        }
    }

    fun toggleParenthesis() {
        _calcState.update { state ->
            val expr = if (state.justEvaluated) "" else state.expression
            val open = expr.count { it == '(' }
            val close = expr.count { it == ')' }
            val last = expr.lastOrNull()
            val token = if (open > close && last != null && (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '%')) {
                ")"
            } else {
                "("
            }
            updatePreview(state.copy(expression = expr + token, justEvaluated = false))
        }
    }

    fun evaluateExpression() {
        val state = _calcState.value
        val expr = state.expression.ifBlank { return }
        val s = settings.value
        when (val res = ExpressionEngine.evaluate(expr, s.angleUnitDegrees)) {
            is ExpressionEngine.EvalResult.Success -> {
                val formatted = NumberFormatter.formatNumber(
                    res.value,
                    precision = s.decimalPrecision,
                    useBengali = false,
                    forceScientific = state.scientificNotationForced
                )
                _calcState.update {
                    it.copy(
                        displayResult = formatted,
                        previewResult = "",
                        errorText = null,
                        justEvaluated = true
                    )
                }
                viewModelScope.launch {
                    repository.recordCalculation(
                        expression = expr,
                        result = formatted,
                        toolId = if (state.scientificExpanded) "sci_calc" else "basic_calc",
                        toolName = if (state.scientificExpanded) "Scientific Calculator" else "Basic Calculator",
                        category = "Core & Math",
                        isToolCalculation = false
                    )
                    settingsRepo.saveLastCalculation(expr, formatted)
                    QuickCalcWidgetProvider.updateWidgetState(getApplication(), expr, formatted)
                }
            }
            is ExpressionEngine.EvalResult.Error -> {
                _calcState.update { it.copy(errorText = res.message, previewResult = "") }
            }
        }
    }

    fun loadExpressionFromHistory(expression: String, result: String) {
        _calcState.update {
            it.copy(
                expression = expression,
                displayResult = result,
                previewResult = "",
                errorText = null,
                justEvaluated = false
            )
        }
    }

    // Memory functions (M+, M-, MR, MC)
    fun memoryAdd() = applyMemoryDelta(1.0)
    fun memorySub() = applyMemoryDelta(-1.0)
    fun memoryClear() {
        _calcState.update { it.copy(memoryValue = 0.0, hasMemory = false) }
    }
    fun memoryRecall() {
        val mem = _calcState.value.memoryValue
        val formatted = NumberFormatter.formatNumber(mem, settings.value.decimalPrecision, useGrouping = false)
        appendToken(formatted)
    }

    private fun applyMemoryDelta(sign: Double) {
        val state = _calcState.value
        val source = state.previewResult.ifBlank { state.displayResult }
        val value = NumberFormatter.parseDouble(source) ?: return
        _calcState.update {
            val next = it.memoryValue + sign * value
            it.copy(memoryValue = next, hasMemory = next != 0.0)
        }
    }

    private fun updatePreview(
        state: CalculatorUiState,
        angleDegOverride: Boolean? = null
    ): CalculatorUiState {
        if (state.expression.isBlank()) {
            return state.copy(previewResult = "")
        }
        val deg = angleDegOverride ?: settings.value.angleUnitDegrees
        val p = ExpressionEngine.tryPreview(state.expression, deg)
        val preview = p?.let {
            NumberFormatter.formatNumber(
                it,
                precision = settings.value.decimalPrecision,
                useBengali = false,
                forceScientific = state.scientificNotationForced
            )
        } ?: ""
        return state.copy(previewResult = preview)
    }

    // ---- Tools Filtering ----
    fun setToolsQuery(q: String) { _toolsQuery.value = q }
    fun setSelectedCategory(cat: ToolCategory?) {
        _selectedCategory.value = cat
        _bdOnlyFilter.value = false
        _favoritesOnlyFilter.value = false
    }
    fun setBdOnlyFilter(enabled: Boolean) {
        _bdOnlyFilter.value = enabled
        if (enabled) {
            _selectedCategory.value = null
            _favoritesOnlyFilter.value = false
        }
    }
    fun setFavoritesOnlyFilter(enabled: Boolean) {
        _favoritesOnlyFilter.value = enabled
        if (enabled) {
            _selectedCategory.value = null
            _bdOnlyFilter.value = false
        }
    }

    fun toggleFavorite(toolId: String) {
        viewModelScope.launch {
            val currently = toolId in favoriteIds.value
            repository.toggleFavorite(toolId, currently)
        }
    }

    fun saveToolResult(tool: CalculatorTool, summaryExpr: String, result: ToolResult) {
        if (result.error != null) return
        viewModelScope.launch {
            repository.recordCalculation(
                expression = summaryExpr,
                result = result.primaryValue,
                toolId = tool.id,
                toolName = tool.nameEn,
                category = tool.category.titleEn,
                isToolCalculation = true
            )
            settingsRepo.saveLastCalculation("${tool.nameEn}: $summaryExpr", result.primaryValue)
            QuickCalcWidgetProvider.updateWidgetState(getApplication(), tool.nameEn, result.primaryValue)
        }
    }

    // ---- History ----
    fun setHistoryQuery(q: String) { _historyQuery.value = q }
    fun togglePin(item: HistoryEntity) { viewModelScope.launch { repository.togglePin(item) } }
    fun deleteHistoryItem(id: Long) { viewModelScope.launch { repository.deleteHistory(id) } }
    fun clearUnpinnedHistory() { viewModelScope.launch { repository.clearUnpinnedHistory() } }
    fun clearAllHistory() { viewModelScope.launch { repository.clearAllHistory() } }

    // ---- Settings ----
    fun setThemeMode(mode: ThemeMode) { viewModelScope.launch { settingsRepo.setThemeMode(mode) } }
    fun setAccentTheme(accent: AccentTheme) { viewModelScope.launch { settingsRepo.setAccentTheme(accent) } }
    fun setLanguage(lang: AppLanguage) { viewModelScope.launch { settingsRepo.setLanguage(lang) } }
    fun setUseBengaliDigits(enabled: Boolean) { viewModelScope.launch { settingsRepo.setUseBengaliDigits(enabled) } }
    fun setHapticEnabled(enabled: Boolean) { viewModelScope.launch { settingsRepo.setHapticEnabled(enabled) } }
    fun setSoundEnabled(enabled: Boolean) { viewModelScope.launch { settingsRepo.setSoundEnabled(enabled) } }
    fun setDecimalPrecision(p: Int) { viewModelScope.launch { settingsRepo.setDecimalPrecision(p) } }
    fun setCompactKeypad(compact: Boolean) { viewModelScope.launch { settingsRepo.setCompactKeypad(compact) } }
    fun setScientificDefault(enabled: Boolean) { viewModelScope.launch { settingsRepo.setScientificDefault(enabled) } }
    fun grantAdFreePass() { viewModelScope.launch { settingsRepo.grantAdFreePass(24L) } }

    suspend fun onToolOpenedAndShouldShowInterstitial(): Boolean {
        val s = settings.value
        if (s.isAdFreeActive) return false
        val opens = settingsRepo.incrementToolOpenCount()
        val cooledDown = System.currentTimeMillis() - s.lastInterstitialMillis >= com.example.ads.AdConfig.INTERSTITIAL_COOLDOWN_MS
        return opens >= com.example.ads.AdConfig.MIN_TOOL_OPENS_BEFORE_INTERSTITIAL && cooledDown
    }

    fun markInterstitialShown() {
        viewModelScope.launch { settingsRepo.markInterstitialShown() }
    }
}
