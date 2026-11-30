package com.bizauto360.companion;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {

    @POST("/api/v1/calls/log")
    Call<ApiResponse<Object>> logCallEvent(
        @Header("X-Device-Api-Key") String apiKey,
        @Body CallLogRequest request
    );
}
