package com.turnin.domain.keywordDetail.usecase.pingPong

import com.turnin.core.domain.model.UserKeywordId
import com.turnin.core.domain.pingPong.model.PingPongStreams
import com.turnin.core.domain.pingPong.repository.PingPongRepository
import javax.inject.Inject

/**
 * 핑퐁 질문/답변 목록 및 전체 개수 조회
 *
 * @see invoke
 */
class GetPingPongsUseCase @Inject constructor(
    private val pingPongRepository: PingPongRepository,
) {
    /**
     * 핑퐁 질문/답변 목록과 전체 개수를 조회한다.
     *
     * 호출마다 새 스트림을 생성하므로, 한 번 호출해 받은 [PingPongStreams]의 두 Flow를 함께 사용해야 한다.
     *
     * @param userKeywordId 사용자 키워드 ID
     */
    operator fun invoke(userKeywordId: Long): PingPongStreams =
        pingPongRepository.getPingPongs(UserKeywordId(userKeywordId))
}
