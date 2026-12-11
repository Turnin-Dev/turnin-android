package com.turnin.presentation.keywordDetail.model.pingPong

import com.turnin.core.common.util.toRelativeTime
import com.turnin.core.domain.pingPong.model.PingPong

/**
 * UI용 핑퐁 모델
 *
 * @property id 핑퐁 ID
 * @property userKeywordId 질문이 달린 사용자 키워드(게시물) ID
 * @property questionerId 질문자 ID
 * @property question 질문 내용
 * @property createdAt 생성 일자
 * @property updatedAt 수정 일자
 *
 * @see [PingPong]
 */
data class UiPingPong(
    val id: Long,
    val userKeywordId: Long,
    val questionerId: Long,
    val question: String,
    val createdAt: String,
    val updatedAt: String,
)

fun PingPong.toUiModel(): UiPingPong = UiPingPong(
    id = id.value,
    userKeywordId = userKeywordId.value,
    questionerId = questionerId.value,
    question = question.value,
    createdAt = createdAt.toRelativeTime(false),
    updatedAt = updatedAt.toRelativeTime(false),
)
