package com.turnin.presentation.keywordDetail.model.pingPong

import com.turnin.core.common.util.toRelativeTime
import com.turnin.core.domain.pingPong.model.PingPongDetail

/**
 * UI용 핑퐁 상세 모델 (목록에서 사용하는 항목)
 *
 * @property pingPong 핑퐁 (질문)
 * @property questioner 질문자 정보
 * @property answerState 답변 표시 상태, 답변 영역을 표시하지 않는 경우 `null`
 */
data class UiPingPongDetail(
    val pingPong: UiPingPong,
    val questioner: UiPingPongQuestioner,
    val answerState: AnswerState?,
)

/**
 * @param isKeywordOwner 현재 사용자가 키워드(게시물) 작성자인지 여부
 *
 * [AnswerState.Writing]은 입력창 상태에 따라 화면에서 결정하므로 여기서 만들지 않는다.
 */
fun PingPongDetail.toUiModel(isKeywordOwner: Boolean): UiPingPongDetail = UiPingPongDetail(
    pingPong = pingPong.toUiModel(),
    questioner = questioner.toUiModel(),
    answerState = toAnswerState(isKeywordOwner),
)

/**
 * 답변 표시 상태로 변환한다.
 *
 * 숨김 처리된 답변도 `answer`가 `null`로 오므로 [PingPongDetail.isAnswerHidden]을 가장 먼저 확인한다.
 */
private fun PingPongDetail.toAnswerState(isKeywordOwner: Boolean): AnswerState? {
    val answer = answer

    return when {
        isAnswerHidden -> AnswerState.Hidden
        answer != null -> AnswerState.Answered(
            // 답변은 키워드 작성자만 작성할 수 있으므로 키워드 작성자이면 내 답변이다.
            isMyAnswer = isKeywordOwner,
            elapsedTime = answer.createdAt.toRelativeTime(false),
            content = answer.answer.value,
        )
        isKeywordOwner -> AnswerState.Pending
        else -> null
    }
}
