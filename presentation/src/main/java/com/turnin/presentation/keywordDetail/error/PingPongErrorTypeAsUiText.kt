package com.turnin.presentation.keywordDetail.error

import com.turnin.core.presentation.common.error.asUiText
import com.turnin.core.presentation.ui.util.UiText
import com.turnin.domain.keywordDetail.error.PingPongErrorType
import com.turnin.presentation.R

internal fun PingPongErrorType.asUiText(): UiText = when (this) {
    PingPongErrorType.AlreadyAnswered -> UiText.StringResource(R.string.ping_pong_already_answered)
    PingPongErrorType.AnswerAlreadyDeleted -> UiText.StringResource(R.string.ping_pong_answer_already_deleted)
    PingPongErrorType.CannotAnswerBlockedQuestioner -> UiText.StringResource(R.string.ping_pong_cannot_answer_blocked_questioner)
    PingPongErrorType.CannotQuestionOwnUserKeyword -> UiText.StringResource(R.string.ping_pong_cannot_question_own_user_keyword)
    PingPongErrorType.InvalidAnswer -> UiText.StringResource(R.string.ping_pong_invalid_answer)
    PingPongErrorType.InvalidQuestion -> UiText.StringResource(R.string.ping_pong_invalid_question)
    PingPongErrorType.NoPermissionToDeleteAnswer -> UiText.StringResource(R.string.ping_pong_no_permission_to_delete_answer)
    PingPongErrorType.NoPermissionToDeleteQuestion -> UiText.StringResource(R.string.ping_pong_no_permission_to_delete_question)
    PingPongErrorType.NotUserKeywordOwner -> UiText.StringResource(R.string.ping_pong_not_user_keyword_owner)
    PingPongErrorType.QuestionAlreadyDeleted -> UiText.StringResource(R.string.ping_pong_question_already_deleted)
    PingPongErrorType.QuestionNotFound -> UiText.StringResource(R.string.ping_pong_question_not_found)
    PingPongErrorType.TooManyQuestions -> UiText.StringResource(R.string.ping_pong_too_many_questions)
    PingPongErrorType.UserKeywordNotFound -> UiText.StringResource(R.string.ping_pong_user_keyword_not_found)
    is PingPongErrorType.CommonError -> this.error.asUiText()
    is PingPongErrorType.Unexpected -> UiText.StringResource(R.string.ping_pong_error_unexpected)
}
