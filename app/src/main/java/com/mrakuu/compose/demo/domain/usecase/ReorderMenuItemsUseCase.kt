package com.mrakuu.compose.demo.domain.usecase

import com.mrakuu.compose.demo.data.repository.MenuRepository
import com.mrakuu.compose.demo.domain.model.MenuItem
import javax.inject.Inject

class ReorderMenuItemsUseCase @Inject constructor(
    private val repository: MenuRepository
) {
    suspend operator fun invoke(items: List<MenuItem>, from: Int, to: Int): List<MenuItem> {
        if (from == to || from !in items.indices || to !in items.indices) return items
        val mutable   = items.toMutableList().also { it.add(to, it.removeAt(from)) }
        val reindexed = mutable.mapIndexed { i, item -> item.copy(position = i) }
        repository.saveOrder(reindexed)
        return reindexed
    }
}
