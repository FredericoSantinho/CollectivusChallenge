package com.neuro.collectivuschallenge.presentation.screens.card.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.neuro.collectivuschallenge.R
import com.neuro.collectivuschallenge.presentation.model.CardAttackUiModel
import com.neuro.collectivuschallenge.presentation.model.CardAttributeUiModel
import com.neuro.collectivuschallenge.presentation.model.CardDetailUiModel
import com.neuro.collectivuschallenge.presentation.screens.card.detail.uievent.CardDetailUiEvent
import com.neuro.collectivuschallenge.presentation.ui.theme.CollectivusChallengeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardDetailScreen(
    onBackClick: () -> Unit,
    viewModel: CardDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var isLeavingScreen by remember { mutableStateOf(false) }

    fun handleBackOnce() {
        if (isLeavingScreen) return
        isLeavingScreen = true
        onBackClick()
    }

    BackHandler(enabled = !isLeavingScreen) {
        handleBackOnce()
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                CardDetailUiEvent.NavigateBack -> handleBackOnce()
                is CardDetailUiEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = uiState.card?.name ?: stringResource(R.string.card_details),
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(
                        enabled = !isLeavingScreen,
                        onClick = viewModel::onBackClicked,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.content_description_go_back),
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
            )
        },
    ) { innerPadding ->
        val errorMessage = uiState.errorMessage
        val card = uiState.card

        when {
            uiState.isLoading && card == null && !uiState.hasFinishedInitialLoad -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null && card == null -> {
                ErrorContent(
                    message = errorMessage,
                    onRetryClick = viewModel::retry,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                )
            }

            card != null -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                ) {
                    CardDetailContent(
                        card = card,
                        modifier = Modifier.fillMaxSize(),
                    )

                    if (uiState.isLoading) {
                        LinearProgressIndicator(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.spacingM),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
            )
            TextButton(onClick = onRetryClick) {
                Text(stringResource(R.string.try_again))
            }
        }
    }
}

@Composable
private fun CardDetailContent(
    card: CardDetailUiModel,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                horizontal = CollectivusChallengeTheme.dimens.paddingM,
                vertical = CollectivusChallengeTheme.dimens.paddingM,
            ),
        verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingM),
    ) {
        item {
            CardHero(card = card)
        }

        item {
            QuickInfoSection(card = card)
        }

        if (card.types.isNotEmpty()) {
            item {
                SimpleSection(
                    title = stringResource(R.string.types),
                    content = {
                        ChipsRow(values = card.types)
                    },
                )
            }
        }

        if (!card.description.isNullOrBlank()) {
            item {
                SimpleSection(
                    title = stringResource(R.string.description),
                    content = {
                        Text(
                            text = card.description,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    },
                )
            }
        }

        if (card.attacks.isNotEmpty()) {
            item {
                SectionTitle(stringResource(R.string.attacks))
            }

            items(card.attacks) { attack ->
                AttackCard(attack = attack)
            }
        }

        if (card.weaknesses.isNotEmpty()) {
            item {
                SimpleSection(
                    title = stringResource(R.string.weaknesses),
                    content = {
                        Column(verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingS)) {
                            card.weaknesses.forEach { weakness ->
                                AttributeRow(attribute = weakness)
                            }
                        }
                    },
                )
            }
        }

        item {
            MetadataSection(card = card)
        }
    }
}

@Composable
private fun CardHero(card: CardDetailUiModel) {
    Card(
        shape = RoundedCornerShape(CollectivusChallengeTheme.dimens.radiusL),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = CollectivusChallengeTheme.dimens.elevationM),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(CollectivusChallengeTheme.dimens.paddingM),
            verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingM),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AsyncImage(
                model = card.imageUrl,
                contentDescription = card.name,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 220.dp, max = 420.dp)
                        .clip(RoundedCornerShape(CollectivusChallengeTheme.dimens.radiusM)),
                contentScale = ContentScale.Fit,
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingS),
            ) {
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )

                Text(
                    text = card.setName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingS),
                    verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingS),
                ) {
                    CardInfoChip(card.category)
                    card.rarity?.takeIf { it.isNotBlank() }?.let { CardInfoChip(it) }
                    card.hp?.takeIf { it.isNotBlank() }
                        ?.let { CardInfoChip(stringResource(R.string.card_hp, it)) }
                    card.stage?.takeIf { it.isNotBlank() }?.let { CardInfoChip(it) }
                }
            }
        }
    }
}

@Composable
private fun QuickInfoSection(card: CardDetailUiModel) {
    SimpleSection(
        title = stringResource(R.string.card_info_title),
        content = {
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    CollectivusChallengeTheme.dimens.paddingS
                )
            ) {
                DetailLine(
                    label = stringResource(R.string.card_info_set),
                    value = card.setName
                )
                DetailLine(
                    label = stringResource(R.string.card_info_set_id),
                    value = card.setId
                )

                card.illustrator?.takeIf { it.isNotBlank() }?.let {
                    DetailLine(
                        label = stringResource(R.string.card_info_illustrator),
                        value = it
                    )
                }

                card.evolveFrom?.takeIf { it.isNotBlank() }?.let {
                    DetailLine(
                        label = stringResource(R.string.card_info_evolves_from),
                        value = it
                    )
                }

                card.retreat?.takeIf { it.isNotBlank() }?.let {
                    DetailLine(
                        label = stringResource(R.string.card_info_retreat),
                        value = it
                    )
                }

                card.regulationMark?.takeIf { it.isNotBlank() }?.let {
                    DetailLine(
                        label = stringResource(R.string.card_info_regulation_mark),
                        value = it
                    )
                }
            }
        },
    )
}

@Composable
private fun MetadataSection(card: CardDetailUiModel) {
    SimpleSection(
        title = stringResource(R.string.metadata),
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingM)) {
                DetailLine(label = stringResource(R.string.card_id), value = card.id)
                DetailLine(label = stringResource(R.string.updated), value = card.updated)
            }
        },
    )
}

@Composable
private fun AttackCard(attack: CardAttackUiModel) {
    Card(
        shape = RoundedCornerShape(CollectivusChallengeTheme.dimens.paddingM),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = CollectivusChallengeTheme.dimens.elevationS),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(CollectivusChallengeTheme.dimens.paddingM),
            verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingS),
        ) {
            Text(
                text = attack.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            if (attack.cost.isNotEmpty()) {
                ChipsRow(values = attack.cost)
            }

            attack.damageText?.takeIf { it.isNotBlank() }?.let {
                DetailLine(label = stringResource(R.string.damage), value = it)
            }

            attack.effect?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AttributeRow(attribute: CardAttributeUiModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = attribute.type,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = attribute.value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SimpleSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(CollectivusChallengeTheme.dimens.radiusM),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = CollectivusChallengeTheme.dimens.elevationS),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = CollectivusChallengeTheme.dimens.paddingM,
                        vertical = CollectivusChallengeTheme.dimens.paddingM,
                    ),
            verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingS),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            )

            content()
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun DetailLine(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingM),
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun ChipsRow(values: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingS),
        verticalArrangement = Arrangement.spacedBy(CollectivusChallengeTheme.dimens.paddingS),
    ) {
        values.forEach { value ->
            CardInfoChip(value)
        }
    }
}

@Composable
private fun CardInfoChip(text: String) {
    Surface(
        shape = RoundedCornerShape(CollectivusChallengeTheme.dimens.radiusM),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        tonalElevation = CollectivusChallengeTheme.dimens.elevation0,
    ) {
        Text(
            text = text,
            modifier =
                Modifier.padding(
                    horizontal = CollectivusChallengeTheme.dimens.paddingS,
                    vertical = CollectivusChallengeTheme.dimens.paddingS,
                ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
        )
    }
}
