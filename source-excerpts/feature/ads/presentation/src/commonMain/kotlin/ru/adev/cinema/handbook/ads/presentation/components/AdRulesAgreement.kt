package ru.adev.cinema.handbook.ads.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import cinemahandbook.core.resources.generated.resources.Res
import cinemahandbook.core.resources.generated.resources.ads_agreement_rules_first
import cinemahandbook.core.resources.generated.resources.ads_agreement_rules_second
import cinemahandbook.core.resources.generated.resources.legal_document_unavailable
import org.jetbrains.compose.resources.stringResource
import ru.adev.cinema.handbook.components.AppCheckBox
import ru.adev.cinema.handbook.legal.LegalDocument
import ru.adev.cinema.handbook.legal.rememberLegalDocumentOpener
import ru.adev.cinema.handbook.theme.AppTheme

@Composable
internal fun AdRulesAgreement(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val document = LegalDocument.LISTING_RULES
    val url = document.url
    val openDocument = rememberLegalDocumentOpener()
    val agreement = stringResource(Res.string.ads_agreement_rules_first)
    val rules = stringResource(Res.string.ads_agreement_rules_second)
    val linkStyle = TextLinkStyles(style = SpanStyle(color = AppTheme.colors.accent.accent80))

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCheckBox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            annotatedString = buildAnnotatedString {
                append(agreement)
                if (url == null) {
                    append(rules)
                } else {
                    withLink(LinkAnnotation.Url(url, linkStyle) { openDocument(document) }) { append(rules) }
                }
            },
        )
        if (url == null) {
            Text(
                text = stringResource(Res.string.legal_document_unavailable),
                style = AppTheme.typography.bodySRegular14,
                color = AppTheme.colors.neutral.dark60,
            )
        }
    }
}
