package com.turnin.core.domain.common.error

/**
 * 외부 시스템(Ex. 서버)과 계약된 에러 코드
 *
 * 명세서와 바로 대조할 수 있도록 enum 이름을 서버 에러 코드 그대로 사용한다. (의미는 각 항목의 KDoc 참고)
 * 의미 있는 이름은 기능별 에러 타입(`XxxErrorType`)으로 변환할 때 부여한다.
 */
sealed interface ContractErrorCode {
    data object Unexpected : ContractErrorCode

    /** 인증 에러 코드 */
    enum class Auth : ContractErrorCode {
        /** 중복된 사용자 */
        A002,
    }
}
