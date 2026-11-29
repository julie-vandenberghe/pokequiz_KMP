package fr.m2.pokequiz.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fr.m2.pokequiz.domain.QuestionResult
import fr.m2.pokequiz.resources.*
import fr.m2.pokequiz.ui.PokemonImage
import fr.m2.pokequiz.ui.theme.QuizColors
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RevealContent(
    result: QuestionResult,
    index: Int,
    total: Int,
    totalPoints: Int,
    isLast: Boolean,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // animateFloatAsState n'anime que si la cible change pendant l'affichage :
    // on part de "gris" puis on passe à "révélé" juste après la composition.
    var revealed by remember(result) { mutableStateOf(false) }
    LaunchedEffect(result) { revealed = true }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = if (result.correct) QuizColors.Correct else QuizColors.Wrong,
                contentColor = Color.White,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(
                        if (result.correct) Res.string.reveal_correct else Res.string.reveal_wrong,
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                )
            }
            Text(
                text = stringResource(Res.string.question_progress, index + 1, total),
                style = MaterialTheme.typography.titleMedium,
            )
            PokemonImage(
                url = result.pokemon.imageUrl,
                grayscale = !revealed,
                modifier = Modifier.size(240.dp),
            )
            Text(
                text = stringResource(Res.string.reveal_answer, result.pokemon.nameFr),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            if (!result.correct) {
                Text(
                    text = stringResource(Res.string.reveal_your_answer, result.answer),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                text = pluralStringResource(Res.plurals.points_gained, result.points, result.points),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            if (result.hintUsed) {
                Text(
                    text = stringResource(Res.string.reveal_hint_used),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                text = stringResource(
                    Res.string.total_score,
                    pluralStringResource(Res.plurals.points, totalPoints, totalPoints),
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            Button(onClick = onNext) {
                Text(
                    stringResource(
                        if (isLast) Res.string.see_results else Res.string.next_question,
                    ),
                )
            }
        }
    }
}
