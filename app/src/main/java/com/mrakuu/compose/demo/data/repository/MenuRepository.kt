package com.mrakuu.compose.demo.data.repository

import com.mrakuu.compose.demo.domain.model.MenuItem

interface MenuRepository {
    suspend fun getMenuItems(): List<MenuItem>
    suspend fun saveOrder(items: List<MenuItem>)
}
