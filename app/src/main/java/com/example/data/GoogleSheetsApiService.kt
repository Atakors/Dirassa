package com.example.data

import retrofit2.Call
import retrofit2.http.*

data class ValueRange(
    val range: String? = null,
    val majorDimension: String = "ROWS",
    val values: List<List<Any>>
)

data class SpreadsheetProperties(
    val title: String
)

data class CreateSpreadsheetBody(
    val properties: SpreadsheetProperties
)

data class SpreadsheetResponse(
    val spreadsheetId: String,
    val spreadsheetUrl: String? = null
)

data class AppendResponse(
    val spreadsheetId: String,
    val updatedRange: String? = null,
    val updatedRows: Int? = null,
    val updatedColumns: Int? = null,
    val updatedCells: Int? = null
)

interface GoogleSheetsApiService {
    @POST("v4/spreadsheets")
    fun createSpreadsheet(
        @Header("Authorization") authHeader: String,
        @Body body: CreateSpreadsheetBody
    ): Call<SpreadsheetResponse>

    @POST("v4/spreadsheets/{spreadsheetId}/values/{range}:append")
    fun appendValues(
        @Header("Authorization") authHeader: String,
        @Path("spreadsheetId") spreadsheetId: String,
        @Path("range") range: String,
        @Query("valueInputOption") valueInputOption: String = "USER_ENTERED",
        @Body body: ValueRange
    ): Call<AppendResponse>

    @PUT("v4/spreadsheets/{spreadsheetId}/values/{range}")
    fun updateValues(
        @Header("Authorization") authHeader: String,
        @Path("spreadsheetId") spreadsheetId: String,
        @Path("range") range: String,
        @Query("valueInputOption") valueInputOption: String = "USER_ENTERED",
        @Body body: ValueRange
    ): Call<AppendResponse>
}
