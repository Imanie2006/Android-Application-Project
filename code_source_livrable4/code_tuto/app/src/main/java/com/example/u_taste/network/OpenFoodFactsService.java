package com.example.u_taste.network;

import com.example.u_taste.network.model.OffProductResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

/** Retrofit service interface for OpenFoodFacts API */
public interface OpenFoodFactsService {
    @GET("api/v2/product/{barcode}.json")
    Call<OffProductResponse> getProduct(@Path("barcode") String barcode);
}
