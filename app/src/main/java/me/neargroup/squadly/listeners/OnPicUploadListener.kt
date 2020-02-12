package me.neargroup.squadly.listeners

import android.widget.ImageView

interface OnPicUploadListener {

    fun onImageSelection(imageView: ImageView, position: Int)

    fun removeImage(position: Int)

    fun onImageDrag()
}