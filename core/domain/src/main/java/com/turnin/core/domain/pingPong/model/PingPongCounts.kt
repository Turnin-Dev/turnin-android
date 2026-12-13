package com.turnin.core.domain.pingPong.model

/**
 * 게시물에 달린 핑퐁의 전체 개수
 *
 * 목록과 같은 기준으로 세며, 목록에서 제외되는 핑퐁은 개수에서도 제외된다.
 *
 * @property questionCount 전체 질문 개수
 * @property answerCount 전체 답변 개수 (숨김 처리된 답변 포함)
 */
data class PingPongCounts(
    val questionCount: Long,
    val answerCount: Long,
)
