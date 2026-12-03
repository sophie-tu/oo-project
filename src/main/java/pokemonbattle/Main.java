package pokemonbattle;

import pokemonbattle.battle.game.GameSetup;
import pokemonbattle.data.JavaRandomSource;
import pokemonbattle.data.RandomSource;
import pokemonbattle.data.ResourceCsvSource;
import pokemonbattle.move.MoveFactory;
import pokemonbattle.pokemon.PokemonFactory;
import pokemonbattle.type.TypeChart;
import pokemonbattle.ui.GameWindow;

public class Main {
    public static void main(String[] args) {
        // nothing calls new on its own dependencies, they are all created here and passed in
        RandomSource random = new JavaRandomSource();
        TypeChart types = new TypeChart(new ResourceCsvSource("/data/type_chart.csv"));
        MoveFactory moves = new MoveFactory(new ResourceCsvSource("/data/moves.csv"), types, random);
        PokemonFactory pokemon = new PokemonFactory(new ResourceCsvSource("/data/pokemon.csv"), types, random);

        GameSetup setup = new GameSetup(pokemon, moves, random);
        new GameWindow(setup).show();
    }
}
