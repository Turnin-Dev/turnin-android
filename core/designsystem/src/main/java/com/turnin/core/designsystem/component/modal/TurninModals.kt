package com.turnin.core.designsystem.component.modal

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.turnin.core.designsystem.R
import com.turnin.core.designsystem.component.button.TurninButtonStyle
import com.turnin.core.designsystem.component.button.TurninNegativeButton
import com.turnin.core.designsystem.component.button.TurninSolidButton
import com.turnin.core.designsystem.theme.TurninAppTheme
import com.turnin.core.designsystem.theme.TurninTheme

/**
 * 기본 모달
 *
 * @param modifier [Modifier]
 * @param isOpen 모달 활성화 여부
 * @param title 모달 타이틀
 * @param acceptLabel 확인 버튼 라벨
 * @param cancelLabel 취소 버튼 라벨
 * @param description 모달 보조 문구
 * @param onAcceptClick 확인 클릭 시 수행할 작업
 * @param onCancelClick 취소 클릭 시 수행할 작업
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TurninSimpleModal(
    modifier: Modifier = Modifier,
    isOpen: Boolean,
    @StringRes title: Int,
    @StringRes acceptLabel: Int = R.string.simple_modal_btn_accept,
    @StringRes cancelLabel: Int = R.string.simple_modal_btn_cancel,
    @StringRes description: Int? = null,
    onAcceptClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    TurninModalWrapper(
        isOpen = isOpen,
        animated = true,
        onDismissRequest = onCancelClick,
    ) {
        Column(
            modifier = Modifier.padding(top = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Title(text = stringResource(title))
                description?.let {
                    Description(text = stringResource(it))
                }
            }

            Spacer(Modifier.height(40.dp))

            Buttons(
                modifier = Modifier.fillMaxWidth(),
                acceptLabel = acceptLabel,
                cancelLabel = cancelLabel,
                onAcceptClick = onAcceptClick,
                onCancelClick = onCancelClick,
            )
        }
    }
}

/**
 * 커스텀 모달
 *
 * 컨텐츠 부분을 자유롭게 구성할 수 있다.
 *
 * @param modifier [Modifier]
 * @param isOpen 모달 활성화 여부
 * @param acceptLabel 확인 버튼 라벨
 * @param cancelLabel 취소 버튼 라벨
 * @param enabledAcceptButton 확인 버튼 활성화 여부
 * @param onAcceptClick 확인 클릭 시 수행할 작업
 * @param onCancelClick 취소 클릭 시 수행할 작업
 * @param content 자유롭게 구성 가능한 모달 내부 컨텐츠
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TurninCustomModal(
    modifier: Modifier = Modifier,
    isOpen: Boolean,
    enabledAcceptButton: Boolean = true,
    @StringRes acceptLabel: Int = R.string.simple_modal_btn_accept,
    @StringRes cancelLabel: Int = R.string.simple_modal_btn_cancel,
    onAcceptClick: () -> Unit,
    onCancelClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    TurninModalWrapper(
        isOpen = isOpen,
        animated = true,
        onDismissRequest = onCancelClick,
    ) {
        Column {
            content()
            Buttons(
                modifier = Modifier.fillMaxWidth(),
                acceptLabel = acceptLabel,
                cancelLabel = cancelLabel,
                onAcceptClick = onAcceptClick,
                onCancelClick = onCancelClick,
                enabledAcceptButton = enabledAcceptButton,
            )
        }
    }
}

/**
 * 모달 타이틀
 *
 * @param modifier [Modifier]
 * @param text 타이틀
 */
@Composable
private fun Title(
    modifier: Modifier = Modifier,
    text: String,
) {
    Text(
        modifier = modifier,
        text = text,
        style = TurninTheme.typography.headline3,
        fontWeight = FontWeight.Medium,
        color = TurninTheme.colorScheme.textNormal,
        textAlign = TextAlign.Center,
    )
}

/**
 * 모달 보조 문구
 *
 * @param modifier [Modifier]
 * @param text 보조 문구
 */
@Composable
private fun Description(
    modifier: Modifier = Modifier,
    text: String,
) {
    Text(
        modifier = modifier,
        text = text,
        style = TurninTheme.typography.body3,
        fontWeight = FontWeight.Normal,
        color = TurninTheme.colorScheme.textAssist,
        textAlign = TextAlign.Center,
    )
}

/**
 * 하단 버튼 영역
 *
 * @param modifier [Modifier]
 * @param acceptLabel 확인 버튼 라벨
 * @param cancelLabel 취소 버튼 라벨
 * @param onAcceptClick `확인` 클릭 시 수행할 작업
 * @param onCancelClick `취소` 클릭 시 수행할 작업
 * @param enabledAcceptButton 확인 버튼 활성화 여부
 */
@Composable
private fun Buttons(
    modifier: Modifier = Modifier,
    @StringRes acceptLabel: Int,
    @StringRes cancelLabel: Int,
    onAcceptClick: () -> Unit,
    onCancelClick: () -> Unit,
    enabledAcceptButton: Boolean = true,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TurninNegativeButton(
            modifier = Modifier.weight(1f),
            text = stringResource(cancelLabel),
            style = TurninButtonStyle.Medium,
            onClick = onCancelClick,
        )
        TurninSolidButton(
            modifier = Modifier.weight(1f),
            text = stringResource(acceptLabel),
            style = TurninButtonStyle.Medium,
            enabled = enabledAcceptButton,
            onClick = onAcceptClick,
        )
    }
}

// ------------------------------ Preview ------------------------------

@Preview
@Composable
private fun TurninSimpleModalFullPreview() {
    TurninAppTheme {
        TurninSimpleModal(
            isOpen = true,
            title = R.string.simple_modal_sample_title,
            description = R.string.simple_modal_sample_desc,
            onAcceptClick = {},
            onCancelClick = {},
        )
    }
}

@Preview
@Composable
private fun TurninSimpleModalPartialPreview() {
    TurninAppTheme {
        TurninSimpleModal(
            isOpen = true,
            title = R.string.simple_modal_sample_title,
            onAcceptClick = {},
            onCancelClick = {},
        )
    }
}
