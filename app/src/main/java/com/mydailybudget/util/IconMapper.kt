package com.mydailybudget.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.ui.graphics.vector.ImageVector

fun mapIcon(iconName: String): ImageVector = when (iconName) {
    "shopping_cart" -> Icons.Rounded.ShoppingCart
    "restaurant" -> Icons.Rounded.Restaurant
    "directions_car" -> Icons.Rounded.DirectionsCar
    "home" -> Icons.Rounded.Home
    "local_hospital" -> Icons.Rounded.LocalHospital
    "star" -> Icons.Rounded.Star
    "shopping_bag" -> Icons.Rounded.ShoppingBag
    "menu_book" -> Icons.AutoMirrored.Rounded.MenuBook
    "card_giftcard" -> Icons.Rounded.CardGiftcard
    "more_horiz" -> Icons.Rounded.MoreHoriz
    "account_balance_wallet" -> Icons.Rounded.AccountBalanceWallet
    "laptop" -> Icons.Rounded.Laptop
    "people" -> Icons.Rounded.People
    "attach_money" -> Icons.Rounded.AttachMoney
    "water_drop" -> Icons.Rounded.WaterDrop
    "bolt" -> Icons.Rounded.Bolt
    "wifi" -> Icons.Rounded.Wifi
    else -> Icons.Rounded.MoreHoriz
}
