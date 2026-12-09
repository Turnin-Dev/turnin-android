package com.turnin.presentation.keywordDetail.model

/**
 * 핑퐁 답변의 표시 상태
 *
 * 질문자·다른 사용자(Viewer)에게 답변이 없는 경우는 답변 영역 자체를 표시하지 않으므로 상태로 두지 않고 `null`로 표현한다.
 */
sealed interface UiAnswerState {
    /** 질문에 대한 답변이 없는 경우 (키워드 작성자가 아직 답변을 하지 않은 상태) */
    data object Pending : UiAnswerState

    /** 키워드 작성자가 답변을 작성 중인 질문 */
    data object Writing : UiAnswerState

    /** 신고 누적 등으로 숨김 처리된 답변 (삭제·신고 대상이 아니므로 더보기 버튼을 두지 않는다) */
    data object Hidden : UiAnswerState

    /**
     * 답변이 달린 질문
     *
     * @property isMyAnswer 현재 사용자가 작성한 답변인지 여부
     * @property elapsedTime 답변 작성 후 경과 시간 (예: 2분 전)
     * @property content 답변 내용
     */
    data class Answered(
        val isMyAnswer: Boolean,
        val elapsedTime: String,
        val content: String,
    ) : UiAnswerState
}
