package com.neuro.collectivuschallenge.presentation.screens.card.list.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.neuro.collectivuschallenge.presentation.model.CardBriefUiModel
import com.neuro.collectivuschallenge.presentation.ui.theme.CollectivusChallengeTheme

@Composable
fun CardListItem(
    card: CardBriefUiModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(CollectivusChallengeTheme.dimens.paddingM),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = card.imageUrl,
            contentDescription = card.name,
            modifier =
                Modifier
                    .size(width = 72.dp, height = 100.dp)
                    .clip(RoundedCornerShape(CollectivusChallengeTheme.dimens.radiusS)),
            contentScale = ContentScale.Crop,
            placeholder = ColorPainter(Color.LightGray),
            error = ColorPainter(Color.LightGray),
        )

        Spacer(modifier = Modifier.width(CollectivusChallengeTheme.dimens.paddingM))

        Column {
            Text(text = card.name, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
