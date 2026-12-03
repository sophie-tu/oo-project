package pokemonbattle.battle;

import org.junit.jupiter.api.Test;
import pokemonbattle.data.FixedRandomSource;
import pokemonbattle.data.ResourceCsvSource;
import pokemonbattle.move.Move;
import pokemonbattle.move.MoveFactory;
import pokemonbattle.pokemon.Pokemon;
import pokemonbattle.pokemon.PokemonFactory;
import pokemonbattle.type.TypeChart;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BattleTest {
    private final TypeChart types = new TypeChart(new ResourceCsvSource("/data/type_chart.csv"));
    private final MoveFactory moveFactory =
            new MoveFactory(new ResourceCsvSource("/data/moves.csv"), types, new FixedRandomSource(0));
    private final PokemonFactory pokemonFactory =
            new PokemonFactory(new ResourceCsvSource("/data/pokemon.csv"), types, new FixedRandomSource(0));


    private final Move surf = moveFactory.create("Surf");
    private final Pokemon blastoise = pokemonFactory.create("Blastoise", List.of(surf));
    private final Pokemon Lycanroc = pokemonFactory.create("Lycanroc", List.of(moveFactory.create("Rock Tomb")));

    // Dependency injection: the computer's strategy is passed in, here a fixed random source
    private final Battle battle = new Battle(blastoise, Lycanroc,
            new RandomMoveSelection(new FixedRandomSource(0)));

    // A fake listener that just writes down what happened
    private final List<String> events = new ArrayList<>();

    private BattleTest() {
        battle.addListener(new BattleListener() {
            public void onBattleStarted(Pokemon a, Pokemon b) { events.add("started"); }
            public void onTurnStarted(Pokemon a, Pokemon d) { events.add("turn:" + a.getName()); }
            public void onMoveUsed(Pokemon a, Move m, Pokemon d) { events.add("move:" + a.getName() + ":" + m.name()); }
            public void onDamageDealt(Pokemon d, int dmg) { events.add("damage:" + d.getName() + ":" + dmg); }
            public void onPokemonFainted(Pokemon p) { events.add("fainted:" + p.getName()); }
            public void onBattleEnded(Pokemon w) { events.add("ended:" + w.getName()); }
        });
    }

    @Test
    void theFasterPokemonGoesFirst() {
        battle.playTurn(surf);
        assertEquals("started", events.get(0));
        assertEquals("turn:Lycanroc", events.get(1));
    }

    @Test
    void listenersAreToldWhatHappened() {
        battle.playTurn(surf);
        assertTrue(events.contains("move:Lycanroc:Rock Tomb"));
        assertTrue(events.contains("damage:Blastoise:30"));
        assertTrue(events.contains("move:Blastoise:Surf"));
    }

    @Test
    void theBattleEndsWhenAPokemonFaints() {
        battle.playTurn(surf);
        assertTrue(Lycanroc.isFainted());
        assertTrue(battle.isOver());
        assertTrue(events.contains("fainted:Lycanroc"));
        assertTrue(events.contains("ended:Blastoise"));
    }

    @Test
    void noTurnsHappenAfterTheBattleEnds() {
        battle.playTurn(surf);
        int eventsBefore = events.size();
        int hpBefore = blastoise.getCurrentHp();

        battle.playTurn(surf);

        assertEquals(eventsBefore, events.size());
        assertEquals(hpBefore, blastoise.getCurrentHp());
    }
}