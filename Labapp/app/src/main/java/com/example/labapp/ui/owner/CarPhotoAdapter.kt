package com.example.labapp.ui.owner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.labapp.R

class CarPhotoAdapter : RecyclerView.Adapter<CarPhotoAdapter.PhotoViewHolder>() {

    private var photos: List<String> = emptyList()

    fun submitList(newPhotos: List<String>) {
        photos = newPhotos
        notifyDataSetChanged()
    }

    class PhotoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.car_photo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_car_photo, parent, false)
        return PhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val density = holder.itemView.resources.displayMetrics.density
        val heightDp = if (position == 0) MAIN_PHOTO_HEIGHT_DP else PHOTO_HEIGHT_DP
        holder.image.layoutParams.height = (heightDp * density).toInt()
        holder.image.load(photos[position])
    }

    override fun getItemCount(): Int = photos.size

    private companion object {
        const val MAIN_PHOTO_HEIGHT_DP = 220
        const val PHOTO_HEIGHT_DP = 120
    }
}
