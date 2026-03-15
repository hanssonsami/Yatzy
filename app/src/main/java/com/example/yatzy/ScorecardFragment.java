package com.example.yatzy;

// Imports för Fragment - behövs för att skapa fragment
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

// Fragment-relaterade imports från AndroidX
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

// Imports för data-hantering
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class ScorecardFragment extends Fragment {

    // Alla poängknappar [13 kategorier][2 spelare]
    private Button[][] scoreButtons = new Button[13][2];
    private TextView totalP1, totalP2;

    // Speldata från MainActivity
    private int[] diceValues;
    private int currentPlayer;
    private int[] player1Scores;
    private int[] player2Scores;
    private boolean[] player1Used;
    private boolean[] player2Used;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_scorecard, container, false);

        // Hitta alla knappar för Player 1
        scoreButtons[0][0] = view.findViewById(R.id.btn_ones_p1);
        scoreButtons[1][0] = view.findViewById(R.id.btn_twos_p1);
        scoreButtons[2][0] = view.findViewById(R.id.btn_threes_p1);
        scoreButtons[3][0] = view.findViewById(R.id.btn_fours_p1);
        scoreButtons[4][0] = view.findViewById(R.id.btn_fives_p1);
        scoreButtons[5][0] = view.findViewById(R.id.btn_sixes_p1);
        scoreButtons[6][0] = view.findViewById(R.id.btn_three_p1);
        scoreButtons[7][0] = view.findViewById(R.id.btn_four_p1);
        scoreButtons[8][0] = view.findViewById(R.id.btn_house_p1);
        scoreButtons[9][0] = view.findViewById(R.id.btn_small_p1);
        scoreButtons[10][0] = view.findViewById(R.id.btn_large_p1);
        scoreButtons[11][0] = view.findViewById(R.id.btn_yatzy_p1);
        scoreButtons[12][0] = view.findViewById(R.id.btn_chance_p1);

        // Hitta alla knappar för Player 2
        scoreButtons[0][1] = view.findViewById(R.id.btn_ones_p2);
        scoreButtons[1][1] = view.findViewById(R.id.btn_twos_p2);
        scoreButtons[2][1] = view.findViewById(R.id.btn_threes_p2);
        scoreButtons[3][1] = view.findViewById(R.id.btn_fours_p2);
        scoreButtons[4][1] = view.findViewById(R.id.btn_fives_p2);
        scoreButtons[5][1] = view.findViewById(R.id.btn_sixes_p2);
        scoreButtons[6][1] = view.findViewById(R.id.btn_three_p2);
        scoreButtons[7][1] = view.findViewById(R.id.btn_four_p2);
        scoreButtons[8][1] = view.findViewById(R.id.btn_house_p2);
        scoreButtons[9][1] = view.findViewById(R.id.btn_small_p2);
        scoreButtons[10][1] = view.findViewById(R.id.btn_large_p2);
        scoreButtons[11][1] = view.findViewById(R.id.btn_yatzy_p2);
        scoreButtons[12][1] = view.findViewById(R.id.btn_chance_p2);

        // Hitta total textviews
        totalP1 = view.findViewById(R.id.total_p1);
        totalP2 = view.findViewById(R.id.total_p2);

        // Lägg till click listeners
        for (int i = 0; i < 13; i++) {
            final int category = i;
            scoreButtons[i][0].setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).onScoreClick(category, 1);
                }
            });
            scoreButtons[i][1].setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).onScoreClick(category, 2);
                }
            });
        }

        return view;
    }

    // Uppdatera poäng från MainActivity
    public void updateScores(int[] dice, int player, int[] p1Scores, int[] p2Scores,
                             boolean[] p1Used, boolean[] p2Used) {
        this.diceValues = dice;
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
            // Player 1 knappar
            if (player1Used[i]) {
                scoreButtons[i][0].setText(String.valueOf(player1Scores[i]));
                scoreButtons[i][0].setEnabled(false);
            } else {
                int score = (currentPlayer == 1 && diceValues != null) ? calculateScore(i) : 0;
                scoreButtons[i][0].setText(diceValues != null && currentPlayer == 1 ? String.valueOf(score) : "-");
                scoreButtons[i][0].setEnabled(currentPlayer == 1 && diceValues != null);
            }

            // Player 2 knappar
            if (player2Used[i]) {
                scoreButtons[i][1].setText(String.valueOf(player2Scores[i]));
                scoreButtons[i][1].setEnabled(false);
            } else {
                int score = (currentPlayer == 2 && diceValues != null) ? calculateScore(i) : 0;
                scoreButtons[i][1].setText(diceValues != null && currentPlayer == 2 ? String.valueOf(score) : "-");
                scoreButtons[i][1].setEnabled(currentPlayer == 2 && diceValues != null);
            }
        }
    }

    private void updateTotals() {
        int total1 = 0, total2 = 0;
        for (int i = 0; i < 13; i++) {
            total1 += player1Scores[i];
            total2 += player2Scores[i];
        }
        totalP1.setText(String.valueOf(total1));
        totalP2.setText(String.valueOf(total2));
    }

    // Räkna poäng för en kategori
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