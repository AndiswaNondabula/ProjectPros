package com.example.careerpath;



import android.content.Context;

import android.content.SharedPreferences;

import android.os.Bundle;

import android.widget.Toast;


import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;

import androidx.appcompat.app.AppCompatActivity;

import androidx.fragment.app.Fragment;

import androidx.fragment.app.FragmentManager;



public class MainActivity extends AppCompatActivity {

    private static final String PREFS = "UserPrefs";
    private static final String KEY_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_TYPE = "userType"; // "admin" or "student"



    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Decide initial screen once (first creation only)
        if (savedInstanceState == null) {
            if (isLoggedIn()) {
                goHome(/*addToBackstack=*/false);
            } else {
                showFragment(new LoginFragment(), false);
            }
        }



        // NOTE: BottomNavigationView was removed, so no nav setup here.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true){
            @Override
            public void handleOnBackPressed() {
                handleBack();
            }
        });
    }



    // ---------- Session helpers ----------
    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private boolean isLoggedIn() {
        return prefs().getBoolean(KEY_LOGGED_IN, false);
    }

    private String userType() {
        return prefs().getString(KEY_USER_TYPE, "");
    }



    private boolean isAdmin() {

        return "admin".equalsIgnoreCase(userType());

    }



    private boolean isStudent() {

        return "student".equalsIgnoreCase(userType()) || "user".equalsIgnoreCase(userType());

    }



    // ---------- Navigation helpers ----------



    /** Show fragment in the single container using FragmentManager. */

    public void showFragment(Fragment fragment, boolean addToBackstack) {

        FragmentManager fm = getSupportFragmentManager();
        var tx = fm.beginTransaction().setReorderingAllowed(true).replace(R.id.nav_host_fragment, fragment);

        if (addToBackstack) {
            tx.addToBackStack(fragment.getClass().getSimpleName());
        }

        tx.commit();
    }



    /** Back button behavior:

     * Pops back stack if possible; otherwise:

     *  - if logged in, return to role home

     *  - if not logged in, finish the activity

     */

    private void handleBack() {

        FragmentManager fm = getSupportFragmentManager();

        if (fm.getBackStackEntryCount() > 0) {

            fm.popBackStack();

        } else if (isLoggedIn()) {

            goHome(false);

        } else {

            finish();

        }

    }




    /** Takes the user to the appropriate home (admin/student) and clears the back stack. */

    public void goHome(boolean addToBackstack) {

        // Clear entire back stack so Home becomes the root
        getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

        Fragment dest = isAdmin() ? new AdminHomePage() : new HomePageFragment();
        showFragment(dest, addToBackstack /* usually false for home */);

    }



    // Overload for convenience
    public void goHome() { goHome(false); }



    /** Public helper for your new profile ImageButton inside HomePageFragment. */
    public void openProfile() {

        if (isStudent()) {

            showFragment(new ProfileFragment(), true);

        } else if (isLoggedIn()) {

            Toast.makeText(this, "Profile is for students only", Toast.LENGTH_SHORT).show();

        } else {

            // If not logged in, send them to login
            showFragment(new LoginFragment(), true);

        }

    }

}