package com.example.labapp.ui.cars

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.labapp.R
import com.example.labapp.domain.model.Car

class CarAdapter(
    private val onBookClick: (Car) -> Unit,
    private val onDetailsClick: (Car) -> Unit
) : RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

    private var cars: List<Car> = emptyList()

    fun submitList(newCars: List<Car>) {
        cars = newCars
        notifyDataSetChanged()
    }

    class CarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val model: TextView = view.findViewById(R.id.car_model)
        val brand: TextView = view.findViewById(R.id.car_brand)
        val price: TextView = view.findViewById(R.id.car_price)
        val transmission: TextView = view.findViewById(R.id.car_transmission)
        val fuel: TextView = view.findViewById(R.id.car_fuel)
        val image: ImageView = view.findViewById(R.id.car_image)
        val bookButton: Button = view.findViewById(R.id.car_book_button)
        val detailsButton: Button = view.findViewById(R.id.car_details_button)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_car, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        val car = cars[position]
        val context = holder.itemView.context

        holder.model.text = car.model
        holder.brand.text = car.brand
        holder.price.text = context.getString(R.string.car_price, car.pricePerDay)
        holder.transmission.text = car.transmission
        holder.fuel.text = car.fuel
        holder.image.load(car.imageUrl) {
            placeholder(R.drawable.ic_car_placeholder)
            error(R.drawable.ic_car_placeholder)
        }
        holder.bookButton.setOnClickListener { onBookClick(car) }
        holder.detailsButton.setOnClickListener { onDetailsClick(car) }
    }

    override fun getItemCount(): Int = cars.size
}
