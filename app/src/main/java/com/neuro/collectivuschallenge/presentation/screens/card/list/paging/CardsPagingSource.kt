package com.neuro.collectivuschallenge.presentation.screens.card.list.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.neuro.collectivuschallenge.domain.model.CardBrief
import com.neuro.collectivuschallenge.domain.usecase.GetCardsUseCase

class CardsPagingSource(
    private val getCardsUseCase: GetCardsUseCase,
    private val query: String,
    private val itemsPerPage: Int,
) : PagingSource<Int, CardBrief>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CardBrief> =
        try {
            val page = params.key ?: FIRST_PAGE

            val cards =
                getCardsUseCase.execute(
                    name = query.takeIf { it.isNotBlank() },
                    page = page,
                    itemsPerPage = itemsPerPage,
                )

            LoadResult.Page(
                data = cards,
                prevKey = if (page == FIRST_PAGE) null else page - 1,
                nextKey = if (cards.isEmpty()) null else page + 1,
            )
        } catch (t: Throwable) {
            LoadResult.Error(t)
        }

    override fun getRefreshKey(state: PagingState<Int, CardBrief>): Int? {
        val anchorPosition = state.anchorPosition ?: return null
        val anchorPage = state.closestPageToPosition(anchorPosition) ?: return null

        return anchorPage.prevKey?.plus(1) ?: anchorPage.nextKey?.minus(1)
    }

    companion object {
        private const val FIRST_PAGE = 1
    }
}
