package com.example.sdrimsac_app.ui.components

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.flow.Flow


class BasePagingSource<Value : Any>(
    private val fetchData: suspend (page: Int, size: Int) -> List<Value>,
    private val onLoadingChanged: ((Boolean) -> Unit)? = null,
    private val onError: ((String?) -> Unit)? = null
) : PagingSource<Int, Value>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Value> {
        return try {
            // Solo mostrar loading en la primera página
            if (params.key == null || params.key == 1) {
                onLoadingChanged?.invoke(true)
            }
            onError?.invoke(null) // Limpiar errores previos

            val page = params.key ?: 1
            val pageSize = params.loadSize
            val data = fetchData(page, pageSize)

            onLoadingChanged?.invoke(false)

            LoadResult.Page(
                data = data,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (data.isEmpty()) null else page + 1
            )
        } catch (e: Exception) {
            onLoadingChanged?.invoke(false)
            onError?.invoke("Error de conexión: ${e.message}")
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Value>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }
}

fun <T : Any> buildPager(
    pageSize: Int = 20,
    fetchData: suspend (page: Int, size: Int) -> List<T>,
    onLoadingChanged: ((Boolean) -> Unit)? = null,
    onError: ((String?) -> Unit)? = null
): Flow<PagingData<T>> {
    return Pager(
        config = PagingConfig(pageSize = pageSize),
        pagingSourceFactory = {
            BasePagingSource(
                fetchData = fetchData,
                onLoadingChanged = onLoadingChanged,
                onError = onError
            )
        }
    ).flow
}