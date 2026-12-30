package com.hossamelrifaei.boks.data

import kotlinx.serialization.Serializable

@Serializable
enum class PropertyType { APARTMENT, VILLA, TOWNHOUSE, LAND, COMMERCIAL, OTHER }

@Serializable
enum class OccupancyStatus { RENTED, VACANT, OWNER_OCCUPIED }

/** Amounts and sizes are text, so no digits are lost. Dates look like 2021-03-15. */
@Serializable
data class Property(
    val id: String,
    val name: String,
    val type: PropertyType,
    val status: OccupancyStatus,
    val countryCode: String,
    val city: String,
    val area: String?,
    val address: String?,
    val unitNumber: String?,
    val sizeSqm: String?,
    val currency: String,
    val purchasePrice: String?,
    val purchaseDate: String?,
    val annualRent: String? = null,
    val currentValue: Valuation?,
)

@Serializable
data class Valuation(val id: String, val amount: String, val valuedOn: String)

/** A place where the app is available. */
data class Market(val countryCode: String, val city: String, val currency: String)

/**
 * The server accepts any country. To launch in another city, add it here and
 * let the user choose one when adding a property.
 */
val LAUNCH_MARKET = Market(countryCode = "AE", city = "Dubai", currency = "AED")

// No defaults in these, so empty fields are sent as null and get cleared.

@Serializable
class CreatePropertyRequest(
    val name: String,
    val type: PropertyType,
    val status: OccupancyStatus,
    val countryCode: String,
    val city: String,
    val area: String?,
    val address: String?,
    val unitNumber: String?,
    val sizeSqm: String?,
    val currency: String,
    val purchasePrice: String?,
    val purchaseDate: String?,
    val annualRent: String?,
    val currentValue: String?,
)

@Serializable
class UpdatePropertyRequest(
    val name: String,
    val type: PropertyType,
    val status: OccupancyStatus,
    val area: String?,
    val address: String?,
    val unitNumber: String?,
    val sizeSqm: String?,
    val purchasePrice: String?,
    val purchaseDate: String?,
    val annualRent: String?,
)

@Serializable
class SaveValuationRequest(val amount: String, val valuedOn: String)
