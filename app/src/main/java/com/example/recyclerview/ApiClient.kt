//singleton pattern
//generics=> generic function is the opposite of specific function. it allows different data types
//to be called in any order
//Any data type doesnt preserve original data type information
//we use retrofit to make api calls
package com.example.recyclerview

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
//        converts kotlin to jason and vice versa

object ApiClient {
    var retrofit = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    fun <T> buildApiClient(apiInterface: Class<T>): T {
        return retrofit.create(apiInterface)
    }
}


//        generic function, the T can be any letter and they can be two
//        research more on generics
//