package pokemonbattle.ui;

import pokemonbattle.battle.BattleListener;
import pokemonbattle.battle.MoveStrategy;
import pokemonbattle.battle.game.Difficulty;
import pokemonbattle.battle.game.GameSetup;
import pokemonbattle.move.Move;
import pokemonbattle.pokemon.Pokemon;
import pokemonbattle.pokemon.PokemonSpec;
import pokemonbattle.battle.Battle;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GameWindow {
    private final GameSetup setup;
    JFrame pokemonFrame = new JFrame();
    JLabel introText = new JLabel();
    ImageIcon introImage = new ImageIcon(getClass().getResource("/img/img_1.png"));
    Border border =BorderFactory.createLineBorder(Color.red,3);
    private final JList<PokemonSpec> pokemonList = new JList<>();
    List<Move> allMoves = new ArrayList<>();
    List<JCheckBox> moveBoxes = new ArrayList<>();
    JPanel movePanel = new JPanel(new GridLayout(0, 1));
    JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());
    JButton startButton = new JButton("Start battle");

    public GameWindow(GameSetup setup){
        this.setup = setup;

        pokemonFrame.setSize(900, 700);
        pokemonFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pokemonFrame.setTitle("Pokemon Battle");
        pokemonFrame.getContentPane().setBackground(new Color(0x12345));

        // Welcome section
        introText.setText("Welcome! Which pokemon do you wanna choose? Be careful!");
        Image scaledImage = introImage.getImage().getScaledInstance(
                500, 300, Image.SCALE_SMOOTH
        );
        introText.setIcon(new ImageIcon(scaledImage));
        introText.setHorizontalTextPosition(JLabel.CENTER);
        introText.setVerticalTextPosition(JLabel.TOP);
        introText.setHorizontalAlignment(JLabel.CENTER);
        introText.setForeground(new Color(255, 182, 193));
        introText.setIconTextGap(20);

        // one checkbox per move
        allMoves = setup.moveChoices();
        for (Move move : allMoves) {
            JCheckBox box = new JCheckBox(move.toString());
            moveBoxes.add(box);
            movePanel.add(box);
        }

        // one panel that holds everything, and it gets the border
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(border);
        content.setOpaque(false);
        content.add(introText, BorderLayout.NORTH);

        // Pokemon list
        pokemonList.setListData(setup.pokemonChoices().toArray(new PokemonSpec[0]));
        pokemonList.setSelectedIndex(0);

        // Pokemon list and moves side by side
        JPanel lists = new JPanel(new GridLayout(1, 2, 10, 0));
        lists.setOpaque(false);
        lists.add(new JScrollPane(pokemonList));
        lists.add(new JScrollPane(movePanel));
        content.add(lists, BorderLayout.CENTER);

        // bottom bar with the dropdown and the button
        JPanel bottom = new JPanel();
        bottom.add(difficultyBox);
        bottom.add(startButton);
        content.add(bottom, BorderLayout.SOUTH);

        // what happens when the button is clicked
        startButton.addActionListener(e -> startBattle());

        pokemonFrame.add(content);
        pokemonFrame.setLocationRelativeTo(null);
    }

    private void startBattle() {
        PokemonSpec mine = pokemonList.getSelectedValue();

        // collect the moves whose checkbox is ticked
        List<Move> chosenMoves = new ArrayList<>();
        for (int i = 0; i < moveBoxes.size(); i++) {
            if (moveBoxes.get(i).isSelected()) {
                chosenMoves.add(allMoves.get(i));
            }
        }

        // check the user picked exactly 4 moves
        if (chosenMoves.size() != 4) {
            JOptionPane.showMessageDialog(pokemonFrame,
                    "Please pick exactly 4 moves (you picked " + chosenMoves.size() + ")");
            return;
        }

        Difficulty difficulty = (Difficulty) difficultyBox.getSelectedItem();

        // ask GameSetup to make everything
        PokemonSpec opponentSpec = setup.opponentFor(mine.name());
        Pokemon player = setup.createPlayer(mine.name(), chosenMoves);
        Pokemon opponent = setup.createOpponent(opponentSpec);
        MoveStrategy strategy = setup.computerStrategy(difficulty);

        // temporary, just to check it works
        pokemonFrame.setVisible(false);
        showBattleWindow(player, opponent, strategy);
    }

    public void show() {
        SwingUtilities.invokeLater(() -> pokemonFrame.setVisible(true));
    }
    private void showBattleWindow(Pokemon player, Pokemon opponent, MoveStrategy strategy) {
        JFrame battleFrame = new JFrame("Pokemon Battle - Fight!");
        battleFrame.setSize(900, 700);
        battleFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        battleFrame.getContentPane().setBackground(new Color(0x12345));

        Battle battle = new Battle(player, opponent, strategy);
        JLabel playerLabel = new JLabel(hpText(player));
        JLabel opponentLabel = new JLabel(hpText(opponent));
        playerLabel.setForeground(Color.WHITE);
        opponentLabel.setForeground(Color.WHITE);

        // left side: the player's label and move buttons (clickable)
        JPanel left = new JPanel(new GridLayout(0, 1, 10, 10));
        left.setOpaque(false);
        left.add(playerLabel);
        List<JButton> buttons = new ArrayList<>();
        for (Move move : player.getMoves()) {
            JButton button = new JButton(move.toString());
            button.addActionListener(e -> battle.playTurn(move));
            buttons.add(button);
            left.add(button);
        }

        // right side: the computer's label and move buttons (same look, but greyed out)
        JPanel right = new JPanel(new GridLayout(0, 1, 10, 10));
        right.setOpaque(false);
        right.add(opponentLabel);
        for (Move move : opponent.getMoves()) {
            JButton button = new JButton(move.toString());
            button.setEnabled(false);
            right.add(button);
        }

        JTextArea log = new JTextArea(8, 40);
        log.setEditable(false);

        // Observer: Battle tells us what happened, we update the screen
        battle.addListener(new BattleListener() {
            public void onBattleStarted(Pokemon a, Pokemon b) {
                log.append("Battle start: " + a.getName() + " vs " + b.getName() + "\n");
            }
            public void onTurnStarted(Pokemon a, Pokemon d) { }
            public void onMoveUsed(Pokemon a, Move m, Pokemon d) {
                log.append(a.getName() + " used " + m.name() + "!\n");
            }
            public void onDamageDealt(Pokemon d, int dmg) {
                log.append(d.getName() + " took " + dmg + " damage.\n");
                playerLabel.setText(hpText(player));
                opponentLabel.setText(hpText(opponent));
            }
            public void onPokemonFainted(Pokemon p) {
                log.append(p.getName() + " fainted!\n");
            }
            public void onBattleEnded(Pokemon winner) {
                log.append(winner.getName() + " wins!\n");
                buttons.forEach(b -> b.setEnabled(false));
                JOptionPane.showMessageDialog(battleFrame, winner == player ? "You win!" : "You lose!");
            }
        });

        JPanel sides = new JPanel(new GridLayout(1, 2, 20, 0));
        sides.setOpaque(false);
        sides.add(left);
        sides.add(right);
        battleFrame.add(sides, BorderLayout.CENTER);
        battleFrame.add(new JScrollPane(log), BorderLayout.SOUTH);
        battleFrame.setLocationRelativeTo(null);
        battleFrame.setVisible(true);
    }

    private String hpText(Pokemon p) {
        return p.getName() + " (" + p.getCurrentHp() + "/" + p.getMaxHp() + ")";
    }


}