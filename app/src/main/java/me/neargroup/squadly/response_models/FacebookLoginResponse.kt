package me.neargroup.squadly.response_models

class FacebookLoginResponse(
    val id: String?=null,
    val name: String,
    val picture: Picture,
    val gender:String?,
    val email:String?
) {
    class Picture(
        val `data`: Data
    ) {
        data class Data(
            val height: Int,
            val is_silhouette: Boolean,
            val url: String,
            val width: Int
        )
    }
}