package pokemonbattle.battle.game;

import pokemonbattle.battle.BestMatchupSelection;
import pokemonbattle.battle.MoveStrategy;
import pokemonbattle.battle.RandomMoveSelection;
import pokemonbattle.data.RandomSource;

import java.util.Random;

public enum Difficulty {
    EASY {
        @Override
        public MoveStrategy createStrategy(RandomSource random) {
            return new RandomMoveSelection(random);
        }
    },
    HARD {
        @Override
        public MoveStrategy createStrategy(RandomSource random) {
            return new BestMatchupSelection();
        }
    };

    public abstract MoveStrategy createStrategy(RandomSource random);
}

