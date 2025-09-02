package com.example.careerpath;

import android.content.Context;
import android.content.Context;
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
    public static void updateProfile(Context context, String username, JSONObject profileData, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "update_profile.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("username", username);

            // Add all profile data fields
            if(profileData.has("firstName")) jsonBody.put("firstName", profileData.getString("firstName"));
            if(profileData.has("lastName")) jsonBody.put("lastName", profileData.getString("lastName"));
            if(profileData.has("email")) jsonBody.put("email", profileData.getString("email"));
            if(profileData.has("phoneNo")) jsonBody.put("phoneNo", profileData.getString("phoneNo"));
            if(profileData.has("userDoB")) jsonBody.put("userDoB", profileData.getString("userDoB"));
            if(profileData.has("grade")) jsonBody.put("grade", profileData.getInt("grade"));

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

    // ✅ NEW: Delete user profile
    public static void deleteProfile(Context context, String username, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "delete_profile.php";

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

    // ✅ NEW: Get quiz questions
    public static void getQuizQuestions(Context context, int quizID, final ApiCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = BASE_URL + "get_quiz_questions.php";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("quizID", quizID);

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

    // ✅ NEW: Submit quiz answers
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

}
