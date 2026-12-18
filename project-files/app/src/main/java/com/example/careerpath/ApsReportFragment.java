package com.example.careerpath;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.careerpath.R;

public class ApsReportFragment extends Fragment {

    private static final String ARG_APS_SCORE = "aps_score";

    private int apsScore;

    public static ApsReportFragment newInstance(Integer apsScore) {
        ApsReportFragment fragment = new ApsReportFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_APS_SCORE, apsScore);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            apsScore = getArguments().getInt(ARG_APS_SCORE, -1);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.aps_report, container, false);

        TextView apsTextView = view.findViewById(R.id.aps_result_text_view);
        TextView apsShortReport = view.findViewById(R.id.aps_report_short);

        if (apsScore == -1) {
            apsTextView.setText("--");
            apsShortReport.setText("Oops! Submit your marks to see your APS");
        } else {
            apsTextView.setText(String.valueOf(apsScore));

            if (apsScore >= 30) {
                apsShortReport.setText("You meet the general admission requirements");
            } else {
                apsShortReport.setText("You might need to improve your marks to qualify");
            }
        }

        return view;
    }
}

