package com.turnin.presentation.keywordDetail.view.pingPong

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.turnin.core.designsystem.component.button.TurninIconButton
import com.turnin.core.designsystem.component.icon.TurninIconSize
import com.turnin.core.designsystem.theme.ThemedColor
import com.turnin.core.designsystem.theme.TurninAppTheme
import com.turnin.core.designsystem.theme.TurninTheme
import com.turnin.core.designsystem.util.icon.Send
import com.turnin.core.designsystem.util.icon.TurninIcons
import com.turnin.presentation.R

/**
 * 핑퐁 질문&답변 입력 창
 *
 * @param text 입력된 텍스트
 * @param onTextChange 텍스트 변경 시 콜백
 * @param placeholder 텍스트가 비어있을 때 표시할 자리표시자 (질문자: 질문, 작성자: 답변)
 * @param onSendClick 보내기 버튼 클릭 시 콜백
 * @param modifier [Modifier]
 * @param isSendEnabled 보내기 버튼 활성화 여부
 */
@Composable
internal fun PingPongInput(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSendEnabled: Boolean = true,
) {
    val shape = RoundedCornerShape(InputCornerRadius)

    Row(
        modifier = modifier
            .background(color = InputBackgroundColor.current, shape = shape)
            .border(
                width = InputBorderWidth,
                color = InputBorderColor.current,
                shape = shape,
            )
            .padding(
                start = InputStartPadding,
                end = InputEndPadding,
                top = InputVerticalPadding,
                bottom = InputVerticalPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(InputContentGap),
        verticalAlignment = Alignment.Bottom,
    ) {
        InputTextField(
            modifier = Modifier.weight(1f),
            text = text,
            onTextChange = onTextChange,
            placeholder = placeholder,
        )
        TurninIconButton(
            icon = TurninIcons.Filled.Normal.Send,
            iconSize = TurninIconSize.Normal,
            contentDescription = stringResource(R.string.ping_pong_input_btn_send),
            enabled = isSendEnabled,
            onClick = onSendClick,
            expandedTouchTarget = false,
        )
    }
}

/**
 * 핑퐁 입력 창의 베이스 텍스트 필드
 *
 * @param text 입력된 텍스트
 * @param onTextChange 텍스트 변경 시 콜백
 * @param placeholder 텍스트가 비어있을 때 표시할 자리표시자
 * @param modifier [Modifier]
 */
@Composable
private fun InputTextField(
    text: String,
    onTextChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val textStyle = TurninTheme.typography.body2.copy(color = TurninTheme.colorScheme.textNormal)

    BasicTextField(
        modifier = modifier,
        value = text,
        onValueChange = onTextChange,
        textStyle = textStyle,
        maxLines = INPUT_MAX_LINES,
        cursorBrush = SolidColor(TurninTheme.colorScheme.textNormal),
    ) { innerTextField ->
        Box(
            modifier = Modifier,
            contentAlignment = Alignment.CenterStart,
        ) {
            if (text.isEmpty()) {
                Text(
                    text = placeholder,
                    style = textStyle,
                    color = TurninTheme.colorScheme.textPlaceholder,
                    maxLines = 1,
                )
            }
            innerTextField()
        }
    }
}

private val InputBackgroundColor = ThemedColor(
    light = Color(0xFFF3F4F6),
    dark = Color(0xFF1E1F23),
)
private val InputBorderColor = ThemedColor(
    light = Color(0xFFE5E7EB),
    dark = Color(0xFF2A2D31),
)

private val InputCornerRadius = 20.dp
private val InputBorderWidth = 1.dp
private val InputStartPadding = 16.dp
private val InputEndPadding = 12.dp
private val InputVerticalPadding = 12.dp
private val InputContentGap = 8.dp
private const val INPUT_MAX_LINES = 6

// ------------------------------ Preview ------------------------------

@Preview(showBackground = true)
@Composable
private fun PingPongInputPreview() {
    PingPongInputPreviewContent(isDarkTheme = false)
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A)
@Composable
private fun PingPongInputDarkPreview() {
    PingPongInputPreviewContent(isDarkTheme = true)
}

// 디자인 시안과 직접 비교하는 용
@Preview
@Composable
private fun ComparePreview() {
    TurninAppTheme {
        PingPongInput(
            modifier = Modifier.width(320.dp),
            text = "",
            onTextChange = { },
            placeholder = stringResource(R.string.ping_pong_input_placeholder_question),
            onSendClick = {},
        )
    }
}

@Composable
private fun PingPongInputPreviewContent(isDarkTheme: Boolean) {
    var questionText by remember { mutableStateOf("") }
    var answerText by remember { mutableStateOf("") }
    var longText by remember {
        mutableStateOf("핑퐁 질문을 입력하는 중이에요. 내용이 길어지면 입력 창이 최대 ${INPUT_MAX_LINES}줄 늘어나요.")
    }

    TurninAppTheme(darkTheme = isDarkTheme) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PingPongInput(
                modifier = Modifier.fillMaxWidth(),
                text = questionText,
                onTextChange = { questionText = it },
                placeholder = stringResource(R.string.ping_pong_input_placeholder_question),
                onSendClick = {},
            )
            PingPongInput(
                modifier = Modifier.fillMaxWidth(),
                text = answerText,
                onTextChange = { answerText = it },
                placeholder = stringResource(R.string.ping_pong_input_placeholder_answer),
                onSendClick = {},
            )
            PingPongInput(
                modifier = Modifier.fillMaxWidth(),
                text = longText,
                onTextChange = { longText = it },
                placeholder = stringResource(R.string.ping_pong_input_placeholder_question),
                onSendClick = {},
            )
        }
    }
}
