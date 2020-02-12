package me.neargroup.squadly.response_models


import com.google.gson.annotations.SerializedName

data class AppConstantResponse(
    @SerializedName("android_version_code")
    var androidVersionCode: Int,
    @SerializedName("avatar_image_50")
    var avatarImage50: String?,
    @SerializedName("blur_pic_25")
    var blurPic25: String?,
    @SerializedName("blur_pic_40")
    var blurPic40: String?,
    @SerializedName("force_update")
    var forceUpdate: Boolean?,
    @SerializedName("original_image")
    var originalImage: String?,
    @SerializedName("soft_update")
    var softUpdate: Boolean?,
    @SerializedName("success")
    var success: Boolean?,
    @SerializedName("thumbnail_image_512")
    var thumbnailImage512: String?
)