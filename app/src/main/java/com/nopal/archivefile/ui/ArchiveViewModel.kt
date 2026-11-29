package com.nopal.archivefile.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import com.nopal.archivefile.data.ArchiveRepository
import com.nopal.archivefile.model.ArchiveDocument
import com.nopal.archivefile.model.DocumentCategory
import com.nopal.archivefile.model.DocumentStatus
import com.nopal.archivefile.model.FamilyMember
import com.nopal.archivefile.model.SubscriptionItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class ArchiveUiState(
    val isAppLocked: Boolean = true,
    val pinInput: String = "",
    val savedPin: String = "1234",
    val searchQuery: String = "",
    val selectedCategory: DocumentCategory? = null,
    val selectedMemberId: String? = null,
    val isDarkMode: Boolean = false,
    val familyMembers: List<FamilyMember> = emptyList(),
    val subscriptions: List<SubscriptionItem> = emptyList(),
    val unpaidSubscriptions: List<SubscriptionItem> = emptyList(),
    val nearestUnpaidSub: SubscriptionItem? = null,
    val unpaidSubCount: Int = 0,
    val totalMonthlyUnpaidDisplay: String = "0",
    val allDocuments: List<ArchiveDocument> = emptyList(),
    val filteredDocuments: List<ArchiveDocument> = emptyList(),
    val isShowingCategoryList: Boolean = false,
    val safeCount: Int = 0,
    val expiringCount: Int = 0,
    val expiredCount: Int = 0,
    val totalCount: Int = 0,
    val emptyPercentage: Int = 0,
    val activePercentage: Int = 0,
    val isAddDocumentDialogOpen: Boolean = false,
    val isAddMemberDialogOpen: Boolean = false,
    val isAddSubDialogOpen: Boolean = false,
    val isSubListSheetOpen: Boolean = false,
    val isChangePinDialogOpen: Boolean = false,
    val selectedDocumentDetail: ArchiveDocument? = null,
    val editingDocument: ArchiveDocument? = null
)

class ArchiveViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ArchiveRepository(application)

    private val _uiState = MutableStateFlow(ArchiveUiState())
    val uiState: StateFlow<ArchiveUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val members = repository.getFamilyMembers()
        val docs = repository.getDocuments()
        val subs = repository.getSubscriptions()
        val darkMode = repository.getDarkMode()
        val pin = repository.getPin()
        val lockEnabled = repository.isLockEnabled()

        _uiState.update { currentState ->
            currentState.copy(
                familyMembers = members,
                allDocuments = docs,
                subscriptions = subs,
                isDarkMode = darkMode,
                savedPin = pin,
                isAppLocked = lockEnabled
            )
        }
        recalculateStats()
        recalculateSubscriptions()
    }

    fun onPinDigitEntered(digit: String) {
        val current = _uiState.value.pinInput
        if (current.length >= 4) return
        val newPin = current + digit
        _uiState.update { it.copy(pinInput = newPin) }

        if (newPin.length == 4) {
            if (newPin == _uiState.value.savedPin) {
                _uiState.update { it.copy(isAppLocked = false, pinInput = "") }
                Toast.makeText(getApplication(), "Access Granted!", Toast.LENGTH_SHORT).show()
            } else {
                _uiState.update { it.copy(pinInput = "") }
                Toast.makeText(getApplication(), "Wrong PIN! Try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun onPinDeleteDigit() {
        val current = _uiState.value.pinInput
        if (current.isNotEmpty()) {
            _uiState.update { it.copy(pinInput = current.dropLast(1)) }
        }
    }

    fun unlockWithBiometrics() {
        _uiState.update { it.copy(isAppLocked = false, pinInput = "") }
        Toast.makeText(getApplication(), "Biometric Verified!", Toast.LENGTH_SHORT).show()
    }

    fun lockApp() {
        _uiState.update { it.copy(isAppLocked = true, pinInput = "") }
    }

    fun changePin(newPin: String) {
        if (newPin.length == 4) {
            repository.savePin(newPin)
            _uiState.update { it.copy(savedPin = newPin, isChangePinDialogOpen = false) }
            Toast.makeText(getApplication(), "PIN successfully updated!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(getApplication(), "PIN must be 4 digits", Toast.LENGTH_SHORT).show()
        }
    }

    fun openChangePinDialog() {
        _uiState.update { it.copy(isChangePinDialogOpen = true) }
    }

    fun closeChangePinDialog() {
        _uiState.update { it.copy(isChangePinDialogOpen = false) }
    }

    fun toggleDarkMode() {
        val newMode = !_uiState.value.isDarkMode
        repository.setDarkMode(newMode)
        _uiState.update { it.copy(isDarkMode = newMode) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        recalculateStats()
    }

    fun selectCategory(category: DocumentCategory?) {
        _uiState.update { currentState ->
            val nextCategory = if (currentState.selectedCategory == category) null else category
            currentState.copy(selectedCategory = nextCategory)
        }
        recalculateStats()
    }

    fun selectMember(memberId: String?) {
        _uiState.update { currentState ->
            val nextMemberId = if (currentState.selectedMemberId == memberId) null else memberId
            currentState.copy(selectedMemberId = nextMemberId)
        }
        recalculateStats()
    }

    // Subscriptions logic
    fun openAddSubDialog() {
        _uiState.update { it.copy(isAddSubDialogOpen = true) }
    }

    fun closeAddSubDialog() {
        _uiState.update { it.copy(isAddSubDialogOpen = false) }
    }

    fun openSubListSheet() {
        _uiState.update { it.copy(isSubListSheetOpen = true) }
    }

    fun closeSubListSheet() {
        _uiState.update { it.copy(isSubListSheetOpen = false) }
    }

    fun addSubscription(
        title: String,
        amount: String,
        cycle: String,
        daysAhead: Long,
        notes: String
    ) {
        if (title.isBlank()) return
        val currentSubs = _uiState.value.subscriptions.toMutableList()
        val dueDate = System.currentTimeMillis() + (daysAhead * 24 * 60 * 60 * 1000)

        val newSub = SubscriptionItem(
            id = "sub_" + UUID.randomUUID().toString().take(8),
            title = title.trim(),
            amount = amount.trim(),
            cycle = cycle,
            dueDateTimestamp = dueDate,
            isPaid = false,
            notes = notes.trim()
        )
        currentSubs.add(0, newSub)
        repository.saveSubscriptions(currentSubs)
        _uiState.update {
            it.copy(
                subscriptions = currentSubs,
                isAddSubDialogOpen = false
            )
        }
        recalculateSubscriptions()
        Toast.makeText(getApplication(), "Subscription added", Toast.LENGTH_SHORT).show()
    }

    fun togglePaidSubscription(sub: SubscriptionItem) {
        val currentSubs = _uiState.value.subscriptions.map {
            if (it.id == sub.id) it.copy(isPaid = !it.isPaid) else it
        }
        repository.saveSubscriptions(currentSubs)
        _uiState.update { it.copy(subscriptions = currentSubs) }
        recalculateSubscriptions()
        val msg = if (!sub.isPaid) "Marked as Paid ✓" else "Payment status reverted"
        Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
    }

    fun deleteSubscription(sub: SubscriptionItem) {
        val currentSubs = _uiState.value.subscriptions.filterNot { it.id == sub.id }
        repository.saveSubscriptions(currentSubs)
        _uiState.update { it.copy(subscriptions = currentSubs) }
        recalculateSubscriptions()
        Toast.makeText(getApplication(), "Subscription deleted", Toast.LENGTH_SHORT).show()
    }

    private fun recalculateSubscriptions() {
        val allSubs = _uiState.value.subscriptions
        val unpaid = allSubs.filter { !it.isPaid }.sortedBy { it.dueDateTimestamp }
        val nearest = unpaid.firstOrNull()

        var totalNumber = 0.0
        var currencyPrefix = "RM "
        unpaid.forEach { sub ->
            val clean = sub.amount.replace(Regex("[^0-9.]"), "")
            val num = clean.toDoubleOrNull() ?: 0.0
            totalNumber += num
            if (sub.amount.contains("Rp", ignoreCase = true)) currencyPrefix = "Rp "
        }

        val totalStr = if (totalNumber > 0) {
            val formatted = String.format(java.util.Locale.getDefault(), "%,.0f", totalNumber)
            "$currencyPrefix$formatted"
        } else {
            "RM 0"
        }

        _uiState.update {
            it.copy(
                unpaidSubscriptions = unpaid,
                nearestUnpaidSub = nearest,
                unpaidSubCount = unpaid.size,
                totalMonthlyUnpaidDisplay = totalStr
            )
        }
    }

    fun openAddDocumentDialog(editDoc: ArchiveDocument? = null) {
        _uiState.update {
            it.copy(
                isAddDocumentDialogOpen = true,
                editingDocument = editDoc
            )
        }
    }

    fun closeAddDocumentDialog() {
        _uiState.update {
            it.copy(
                isAddDocumentDialogOpen = false,
                editingDocument = null
            )
        }
    }

    fun openAddMemberDialog() {
        _uiState.update { it.copy(isAddMemberDialogOpen = true) }
    }

    fun closeAddMemberDialog() {
        _uiState.update { it.copy(isAddMemberDialogOpen = false) }
    }

    fun openDocumentDetail(doc: ArchiveDocument) {
        _uiState.update { it.copy(selectedDocumentDetail = doc) }
    }

    fun closeDocumentDetail() {
        _uiState.update { it.copy(selectedDocumentDetail = null) }
    }

    fun saveDocument(
        title: String,
        category: DocumentCategory,
        familyMemberId: String,
        familyMemberName: String,
        documentNumber: String,
        hasExpiry: Boolean,
        expiryTimestamp: Long?,
        imageUri: String?,
        notes: String
    ) {
        val currentDocs = _uiState.value.allDocuments.toMutableList()
        val editing = _uiState.value.editingDocument

        if (editing != null) {
            val index = currentDocs.indexOfFirst { it.id == editing.id }
            if (index != -1) {
                currentDocs[index] = editing.copy(
                    title = title,
                    category = category,
                    familyMemberId = familyMemberId,
                    familyMemberName = familyMemberName,
                    documentNumber = documentNumber,
                    hasExpiry = hasExpiry,
                    expiryTimestamp = if (hasExpiry) expiryTimestamp else null,
                    imageUri = imageUri,
                    notes = notes
                )
            }
        } else {
            val newDoc = ArchiveDocument(
                id = "doc_" + UUID.randomUUID().toString().take(8),
                title = title,
                category = category,
                familyMemberId = familyMemberId,
                familyMemberName = familyMemberName,
                documentNumber = documentNumber,
                hasExpiry = hasExpiry,
                expiryTimestamp = if (hasExpiry) expiryTimestamp else null,
                imageUri = imageUri,
                notes = notes,
                createdAt = System.currentTimeMillis()
            )
            currentDocs.add(0, newDoc)
        }

        repository.saveDocuments(currentDocs)
        _uiState.update {
            it.copy(
                allDocuments = currentDocs,
                isAddDocumentDialogOpen = false,
                editingDocument = null,
                selectedDocumentDetail = null
            )
        }
        recalculateStats()
        val message = if (editing != null) "Document updated" else "Document saved successfully"
        Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
    }

    fun deleteDocument(doc: ArchiveDocument) {
        val currentDocs = _uiState.value.allDocuments.filterNot { it.id == doc.id }
        repository.saveDocuments(currentDocs)
        _uiState.update {
            it.copy(
                allDocuments = currentDocs,
                selectedDocumentDetail = null
            )
        }
        recalculateStats()
        Toast.makeText(getApplication(), "Document deleted", Toast.LENGTH_SHORT).show()
    }

    fun addFamilyMember(name: String) {
        if (name.isBlank()) return
        val currentMembers = _uiState.value.familyMembers.toMutableList()
        val initials = name.trim().split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifEmpty { name.take(2).uppercase() }

        val colors = listOf(0xFF2563EB, 0xFF3B82F6, 0xFF059669, 0xFFD97706, 0xFF8B5CF6, 0xFFEC4899)
        val colorHex = colors[currentMembers.size % colors.size]

        val newMember = FamilyMember(
            id = "mem_" + UUID.randomUUID().toString().take(8),
            name = name.trim(),
            initials = initials,
            colorHex = colorHex
        )
        currentMembers.add(newMember)
        repository.saveFamilyMembers(currentMembers)
        _uiState.update {
            it.copy(
                familyMembers = currentMembers,
                isAddMemberDialogOpen = false
            )
        }
        Toast.makeText(getApplication(), "Family member added", Toast.LENGTH_SHORT).show()
    }

    fun copyToClipboard(text: String, label: String = "Document Number") {
        if (text.isBlank()) return
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(getApplication(), "$label copied!", Toast.LENGTH_SHORT).show()
    }

    private fun recalculateStats() {
        val all = _uiState.value.allDocuments
        val query = _uiState.value.searchQuery.trim().lowercase()
        val categoryFilter = _uiState.value.selectedCategory
        val memberFilter = _uiState.value.selectedMemberId

        val isShowingList = (categoryFilter != null || query.isNotEmpty() || memberFilter != null)

        val filtered = if (!isShowingList) {
            emptyList()
        } else {
            all.filter { doc ->
                val matchesQuery = query.isEmpty() ||
                        doc.title.lowercase().contains(query) ||
                        doc.documentNumber.lowercase().contains(query) ||
                        doc.notes.lowercase().contains(query) ||
                        doc.familyMemberName.lowercase().contains(query) ||
                        doc.category.title.lowercase().contains(query)

                val matchesCategory = categoryFilter == null || doc.category == categoryFilter
                val matchesMember = memberFilter == null || doc.familyMemberId == memberFilter

                matchesQuery && matchesCategory && matchesMember
            }
        }

        var safe = 0
        var expiring = 0
        var expired = 0

        all.forEach { doc ->
            when (doc.getStatus()) {
                DocumentStatus.SAFE -> safe++
                DocumentStatus.EXPIRING -> expiring++
                DocumentStatus.EXPIRED -> expired++
            }
        }

        val total = all.size
        val emptyPct = if (total == 0) 100 else 0
        val activePct = if (total == 0) 0 else ((safe.toDouble() / total.toDouble()) * 100).toInt()

        _uiState.update {
            it.copy(
                filteredDocuments = filtered,
                isShowingCategoryList = isShowingList,
                safeCount = safe,
                expiringCount = expiring,
                expiredCount = expired,
                totalCount = total,
                emptyPercentage = emptyPct,
                activePercentage = activePct
            )
        }
    }
}
