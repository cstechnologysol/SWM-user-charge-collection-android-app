package com.pos.data.db

import com.pos.ui.contextutils.helper.showELog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

interface DbHelper {

    fun <T> dbHelper(dbCall: () -> T): Flow<DbStatus<T>> {
        return flow<DbStatus<T>> {
            emit(DbStatus.Success(dbCall()))
        }
            .catch { e ->
                showELog("Room db Failed: ${e.message}")
                emit(DbStatus.Failure(e.message))
            }
            .flowOn(Dispatchers.IO) // Ensure db calls happen on IO thread
    }
}
