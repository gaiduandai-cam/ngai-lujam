package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HymnEntity
import com.example.data.model.HymnCategory
import com.example.data.model.LujamSortMode
import com.example.data.model.ReaderPaperMode
import com.example.data.model.ReaderSettings
import com.example.data.repository.HymnRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HymnalUiState(
    val isLoading: Boolean = true,
    val allHymns: List<HymnEntity> = emptyList(),
    val filteredHymns: List<HymnEntity> = emptyList(),
    val favorites: List<HymnEntity> = emptyList(),
    val setlist: List<HymnEntity> = emptyList(),
    val recentlyOpened: List<HymnEntity> = emptyList(),
    val featuredHymn: HymnEntity? = null,
    val searchQuery: String = "",
    val selectedCategory: HymnCategory? = null,
    val selectedLetter: String? = null,
    val sortMode: LujamSortMode = LujamSortMode.ALPHABETICAL,
    val readerSettings: ReaderSettings = ReaderSettings()
)

class HymnalViewModel(
    private val repository: HymnRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<HymnCategory?>(null)
    private val selectedLetter = MutableStateFlow<String?>(null)
    private val sortMode = MutableStateFlow(LujamSortMode.ALPHABETICAL)
    private val isSeeded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeeded.value = true
        }
    }

    private val coreDataFlow = combine(
        repository.allHymns,
        repository.favorites,
        repository.setlist,
        repository.recentlyOpened,
        repository.readerSettings
    ) { all, favs, setlist, recent, settings ->
        CoreDataBundle(all, favs, setlist, recent, settings)
    }

    private val filterControlsFlow = combine(
        searchQuery,
        selectedCategory,
        selectedLetter,
        sortMode
    ) { query, category, letter, sort ->
        FilterControls(query, category, letter, sort)
    }

    val uiState: StateFlow<HymnalUiState> = combine(
        coreDataFlow,
        filterControlsFlow,
        isSeeded
    ) { bundle, controls, seeded ->
        val trimmed = controls.query.trim().lowercase()
        val letterUpper = controls.letter?.uppercase()

        val filteredUnsorted = bundle.all.filter { hymn ->
            val matchesCategory = controls.category == null || hymn.belongsToCategory(controls.category)
            val matchesLetter = letterUpper == null ||
                hymn.title.trimStart().uppercase().startsWith(letterUpper)
            val matchesQuery = trimmed.isEmpty() ||
                hymn.number.toString().contains(trimmed) ||
                hymn.title.lowercase().contains(trimmed) ||
                hymn.englishSubtitle.lowercase().contains(trimmed) ||
                hymn.versesText.lowercase().contains(trimmed) ||
                hymn.chorusText.lowercase().contains(trimmed)
            matchesCategory && matchesLetter && matchesQuery
        }

        val filtered = when (controls.sortMode) {
            LujamSortMode.ALPHABETICAL -> filteredUnsorted.sortedWith(
                compareBy<HymnEntity> { it.title.lowercase() }.thenBy { it.number }
            )
            LujamSortMode.NUMBER -> filteredUnsorted.sortedWith(
                compareBy<HymnEntity> { it.number }.thenBy { it.title.lowercase() }
            )
        }

        val featured = bundle.all.firstOrNull { it.number == 61 } ?: bundle.all.firstOrNull()

        HymnalUiState(
            isLoading = !seeded && bundle.all.isEmpty(),
            allHymns = bundle.all,
            filteredHymns = filtered,
            favorites = bundle.favorites,
            setlist = bundle.setlist,
            recentlyOpened = bundle.recent,
            featuredHymn = featured,
            searchQuery = controls.query,
            selectedCategory = controls.category,
            selectedLetter = controls.letter,
            sortMode = controls.sortMode,
            readerSettings = bundle.settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HymnalUiState()
    )

    fun observeHymn(id: Int): Flow<HymnEntity?> = repository.observeHymn(id)

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: HymnCategory?) {
        selectedCategory.value = category
    }

    fun selectLetter(letter: String?) {
        selectedLetter.value = letter
    }

    fun toggleSortMode() {
        sortMode.value = when (sortMode.value) {
            LujamSortMode.ALPHABETICAL -> LujamSortMode.NUMBER
            LujamSortMode.NUMBER -> LujamSortMode.ALPHABETICAL
        }
    }

    fun markOpened(id: Int) {
        viewModelScope.launch {
            repository.markOpened(id)
        }
    }

    fun toggleFavorite(hymn: HymnEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(hymn.id, hymn.isFavorite)
        }
    }

    fun toggleSetlist(hymn: HymnEntity) {
        viewModelScope.launch {
            repository.toggleSetlist(hymn.id, hymn.isInSetlist)
        }
    }

    fun clearSetlist() {
        viewModelScope.launch {
            repository.clearSetlist()
        }
    }

    suspend fun findHymnIdByNumber(number: Int): Int? {
        return repository.getHymnByNumber(number)?.id
    }

    suspend fun getHymnById(id: Int): HymnEntity? {
        return repository.getHymnById(id)
    }

    suspend fun saveHymn(
        existingId: Int?,
        number: Int,
        title: String,
        englishSubtitle: String,
        category: HymnCategory,
        tuneOrKey: String,
        versesText: String,
        chorusText: String
    ): Int {
        val existing = if (existingId != null && existingId > 0) {
            repository.getHymnById(existingId)
        } else null

        val csv = if (category == HymnCategory.KHRISTIAN_LUZAAM) {
            HymnCategory.KHRISTIAN_LUZAAM.id
        } else {
            "${HymnCategory.KHRISTIAN_LUZAAM.id},${category.id}"
        }

        val entity = HymnEntity(
            id = existing?.id ?: 0,
            number = number,
            title = title.trim(),
            englishSubtitle = englishSubtitle.trim(),
            categoryId = category.id,
            categoriesCsv = csv,
            versesText = versesText.trim(),
            chorusText = chorusText.trim(),
            tuneOrKey = tuneOrKey.trim().ifBlank { "Ngai Lujam" },
            isFavorite = existing?.isFavorite ?: false,
            isInSetlist = existing?.isInSetlist ?: false,
            setlistOrder = existing?.setlistOrder ?: 0,
            lastOpenedAt = existing?.lastOpenedAt ?: 0L,
            isUserCustom = existing?.isUserCustom ?: true
        )
        return repository.saveHymn(entity)
    }

    fun deleteHymn(id: Int) {
        viewModelScope.launch {
            repository.deleteHymn(id)
        }
    }

    fun updateFontSize(sizeSp: Float) {
        viewModelScope.launch {
            repository.updateFontSize(sizeSp)
        }
    }

    fun updatePaperMode(mode: ReaderPaperMode) {
        viewModelScope.launch {
            repository.updatePaperMode(mode)
        }
    }

    fun updateKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateKeepScreenOn(enabled)
        }
    }

    private data class CoreDataBundle(
        val all: List<HymnEntity>,
        val favorites: List<HymnEntity>,
        val setlist: List<HymnEntity>,
        val recent: List<HymnEntity>,
        val settings: ReaderSettings
    )

    private data class FilterControls(
        val query: String,
        val category: HymnCategory?,
        val letter: String?,
        val sortMode: LujamSortMode
    )
}

class HymnalViewModelFactory(
    private val repository: HymnRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HymnalViewModel::class.java)) {
            return HymnalViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
