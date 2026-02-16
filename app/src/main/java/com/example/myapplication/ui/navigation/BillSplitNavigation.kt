package com.example.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.myapplication.ui.dashboard.DashboardRoute
import com.example.myapplication.ui.expense.AddExpenseRoute
import com.example.myapplication.ui.group.CreateGroupRoute
import com.example.myapplication.ui.group.GroupDetailRoute
import com.example.myapplication.ui.ocrreview.OcrReviewRoute
import com.example.myapplication.ui.screens.BillCaptureRoute

object Routes {
    const val DASHBOARD = "dashboard"
    const val CREATE_GROUP = "create_group"
    const val GROUP_DETAIL = "group_detail/{groupId}"
    const val ADD_EXPENSE = "add_expense/{groupId}"
    const val EDIT_EXPENSE = "edit_expense/{groupId}/{expenseId}"
    const val OCR_REVIEW = "ocr_review/{groupId}"
    const val BILL_CAPTURE = "bill_capture/{groupId}"

    fun groupDetail(groupId: Long) = "group_detail/$groupId"
    fun addExpense(groupId: Long) = "add_expense/$groupId"
    fun editExpense(groupId: Long, expenseId: Long) = "edit_expense/$groupId/$expenseId"
    fun ocrReview(groupId: Long) = "ocr_review/$groupId"
    fun billCapture(groupId: Long) = "bill_capture/$groupId"
}

@Composable
fun BillSplitNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD,
    ) {
        composable(Routes.DASHBOARD) {
            DashboardRoute(
                onGroupClick = { groupId ->
                    navController.navigate(Routes.groupDetail(groupId))
                },
                onCreateGroup = {
                    navController.navigate(Routes.CREATE_GROUP)
                },
            )
        }

        composable(Routes.CREATE_GROUP) {
            CreateGroupRoute(
                onGroupCreated = { groupId ->
                    navController.popBackStack()
                    navController.navigate(Routes.groupDetail(groupId))
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.GROUP_DETAIL,
            arguments = listOf(navArgument("groupId") { type = NavType.LongType }),
        ) {
            GroupDetailRoute(
                onBack = { navController.popBackStack() },
                onAddExpense = { groupId ->
                    navController.navigate(Routes.addExpense(groupId))
                },
                onEditExpense = { groupId, expenseId ->
                    navController.navigate(Routes.editExpense(groupId, expenseId))
                },
                onCapturePhoto = { groupId ->
                    navController.navigate(Routes.billCapture(groupId))
                },
            )
        }

        composable(
            route = Routes.ADD_EXPENSE,
            arguments = listOf(navArgument("groupId") { type = NavType.LongType }),
        ) {
            AddExpenseRoute(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.EDIT_EXPENSE,
            arguments = listOf(
                navArgument("groupId") { type = NavType.LongType },
                navArgument("expenseId") { type = NavType.LongType },
            ),
        ) {
            AddExpenseRoute(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.BILL_CAPTURE,
            arguments = listOf(navArgument("groupId") { type = NavType.LongType }),
        ) {
            BillCaptureRoute(
                onBack = { navController.popBackStack() },
                onNavigateToReview = { groupId ->
                    navController.navigate(Routes.ocrReview(groupId))
                },
                onManualEntry = { groupId ->
                    navController.popBackStack()
                    navController.navigate(Routes.addExpense(groupId))
                },
            )
        }

        composable(
            route = Routes.OCR_REVIEW,
            arguments = listOf(navArgument("groupId") { type = NavType.LongType }),
        ) {
            OcrReviewRoute(
                onBack = { navController.popBackStack() },
                onProceedToSplit = { groupId ->
                    navController.popBackStack()
                    navController.navigate(Routes.addExpense(groupId))
                },
            )
        }
    }
}
