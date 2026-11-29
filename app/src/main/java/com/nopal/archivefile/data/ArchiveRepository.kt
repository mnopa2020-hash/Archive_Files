package com.nopal.archivefile.data

import android.content.Context
import android.content.SharedPreferences
import com.nopal.archivefile.model.ArchiveDocument
import com.nopal.archivefile.model.DocumentCategory
import com.nopal.archivefile.model.FamilyMember
import com.nopal.archivefile.model.SubscriptionItem
import org.json.JSONArray
import org.json.JSONObject

class ArchiveRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("archive_vault_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DOCUMENTS = "key_documents"
        private const val KEY_MEMBERS = "key_members"
        private const val KEY_SUBSCRIPTIONS = "key_subscriptions"
        private const val KEY_DARK_MODE = "key_dark_mode"
        private const val KEY_PIN = "key_pin"
        private const val KEY_LOCK_ENABLED = "key_lock_enabled"
    }

    fun getDarkMode(): Boolean {
        return prefs.getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    fun getPin(): String {
        return prefs.getString(KEY_PIN, "1234") ?: "1234"
    }

    fun savePin(pin: String) {
        prefs.edit().putString(KEY_PIN, pin).apply()
    }

    fun isLockEnabled(): Boolean {
        return prefs.getBoolean(KEY_LOCK_ENABLED, true)
    }

    fun setLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_ENABLED, enabled).apply()
    }

    fun getFamilyMembers(): List<FamilyMember> {
        val jsonString = prefs.getString(KEY_MEMBERS, null)
        if (jsonString.isNullOrEmpty()) {
            return emptyList()
        }
        val list = mutableListOf<FamilyMember>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    FamilyMember(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        initials = obj.getString("initials"),
                        colorHex = obj.getLong("colorHex")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveFamilyMembers(members: List<FamilyMember>) {
        val array = JSONArray()
        members.forEach { m ->
            val obj = JSONObject()
            obj.put("id", m.id)
            obj.put("name", m.name)
            obj.put("initials", m.initials)
            obj.put("colorHex", m.colorHex)
            array.put(obj)
        }
        prefs.edit().putString(KEY_MEMBERS, array.toString()).apply()
    }

    fun getSubscriptions(): List<SubscriptionItem> {
        val jsonString = prefs.getString(KEY_SUBSCRIPTIONS, null)
        if (jsonString.isNullOrEmpty()) {
            return emptyList()
        }
        val list = mutableListOf<SubscriptionItem>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    SubscriptionItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        amount = obj.getString("amount"),
                        cycle = obj.optString("cycle", "Bulanan"),
                        dueDateTimestamp = obj.getLong("dueDateTimestamp"),
                        isPaid = obj.optBoolean("isPaid", false),
                        notes = obj.optString("notes", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveSubscriptions(subs: List<SubscriptionItem>) {
        val array = JSONArray()
        subs.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("title", item.title)
            obj.put("amount", item.amount)
            obj.put("cycle", item.cycle)
            obj.put("dueDateTimestamp", item.dueDateTimestamp)
            obj.put("isPaid", item.isPaid)
            obj.put("notes", item.notes)
            array.put(obj)
        }
        prefs.edit().putString(KEY_SUBSCRIPTIONS, array.toString()).apply()
    }

    fun getDocuments(): List<ArchiveDocument> {
        val jsonString = prefs.getString(KEY_DOCUMENTS, null)
        if (jsonString.isNullOrEmpty()) {
            return emptyList()
        }
        val list = mutableListOf<ArchiveDocument>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val categoryName = obj.optString("category", DocumentCategory.IDENTITAS.name)
                val category = try { DocumentCategory.valueOf(categoryName) } catch (e: Exception) { DocumentCategory.IDENTITAS }

                list.add(
                    ArchiveDocument(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        category = category,
                        familyMemberId = obj.getString("familyMemberId"),
                        familyMemberName = obj.getString("familyMemberName"),
                        documentNumber = obj.optString("documentNumber", ""),
                        issueDate = obj.optString("issueDate", ""),
                        expiryTimestamp = if (obj.has("expiryTimestamp") && !obj.isNull("expiryTimestamp")) obj.getLong("expiryTimestamp") else null,
                        hasExpiry = obj.optBoolean("hasExpiry", false),
                        imageUri = if (obj.has("imageUri") && !obj.isNull("imageUri")) obj.getString("imageUri") else null,
                        notes = obj.optString("notes", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveDocuments(documents: List<ArchiveDocument>) {
        val array = JSONArray()
        documents.forEach { doc ->
            val obj = JSONObject()
            obj.put("id", doc.id)
            obj.put("title", doc.title)
            obj.put("category", doc.category.name)
            obj.put("familyMemberId", doc.familyMemberId)
            obj.put("familyMemberName", doc.familyMemberName)
            obj.put("documentNumber", doc.documentNumber)
            obj.put("issueDate", doc.issueDate)
            doc.expiryTimestamp?.let { obj.put("expiryTimestamp", it) }
            obj.put("hasExpiry", doc.hasExpiry)
            doc.imageUri?.let { obj.put("imageUri", it) }
            obj.put("notes", doc.notes)
            obj.put("createdAt", doc.createdAt)
            array.put(obj)
        }
        prefs.edit().putString(KEY_DOCUMENTS, array.toString()).apply()
    }
}
