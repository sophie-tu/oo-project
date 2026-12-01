package pokemonbattle.battle.game;

import pokemonbattle.battle.MoveStrategy;
import pokemonbattle.data.RandomSource;
import pokemonbattle.move.Move;
import pokemonbattle.move.MoveFactory;
import pokemonbattle.pokemon.Pokemon;
import pokemonbattle.pokemon.PokemonFactory;
import pokemonbattle.pokemon.PokemonSpec;

import java.util.List;

public class GameSetup {
    private final PokemonFactory pokemonFactory;
    private final MoveFactory moveFactory;
    private final RandomSource random;

    public GameSetup(PokemonFactory pokemonFactory, MoveFactory moveFactory, RandomSource random) {
        this.pokemonFactory = pokemonFactory;
        this.moveFactory = moveFactory;
        this.random = random;
    }

    public List<PokemonSpec> pokemonChoices() {
        return pokemonFactory.available();
    }

    public List<Move> moveChoices() {
        return moveFactory.allMoves();
    }

    public PokemonSpec opponentFor(String playerChoice) {
        return pokemonFactory.randomOpponent(playerChoice);
    }

    public Pokemon createPlayer(String name, List<Move> chosenMoves) {
        return pokemonFactory.create(name, chosenMoves);
    }

    public Pokemon createOpponent(PokemonSpec spec) {
        return pokemonFactory.create(spec.name(), moveFactory.randomMoves(Pokemon.MAX_MOVES));
    }

    public MoveStrategy computerStrategy(Difficulty difficulty) {
        return difficulty.createStrategy(random);
    }
}
