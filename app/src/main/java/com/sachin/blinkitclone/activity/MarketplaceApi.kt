package com.sachin.blinkitclone.activity

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

object MarketplaceApi {
    private val client=OkHttpClient()
    private val baseUrl=com.sachin.blinkitclone.BuildConfig.API_BASE_URL.trimEnd('/')+"/"
    @Volatile private var bearerToken:String?=null
    fun setToken(token:String?) { bearerToken=token }

    fun get(path:String,callback:(Boolean,String)->Unit) = request("GET",path,null,callback)
    fun post(path:String,body:JSONObject,callback:(Boolean,String)->Unit) = request("POST",path,body,callback)

    private fun request(method:String,path:String,body:JSONObject?,callback:(Boolean,String)->Unit) {
        execute(method,path,body,bearerToken,callback)
    }

    private fun execute(method:String,path:String,body:JSONObject?,token:String?,callback:(Boolean,String)->Unit) {
        val builder=Request.Builder().url(baseUrl+path.trimStart('/'))
            .header("Accept","application/json")
        if(!token.isNullOrBlank()) builder.header("Authorization","Bearer "+token)
        val request=if(method=="POST") builder.post((body?.toString() ?: "{}").toRequestBody("application/json; charset=utf-8".toMediaType())).build() else builder.get().build()
        client.newCall(request).enqueue(object:Callback {
            override fun onFailure(call:Call,e:IOException) { callback(false,e.localizedMessage ?: "Network request failed") }
            override fun onResponse(call:Call,response:Response) {
                response.use { callback(it.isSuccessful,it.body?.string() ?: "") }
            }
        })
    }
}
