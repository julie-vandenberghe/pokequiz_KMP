package fr.m2.pokequiz.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import fr.m2.pokequiz.data.FakePokemons
import fr.m2.pokequiz.data.FakeScores
import fr.m2.pokequiz.domain.PokemonSummary
import fr.m2.pokequiz.domain.QuestionResult
import fr.m2.pokequiz.ui.leaderboard.LeaderboardScreen
import fr.m2.pokequiz.ui.pokedex.PokedexScreen
import fr.m2.pokequiz.ui.pokedex.PokemonDetailScreen
import fr.m2.pokequiz.ui.quiz.EnterPseudoContent
import fr.m2.pokequiz.ui.quiz.QuestionContent
import fr.m2.pokequiz.ui.quiz.RevealContent
import fr.m2.pokequiz.ui.theme.PokeQuizTheme
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

// Les images réseau n'apparaissent pas dans les previews : seul le reste de l'écran s'affiche.

@Composable
private fun PreviewBox(dark: Boolean, content: @Composable () -> Unit) {
    PokeQuizTheme(darkTheme = dark) {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

private val previewSummaries = FakePokemons.all.map {
    PokemonSummary(id = it.id, name = it.nameEn, imageUrl = it.imageUrl)
}

private val previewWrongResult = QuestionResult(
    pokemon = FakePokemons.pikachu,
    answer = "Raichu",
    correct = false,
    hintUsed = true,
    elapsed = Duration.ZERO,
    points = 0,
)

private val previewGoodResult = previewWrongResult.copy(answer = "Pikachu", correct = true, points = 6)

@Composable
private fun HomeContent(dark: Boolean) = PreviewBox(dark) {
    HomeScreen(onPokedex = {}, onQuiz = {}, onLeaderboard = {})
}

@Composable
private fun PokedexContent(dark: Boolean) = PreviewBox(dark) {
    PokedexScreen(items = previewSummaries, onClick = {})
}

@Composable
private fun DetailContent(dark: Boolean) = PreviewBox(dark) {
    PokemonDetailScreen(pokemon = FakePokemons.all.first { it.id == 39 }, onBack = {})
}

@Composable
private fun QuestionPreviewContent(dark: Boolean) = PreviewBox(dark) {
    QuestionContent(
        index = 1,
        total = 5,
        pokemon = FakePokemons.pikachu,
        input = "pika",
        hint = "P",
        elapsed = 42.seconds,
        totalPoints = 11,
        onInputChange = {},
        onHint = {},
        onSubmit = {},
    )
}

@Composable
private fun RevealPreviewContent(dark: Boolean, good: Boolean) = PreviewBox(dark) {
    RevealContent(
        result = if (good) previewGoodResult else previewWrongResult,
        index = 1,
        total = 5,
        totalPoints = 17,
        isLast = false,
        onNext = {},
    )
}

@Composable
private fun PseudoContent(dark: Boolean) = PreviewBox(dark) {
    EnterPseudoContent(
        totalPoints = 42,
        totalTime = 95.seconds,
        pseudo = "",
        error = null,
        onPseudoChange = {},
        onSave = {},
    )
}

@Composable
private fun LeaderboardContent(dark: Boolean) = PreviewBox(dark) {
    LeaderboardScreen(scores = FakeScores.initial, highlightId = 2L)
}

@Preview
@Composable
private fun HomeLightPreview() = HomeContent(dark = false)

@Preview
@Composable
private fun HomeDarkPreview() = HomeContent(dark = true)

@Preview
@Composable
private fun PokedexLightPreview() = PokedexContent(dark = false)

@Preview
@Composable
private fun PokedexDarkPreview() = PokedexContent(dark = true)

@Preview
@Composable
private fun DetailLightPreview() = DetailContent(dark = false)

@Preview
@Composable
private fun DetailDarkPreview() = DetailContent(dark = true)

@Preview
@Composable
private fun QuestionLightPreview() = QuestionPreviewContent(dark = false)

@Preview
@Composable
private fun QuestionDarkPreview() = QuestionPreviewContent(dark = true)

@Preview
@Composable
private fun RevealWrongLightPreview() = RevealPreviewContent(dark = false, good = false)

@Preview
@Composable
private fun RevealGoodDarkPreview() = RevealPreviewContent(dark = true, good = true)

@Preview
@Composable
private fun PseudoLightPreview() = PseudoContent(dark = false)

@Preview
@Composable
private fun PseudoDarkPreview() = PseudoContent(dark = true)

@Preview
@Composable
private fun LeaderboardLightPreview() = LeaderboardContent(dark = false)

@Preview
@Composable
private fun LeaderboardDarkPreview() = LeaderboardContent(dark = true)
