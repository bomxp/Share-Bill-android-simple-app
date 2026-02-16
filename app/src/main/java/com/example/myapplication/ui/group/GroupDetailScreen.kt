package com.example.myapplication.ui.group

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.model.Expense
import com.example.myapplication.model.Group
import com.example.myapplication.model.GroupWithMembers
import com.example.myapplication.model.Member
import com.example.myapplication.model.SplitMethod
import com.example.myapplication.model.Transaction
import com.example.myapplication.split.formatVnd
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

@Composable
fun GroupDetailRoute(
    onBack: () -> Unit,
    onAddExpense: (Long) -> Unit,
    onEditExpense: (Long, Long) -> Unit,
    onCapturePhoto: (Long) -> Unit,
    viewModel: GroupDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    GroupDetailScreen(
        uiState = uiState,
        groupId = viewModel.groupId,
        onBack = onBack,
        onAddExpense = { onAddExpense(viewModel.groupId) },
        onCapturePhoto = { onCapturePhoto(viewModel.groupId) },
        onExpenseClick = { expenseId -> onEditExpense(viewModel.groupId, expenseId) },
        onDeleteExpense = { viewModel.deleteExpense(it) },
        onSettleTransaction = { /* simplified: mark all related splits settled */ },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDetailScreen(
    uiState: GroupDetailUiState,
    groupId: Long,
    onBack: () -> Unit,
    onAddExpense: () -> Unit,
    onCapturePhoto: () -> Unit,
    onExpenseClick: (Long) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onSettleTransaction: (Transaction) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val tabs = listOf("Expenses", "Balances", "Settle")

    val title = when (uiState) {
        is GroupDetailUiState.Success -> uiState.group.group.name
        else -> "Group"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onCapturePhoto) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Scan receipt")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddExpense) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense")
            }
        },
    ) { padding ->
        when (uiState) {
            is GroupDetailUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            is GroupDetailUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                ) {
                    TabRow(selectedTabIndex = pagerState.currentPage) {
                        tabs.forEachIndexed { index, tabTitle ->
                            Tab(
                                selected = pagerState.currentPage == index,
                                onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                                text = { Text(tabTitle) },
                            )
                        }
                    }
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        when (page) {
                            0 -> ExpenseListPage(
                                expenses = uiState.expenses,
                                onExpenseClick = onExpenseClick,
                                onDeleteExpense = onDeleteExpense,
                            )
                            1 -> BalancesPage(
                                balances = uiState.balances,
                            )
                            2 -> SettlementPage(
                                settlements = uiState.settlements,
                                onSettle = onSettleTransaction,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseListPage(
    expenses: List<Expense>,
    onExpenseClick: (Long) -> Unit,
    onDeleteExpense: (Long) -> Unit,
) {
    if (expenses.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "No expenses yet.\nTap + to add one!",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
        ) {
            items(expenses, key = { it.id }) { expense ->
                ExpenseCard(
                    expense = expense,
                    onClick = { onExpenseClick(expense.id) },
                    onDelete = { onDeleteExpense(expense.id) },
                )
            }
        }
    }
}

@Composable
fun ExpenseCard(
    expense: Expense,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Paid by ${expense.payerName} - ${expense.splitMethod.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatVnd(expense.totalAmount),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
fun BalancesPage(balances: Map<Member, Long>) {
    if (balances.isEmpty() || balances.values.all { it == 0L }) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "All settled!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
        ) {
            items(balances.entries.toList()) { (member, balance) ->
                BalanceCard(member = member, balance = balance)
            }
        }
    }
}

@Composable
fun BalanceCard(member: Member, balance: Long) {
    val balanceColor = when {
        balance > 0 -> Color(0xFF2E7D32)  // green - is owed
        balance < 0 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    val balanceLabel = when {
        balance > 0 -> "is owed ${formatVnd(balance)}"
        balance < 0 -> "owes ${formatVnd(-balance)}"
        else -> "settled"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = member.name,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = balanceLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = balanceColor,
            )
        }
    }
}

@Composable
fun SettlementPage(
    settlements: List<Transaction>,
    onSettle: (Transaction) -> Unit,
) {
    if (settlements.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.padding(8.dp),
                )
                Text(
                    text = "All settled!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
        ) {
            items(settlements) { tx ->
                SettlementCard(
                    from = tx.from.name,
                    to = tx.to.name,
                    amount = tx.amount,
                    onMarkSettled = { onSettle(tx) },
                )
            }
        }
    }
}

@Composable
fun SettlementCard(
    from: String,
    to: String,
    amount: Long,
    onMarkSettled: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$from  ->  $to",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = formatVnd(amount),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            TextButton(onClick = onMarkSettled) {
                Text("Settled")
            }
        }
    }
}

// --- Previews ---

private val mockMembers = listOf(
    Member(1, "Linh"),
    Member(2, "Minh"),
    Member(3, "Hoa"),
)

private val mockExpenses = listOf(
    Expense(1, 1, 1, "Linh", "Team lunch at Pho 24", 330_000, SplitMethod.EQUAL),
    Expense(2, 1, 2, "Minh", "Coffee run", 120_000, SplitMethod.EQUAL),
)

private val mockBalances = mapOf(
    Member(1, "Linh") to 120_000L,
    Member(2, "Minh") to -80_000L,
    Member(3, "Hoa") to -40_000L,
)

private val mockSettlements = listOf(
    Transaction(from = Member(2, "Minh"), to = Member(1, "Linh"), amount = 80_000),
    Transaction(from = Member(3, "Hoa"), to = Member(1, "Linh"), amount = 40_000),
)

@Preview(showBackground = true, name = "GroupDetail - Light")
@Composable
private fun GroupDetailScreenPreviewLight() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        GroupDetailScreen(
            uiState = GroupDetailUiState.Success(
                group = GroupWithMembers(Group(1, "Team Lunch Q1"), mockMembers),
                expenses = mockExpenses,
                balances = mockBalances,
                settlements = mockSettlements,
            ),
            groupId = 1L,
            onBack = {},
            onAddExpense = {},
            onCapturePhoto = {},
            onExpenseClick = {},
            onDeleteExpense = {},
            onSettleTransaction = {},
        )
    }
}

@Preview(showBackground = true, name = "GroupDetail - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupDetailScreenPreviewDark() {
    MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        GroupDetailScreen(
            uiState = GroupDetailUiState.Success(
                group = GroupWithMembers(Group(1, "Team Lunch Q1"), mockMembers),
                expenses = mockExpenses,
                balances = mockBalances,
                settlements = mockSettlements,
            ),
            groupId = 1L,
            onBack = {},
            onAddExpense = {},
            onCapturePhoto = {},
            onExpenseClick = {},
            onDeleteExpense = {},
            onSettleTransaction = {},
        )
    }
}

@Preview(showBackground = true, name = "GroupDetail - FontScale 1.5", fontScale = 1.5f)
@Composable
private fun GroupDetailScreenPreviewLargeFont() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        GroupDetailScreen(
            uiState = GroupDetailUiState.Success(
                group = GroupWithMembers(Group(1, "Team Lunch Q1"), mockMembers),
                expenses = mockExpenses,
                balances = mockBalances,
                settlements = mockSettlements,
            ),
            groupId = 1L,
            onBack = {},
            onAddExpense = {},
            onCapturePhoto = {},
            onExpenseClick = {},
            onDeleteExpense = {},
            onSettleTransaction = {},
        )
    }
}
