package com.abkanov.quotes.ui.quotes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abkanov.quotes.R
import com.abkanov.quotes.data.ConnectionState
import com.abkanov.quotes.ui.theme.LocalQuoteColors

@Composable
fun QuotesRoute(viewModel: QuotesViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    QuotesScreen(
        state = state,
        onSelectList = viewModel::select,
        onRetry = viewModel::retry,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotesScreen(
    state: QuotesUiState,
    onSelectList: (QuoteList) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold(
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.quotes_title))
                            if (state.connection == ConnectionState.Connecting) {
                                Text(
                                    text = stringResource(R.string.quotes_connecting),
                                    fontSize = 11.sp,
                                    color = LocalQuoteColors.current.secondaryText,
                                )
                            }
                        }
                    },
                )
                ListTabs(selected = state.list, onSelect = onSelectList)
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (val content = state.content) {
                QuotesContent.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                QuotesContent.Error -> ErrorState(onRetry, Modifier.align(Alignment.Center))
                is QuotesContent.Rows -> LazyColumn(Modifier.fillMaxSize()) {
                    items(content.rows, key = { it.ticker }) { row -> QuoteRow(row) }
                }
            }
        }
    }
}

@Composable
private fun ListTabs(selected: QuoteList, onSelect: (QuoteList) -> Unit) {
    val lists = QuoteList.entries
    val colors = LocalQuoteColors.current
    val selectedIndex = lists.indexOf(selected)
    TabRow(
        selectedTabIndex = selectedIndex,
        contentColor = colors.primaryText,
        indicator = { positions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(positions[selectedIndex]),
                color = colors.primaryText,
            )
        },
        divider = { HorizontalDivider(color = colors.divider) },
    ) {
        lists.forEach { list ->
            Tab(
                selected = list == selected,
                onClick = { onSelect(list) },
                selectedContentColor = colors.primaryText,
                unselectedContentColor = colors.secondaryText,
                text = {
                    Text(
                        stringResource(
                            when (list) {
                                QuoteList.Default -> R.string.quotes_tab_default
                                QuoteList.TopRussia -> R.string.quotes_tab_top_russia
                            },
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun ErrorState(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.quotes_error),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry) { Text(stringResource(R.string.quotes_retry)) }
    }
}
