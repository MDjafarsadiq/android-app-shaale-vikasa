package com.mindmatrix.shaalevikas.data

import android.content.Context
import com.google.gson.Gson
import com.mindmatrix.shaalevikas.R
import com.mindmatrix.shaalevikas.model.Need
import com.mindmatrix.shaalevikas.model.SchoolData
import com.mindmatrix.shaalevikas.model.Donor
import com.mindmatrix.shaalevikas.model.School
import java.io.InputStreamReader

class SchoolRepository(private val context: Context) {
    private var schoolData: SchoolData? = null
    private val mutableNeeds = mutableListOf<Need>()
    private val mutableDonors = mutableListOf<Donor>()

    init {
        loadData()
    }

    private fun loadData() {
        try {
            val inputStream = context.resources.openRawResource(R.raw.school_data)
            val reader = InputStreamReader(inputStream)
            schoolData = Gson().fromJson(reader, SchoolData::class.java)
            reader.close()

            // Copy to mutable lists for editing
            mutableNeeds.clear()
            mutableNeeds.addAll(schoolData?.needs ?: emptyList())
            mutableDonors.clear()
            mutableDonors.addAll(schoolData?.donors ?: emptyList())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // School info
    fun getSchoolInfo(): School? {
        return schoolData?.school
    }

    // Needs functions
    fun getAllNeeds(): List<Need> {
        return mutableNeeds.toList()
    }

    // CRUD operations for Needs
    fun addNeed(need: Need) {
        mutableNeeds.add(need)
    }

    fun updateNeed(need: Need) {
        val index = mutableNeeds.indexOfFirst { it.id == need.id }
        if (index != -1) {
            mutableNeeds[index] = need
        }
    }

    fun deleteNeed(needId: Int) {
        mutableNeeds.removeAll { it.id == needId }
    }

    fun getNeedById(id: Int): Need? {
        return getAllNeeds().find { it.id == id }
    }

    fun getNeedsByStatus(status: String): List<Need> {
        return getAllNeeds().filter { it.status == status }
    }

    fun getNeedsByPriority(priority: String): List<Need> {
        return getAllNeeds().filter { it.priority == priority }
    }

    fun getOpenNeeds(): List<Need> {
        return getNeedsByStatus("Open")
    }

    fun getCompletedNeeds(): List<Need> {
        return getNeedsByStatus("Completed")
    }

    fun getProgressPercentage(need: Need): Float {
        if (need.costEstimate == 0.0) return 0f
        return ((need.amountCollected / need.costEstimate) * 100).toFloat().coerceIn(0f, 100f)
    }

    // Donor functions
    fun getAllDonors(): List<Donor> {
        return schoolData?.donors ?: emptyList()
    }

    fun getDonorById(id: Int): Donor? {
        return getAllDonors().find { it.id == id }
    }

    fun getDonorsForNeed(needId: Int): List<Donor> {
        return getAllDonors().filter { it.needId == needId }
    }

    fun getTopDonors(limit: Int = 10): List<Donor> {
        return getAllDonors()
            .sortedByDescending { donor ->
                // Extract numeric value from amountOrItems if it starts with ₹
                donor.amountOrItems.replace("₹", "").replace(",", "").toDoubleOrNull() ?: 0.0
            }
            .take(limit)
    }

    // Statistics
    fun getTotalFundsCollected(): Double {
        return getAllNeeds().sumOf { it.amountCollected }
    }

    fun getTotalFundsNeeded(): Double {
        return getAllNeeds().sumOf { it.costEstimate }
    }

    fun getOverallProgress(): Float {
        val total = getTotalFundsNeeded()
        if (total == 0.0) return 0f
        return ((getTotalFundsCollected() / total) * 100).toFloat()
    }
}
