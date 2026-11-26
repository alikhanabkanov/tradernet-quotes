package com.abkanov.quotes.ui.quotes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abkanov.quotes.data.DEFAULT_TICKERS
import com.abkanov.quotes.data.QuotesRepository
import com.abkanov.quotes.data.TopSecuritiesApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class QuotesViewModel @Inject constructor(
    private val repository: QuotesRepository,
    private val topSecuritiesApi: TopSecuritiesApi,
) : ViewModel() {

    private val selectedList = MutableStateFlow(QuoteList.Default)
    private val reloadToken = MutableStateFlow(0)

    /**
     * The socket is open only while the screen is visible: [SharingStarted.WhileSubscribed]
     * unsubscribes 5 s after the app goes to background and survives configuration changes.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<QuotesUiState> = combine(selectedList, reloadToken) { list, _ -> list }
        .flatMapLatest(::observeList)
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QuotesUiState())

    fun select(list: QuoteList) = selectedList.update { list }

    fun retry() = reloadToken.update { it + 1 }

    private fun observeList(list: QuoteList): Flow<QuotesUiState> = flow {
        emit(QuotesUiState(list = list, content = QuotesContent.Loading))

        val tickers = when (list) {
            QuoteList.Default -> DEFAULT_TICKERS
            QuoteList.TopRussia -> try {
                topSecuritiesApi.russianStocks()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emit(QuotesUiState(list = list, content = QuotesContent.Error))
                return@flow
            }
        }

        val highlights = HighlightTracker()
        repository.observe(tickers)
            .conflate()
            .map { snapshot ->
                QuotesUiState(
                    list = list,
                    content = QuotesContent.Rows(
                        snapshot.quotes.map { it.toRowUi(highlights.track(it.ticker, it.changePercent)) },
                    ),
                    connection = snapshot.connection,
                )
            }
            .collect(::emit)
    }
}
