package com.example.yatzy;

// Imports för Fragment
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

// Fragment imports från AndroidX
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class RulesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Ladda layout för regelfragmentet
        View view = inflater.inflate(R.layout.fragment_rules, container, false);

        // Hitta stäng-knappen
        Button closeButton = view.findViewById(R.id.close_rules_button);

        // När man klickar på stäng, gå tillbaka till scorecard
        closeButton.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).showScorecard();
            }
        });

        return view;
    }
}