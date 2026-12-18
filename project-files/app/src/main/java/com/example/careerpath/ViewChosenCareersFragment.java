// ViewChosenCareersFragment.java

package com.example.careerpath;



import android.content.Context;

import android.content.SharedPreferences;

import android.os.Bundle;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.LinearLayout;

import android.widget.TextView;

import android.widget.Toast;



import androidx.annotation.Nullable;

import androidx.fragment.app.Fragment;



import java.util.List;



import retrofit2.Call;

import retrofit2.Callback;

import retrofit2.Response;



public class ViewChosenCareersFragment extends Fragment {



    private String username;  // from the SAME prefs as LoginFragment ("UserPrefs"/"username")

    private LinearLayout careersList;

    private CareerPathApi api;



    @Override

    public void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        api = RetrofitClient.get().create(CareerPathApi.class);



        // Pull the username from the same SharedPreferences you use in LoginFragment

        username = LoginFragment.getCurrentUsername(requireContext());

        if (username == null || username.trim().isEmpty()) {

            SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);

            username = prefs.getString("username", "");

        }

    }



    @Override

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_view_chosen_careers, container, false);

        careersList = root.findViewById(R.id.careers_list);

        careersList.removeAllViews();



        if (username == null || username.trim().isEmpty()) {

            Toast.makeText(requireContext(), "Missing username. Please log in again.", Toast.LENGTH_SHORT).show();

            return root;

        }



        loadChosenCareersJoined(username);

        return root;

    }



    private void loadChosenCareersJoined(String username) {

        api.getChosenCareers(username).enqueue(new Callback<ChosenCareersResponse>() {

            @Override
            public void onResponse(Call<ChosenCareersResponse> call, Response<ChosenCareersResponse> resp) {

                if (!isAdded()) return;



                if (!resp.isSuccessful() || resp.body() == null) {

                    Toast.makeText(requireContext(), "Failed to load careers.", Toast.LENGTH_SHORT).show();

                    return;

                }



                ChosenCareersResponse body = resp.body();

                if (!"success".equalsIgnoreCase(body.status)) {

                    // Backend reported an error

                    String msg = (body.message != null && !body.message.isEmpty())

                            ? body.message

                            : "Server returned error.";

                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();

                    return;

                }



                List<ChosenCareer> items = body.careers;

                if (items == null || items.isEmpty()) {

                    Toast.makeText(requireContext(), "No careers chosen yet.", Toast.LENGTH_SHORT).show();

                } else {
                    inflateCareerCards(items);
                }
            }


            @Override
            public void onFailure(Call<ChosenCareersResponse> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }



    private void inflateCareerCards(List<ChosenCareer> careers) {

        LayoutInflater inflater = LayoutInflater.from(requireContext());

        careersList.removeAllViews();



        for (ChosenCareer c : careers) {

            // Use your actual card layout name (you showed a custom one)

            View card = inflater.inflate(R.layout.chosen_career_card, careersList, false);



            TextView tvName = card.findViewById(R.id.name_of_career);

            TextView tvDesc = card.findViewById(R.id.description_of_career);



            tvName.setText(c.name != null ? c.name : "Unknown career");

            tvDesc.setText(c.description != null ? c.description : "No description available.");



            careersList.addView(card);

        }

    }



    private int dp(int value) {

        float density = getResources().getDisplayMetrics().density;

        return Math.round(value * density);

    }

} 