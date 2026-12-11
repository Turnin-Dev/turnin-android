package com.turnin.presentation.keywordDetail.model.pingPong

import com.turnin.core.domain.pingPong.model.PingPongQuestioner

/**
 * UI용 질문자 정보 모델
 *
 * @property userId 질문자 ID
 * @property userName 질문자 이름
 * @property profileImageUrl 질문자 프로필 사진 url
 *
 * @see [PingPongQuestioner]
 */
data class UiPingPongQuestioner(
    val userId: Long,
    val userName: String,
    val profileImageUrl: String?,
)

fun PingPongQuestioner.toUiModel(): UiPingPongQuestioner =
    UiPingPongQuestioner(
        userId = userId.value,
        userName = userName.value,
        profileImageUrl = profileImageUrl,
    )
