package com.example.labapp.ui.bookings

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.labapp.R
import com.example.labapp.domain.model.Booking
import com.example.labapp.ui.formatLong

class BookingAdapter(
    private val onActiveBookingClick: (Booking) -> Unit
) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    private var bookings: List<Booking> = emptyList()

    fun submitList(newBookings: List<Booking>) {
        bookings = newBookings
        notifyDataSetChanged()
    }

    class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val item: View = view.findViewById(R.id.booking_item)
        val car: TextView = view.findViewById(R.id.booking_car)
        val date: TextView = view.findViewById(R.id.booking_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]
        val context = holder.itemView.context

        holder.car.text = context.getString(R.string.booking_car_name, booking.car.brand, booking.car.model)

        if (booking.isActive()) {
            val start = context.getString(R.string.rental_time_date, booking.startDate.formatLong())
            holder.date.text = context.getString(R.string.booking_active_start, start)
            holder.item.setOnClickListener { onActiveBookingClick(booking) }
        } else {
            holder.date.text = context.getString(R.string.booking_finished, booking.endDate.formatLong())
            holder.item.setOnClickListener(null)
            holder.item.isClickable = false
        }
    }

    override fun getItemCount(): Int = bookings.size
}
