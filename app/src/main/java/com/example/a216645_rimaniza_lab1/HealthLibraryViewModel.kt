package com.example.a216645_rimaniza_lab1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a216645_rimaniza_lab1.data.remote.HealthArticle
import com.example.a216645_rimaniza_lab1.data.remote.HealthLibraryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class HealthTopic(
    val label: String,
    val keyword: String
) {
    MENSTRUAL_HEALTH(
        "Menstrual Health",
        "menstruation"
    ),
    PERIOD_PAIN(
        "Period Pain",
        "menstrual cramps"
    ),
    PMS(
        "PMS",
        "premenstrual syndrome"
    ),
    IRREGULAR_PERIODS(
        "Irregular Periods",
        "menstrual disorders"
    ),
    PCOS(
        "PCOS",
        "polycystic ovary syndrome"
    ),
    ENDOMETRIOSIS(
        "Endometriosis",
        "endometriosis"
    )
}

data class HealthLibraryState(
    val selectedTopic: HealthTopic = HealthTopic.MENSTRUAL_HEALTH,
    val articles: List<HealthArticle> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val error: String? = null
)

class HealthLibraryViewModel : ViewModel() {

    private val _state = MutableStateFlow(
        HealthLibraryState()
    )

    val state = _state.asStateFlow()

    // Select health topic
    fun selectTopic(topic: HealthTopic) {

        if (_state.value.isLoading) return

        _state.value = HealthLibraryState(
            selectedTopic = topic
        )
    }

    // Fetch articles from MedlinePlus
    fun searchArticles() {

        if (_state.value.isLoading) return

        val topic = _state.value.selectedTopic

        _state.value = _state.value.copy(
            isLoading = true,
            hasSearched = false,
            error = null,
            articles = emptyList()
        )

        viewModelScope.launch {

            try {

                val articles =
                    HealthLibraryRepository.searchArticles(
                        topic.keyword
                    )

                _state.value = _state.value.copy(
                    articles = articles,
                    isLoading = false,
                    hasSearched = true
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Unable to load articles. " +
                            "Check your internet connection and try again."
                )
            }
        }
    }
}