package com.example.careerpath;



import android.os.Bundle;

import androidx.annotation.NonNull;

import androidx.annotation.Nullable;

import androidx.fragment.app.Fragment;

import androidx.navigation.NavController;

import androidx.navigation.fragment.NavHostFragment;

import androidx.navigation.ui.NavigationUI;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import com.google.android.material.bottomnavigation.BottomNavigationView;



public class BottomNavHostFragment extends Fragment {



    public BottomNavHostFragment() {}



    @Nullable

    @Override

    public View onCreateView(@NonNull LayoutInflater inflater,

                             @Nullable ViewGroup container,

                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_bottom_nav_host, container, false);



        BottomNavigationView bottomNav = view.findViewById(R.id.bottomNavigationView);



        // Get NavController from the NavHostFragment

        NavHostFragment navHostFragment = (NavHostFragment)

                getChildFragmentManager().findFragmentById(R.id.nav_host_fragment);



        if (navHostFragment != null) {

            NavController navController = navHostFragment.getNavController();

            NavigationUI.setupWithNavController(bottomNav, navController);

        }



        return view;

    }

}