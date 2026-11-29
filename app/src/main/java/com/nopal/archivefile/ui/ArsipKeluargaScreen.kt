package com.nopal.archivefile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nopal.archivefile.ui.components.AddDocumentDialog
import com.nopal.archivefile.ui.components.AddFamilyMemberDialog
import com.nopal.archivefile.ui.components.AddSubscriptionDialog
import com.nopal.archivefile.ui.components.ArchiveStatusCard
import com.nopal.archivefile.ui.components.CategoriesGridSection
import com.nopal.archivefile.ui.components.ChangePinDialog
import com.nopal.archivefile.ui.components.DocumentDetailDialog
import com.nopal.archivefile.ui.components.DocumentListSection
import com.nopal.archivefile.ui.components.FamilyMembersSection
import com.nopal.archivefile.ui.components.HeaderSection
import com.nopal.archivefile.ui.components.LockScreen
import com.nopal.archivefile.ui.components.SearchBarSection
import com.nopal.archivefile.ui.components.SubscriptionListSheet
import com.nopal.archivefile.ui.components.SubscriptionSummaryCard
import com.nopal.archivefile.ui.theme.ArchiveFileTheme
import com.nopal.archivefile.ui.theme.VaultPrimary

@Composable
fun ArsipKeluargaScreen(
    viewModel: ArchiveViewModel = viewModel(),
    onTriggerBiometric: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    ArchiveFileTheme(darkTheme = uiState.isDarkMode) {
        if (uiState.isAppLocked) {
            LockScreen(
                pinInput = uiState.pinInput,
                onDigitClick = { viewModel.onPinDigitEntered(it) },
                onDeleteClick = { viewModel.onPinDeleteDigit() },
                onBiometricsClick = onTriggerBiometric
            )
        } else {
            Scaffold(
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = { viewModel.openAddDocumentDialog() },
                        containerColor = VaultPrimary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier
                            .padding(bottom = 12.dp, end = 8.dp)
                            .shadow(
                                elevation = 10.dp,
                                shape = CircleShape,
                                spotColor = VaultPrimary.copy(alpha = 0.4f)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Document",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(paddingValues)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Top Header Title, Lock, Change PIN & Dark mode toggle with credit nopalodon
                        HeaderSection(
                            isDarkMode = uiState.isDarkMode,
                            onToggleDarkMode = { viewModel.toggleDarkMode() },
                            onLockClick = { viewModel.lockApp() },
                            onChangePinClick = { viewModel.openChangePinDialog() }
                        )

                        // Search input bar
                        SearchBarSection(
                            query = uiState.searchQuery,
                            onQueryChange = { viewModel.updateSearchQuery(it) }
                        )

                        // Status Arsip Card
                        ArchiveStatusCard(
                            totalCount = uiState.totalCount,
                            safeCount = uiState.safeCount,
                            expiringCount = uiState.expiringCount,
                            expiredCount = uiState.expiredCount,
                            emptyPercentage = uiState.emptyPercentage,
                            activePercentage = uiState.activePercentage
                        )

                        // Subscription Summary Status Card (Top Box)
                        SubscriptionSummaryCard(
                            nearestSub = uiState.nearestUnpaidSub,
                            unpaidCount = uiState.unpaidSubCount,
                            totalMonthlyUnpaidDisplay = uiState.totalMonthlyUnpaidDisplay,
                            onClick = { viewModel.openSubListSheet() }
                        )

                        // Anggota Keluarga Section
                        FamilyMembersSection(
                            members = uiState.familyMembers,
                            documents = uiState.allDocuments,
                            selectedMemberId = uiState.selectedMemberId,
                            onSelectMember = { viewModel.selectMember(it) },
                            onAddMemberClick = { viewModel.openAddMemberDialog() }
                        )

                        // Kategori Grid Section (Identitas, Sijil, PW, Lain-lain)
                        CategoriesGridSection(
                            documents = uiState.allDocuments,
                            selectedCategory = uiState.selectedCategory,
                            onSelectCategory = { viewModel.selectCategory(it) }
                        )

                        // Document List Section (Default empty until category or filter clicked)
                        val selectedMember = uiState.familyMembers.find { it.id == uiState.selectedMemberId }
                        DocumentListSection(
                            documents = uiState.filteredDocuments,
                            selectedCategory = uiState.selectedCategory,
                            selectedMemberName = selectedMember?.name,
                            searchQuery = uiState.searchQuery,
                            isShowingCategoryList = uiState.isShowingCategoryList,
                            onDocumentClick = { viewModel.openDocumentDetail(it) },
                            onEditDocumentClick = { viewModel.openAddDocumentDialog(it) },
                            onCopyNumber = { viewModel.copyToClipboard(it) }
                        )

                        Spacer(modifier = Modifier.height(80.dp))
                    }

                    // Dialogs & Sheets
                    if (uiState.isSubListSheetOpen) {
                        SubscriptionListSheet(
                            allSubscriptions = uiState.subscriptions,
                            unpaidSubscriptions = uiState.unpaidSubscriptions,
                            totalMonthlyUnpaidDisplay = uiState.totalMonthlyUnpaidDisplay,
                            onDismiss = { viewModel.closeSubListSheet() },
                            onTogglePaid = { viewModel.togglePaidSubscription(it) },
                            onDeleteSub = { viewModel.deleteSubscription(it) },
                            onAddNewSubClick = { viewModel.openAddSubDialog() }
                        )
                    }

                    if (uiState.isChangePinDialogOpen) {
                        ChangePinDialog(
                            onDismiss = { viewModel.closeChangePinDialog() },
                            onChangePin = { viewModel.changePin(it) }
                        )
                    }

                    if (uiState.isAddDocumentDialogOpen) {
                        AddDocumentDialog(
                            editingDocument = uiState.editingDocument,
                            familyMembers = uiState.familyMembers,
                            onDismiss = { viewModel.closeAddDocumentDialog() },
                            onSave = { title, category, familyMemberId, familyMemberName, documentNumber, hasExpiry, expiryTimestamp, imageUri, notes ->
                                viewModel.saveDocument(
                                    title,
                                    category,
                                    familyMemberId,
                                    familyMemberName,
                                    documentNumber,
                                    hasExpiry,
                                    expiryTimestamp,
                                    imageUri,
                                    notes
                                )
                            }
                        )
                    }

                    if (uiState.isAddMemberDialogOpen) {
                        AddFamilyMemberDialog(
                            onDismiss = { viewModel.closeAddMemberDialog() },
                            onAdd = { name -> viewModel.addFamilyMember(name) }
                        )
                    }

                    if (uiState.isAddSubDialogOpen) {
                        AddSubscriptionDialog(
                            onDismiss = { viewModel.closeAddSubDialog() },
                            onSave = { title, amount, cycle, daysAhead, notes ->
                                viewModel.addSubscription(title, amount, cycle, daysAhead, notes)
                            }
                        )
                    }

                    uiState.selectedDocumentDetail?.let { doc ->
                        DocumentDetailDialog(
                            document = doc,
                            onDismiss = { viewModel.closeDocumentDetail() },
                            onEdit = { viewModel.openAddDocumentDialog(doc) },
                            onDelete = { viewModel.deleteDocument(doc) },
                            onCopyNumber = { viewModel.copyToClipboard(doc.documentNumber) }
                        )
                    }
                }
            }
        }
    }
}
