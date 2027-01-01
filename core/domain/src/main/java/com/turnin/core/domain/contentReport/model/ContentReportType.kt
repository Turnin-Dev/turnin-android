package com.turnin.core.domain.contentReport.model

import com.turnin.core.domain.model.ThoughtId

/**
 * 콘텐츠 신고 대상
 *
 * 콘텐츠 유형마다 참조하는 ID가 다르므로, 유형과 ID를 한 쌍으로 묶어 잘못된 조합을 막는다.
 */
sealed interface ContentReportType {
    /**
     * 생각
     *
     * @property thoughtId 신고 대상 생각 ID
     */
    data class Thought(
        val thoughtId: ThoughtId,
    ) : ContentReportType
}
