package com.example.careerpath;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface CareerPathApi {
    @POST("submit_marks.php")
    Call<ApiResponse> submitMarks(@Body SubmitMarksRequest request);

    @POST("get_marks.php")
    Call<GetMarksResponse> getMarks(@Body UserOnlyRequest request);

    @GET("get_marks.php")
    Call<GetMarksResponse> getMarks(@Query("username") String username);

    @Headers("Content-Type: application/json")
    @POST("create_university.php")
    Call<ApiResponse> createUniversity(@Body UniversityPayload payload);

    @POST("create_quiz.php")
    Call<ApiResponse> createQuiz(@Body CreateQuizRequest body);

    // Load lists

    @GET("list_universities.php")
    Call<List<IdName>> listUniversities();

    @GET("list_courses.php")
    Call<List<IdName>> listCourses();

    @POST("create_course.php")
    Call<ApiResponse> createCourse(@Body CreateCourseRequest body);

    // Delete entire university
    @POST("delete_university.php")
    Call<ApiResponse> deleteUniversity(@Body Map<String, Integer> body);

    @POST("delete_university_from_course.php")
    Call<ApiResponse> deleteUniversityFromCourse(@Body Map<String, Integer> body);

    @POST("create_university_requirements.php")
    Call<ApiResponse> createUniversityRequirements(@Body List<UniRequirementPayload> payload);

    @POST("add_career_option.php")
    Call<ApiResponse> addCareerOption(@Body CareerOption careerOption);

    @POST("users/register")
    Call<String> registerUser(@Body UserProfile user);

    @POST("users/login")
    Call<ApiResponse> loginUser(@Body  Login login);

    @PUT("users/update/{username}")
    Call<String> updateProfile(@Path("username") String username, @Body UserProfile user);

    @DELETE("users/delete/{username}")
    Call<String> deleteProfile(@Path("username") String username);

    @POST("aps/calculate/{username}")
    Call<String> calculateAPS(@Path("username") String username);



    @POST("marks/submit")
    Call<String> submitMarks(@Body com.example.careerpath.SubmitMarksFragment submission);

    @POST("users/login") // Must match your API endpoint
    Call<ApiResponse> login(@Body Login request);


}
