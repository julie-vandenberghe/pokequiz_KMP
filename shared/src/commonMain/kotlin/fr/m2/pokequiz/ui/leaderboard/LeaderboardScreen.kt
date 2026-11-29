package fr.m2.pokequiz.ui.leaderboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fr.m2.pokequiz.domain.Score
import fr.m2.pokequiz.resources.*
import fr.m2.pokequiz.ui.formatDuration
import org.jetbrains.compose.resources.stringResource

private val RankWidth = 56.dp
private val PointsWidth = 72.dp
private val TimeWidth = 64.dp

/** `scores` arrive déjà trié : l'écran n'ordonne rien. */
@Composable
fun LeaderboardScreen(
    scores: List<Score>,
    highlightId: Long?,
    modifier: Modifier = Modifier,
) {
    if (scores.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(Res.string.leaderboard_empty))
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { HeaderRow() }
            itemsIndexed(scores, key = { _, score -> score.id }) { index, score ->
                ScoreRow(
                    rank = index + 1,
                    score = score,
                    highlighted = score.id == highlightId,
                )
            }
        }
    }
}

@Composable
private fun HeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.leaderboard_rank),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.width(RankWidth),
        )
        Text(
            text = stringResource(Res.string.leaderboard_pseudo),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(Res.string.leaderboard_points),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.width(PointsWidth),
        )
        Text(
            text = stringResource(Res.string.leaderboard_time),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.width(TimeWidth),
        )
    }
}

@Composable
private fun ScoreRow(rank: Int, score: Score, highlighted: Boolean) {
    Surface(
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.width(RankWidth),
            )
            Text(
                text = score.pseudo,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = score.points.toString(),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.End,
                modifier = Modifier.width(PointsWidth),
            )
            Text(
                text = formatDuration(score.totalTime),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.End,
                modifier = Modifier.width(TimeWidth),
            )
        }
    }
}
