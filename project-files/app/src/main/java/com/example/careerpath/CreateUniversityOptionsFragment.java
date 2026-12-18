package com.example.careerpath;


import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import static com.google.android.material.internal.ViewUtils.hideKeyboard;

import android.app.AutomaticZenRule;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.nfc.Tag;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class CreateUniversityOptionsFragment extends Fragment {
    private EditText et_name, etSuburb, etCity, etProvince, etPostal_Code, etWebsite;
    private Spinner spUniType;
    private static final String TAG="CreateUniOptions";
    private ScrollView scrollView;
    private AppCompatButton btnSave;

    public CreateUniversityOptionsFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_create_university_options, container, false);

        et_name = v.findViewById(R.id.editText_Name);
        spUniType = v.findViewById(R.id.spinner_uni_type);
        etSuburb = v.findViewById(R.id.editText_UniSuburb);
        etCity = v.findViewById(R.id.editText_UniCity);
        etWebsite = v.findViewById(R.id.editText_Website);
        etPostal_Code= v.findViewById(R.id.editText_Postal_Code);
        etProvince=v.findViewById(R.id.editText_Province);
        spUniType = v.findViewById(R.id.spinner_uni_type);
        setUpUniTypeSpinner();

        btnSave = v.findViewById(R.id.btn_save_uni);
        if(btnSave!=null) btnSave.setOnClickListener(view-> onSave());
        scrollView = v.findViewById(R.id.scroll_view_uni);


        // Inflate the layout for this fragment
        return v;
    }

    private void setUpUniTypeSpinner(){
        List<String> type = new ArrayList<>();
        type.add("Select Type");
        type.add("Public University");
        type.add("Private University");
        type.add("University of Technology");
        type.add("TVET College");
        type.add("Private College");
        type.add("Distance Learning Institution");
        type.add("Community Education and Training College");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, type);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spUniType.setAdapter(adapter);

    }

    private void onSave(){
        String name = safe(et_name);
        String suburb = safe(etSuburb);
        String city = safe(etCity);
        String province = safe(etProvince);
        String postal_code = etPostal_Code.getText().toString().trim();
        String uniType = (spUniType.getSelectedItem()!= null)? spUniType.getSelectedItem().toString() : "";
        String website = safe(etWebsite);
        int postalCode=0;
        try {
            postalCode = Integer.parseInt(postal_code);
        } catch (NumberFormatException e) {
            etPostal_Code.setError("Postal code must be a number");
            return;
        }





        if(spUniType.getSelectedItemPosition()==0){
            Toast.makeText(getContext(), "Please select a university type", Toast.LENGTH_SHORT).show();
            spUniType.requestFocus();
            return;
        }
        if(TextUtils.isEmpty(suburb)){etSuburb.setError("Required"); etSuburb.requestFocus(); return;}
        if(TextUtils.isEmpty(city)){etCity.setError("Required"); etCity.requestFocus(); return;}
        if(TextUtils.isEmpty(province)){etProvince.setError("Required"); etProvince.requestFocus(); return;}
        if(TextUtils.isEmpty(postal_code)){etPostal_Code.setError("Required"); etPostal_Code.requestFocus(); return;}

        UniversityPayload payload = new UniversityPayload(name, uniType,suburb, city, province, postalCode, website);
        Log.d(TAG,"Submitting payload: " + payload);
        saveToServer(payload);
    }

    private void clearForm(){
        et_name.setText("");
        etSuburb.setText("");
        etCity.setText("");
        etProvince.setText("");
        etPostal_Code.setText("");
        etWebsite.setText("");

        if(spUniType!=null && spUniType.getAdapter()!=null){
            spUniType.setSelection(0);
        }
        if(scrollView!=null){
            scrollView.post(()-> scrollView.smoothScrollTo(0,0));
        }

        hideKeyboard();
        et_name.requestFocus();

    }

    private void hideKeyboard(){
        try{
            View v = requireActivity().getCurrentFocus();
            if(v!=null){
                InputMethodManager imm = (InputMethodManager) requireActivity().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            }
        }catch(Exception ignored){}
    }

    private String safe(EditText et){
        return et.getText() == null?"" : et.getText().toString().trim();
    }

    private void saveToServer(UniversityPayload payload) {

        CareerPathApi api = RetrofitClient.get().create(CareerPathApi.class);
        // Disable save button safely
        if (btnSave != null) btnSave.setEnabled(false);
        api.createUniversity(payload).enqueue(new retrofit2.Callback<ApiResponse>() {
            @Override
            public void onResponse(retrofit2.Call<ApiResponse> call,retrofit2.Response<ApiResponse> response) {
                // Re-enable safely
                if (btnSave != null) btnSave.setEnabled(true);
                if (!isAdded()) return; // Fragment no longer attached
                if (response.isSuccessful() && response.body() != null && response.body().ok) {
                    Toast.makeText(getContext(), "University saved!", Toast.LENGTH_SHORT).show();
                    clearForm();
                    showUniOptCreatedPopup();
                } else {
                    // Try to get server error details if provided
                    String msg = parseServerError(response);
                    Toast.makeText(getContext(), "Save failed: " + msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<ApiResponse> call, Throwable t) {
                if (btnSave != null) btnSave.setEnabled(true);
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }

        });
    }



// Helper to show useful error messages from PHP

    private String parseServerError(retrofit2.Response<ApiResponse> response) {

        try {
            if (response.errorBody() != null) {
                String raw = response.errorBody().string();
                // If your PHP returns {"ok":false,"message":"...","details":"..."}
                return raw;
            }

            if (response.body() != null && response.body().message != null) {
                return response.body().message;
            }
        } catch (Exception ignored) { }
        return "Server error (" + response.code() + ")";

    }

    private void showUniOptCreatedPopup() {

        if (!isAdded()) return;



        android.app.Dialog dialog = new android.app.Dialog(requireContext());
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.uni_opt_created);  // your XML

        dialog.setCancelable(true);



        // Make background transparent so your rounded card shows nicely

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawable(

                    new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)

            );

            dialog.getWindow().setLayout(

                    ViewGroup.LayoutParams.MATCH_PARENT,

                    ViewGroup.LayoutParams.WRAP_CONTENT

            );

        }



        // Wire up exit button to dismiss

        ImageButton btnExit = dialog.findViewById(R.id.btn_exit);

        if (btnExit != null) {

            btnExit.setOnClickListener(v -> dialog.dismiss());

        }



        dialog.show();

    }
}