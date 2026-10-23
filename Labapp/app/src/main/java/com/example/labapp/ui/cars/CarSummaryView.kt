package com.example.labapp.ui.cars

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import coil.load
import com.example.labapp.R
import com.example.labapp.domain.model.Car

fun showCarSummary(root: View, car: Car) {
    root.findViewById<TextView>(R.id.summary_model).text = car.model
    root.findViewById<TextView>(R.id.summary_brand).text = car.brand
    root.findViewById<TextView>(R.id.summary_price).text =
        root.context.getString(R.string.money, car.pricePerDay)
    root.findViewById<ImageView>(R.id.summary_image).load(car.imageUrl) {
        placeholder(R.drawable.ic_car_placeholder)
        error(R.drawable.ic_car_placeholder)
    }
}
