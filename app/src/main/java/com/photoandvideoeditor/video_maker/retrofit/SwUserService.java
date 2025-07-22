package com.photoandvideoeditor.video_maker.retrofit;

import com.google.gson.JsonObject;
import com.photoandvideoeditor.video_maker.model.ModelAdmanger;
import com.photoandvideoeditor.video_maker.model.ModelCategoryResponse;
import com.photoandvideoeditor.video_maker.model.ModelOptionsResponse;
import com.photoandvideoeditor.video_maker.model.ModelVideoResponce;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface SwUserService {

    //categoery wise data api call
    @POST("getdatacategorywise1.php")
    @Headers({"Accept: application/json", "Content-Type: application/json"})
    Call<ModelVideoResponce> getCatVideo(@Body JsonObject jsonObject);

    @POST("ooption.php")
    @Headers({"Accept: application/json", "Content-Type: application/json"})
    Call<ModelOptionsResponse> getCatVideoOoptions(@Body JsonObject jsonObject);

    //get categoery api call
    @POST("getallcategory.php")
    @Headers({"Accept: application/json", "Content-Type: application/json"})
    Call<ModelCategoryResponse> getAllCategory(@Body JsonObject jsonObject);

    //download file api
    @POST("download.php")
    Call<JsonObject> updateDownloads(@Body JsonObject jsonObject);

    //get categoery api call
    @POST("adssettings.php")
    @Headers({"Accept: application/json", "Content-Type: application/json"})
    Call<ModelAdmanger> getAdsid(@Body JsonObject jsonObject);
}
