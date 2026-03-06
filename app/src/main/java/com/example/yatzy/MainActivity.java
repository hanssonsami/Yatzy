package com.example.yatzy;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class MainActivity extends AppCompatActivity implements ScorecardFragment.OnScoreSelectedListener {

    // 5 dice
    private ImageView[] dice;
    private Switch[] locks;
    private int[] diceValues;

    private TextView playerTurnText;
    private TextView rollsText;
    private int currentPlayer = 1; // 1 or 2
    private int rollsRemaining = 3;
    private boolean hasRolled = false;

    private Random rand;

    // Scoring
    private int[] player1Scores = new int[13];
    private int[] player2Scores = new int[13];
    private boolean[] player1Used = new boolean[13];
    private boolean[] player2Used = new boolean[13];

    // Dice drawable resources
    private int[] diceImages = {
            R.drawable.number1,
            R.drawable.number2,
            R.drawable.number3,
            R.drawable.number4,
            R.drawable.number5,
            R.drawable.number6
    };

    private ScorecardFragment scorecardFragment;
    private RulesFragment rulesFragment;
    private boolean showingRules = false;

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

        // Initialize the 5 dice ImageViews
        dice = new ImageView[5];
        dice[0] = findViewById(R.id.die1);
        dice[1] = findViewById(R.id.die2);
        dice[2] = findViewById(R.id.die3);
        dice[3] = findViewById(R.id.die4);
        dice[4] = findViewById(R.id.die5);

        // Initialize the 5 lock switches
        locks = new Switch[5];
        locks[0] = findViewById(R.id.lock1);
        locks[1] = findViewById(R.id.lock2);
        locks[2] = findViewById(R.id.lock3);
        locks[3] = findViewById(R.id.lock4);
        locks[4] = findViewById(R.id.lock5);

        // Initialize dice values array
        diceValues = new int[5];
        for (int i = 0; i < 5; i++) {
            diceValues[i] = 1;
        }

        // Initialize UI
        playerTurnText = findViewById(R.id.player_turn_text);
        rollsText = findViewById(R.id.rolls_text);

        // Load scorecard fragment
        scorecardFragment = new ScorecardFragment();
        rulesFragment = new RulesFragment();
        loadFragment(scorecardFragment);

        updateUI();
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    // Roll button click
    public void OnButtonClick(View view) {
        if (rollsRemaining > 0) {
            // Roll each die that isn't locked
            for (int i = 0; i < 5; i++) {
                if (!locks[i].isChecked()) {
                    diceValues[i] = rand.nextInt(6) + 1;
                    dice[i].setImageResource(diceImages[diceValues[i] - 1]);
                }
            }
            rollsRemaining--;
            hasRolled = true;
            updateUI();
            updateScorecardFragment();
        } else {
            Toast.makeText(this, "No rolls remaining! Select a category to score.", Toast.LENGTH_SHORT).show();
        }
    }

    // Rules button click
    public void OnRulesClick(View view) {
        if (showingRules) {
            loadFragment(scorecardFragment);
            showingRules = false;
        } else {
            loadFragment(rulesFragment);
            showingRules = true;
        }
    }

    private void updateUI() {
        playerTurnText.setText("Player " + currentPlayer + "'s Turn");
        rollsText.setText("Rolls: " + rollsRemaining);
    }

    private void updateScorecardFragment() {
        if (scorecardFragment != null && !showingRules) {
            scorecardFragment.updateScores(diceValues, hasRolled, currentPlayer,
                    player1Scores, player2Scores, player1Used, player2Used);
        }
    }

    @Override
    public void onScoreSelected(int category) {
        if (!hasRolled) {
            Toast.makeText(this, "You must roll first!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean[] usedCategories = (currentPlayer == 1) ? player1Used : player2Used;

        if (usedCategories[category]) {
            Toast.makeText(this, "Category already used!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Calculate and save score
        int score = calculateScore(category);
        if (currentPlayer == 1) {
            player1Scores[category] = score;
            player1Used[category] = true;
        } else {
            player2Scores[category] = score;
            player2Used[category] = true;
        }

        Toast.makeText(this, "Scored " + score + " points!", Toast.LENGTH_SHORT).show();

        // Check if game is over
        if (isGameOver()) {
            endGame();
        } else {
            nextTurn();
        }
    }

    private int calculateScore(int category) {
        int[] sorted = Arrays.copyOf(diceValues, 5);
        Arrays.sort(sorted);

        switch (category) {
            case 0: return countNumber(1) * 1; // Ones
            case 1: return countNumber(2) * 2; // Twos
            case 2: return countNumber(3) * 3; // Threes
            case 3: return countNumber(4) * 4; // Fours
            case 4: return countNumber(5) * 5; // Fives
            case 5: return countNumber(6) * 6; // Sixes
            case 6: return hasNOfAKind(3) ? sumAllDice() : 0; // Three of a Kind
            case 7: return hasNOfAKind(4) ? sumAllDice() : 0; // Four of a Kind
            case 8: return isFullHouse() ? 25 : 0; // Full House
            case 9: return isSmallStraight() ? 30 : 0; // Small Straight
            case 10: return isLargeStraight() ? 40 : 0; // Large Straight
            case 11: return hasNOfAKind(5) ? 50 : 0; // Yatzy
            case 12: return sumAllDice(); // Chance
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
        // Switch player
        currentPlayer = (currentPlayer == 1) ? 2 : 1;
        rollsRemaining = 3;
        hasRolled = false;

        // Reset locks
        for (Switch lock : locks) {
            lock.setChecked(false);
        }

        updateUI();
        updateScorecardFragment();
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
        int player1Total = 0;
        int player2Total = 0;

        for (int i = 0; i < 13; i++) {
            player1Total += player1Scores[i];
            player2Total += player2Scores[i];
        }

        String winner;
        if (player1Total > player2Total) {
            winner = "Player 1 WINS!";
        } else if (player2Total > player1Total) {
            winner = "Player 2 WINS!";
        } else {
            winner = "It's a TIE!";
        }

        new AlertDialog.Builder(this)
                .setTitle("GAME OVER!")
                .setMessage(winner + "\n\nPlayer 1: " + player1Total + " points\nPlayer 2: " + player2Total + " points")
                .setPositiveButton("New Game", (dialog, which) -> newGame())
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

        updateUI();
        updateScorecardFragment();
    }
}