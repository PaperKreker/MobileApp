package com.example.labapp.ui

import android.graphics.BitmapFactory
import android.graphics.Outline
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView

fun ImageView.showAvatar(avatar: ByteArray?) {
    if (avatar == null) return

    scaleType = ImageView.ScaleType.CENTER_CROP
    outlineProvider = object : ViewOutlineProvider() {
        override fun getOutline(view: View, outline: Outline) {
            outline.setOval(0, 0, view.width, view.height)
        }
    }
    clipToOutline = true
    setImageBitmap(BitmapFactory.decodeByteArray(avatar, 0, avatar.size))
}
