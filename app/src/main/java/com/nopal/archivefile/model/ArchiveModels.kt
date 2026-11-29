package com.nopal.archivefile.model

enum class DocumentCategory(
    val title: String,
    val description: String,
    val colorHex: Long
) {
    IDENTITAS("Identity", "ID Card, Driving License, Passport", 0xFF2563EB),
    SIJIL("Certificates", "Diplomas, Degrees, Certificates", 0xFF059669),
    PW("PW (Passwords)", "Passwords, PINs, Accounts", 0xFFD97706),
    LAINNYA("Others", "Additional Documents", 0xFF6B7280)
}

enum class DocumentStatus {
    SAFE,      // Active & Safe
    EXPIRING,  // Expiring Soon (within 30 days)
    EXPIRED    // Expired
}

data class FamilyMember(
    val id: String,
    val name: String,
    val initials: String,
    val colorHex: Long
)

data class SubscriptionItem(
    val id: String,
    val title: String,
    val amount: String,
    val cycle: String = "Monthly", // Monthly, Yearly
    val dueDateTimestamp: Long,
    val isPaid: Boolean = false,
    val notes: String = ""
) {
    fun getDaysLeft(): Long {
        val diff = dueDateTimestamp - System.currentTimeMillis()
        val days = diff / (1000 * 60 * 60 * 24)
        return if (days >= 0) days else 0
    }
}

data class ArchiveDocument(
    val id: String,
    val title: String,
    val category: DocumentCategory,
    val familyMemberId: String,
    val familyMemberName: String,
    val documentNumber: String = "",
    val issueDate: String = "",
    val expiryTimestamp: Long? = null,
    val hasExpiry: Boolean = false,
    val imageUri: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getStatus(): DocumentStatus {
        if (!hasExpiry || expiryTimestamp == null) return DocumentStatus.SAFE
        val currentTime = System.currentTimeMillis()
        if (currentTime > expiryTimestamp) {
            return DocumentStatus.EXPIRED
        }
        val thirtyDaysInMillis = 30L * 24 * 60 * 60 * 1000
        if (expiryTimestamp - currentTime <= thirtyDaysInMillis) {
            return DocumentStatus.EXPIRING
        }
        return DocumentStatus.SAFE
    }

    fun getDaysUntilExpiry(): Long? {
        if (!hasExpiry || expiryTimestamp == null) return null
        val diff = expiryTimestamp - System.currentTimeMillis()
        val days = diff / (1000 * 60 * 60 * 24)
        return if (days >= 0) days else 0
    }
}
