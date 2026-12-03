package com.example.snapboxmobileapp.navigation

import androidx.annotation.DrawableRes
import com.example.snapboxmobileapp.R

enum class ScannerMode(val label: String, @DrawableRes val icon: Int) {
    View("VIEW", R.drawable.ic_view),
    Encode("ENCODE", R.drawable.ic_encode),
    CheckIn("CHECK IN", R.drawable.ic_check_in),
    CheckOut("CHECK OUT", R.drawable.ic_check_out),
    Verify("VERIFY", R.drawable.ic_verify)
}