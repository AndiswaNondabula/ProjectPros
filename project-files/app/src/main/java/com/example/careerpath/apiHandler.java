package com.example.careerpath;

import android.content.Context;
import android.content.Context;
import android.util.Log;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class apiHandler {

    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    private static final String BASE_URL = "http://10.0.2.2/careerpath_api/";

    public static void registerUser(
            Context context,
            String username,
            String password,
            String firstName,
            String lastName,
            String email,
            String phoneNo,
            String userDoB,
            int grade,
            final ApiCallback callback
    ) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "create_profile.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("password", password);
            jsonBody.put("firstName", firstName);
            jsonBody.put("lastName", lastName);
            jsonBody.put("email", email);
            jsonBody.put("phoneNo", phoneNo);
            jsonBody.put("userDoB", userDoB);
            jsonBody.put("grade", grade);

            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            try {
                                if (response.getString("status").equals("success")) {
                                    callback.onSuccess(response.getString("message"));
                                } else {
                                    callback.onError(response.getString("message"));
                                }
                            } catch (JSONException e) {
                                callback.onError("Response parsing error");
                            }
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            callback.onError(error.getMessage());
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(jsonObjectRequest);

        } catch (JSONException e) {
            callback.onError("Request creation error");
        }
    }

    public static void submitMarks(Context context, String username, JSONArray marksArray, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "submit_marks.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("marks", marksArray);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String errorMessage = "Network error";
                            if (error.networkResponse != null && error.networkResponse.data != null) {
                                try {
                                    String errorData = new String(error.networkResponse.data);
                                    JSONObject errorJson = new JSONObject(errorData);
                                    errorMessage = errorJson.getString("message");
                                } catch (Exception e) {
                                    errorMessage = error.getMessage();
                                }
                            }
                            callback.onError(errorMessage);
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    public static void getAPSReport(Context context, String username, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "get_aps_report.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String errorMessage = "Network error";
                            if (error.networkResponse != null && error.networkResponse.data != null) {
                                try {
                                    String errorData = new String(error.networkResponse.data);
                                    JSONObject errorJson = new JSONObject(errorData);
                                    errorMessage = errorJson.getString("message");
                                } catch (Exception e) {
                                    errorMessage = error.getMessage();
                                }
                            }
                            callback.onError(errorMessage);
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    // ✅ NEW: Login user
    public static void loginUser(Context context, String username, String password, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "login.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("password", password);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String errorMessage = "Network error";
                            if (error.networkResponse != null && error.networkResponse.data != null) {
                                try {
                                    String errorData = new String(error.networkResponse.data);
                                    JSONObject errorJson = new JSONObject(errorData);
                                    errorMessage = errorJson.getString("message");
                                } catch (Exception e) {
                                    errorMessage = error.getMessage();
                                }
                            }
                            callback.onError(errorMessage);
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    // ✅ NEW: Get user profile
    public static void getProfile(Context context, String username, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "get_profile.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String errorMessage = "Network error";
                            if (error.networkResponse != null && error.networkResponse.data != null) {
                                try {
                                    String errorData = new String(error.networkResponse.data);
                                    JSONObject errorJson = new JSONObject(errorData);
                                    errorMessage = errorJson.getString("message");
                                } catch (Exception e) {
                                    errorMessage = error.getMessage();
                                }
                            }
                            callback.onError(errorMessage);
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    // ✅ NEW: Update user profile
    // apiHandler.java (add/replace these)

    public static void updateProfile(Context ctx, String username, JSONObject payload, final ApiCallback cb) {

        // Ensure username is present for PHP

        try { if (!payload.has("username")) payload.put("username", username); } catch (JSONException ignored) {}



        RequestQueue q = Volley.newRequestQueue(ctx.getApplicationContext());

        String url = BASE_URL + "update_profile.php";



        JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, url, payload,

                resp -> cb.onSuccess(resp.toString()),

                err  -> cb.onError(parseVolleyError(err))) {

            @Override public Map<String, String> getHeaders() {

                Map<String,String> h=new HashMap<>();

                h.put("Content-Type","application/json");

                return h;

            }

        };

        q.add(req);

    }



    public static void deleteProfile(Context ctx, String username, final ApiCallback cb) {

        // If your backend uses users/delete/{username}, keep it; otherwise provide delete_profile.php

        RequestQueue q = Volley.newRequestQueue(ctx.getApplicationContext());

        String url = BASE_URL + "delete_profile.php"; // or your existing endpoint



        JSONObject body = new JSONObject();

        try { body.put("username", username); } catch (JSONException ignored) {}



        JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, url, body,

                resp -> cb.onSuccess(resp.toString()),

                err  -> cb.onError(parseVolleyError(err))) {

            @Override public Map<String, String> getHeaders() {

                Map<String,String> h=new HashMap<>();

                h.put("Content-Type","application/json");

                return h;

            }

        };

        q.add(req);

    }

    public static void getQuizQuestions(Context context, int quizID, ApiCallback callback) {

        String url = "http://10.0.2.2/careerpath_api/get_questions.php"; // Emulator localhost



        // Create JSON payload

        JSONObject jsonBody = new JSONObject();

        try {

            jsonBody.put("quizID", quizID);

        } catch (JSONException e) {

            callback.onError("Failed to build request JSON");

            return;

        }



        // Send POST request

        JsonObjectRequest request = new JsonObjectRequest(

                Request.Method.POST,

                url,

                jsonBody,

                response -> callback.onSuccess(response.toString()),

                error -> {

                    String errorMsg = (error.getMessage() != null) ? error.getMessage() : "Unknown network error";

                    callback.onError("Request error: " + errorMsg);

                }

        );



        // Optional retry policy

        request.setRetryPolicy(new DefaultRetryPolicy(

                5000,

                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,

                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT

        ));



        Volley.newRequestQueue(context).add(request);

    }


    public static void submitQuiz(Context context, String username, int quizID, JSONArray answers, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "submit_quiz.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("quizID", quizID);
            jsonBody.put("answers", answers);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override

                        public void onErrorResponse(VolleyError error) {

                            String errorMessage = "Network error";

                            if (error.networkResponse != null && error.networkResponse.data != null) {

                                try {

                                    String errorData = new String(error.networkResponse.data);

                                    Log.e("Volley", "Error body: " + errorData);  // Add this

                                    JSONObject errorJson = new JSONObject(errorData);

                                    errorMessage = errorJson.getString("message");

                                } catch (Exception e) {

                                    errorMessage = "Non-JSON error: " + error.getMessage(); // Capture HTML/403/etc

                                }

                            }

                            callback.onError(errorMessage);

                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    // ✅ NEW: Delete quiz attempt
    public static void deleteQuizAttempt(Context context, int reportID, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "delete_quiz_attempt.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("reportID", reportID);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            callback.onError(error.getMessage());
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    // ✅ NEW: Get quiz attempts
    public static void getQuizAttempts(Context context, String username, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "get_quiz_attempts.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            callback.onError(error.getMessage());
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    public static void getCareerOptions(Context context, String username, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "get_career_options.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            callback.onError(error.getMessage());
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    // Save career choices
    public static void saveCareerChoices(Context context, String username, JSONArray selectedCareers, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "save_career_choices.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("selectedCareers", selectedCareers);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            callback.onError(error.getMessage());
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    // Remove single career choice
    public static void removeCareerChoice(Context context, String username, int careerID, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "remove_career_choice.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("careerID", careerID);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            callback.onError(error.getMessage());
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    // ✅ NEW: Get quiz report
    public static void getQuizReport(Context context, String username, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "get_quiz_report.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            callback.onSuccess(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            String errorMessage = "Network error";
                            if (error.networkResponse != null && error.networkResponse.data != null) {
                                try {
                                    String errorData = new String(error.networkResponse.data);
                                    JSONObject errorJson = new JSONObject(errorData);
                                    errorMessage = errorJson.getString("message");
                                } catch (Exception e) {
                                    errorMessage = error.getMessage();
                                }
                            }
                            callback.onError(errorMessage);
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    // In apiHandler.java

    public static void getRecommendedCourses(

            Context context,

            String username,

            final ApiCallback callback

    ) {

        String url = BASE_URL + "get_recommended_courses.php";



        try {

            JSONObject jsonBody = new JSONObject();

            jsonBody.put("username", username);



            JsonObjectRequest request = new JsonObjectRequest(

                    Request.Method.POST, url, jsonBody,

                    response -> callback.onSuccess(response.toString()),

                    error -> {

                        String msg = (error.getMessage() != null) ? error.getMessage() : "Network error";

                        callback.onError(msg);

                    }

            ) {

                @Override

                public Map<String, String> getHeaders() {

                    Map<String, String> headers = new HashMap<>();

                    headers.put("Content-Type", "application/json");

                    return headers;

                }

            };



            Volley.newRequestQueue(context).add(request);



        } catch (Exception e) {

            callback.onError("Request build error: " + e.getMessage());

        }

    }

    public static void fetchCourses(Context context, String username, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "fetch_course.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    response -> callback.onSuccess(response.toString()),
                    error -> {
                        String errorMessage = "Network error";
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            try {
                                String errorData = new String(error.networkResponse.data);
                                JSONObject errorJson = new JSONObject(errorData);
                                errorMessage = errorJson.getString("message");
                            } catch (Exception e) {
                                errorMessage = error.getMessage();
                            }
                        }
                        callback.onError(errorMessage);
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);
        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    public static void bookmarkCourse(Context context, String username, int courseID, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context.getApplicationContext());
        String url = BASE_URL + "bookmark_course.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("courseID", courseID);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    response -> {
                        try {
                            callback.onSuccess(response.toString());
                        } catch (Exception e) {
                            callback.onError("Parsing error: " + e.getMessage());
                        }
                    },
                    error -> {
                        String errorMessage = "Network error";
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            try {
                                String errorData = new String(error.networkResponse.data);
                                JSONObject errorJson = new JSONObject(errorData);
                                errorMessage = errorJson.optString("message", errorMessage);
                            } catch (Exception e) {
                                errorMessage = e.getMessage();
                            }
                        }
                        callback.onError(errorMessage);
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);
        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    public static void deleteBookmarkedCourse(Context context, String username, int courseID, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        // FIX: Corrected filename to match your PHP script
        String url = BASE_URL + "delete_course_bookmark.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);
            jsonBody.put("courseID", courseID);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST, url, jsonBody,
                    response -> callback.onSuccess(response.toString()),
                    error -> {
                        String errorMessage = "Network error";
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            try {
                                String errorData = new String(error.networkResponse.data);
                                JSONObject errorJson = new JSONObject(errorData);
                                errorMessage = errorJson.getString("message");
                            } catch (Exception e) {
                                errorMessage = error.getMessage();
                            }
                        }
                        callback.onError(errorMessage);
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);
        } catch (JSONException e) {
            callback.onError("Request creation error: " + e.getMessage());
        }
    }

    public static void requestPasswordReset(Context context, String usernameOrEmail, final ApiCallback cb) {
        RequestQueue q = Volley.newRequestQueue(context.getApplicationContext());
        String url = BASE_URL + "forgot_password_request.php";

        try {

            JSONObject body = new JSONObject();
            body.put("username", usernameOrEmail);  // or "email" if you prefer

            JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, url, body, resp -> cb.onSuccess(resp.toString()), err  -> cb.onError(parseVolleyError(err))) {

                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> h = new HashMap<>();
                    h.put("Content-Type", "application/json");
                    return h;

                }

            };

            q.add(req);

        } catch (JSONException e) {
            cb.onError("Request error: " + e.getMessage());
        }

    }



    public static void confirmPasswordReset(Context context, String username, String code, String newPassword, final ApiCallback cb) {
        RequestQueue q = Volley.newRequestQueue(context.getApplicationContext());
        String url = BASE_URL + "forgot_password_confirm.php";

        try {
            JSONObject body = new JSONObject();
            body.put("username", username);
            body.put("token", code);
            body.put("newPassword", newPassword);

            JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, url, body, resp -> cb.onSuccess(resp.toString()), err  -> cb.onError(parseVolleyError(err))) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> h = new HashMap<>();
                    h.put("Content-Type", "application/json");
                    return h;
                }
            };

            q.add(req);

        } catch (JSONException e) {
            cb.onError("Request error: " + e.getMessage());
        }
    }



    private static String parseVolleyError(VolleyError error) {
        String msg = "Network error";
        if (error.networkResponse != null && error.networkResponse.data != null) {

            try {
                JSONObject j = new JSONObject(new String(error.networkResponse.data));
                msg = j.optString("message", msg);

            } catch (Exception ignored) {}

        }
        return msg;
    }

}
