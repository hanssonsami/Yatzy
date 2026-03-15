package com.example.yatzy;

// Basic Android imports
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

// Imports för AlertDialog
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

// Imports för edge-to-edge display
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Fragment imports
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

// Data handling imports
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    // Tärningar och lås
    private ImageView[] dice;
    private Switch[] locks;
    private int[] diceValues;

    // UI element
    private TextView playerTurnText;
    private TextView rollsText;
    private Button rollButton;
    private Button rulesButton;

    // Spelstatus
    private int currentPlayer = 1;
    private int rollsRemaining = 3;
    private boolean hasRolled = false;

    // Poäng
    private int[] player1Scores = new int[13];
    private int[] player2Scores = new int[13];
    private boolean[] player1Used = new boolean[13];
    private boolean[] player2Used = new boolean[13];

    // Fragment
    private ScorecardFragment scorecardFragment;
    private RulesFragment rulesFragment;
    private boolean showingRules = false;

    private Random rand;

    // Tärningsbilder
    private int[] diceImages = {
            R.drawable.number1, R.drawable.number2, R.drawable.number3,
            R.drawable.number4, R.drawable.number5, R.drawable.number6
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rand = new Random();

        // Hitta tärningar
        dice = new ImageView[5];
        dice[0] = findViewById(R.id.die1);
        dice[1] = findViewById(R.id.die2);
        dice[2] = findViewById(R.id.die3);
        dice[3] = findViewById(R.id.die4);
        dice[4] = findViewById(R.id.die5);

        // Hitta lås
        locks = new Switch[5];
        locks[0] = findViewById(R.id.lock1);
        locks[1] = findViewById(R.id.lock2);
        locks[2] = findViewById(R.id.lock3);
        locks[3] = findViewById(R.id.lock4);
        locks[4] = findViewById(R.id.lock5);

        diceValues = new int[5];
        for (int i = 0; i < 5; i++) {
            diceValues[i] = 1;
        }

        // Hitta UI element
        playerTurnText = findViewById(R.id.player_turn_text);
        rollsText = findViewById(R.id.rolls_text);
        rollButton = findViewById(R.id.roll_button);
        rulesButton = findViewById(R.id.rules_button);

        // Sätt upp knappar
        rollButton.setOnClickListener(v -> onRollClick());
        rulesButton.setOnClickListener(v -> toggleRules());

        // Skapa fragment
        scorecardFragment = new ScorecardFragment();
        rulesFragment = new RulesFragment();

        // Visa scorecard fragment
        loadFragment(scorecardFragment);

        updateUI();
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    private void onRollClick() {
        if (rollsRemaining > 0) {
            // Rulla varje tärning som inte är låst
            for (int i = 0; i < 5; i++) {
                if (!locks[i].isChecked()) {
                    diceValues[i] = rand.nextInt(6) + 1;
                    dice[i].setImageResource(diceImages[diceValues[i] - 1]);
                }
            }
            rollsRemaining--;
            hasRolled = true;
            updateUI();
            updateScorecard();
        } else {
            Toast.makeText(this, "Inga kast kvar! Välj en kategori.", Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleRules() {
        if (showingRules) {
            loadFragment(scorecardFragment);
            rulesButton.setText("VISA REGLER");
            showingRules = false;
        } else {
            loadFragment(rulesFragment);
            rulesButton.setText("VISA POÄNG");
            showingRules = true;
        }
    }

    public void showScorecard() {
        loadFragment(scorecardFragment);
        rulesButton.setText("VISA REGLER");
        showingRules = false;
    }

    public void onScoreClick(int category, int player) {
        if (player != currentPlayer) {
            Toast.makeText(this, "Inte din tur!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!hasRolled) {
            Toast.makeText(this, "Du måste kasta först!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean[] usedCategories = (player == 1) ? player1Used : player2Used;

        if (usedCategories[category]) {
            Toast.makeText(this, "Redan använd!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Räkna och spara poäng
        int score = calculateScore(category);
        if (player == 1) {
            player1Scores[category] = score;
            player1Used[category] = true;
        } else {
            player2Scores[category] = score;
            player2Used[category] = true;
        }

        Toast.makeText(this, "Du fick " + score + " poäng!", Toast.LENGTH_SHORT).show();

        // Kolla om spelet är slut
        if (isGameOver()) {
            endGame();
        } else {
            nextTurn();
        }
    }

    private int calculateScore(int category) {
        switch (category) {
            case 0: return countNumber(1) * 1;
            case 1: return countNumber(2) * 2;
            case 2: return countNumber(3) * 3;
            case 3: return countNumber(4) * 4;
            case 4: return countNumber(5) * 5;
            case 5: return countNumber(6) * 6;
            case 6: return hasNOfAKind(3) ? sumAllDice() : 0;
            case 7: return hasNOfAKind(4) ? sumAllDice() : 0;
            case 8: return isFullHouse() ? 25 : 0;
            case 9: return isSmallStraight() ? 30 : 0;
            case 10: return isLargeStraight() ? 40 : 0;
            case 11: return hasNOfAKind(5) ? 50 : 0;
            case 12: return sumAllDice();
            default: return 0;
        }
    }

    private int countNumber(int number) {
        int count = 0;
        for (int value : diceValues) {
            if (value == number) count++;
        }
        return count;
    }

    private int sumAllDice() {
        int sum = 0;
        for (int value : diceValues) {
            sum += value;
        }
        return sum;
    }

    private boolean hasNOfAKind(int n) {
        Map<Integer, Integer> counts = new HashMap<>();
        for (int value : diceValues) {
            counts.put(value, counts.getOrDefault(value, 0) + 1);
            if (counts.get(value) >= n) return true;
        }
        return false;
    }

    private boolean isFullHouse() {
        Map<Integer, Integer> counts = new HashMap<>();
        for (int value : diceValues) {
            counts.put(value, counts.getOrDefault(value, 0) + 1);
        }
        return counts.size() == 2 && counts.containsValue(3) && counts.containsValue(2);
    }

    private boolean isSmallStraight() {
        String sorted = Arrays.toString(diceValues);
        return sorted.contains("1, 2, 3, 4") ||
                sorted.contains("2, 3, 4, 5") ||
                sorted.contains("3, 4, 5, 6");
    }

    private boolean isLargeStraight() {
        int[] sorted = Arrays.copyOf(diceValues, 5);
        Arrays.sort(sorted);
        return (sorted[0] == 1 && sorted[1] == 2 && sorted[2] == 3 &&
                sorted[3] == 4 && sorted[4] == 5) ||
                (sorted[0] == 2 && sorted[1] == 3 && sorted[2] == 4 &&
                        sorted[3] == 5 && sorted[4] == 6);
    }

    private void nextTurn() {
        currentPlayer = (currentPlayer == 1) ? 2 : 1;
        rollsRemaining = 3;
        hasRolled = false;

        for (Switch lock : locks) {
            lock.setChecked(false);
        }

        updateUI();
        updateScorecard();
    }

    private void updateUI() {
        playerTurnText.setText("Spelare " + currentPlayer + "s tur");
        rollsText.setText("Kast kvar: " + rollsRemaining);
        rollButton.setEnabled(rollsRemaining > 0);
    }

    private void updateScorecard() {
        if (scorecardFragment != null && !showingRules) {
            scorecardFragment.updateScores(hasRolled ? diceValues : null, currentPlayer,
                    player1Scores, player2Scores, player1Used, player2Used);
        }
    }

    private boolean isGameOver() {
        for (int i = 0; i < 13; i++) {
            if (!player1Used[i] || !player2Used[i]) {
                return false;
            }
        }
        return true;
    }

    private void endGame() {
        int total1 = 0, total2 = 0;
        for (int i = 0; i < 13; i++) {
            total1 += player1Scores[i];
            total2 += player2Scores[i];
        }

        String winner;
        if (total1 > total2) {
            winner = "Spelare 1 VINNER!";
        } else if (total2 > total1) {
            winner = "Spelare 2 VINNER!";
        } else {
            winner = "Det blev OAVGJORT!";
        }

        new AlertDialog.Builder(this)
                .setTitle("SPELET ÄR SLUT!")
                .setMessage(winner + "\n\nSpelare 1: " + total1 + " poäng\nSpelare 2: " + total2 + " poäng")
                .setPositiveButton("Nytt spel", (dialog, which) -> newGame())
                .setCancelable(false)
                .show();
    }

    private void newGame() {
        currentPlayer = 1;
        rollsRemaining = 3;
        hasRolled = false;

        player1Scores = new int[13];
        player2Scores = new int[13];
        player1Used = new boolean[13];
        player2Used = new boolean[13];

        for (int i = 0; i < 5; i++) {
            diceValues[i] = 1;
            dice[i].setImageResource(diceImages[0]);
            locks[i].setChecked(false);
        }

        if (showingRules) {
            showScorecard();
        }

        updateUI();
        updateScorecard();
    }
}