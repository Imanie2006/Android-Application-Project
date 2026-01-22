package com.example.u_taste.network;

import com.example.u_taste.network.model.OffProductResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

/**
 * Interface Retrofit pour accéder à l’API OpenFoodFacts.
 * Exemple d’URL : https://world.openfoodfacts.org/api/v0/product/3017620422003.json
 */
public interface OpenFoodFactsApiService {

    @GET("api/v0/product/{barcode}.json")
    Call<OffProductResponse> getProduct(@Path("barcode") String barcode);
}

