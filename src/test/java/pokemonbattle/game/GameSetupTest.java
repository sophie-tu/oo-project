package pokemonbattle.game;

import org.junit.jupiter.api.Test;
import pokemonbattle.battle.BestMatchupSelection;
import pokemonbattle.battle.RandomMoveSelection;
import pokemonbattle.battle.game.Difficulty;
import pokemonbattle.battle.game.GameSetup;
import pokemonbattle.data.FixedRandomSource;
import pokemonbattle.data.RandomSource;
import pokemonbattle.data.ResourceCsvSource;
import pokemonbattle.move.Move;
import pokemonbattle.move.MoveFactory;
import pokemonbattle.pokemon.Pokemon;
import pokemonbattle.pokemon.PokemonFactory;
import pokemonbattle.pokemon.PokemonSpec;
import pokemonbattle.type.TypeChart;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameSetupTest {
    private final RandomSource random = new FixedRandomSource(0);
    private final TypeChart types = new TypeChart(new ResourceCsvSource("/data/type_chart.csv"));
    private final MoveFactory moveFactory = new MoveFactory(new ResourceCsvSource("/data/moves.csv"), types, random);
    private final PokemonFactory pokemonFactory = new PokemonFactory(new ResourceCsvSource("/data/pokemon.csv"), types, random);
    private final GameSetup setup = new GameSetup(pokemonFactory, moveFactory, random);

    @Test
    void offesTenPokemon() {
        List<PokemonSpec> choices = setup.pokemonChoices();
        assertEquals(10, choices.size());
    }

    @Test
    void offesTwentyMoves() {
        List<Move> choices = setup.moveChoices();
        assertEquals(20, choices.size());
    }

    @Test
    void opponentIsNeverThePlayersChoice() {
        PokemonSpec opponent = setup.opponentFor("Typhlosion");
        assertNotEquals("Typhlosion", opponent.name());
    }

    @Test
    void opponentGetsFourMoves() {
        Pokemon opponent = setup.createOpponent(setup.opponentFor("Typhlosion"));
        assertEquals(Pokemon.MAX_MOVES, opponent.getMoves().size());
    }

    @Test
    void playerGetsTheMovesTheyChose() {
        List<Move> chosen = List.of(moveFactory.create("Surf"), moveFactory.create("Ice Beam"));
        Pokemon player = setup.createPlayer("Blastoise", chosen);
        assertEquals(chosen, player.getMoves());
    }

    @Test
    void easyDifficultyUsesRandomSelection() {
        assertInstanceOf(RandomMoveSelection.class, setup.computerStrategy(Difficulty.EASY));
    }

    @Test
    void hardDifficultyUsesBestMatchupSelection() {
        assertInstanceOf(BestMatchupSelection.class, setup.computerStrategy(Difficulty.HARD));
    }
}
