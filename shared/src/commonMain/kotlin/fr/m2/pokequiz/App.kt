package fr.m2.pokequiz

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import fr.m2.pokequiz.data.FakePokemonRepository
import fr.m2.pokequiz.data.FakeScores
import fr.m2.pokequiz.domain.AnswerChecker
import fr.m2.pokequiz.domain.Pokemon
import fr.m2.pokequiz.domain.PokemonRepository
import fr.m2.pokequiz.domain.PokemonSummary
import fr.m2.pokequiz.domain.QuestionResult
import fr.m2.pokequiz.domain.QuizEngine
import fr.m2.pokequiz.domain.Score
import fr.m2.pokequiz.resources.*
import fr.m2.pokequiz.ui.HomeScreen
import fr.m2.pokequiz.ui.leaderboard.LeaderboardScreen
import fr.m2.pokequiz.ui.pokedex.PokedexScreen
import fr.m2.pokequiz.ui.pokedex.PokemonDetailScreen
import fr.m2.pokequiz.ui.quiz.EnterPseudoContent
import fr.m2.pokequiz.ui.quiz.QuestionContent
import fr.m2.pokequiz.ui.quiz.RevealContent
import fr.m2.pokequiz.ui.theme.PokeQuizTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration

// Navigation provisoire : elle sera remplacée au lab 4 par Navigation 3 + QuizViewModel.
sealed interface Screen {
    data object Home : Screen
    data object Pokedex : Screen
    data class Detail(val id: Int) : Screen
    data object Quiz : Screen
    data class Leaderboard(val highlightId: Long? = null) : Screen
}

private const val MAX_PSEUDO_LENGTH = 12

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    PokeQuizTheme {
        val repository = remember { FakePokemonRepository() }
        var screen by remember { mutableStateOf<Screen>(Screen.Home) }
        val scores = remember { mutableStateListOf<Score>().apply { addAll(FakeScores.initial) } }
        val ranking by remember {
            derivedStateOf {
                scores.sortedWith(compareByDescending<Score> { it.points }.thenBy { it.totalTime }).take(20)
            }
        }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            stringResource(
                                when (screen) {
                                    Screen.Home -> Res.string.app_name
                                    Screen.Pokedex -> Res.string.pokedex_title
                                    is Screen.Detail -> Res.string.detail_title
                                    Screen.Quiz -> Res.string.quiz_title
                                    is Screen.Leaderboard -> Res.string.leaderboard_title
                                },
                            ),
                        )
                    },
                    navigationIcon = {
                        if (screen != Screen.Home) {
                            TextButton(
                                onClick = {
                                    // Depuis une fiche, on revient au Pokédex ; sinon à l'accueil.
                                    screen = if (screen is Screen.Detail) Screen.Pokedex else Screen.Home
                                },
                            ) {
                                Text(stringResource(Res.string.back))
                            }
                        }
                    },
                )
            },
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                when (val current = screen) {
                    Screen.Home -> HomeScreen(
                        onPokedex = { screen = Screen.Pokedex },
                        onQuiz = { screen = Screen.Quiz },
                        onLeaderboard = { screen = Screen.Leaderboard() },
                    )
                    Screen.Pokedex -> PokedexRoute(
                        repository = repository,
                        onClick = { id -> screen = Screen.Detail(id) },
                    )
                    is Screen.Detail -> DetailRoute(
                        repository = repository,
                        id = current.id,
                        onBack = { screen = Screen.Pokedex },
                    )
                    Screen.Quiz -> QuizRoute(
                        repository = repository,
                        onSaved = { score ->
                            val id = (scores.maxOfOrNull { it.id } ?: 0L) + 1L
                            scores.add(score.copy(id = id))
                            screen = Screen.Leaderboard(highlightId = id)
                        },
                    )
                    is Screen.Leaderboard -> LeaderboardScreen(ranking, current.highlightId)
                }
            }
        }
    }
}

@Composable
private fun LoadingBox() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

// Les méthodes du dépôt sont `suspend` : on les appelle dans un LaunchedEffect.
@Composable
private fun PokedexRoute(repository: PokemonRepository, onClick: (Int) -> Unit) {
    var items by remember { mutableStateOf<List<PokemonSummary>?>(null) }
    LaunchedEffect(Unit) { items = repository.page(offset = 0, limit = 50) }
    val loaded = items
    if (loaded == null) LoadingBox() else PokedexScreen(items = loaded, onClick = onClick)
}

@Composable
private fun DetailRoute(repository: PokemonRepository, id: Int, onBack: () -> Unit) {
    var pokemon by remember(id) { mutableStateOf<Pokemon?>(null) }
    LaunchedEffect(id) { pokemon = repository.pokemon(id) }
    val loaded = pokemon
    if (loaded == null) LoadingBox() else PokemonDetailScreen(pokemon = loaded, onBack = onBack)
}

private sealed interface QuizPhase {
    data object Question : QuizPhase
    data class Reveal(val result: QuestionResult) : QuizPhase
    data object EnterPseudo : QuizPhase
}

@Composable
private fun QuizRoute(repository: PokemonRepository, onSaved: (Score) -> Unit) {
    var engine by remember { mutableStateOf<QuizEngine?>(null) }
    var phase by remember { mutableStateOf<QuizPhase>(QuizPhase.Question) }
    var input by remember { mutableStateOf("") }
    var hintUsed by remember { mutableStateOf(false) }
    var pseudo by remember { mutableStateOf("") }
    var pseudoError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { engine = QuizEngine(repository.randomPokemons()) }
    val quiz = engine
    if (quiz == null) {
        LoadingBox()
        return
    }

    // QuizEngine n'est pas un état Compose : c'est le changement de `phase`
    // qui déclenche la recomposition, et on relit alors les valeurs du moteur.
    when (val p = phase) {
        QuizPhase.Question -> {
            val pokemon = quiz.current ?: return
            QuestionContent(
                index = quiz.currentIndex,
                total = quiz.total,
                pokemon = pokemon,
                input = input,
                hint = if (hintUsed) AnswerChecker.hint(pokemon.nameFr) else null,
                elapsed = Duration.ZERO, // chrono factice : vrai chrono au lab 4
                totalPoints = quiz.totalPoints,
                onInputChange = { input = it },
                onHint = { hintUsed = true },
                onSubmit = {
                    val result = quiz.submit(
                        answer = input,
                        hintUsed = hintUsed,
                        elapsed = Duration.ZERO,
                    )
                    input = ""
                    hintUsed = false
                    phase = QuizPhase.Reveal(result)
                },
            )
        }
        is QuizPhase.Reveal -> RevealContent(
            result = p.result,
            index = quiz.results.size - 1,
            total = quiz.total,
            totalPoints = quiz.totalPoints,
            isLast = quiz.isFinished,
            onNext = {
                phase = if (quiz.isFinished) QuizPhase.EnterPseudo else QuizPhase.Question
            },
        )
        QuizPhase.EnterPseudo -> {
            val blankMessage = stringResource(Res.string.pseudo_error_blank)
            val lengthMessage = stringResource(Res.string.pseudo_error_length, MAX_PSEUDO_LENGTH)
            EnterPseudoContent(
                totalPoints = quiz.totalPoints,
                totalTime = quiz.totalTime,
                pseudo = pseudo,
                error = pseudoError,
                onPseudoChange = {
                    pseudo = it
                    pseudoError = null
                },
                onSave = {
                    val name = pseudo.trim()
                    when {
                        name.isEmpty() -> pseudoError = blankMessage
                        name.length > MAX_PSEUDO_LENGTH -> pseudoError = lengthMessage
                        else -> onSaved(
                            Score(
                                pseudo = name,
                                points = quiz.totalPoints,
                                totalTime = quiz.totalTime,
                            ),
                        )
                    }
                },
            )
        }
    }
}
