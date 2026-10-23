package com.example.labapp.ui

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru"))

fun LocalDate.formatLong(): String = format(DATE_FORMATTER)
