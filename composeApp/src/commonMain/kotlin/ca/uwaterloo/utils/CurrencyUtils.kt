package ca.uwaterloo.utils

import kotlin.math.round

fun formatCurrency(amount: Double): String {
    val rounded = round(amount * 100) / 100
    val intPart = rounded.toLong()
    val decPart = ((rounded - intPart) * 100).toInt()
    return "$intPart.${decPart.toString().padStart(2, '0')}" // rounds a double to 2 dec. places
}
