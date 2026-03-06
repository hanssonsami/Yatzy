package com.example.yatzy;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class ScorecardFragment extends Fragment {

    private Button[][] scoreButtons = new Button[13][2]; // 13 categories, 2 players
    private TextView upperTotalP1, upperTotalP2;
    private TextView grandTotalP1, grandTotalP2;

    private int[] diceValues;
    private boolean hasRolled;
    private int currentPlayer;
    private int[] player1Scores;
    private int[] player2Scores;
    private boolean[] player1Used;
    private boolean[] player2Used;

    private String[] categoryNames = {
            "Ones", "Twos", "Threes", "Fours", "Fives", "Sixes",
            "3 of Kind", "4 of Kind", "Full House", "Sm Straight",
            "Lg Straight", "YATZY", "Chance"
    };

    private OnScoreSelectedListener listener;

    public interface OnScoreSelectedListener {
        void onScoreSelected(int category);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnScoreSelectedListener) {
            listener = (OnScoreSelectedListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_scorecard, container, false);

        // Initialize row views
        int[] rowIds = {
                R.id.row_ones, R.id.row_twos, R.id.row_threes, R.id.row_fours,
                R.id.row_fives, R.id.row_sixes, R.id.row_three_kind, R.id.row_four_kind,
                R.id.row_full_house, R.id.row_small_straight, R.id.row_large_straight,
                R.id.row_yatzy, R.id.row_chance
        };

        for (int i = 0; i < 13; i++) {
            View row = view.findViewById(rowIds[i]);
            TextView categoryName = row.findViewById(R.id.category_name);
            categoryName.setText(categoryNames[i]);

            scoreButtons[i][0] = row.findViewById(R.id.score_p1);
            scoreButtons[i][1] = row.findViewById(R.id.score_p2);

            final int category = i;
            scoreButtons[i][0].setOnClickListener(v -> onButtonClick(category, 1));
            scoreButtons[i][1].setOnClickListener(v -> onButtonClick(category, 2));
        }

        upperTotalP1 = view.findViewById(R.id.upper_total_p1);
        upperTotalP2 = view.findViewById(R.id.upper_total_p2);
        grandTotalP1 = view.findViewById(R.id.grand_total_p1);
        grandTotalP2 = view.findViewById(R.id.grand_total_p2);

        return view;
    }

    private void onButtonClick(int category, int player) {
        if (player == currentPlayer && listener != null) {
            listener.onScoreSelected(category);
        }
    }

    public void updateScores(int[] dice, boolean rolled, int player,
                             int[] p1Scores, int[] p2Scores,
                             boolean[] p1Used, boolean[] p2Used) {
        this.diceValues = dice;
        this.hasRolled = rolled;
        this.currentPlayer = player;
        this.player1Scores = p1Scores;
        this.player2Scores = p2Scores;
        this.player1Used = p1Used;
        this.player2Used = p2Used;

        updateButtons();
        updateTotals();
    }

    private void updateButtons() {
        for (int i = 0; i < 13; i++) {
            // Player 1 button
            if (player1Used[i]) {
                scoreButtons[i][0].setText(String.valueOf(player1Scores[i]));
                scoreButtons[i][0].setEnabled(false);
            } else {
                int potentialScore = (currentPlayer == 1 && hasRolled) ? calculateScore(i) : 0;
                scoreButtons[i][0].setText(hasRolled && currentPlayer == 1 ? String.valueOf(potentialScore) : "-");
                scoreButtons[i][0].setEnabled(currentPlayer == 1 && hasRolled);
            }

            // Player 2 button
            if (player2Used[i]) {
                scoreButtons[i][1].setText(String.valueOf(player2Scores[i]));
                scoreButtons[i][1].setEnabled(false);
            } else {
                int potentialScore = (currentPlayer == 2 && hasRolled) ? calculateScore(i) : 0;
                scoreButtons[i][1].setText(hasRolled && currentPlayer == 2 ? String.valueOf(potentialScore) : "-");
                scoreButtons[i][1].setEnabled(currentPlayer == 2 && hasRolled);
            }
        }
    }

    private void updateTotals() {
        int upperP1 = 0, upperP2 = 0;
        int grandP1 = 0, grandP2 = 0;

        for (int i = 0; i < 6; i++) {
            upperP1 += player1Scores[i];
            upperP2 += player2Scores[i];
        }

        for (int i = 0; i < 13; i++) {
            grandP1 += player1Scores[i];
            grandP2 += player2Scores[i];
        }

        upperTotalP1.setText(String.valueOf(upperP1));
        upperTotalP2.setText(String.valueOf(upperP2));
        grandTotalP1.setText(String.valueOf(grandP1));
        grandTotalP2.setText(String.valueOf(grandP2));
    }

    private int calculateScore(int category) {
        if (diceValues == null) return 0;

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
}