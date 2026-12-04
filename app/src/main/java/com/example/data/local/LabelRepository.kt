package com.example.data.local

import com.example.model.LabelDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LabelRepository(private val labelDao: LabelDao) {
    val savedLabels: Flow<List<LabelDraft>> = labelDao.observeAll().map { entities ->
        entities.map { it.toDraft() }
    }

    suspend fun getLabel(id: Long): LabelDraft? = labelDao.getById(id)?.toDraft()

    suspend fun saveLabel(draft: LabelDraft): Long {
        val entity = LabelEntity.fromDraft(draft)
        return labelDao.upsert(entity)
    }

    suspend fun duplicateLabel(draft: LabelDraft): Long {
        val copy = draft.copy(
            id = 0L,
            title = "${draft.title.ifBlank { "Label" }} (Copy)",
            updatedAt = System.currentTimeMillis()
        )
        return labelDao.upsert(LabelEntity.fromDraft(copy))
    }

    suspend fun deleteLabel(id: Long) {
        labelDao.deleteById(id)
    }
}
