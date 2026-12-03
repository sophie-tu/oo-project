package pokemonbattle.battle;

import pokemonbattle.move.Move;
import pokemonbattle.pokemon.Pokemon;

import java.util.ArrayList;
import java.util.List;

/** The Observer "subject": it keeps a list of listeners and tells them what happens. */
public class Battle {
    private final Pokemon player;
    private final Pokemon opponent;
    private final MoveStrategy opponentStrategy;
    private final List<BattleListener> listeners = new ArrayList<>();
    private boolean started = false;
    private boolean over = false;

    public Battle(Pokemon player, Pokemon opponent, MoveStrategy opponentStrategy) {
        this.player = player;
        this.opponent = opponent;
        this.opponentStrategy = opponentStrategy;
    }

    public void addListener(BattleListener listener) {
        listeners.add(listener);
    }

    public boolean isOver() {
        return over;
    }

    /** One round: the player picks a move, the computer picks its own, the faster Pokemon goes first. */
    public void playTurn(Move playerMove) {
        if (over) {
            return;
        }
        if (!started) {
            started = true;
            for (BattleListener listener : listeners) {
                listener.onBattleStarted(player, opponent);
            }
        }

        Move opponentMove = opponentStrategy.selectMove(opponent, player);

        // the faster Pokemon attacks first (a tie goes to the player)
        if (opponent.getSpeed() > player.getSpeed()) {
            attack(opponent, opponentMove, player);
            attack(player, playerMove, opponent);
        } else {
            attack(player, playerMove, opponent);
            attack(opponent, opponentMove, player);
        }
    }

    private void attack(Pokemon attacker, Move move, Pokemon defender) {
        // if someone already fainted this round, nobody else attacks
        if (over) {
            return;
        }

        for (BattleListener listener : listeners) {
            listener.onTurnStarted(attacker, defender);
            listener.onMoveUsed(attacker, move, defender);
        }

        int damage = defender.takeDamage(move.damageAgainst(defender.getType()));
        for (BattleListener listener : listeners) {
            listener.onDamageDealt(defender, damage);
        }

        if (defender.isFainted()) {
            over = true;
            for (BattleListener listener : listeners) {
                listener.onPokemonFainted(defender);
                listener.onBattleEnded(attacker);
            }
        }
    }
}
