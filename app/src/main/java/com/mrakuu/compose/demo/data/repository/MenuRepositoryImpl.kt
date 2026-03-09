package com.mrakuu.compose.demo.data.repository

import com.mrakuu.compose.demo.R
import com.mrakuu.compose.demo.domain.model.MenuItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory stub — swap in Room + DataStore without touching domain or UI.
 */
@Singleton
class MenuRepositoryImpl @Inject constructor() : MenuRepository {

    private val store = mutableListOf(
        MenuItem("attendance",   "Attendance",   R.drawable.ic_attendance,   0xFFA2D37CL, 0),
        MenuItem("schedule",     "Schedule",     R.drawable.ic_schedule,     0xFF5AB2F0L, 1),
        MenuItem("outdoor",      "Outdoor",      R.drawable.ic_outdoor,      0xFFF08080L, 2),
        MenuItem("request",      "Request",      R.drawable.ic_request,      0xFFBA68C8L, 3),
        MenuItem("announcement", "Announcement", R.drawable.ic_announcement, 0xFFC0B050L, 4),
        MenuItem("reports",      "Reports",      R.drawable.ic_reports,      0xFFE6B86AL, 5),
        MenuItem("contact",      "Contact",      R.drawable.ic_contact,      0xFF8FA4ADL, 6),
    )

    override suspend fun getMenuItems() = withContext(Dispatchers.IO) { store.toList() }
    override suspend fun saveOrder(items: List<MenuItem>) = withContext(Dispatchers.IO) {
        store.clear(); store.addAll(items)
    }
}
