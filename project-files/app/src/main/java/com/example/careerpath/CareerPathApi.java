package com.example.careerpath;



import com.example.careerpath.models.APSReport;
import com.example.careerpath.models.UserProfile;

import java.util.List;

import java.util.Map;


import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;

import retrofit2.http.Body;

import retrofit2.http.DELETE;

import retrofit2.http.GET;

import retrofit2.http.Headers;

import retrofit2.http.POST;

import retrofit2.http.PUT;

import retrofit2.http.Path;

import retrofit2.http.Query;



public interface CareerPathApi {

    @POST("submit_marks.php")
    Call<ApiResponse> submitMarks(@Body SubmitMarksRequest request);

    @GET("aps/report/{username}")
    Call<APSReport> getAPSReport(@Path("username") String username);

    @GET("list_careers.php")
    Call<List<IdName>>listCareers();





    @POST("get_marks.php")

    Call<GetMarksResponse> getMarks(@Body UserOnlyRequest request);



    @Headers("Content-Type: application/json")
    @POST("create_university.php")
    Call<ApiResponse> createUniversity(@Body UniversityPayload payload);



    @POST("create_quiz.php")

    Call<ApiResponse> createQuiz(@Body CreateQuizRequest body);



    // Lists

    @GET("list_universities.php")

    Call<List<IdName>> listUniversities();



    @GET("list_courses.php")

    Call<List<Course>> listCourses();



    @GET("list_courses_for_university.php")

    Call<List<Course>> listCoursesForUniversity(@Query("uniId") int uniId);



    // Only items WITH requirements

    @GET("list_courses_with_requirements.php")
    Call<List<Course>> listCoursesWithRequirements(@Query("uniId") int uniId);



    @GET("list_universities_with_requirements.php")

    Call<List<IdName>> listUniversitiesWithRequirements();



    @POST("create_course.php")

    Call<ApiResponse> createCourse(@Body CreateCourseRequest body);



    @POST("create_profile.php")

    Call<ApiResponse> createProfile(@Body CreateProfileRequest body);



    @GET("get_questions.php")

    Call<QuestionResponse> getQuestions();



    // Deletes

    @POST("delete_university.php")

    Call<ApiResponse> deleteUniversity(@Body Map<String, Integer> body);

    @POST("get_courses_for_user.php")
    Call<ResponseBody> getCoursesForUser(@Body Map<String, String> body);

    @GET("list_unis_for_course_with_requirements.php")

    Call<UniCourseResponse> getUnisForCourse(
            @Query("courseId") int courseId,
            @Query("username") String username

    );
    @GET("get_chosen_career.php")
    Call<ChosenCareersResponse> getSelectedCourses(@Query("username") String username);

    @Headers("Content-Type: application/json")
    @POST("bookmark_course.php")
    Call<ApiResponse> bookmarkCourse(@Body Map<String, Object> body);

    @Headers("Content-Type: application/json")
    @POST("delete_bookmark_course.php")
    Call<ApiResponse> deleteBookmarkedCourse(@Body Map<String, Object> body);

    @POST("get_bookmarked_courses.php")
    Call<ResponseBody> getBookmarkedCourses(@Body Map<String, String> body);




    @POST("delete_university_from_course.php")

    Call<ApiResponse> deleteUniversityFromCourse(@Body Map<String, Integer> body);



    // Create requirements (existing)
    @POST("create_university_requirements.php")
    Call<ApiResponse> createUniversityRequirements(@Body List<UniRequirementPayload> payload);

    @POST("add_career_option.php")
    Call<ApiResponse> addCareerOption(@Body CareerOption careerOption);

    // Users
    @POST("create_profile.php")
    Call<ResponseBody> registerUser(@Body RequestBody user);

    @Headers("Content-Type: application/json")
    @POST("update_profile.php")
    Call<ResponseBody> updateProfile(@Body UpdateProfileRequest body);


    @DELETE("users/delete/{username}")
    Call<String> deleteProfile(@Path("username") String username);

    @POST("aps/calculate/{username}")
    Call<String> calculateAPS(@Path("username") String username);

    // -------- Update requirements flow --------
    @GET("get_university_requirements.php")
    Call<GetUniReqResponse> getUniversityRequirements(@Query("courseId") int courseId, @Query("uniId") int uniId);


    @Headers("Content-Type: application/json")
    @POST("update_university_requirements.php")
    Call<ApiResponse> updateUniversityRequirements(@Body com.example.careerpath.model.UpdateReqBody body);

    // Auth
    @POST("users/login")
    Call<ApiResponse> login(@Body Login request);

    // CareerPathApi.java (additions)

    @GET("get_chosen_careers.php")
    Call<ChosenCareersResponse> getChosenCareers(@Query("username") String username);

    /** Delete a course from the entire system (delete_course.php) */
    @POST("delete_course.php")
    Call<ApiResponse> deleteCourse(@Body Map<String, Integer> body);


    @POST("delete_course_from_university.php")
    Call<ApiResponse> deleteCourseFromUniversity(@Body Map<String, Integer> body);

    // Returns only universities that actually offer the given course

    @GET("list_universities_for_course.php")
    Call<List<IdName>> listUniversitiesForCourse(@Query("courseID") int courseId);


}