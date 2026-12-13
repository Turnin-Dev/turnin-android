package com.turnin.core.data.source.network.dto.pingPong.response

import com.squareup.moshi.JsonClass
import com.turnin.core.data.source.network.util.CursorPageResponse
import com.turnin.core.domain.pingPong.model.PingPongCounts

/**
 * 핑퐁 질문/답변 커서 페이지 응답 바디
 *
 * @property totalQuestionCount 전체 질문 개수 (첫 페이지가 아니면 `null`)
 * @property totalAnswerCount 전체 답변 개수, 숨김 처리된 답변 포함 (첫 페이지가 아니면 `null`)
 */
@JsonClass(generateAdapter = true)
data class PingPongCursorPageResponse(
    override val items: List<PingPongDetailResponse>,
    override val nextCursor: Long?,
    val totalQuestionCount: Long?,
    val totalAnswerCount: Long?,
) : CursorPageResponse<PingPongDetailResponse, Long>

/** 전체 개수를 변환한다. 개수가 없는 응답(첫 페이지 이후)이면 `null`을 반환한다. */
fun PingPongCursorPageResponse.toCountsOrNull(): PingPongCounts? {
    return PingPongCounts(
        questionCount = totalQuestionCount ?: return null,
        answerCount = totalAnswerCount ?: return null,
    )
}
