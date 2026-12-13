package com.turnin.core.domain.pingPong.model

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

/**
 * 핑퐁 목록 조회로 얻는 스트림 묶음
 *
 * 개수는 목록의 첫 페이지 응답에 함께 오므로, [pingPongs]가 수집되어야 [counts]도 값을 방출한다.
 *
 * @property pingPongs 핑퐁 목록 (조회 에러는 Paging의 `LoadState`로 전달된다.)
 * @property counts 핑퐁 전체 개수 (첫 페이지 조회 및 새로고침에 성공할 때마다 갱신된다.)
 */
class PingPongStreams(
    val pingPongs: Flow<PagingData<PingPongDetail>>,
    val counts: Flow<PingPongCounts>,
)
