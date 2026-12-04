package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DoNotDisturb
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.ui.graphics.vector.ImageVector

enum class ClipArtCategory(val displayName: String) {
    HOME("Home & Storage"),
    OFFICE("Office & Tech"),
    TOOLS("Tools & Workshop"),
    FOOD("Food & Pantry"),
    SYMBOLS("Symbols & Arrows"),
    SHIPPING("Shipping & Retail")
}

data class ClipArtItem(
    val id: String,
    val name: String,
    val category: ClipArtCategory,
    val keywords: List<String>,
    val icon: ImageVector
)

object ClipArtCatalog {
    val items: List<ClipArtItem> = listOf(
        // Home & Storage
        ClipArtItem("home_house", "Home", ClipArtCategory.HOME, listOf("house", "home", "room"), Icons.Filled.Home),
        ClipArtItem("home_box", "Storage Box", ClipArtCategory.HOME, listOf("box", "bin", "storage", "inventory"), Icons.Filled.Inventory2),
        ClipArtItem("home_archive", "Archive", ClipArtCategory.HOME, listOf("archive", "box", "crate", "attic"), Icons.Filled.Archive),
        ClipArtItem("home_kitchen", "Fridge", ClipArtCategory.HOME, listOf("fridge", "kitchen", "appliance"), Icons.Filled.Kitchen),
        ClipArtItem("home_laundry", "Laundry", ClipArtCategory.HOME, listOf("laundry", "wash", "clothes"), Icons.Filled.LocalLaundryService),
        ClipArtItem("home_bed", "Bedroom", ClipArtCategory.HOME, listOf("bed", "linen", "sheets", "pillow"), Icons.Filled.Bed),
        ClipArtItem("home_clean", "Cleaning", ClipArtCategory.HOME, listOf("clean", "spray", "soap", "detergent"), Icons.Filled.CleaningServices),
        ClipArtItem("home_key", "Keys", ClipArtCategory.HOME, listOf("key", "lock", "spare", "garage"), Icons.Filled.Key),
        ClipArtItem("home_trash", "Trash", ClipArtCategory.HOME, listOf("trash", "bin", "waste", "garbage"), Icons.Filled.Delete),
        ClipArtItem("home_water", "Water", ClipArtCategory.HOME, listOf("water", "liquid", "plant", "humid"), Icons.Filled.WaterDrop),
        ClipArtItem("home_plant", "Garden", ClipArtCategory.HOME, listOf("plant", "flower", "herb", "seed"), Icons.Filled.LocalFlorist),
        ClipArtItem("home_med", "First Aid", ClipArtCategory.HOME, listOf("medicine", "medical", "first aid", "pill"), Icons.Filled.MedicalServices),

        // Office & Tech
        ClipArtItem("office_usb", "USB Cable", ClipArtCategory.OFFICE, listOf("usb", "cable", "cord", "charger"), Icons.Filled.Usb),
        ClipArtItem("office_plug", "Power Cord", ClipArtCategory.OFFICE, listOf("plug", "power", "cord", "ac", "adapter"), Icons.Filled.ElectricalServices),
        ClipArtItem("office_power", "Power Button", ClipArtCategory.OFFICE, listOf("power", "switch", "on", "off"), Icons.Filled.Power),
        ClipArtItem("office_battery", "Battery", ClipArtCategory.OFFICE, listOf("battery", "charge", "cell", "aa", "aaa"), Icons.Filled.BatteryChargingFull),
        ClipArtItem("office_wifi", "Wi-Fi", ClipArtCategory.OFFICE, listOf("wifi", "network", "internet", "password"), Icons.Filled.Wifi),
        ClipArtItem("office_router", "Router", ClipArtCategory.OFFICE, listOf("router", "modem", "ethernet", "switch"), Icons.Filled.Router),
        ClipArtItem("office_bluetooth", "Bluetooth", ClipArtCategory.OFFICE, listOf("bluetooth", "wireless", "pair"), Icons.Filled.Bluetooth),
        ClipArtItem("office_laptop", "Laptop", ClipArtCategory.OFFICE, listOf("laptop", "computer", "pc", "mac"), Icons.Filled.Laptop),
        ClipArtItem("office_phone", "Phone", ClipArtCategory.OFFICE, listOf("phone", "mobile", "device"), Icons.Filled.PhoneAndroid),
        ClipArtItem("office_headphones", "Audio", ClipArtCategory.OFFICE, listOf("audio", "headphones", "mic"), Icons.Filled.Headphones),
        ClipArtItem("office_printer", "Printer", ClipArtCategory.OFFICE, listOf("printer", "print", "ink", "paper"), Icons.Filled.Print),
        ClipArtItem("office_folder", "Folder", ClipArtCategory.OFFICE, listOf("folder", "file", "binder", "tax"), Icons.Filled.Folder),
        ClipArtItem("office_doc", "Document", ClipArtCategory.OFFICE, listOf("document", "paper", "notes", "manual"), Icons.Filled.Description),
        ClipArtItem("office_book", "Book", ClipArtCategory.OFFICE, listOf("book", "notebook", "manual", "journal"), Icons.Filled.Book),
        ClipArtItem("office_clip", "Paperclip", ClipArtCategory.OFFICE, listOf("clip", "attach", "office", "stationery"), Icons.Filled.AttachFile),
        ClipArtItem("office_qr", "QR Code", ClipArtCategory.OFFICE, listOf("qr", "barcode", "scan", "asset"), Icons.Filled.QrCode2),
        ClipArtItem("office_lock", "Locked", ClipArtCategory.OFFICE, listOf("lock", "secure", "private", "safe"), Icons.Filled.Lock),

        // Tools & Workshop
        ClipArtItem("tool_wrench", "Wrench", ClipArtCategory.TOOLS, listOf("wrench", "tool", "repair", "fix"), Icons.Filled.Build),
        ClipArtItem("tool_handyman", "Tools", ClipArtCategory.TOOLS, listOf("hammer", "wrench", "workshop", "hardware"), Icons.Filled.Handyman),
        ClipArtItem("tool_construction", "Workshop", ClipArtCategory.TOOLS, listOf("construction", "gear", "drill", "screw"), Icons.Filled.Construction),
        ClipArtItem("tool_cut", "Scissors", ClipArtCategory.TOOLS, listOf("scissors", "cut", "craft", "tape"), Icons.Filled.ContentCut),
        ClipArtItem("tool_bulb", "Light Bulb", ClipArtCategory.TOOLS, listOf("bulb", "light", "lamp", "watt"), Icons.Filled.Lightbulb),
        ClipArtItem("tool_bolt", "High Voltage", ClipArtCategory.TOOLS, listOf("bolt", "electric", "voltage", "breaker", "fuse"), Icons.Filled.Bolt),
        ClipArtItem("tool_science", "Lab / Chemical", ClipArtCategory.TOOLS, listOf("science", "lab", "liquid", "chemical", "solvent"), Icons.Filled.Science),
        ClipArtItem("tool_car", "Auto / Garage", ClipArtCategory.TOOLS, listOf("car", "auto", "garage", "oil", "part"), Icons.Filled.DirectionsCar),
        ClipArtItem("tool_recycle", "Recycle", ClipArtCategory.TOOLS, listOf("recycle", "plastic", "bin", "sort"), Icons.Filled.Recycling),
        ClipArtItem("tool_bug", "Pest / Debug", ClipArtCategory.TOOLS, listOf("bug", "test", "inspect"), Icons.Filled.BugReport),

        // Food & Pantry
        ClipArtItem("food_coffee", "Coffee", ClipArtCategory.FOOD, listOf("coffee", "beans", "espresso", "roast"), Icons.Filled.Coffee),
        ClipArtItem("food_cafe", "Tea / Mug", ClipArtCategory.FOOD, listOf("tea", "mug", "hot", "drink"), Icons.Filled.LocalCafe),
        ClipArtItem("food_drink", "Beverage", ClipArtCategory.FOOD, listOf("drink", "cup", "juice", "milk"), Icons.Filled.LocalDrink),
        ClipArtItem("food_utensils", "Pantry / Meal", ClipArtCategory.FOOD, listOf("food", "meal", "pantry", "spice", "dinner"), Icons.Filled.Restaurant),
        ClipArtItem("food_cake", "Baking / Sweet", ClipArtCategory.FOOD, listOf("cake", "sugar", "flour", "bake", "dessert"), Icons.Filled.Cake),
        ClipArtItem("food_cookie", "Snacks", ClipArtCategory.FOOD, listOf("cookie", "snack", "treat", "biscuit"), Icons.Filled.Cookie),
        ClipArtItem("food_eco", "Organic", ClipArtCategory.FOOD, listOf("organic", "leaf", "vegan", "herb", "fresh"), Icons.Filled.Eco),
        ClipArtItem("food_frozen", "Frozen", ClipArtCategory.FOOD, listOf("frozen", "freezer", "ice", "cold"), Icons.Filled.AcUnit),
        ClipArtItem("food_timer", "Best By / Timer", ClipArtCategory.FOOD, listOf("timer", "date", "expiry", "prep"), Icons.Filled.Timer),
        ClipArtItem("food_wine", "Glass / Jar", ClipArtCategory.FOOD, listOf("wine", "glass", "jar", "fragile"), Icons.Filled.WineBar),

        // Symbols & Arrows
        ClipArtItem("sym_star", "Star", ClipArtCategory.SYMBOLS, listOf("star", "favorite", "priority", "vip"), Icons.Filled.Star),
        ClipArtItem("sym_heart", "Heart", ClipArtCategory.SYMBOLS, listOf("heart", "love", "gift", "care"), Icons.Filled.Favorite),
        ClipArtItem("sym_check", "Checked", ClipArtCategory.SYMBOLS, listOf("check", "done", "ok", "verified"), Icons.Filled.CheckCircle),
        ClipArtItem("sym_warning", "Warning", ClipArtCategory.SYMBOLS, listOf("warning", "caution", "alert", "danger"), Icons.Filled.Warning),
        ClipArtItem("sym_info", "Info", ClipArtCategory.SYMBOLS, listOf("info", "note", "help", "readme"), Icons.Filled.Info),
        ClipArtItem("sym_stop", "Do Not Touch", ClipArtCategory.SYMBOLS, listOf("stop", "no", "ban", "restricted"), Icons.Filled.DoNotDisturb),
        ClipArtItem("sym_arrow_right", "Arrow Right", ClipArtCategory.SYMBOLS, listOf("arrow", "right", "next", "direction"), Icons.Filled.ArrowForward),
        ClipArtItem("sym_arrow_up", "This Way Up", ClipArtCategory.SYMBOLS, listOf("arrow", "up", "top", "direction"), Icons.Filled.ArrowUpward),
        ClipArtItem("sym_arrow_down", "Arrow Down", ClipArtCategory.SYMBOLS, listOf("arrow", "down", "bottom", "direction"), Icons.Filled.ArrowDownward),
        ClipArtItem("sym_smile", "Smile", ClipArtCategory.SYMBOLS, listOf("smile", "happy", "kids", "fun"), Icons.Filled.SentimentSatisfied),
        ClipArtItem("sym_pets", "Pet", ClipArtCategory.SYMBOLS, listOf("pet", "dog", "cat", "paw", "food"), Icons.Filled.Pets),
        ClipArtItem("sym_music", "Music", ClipArtCategory.SYMBOLS, listOf("music", "note", "instrument"), Icons.Filled.MusicNote),
        ClipArtItem("sym_bookmark", "Bookmark", ClipArtCategory.SYMBOLS, listOf("bookmark", "save", "tab"), Icons.Filled.Bookmark),

        // Shipping & Retail
        ClipArtItem("ship_truck", "Shipping", ClipArtCategory.SHIPPING, listOf("shipping", "delivery", "truck", "parcel"), Icons.Filled.LocalShipping),
        ClipArtItem("ship_tag", "Price Tag", ClipArtCategory.SHIPPING, listOf("price", "tag", "sale", "retail"), Icons.Filled.Sell),
        ClipArtItem("ship_label", "Label", ClipArtCategory.SHIPPING, listOf("label", "badge", "sku", "id"), Icons.Filled.Label),
        ClipArtItem("ship_cart", "Cart", ClipArtCategory.SHIPPING, listOf("cart", "shop", "order", "buy"), Icons.Filled.ShoppingCart),
        ClipArtItem("ship_bag", "Bag", ClipArtCategory.SHIPPING, listOf("bag", "pack", "retail", "gift"), Icons.Filled.ShoppingBag),
        ClipArtItem("ship_receipt", "Receipt", ClipArtCategory.SHIPPING, listOf("receipt", "invoice", "order", "list"), Icons.Filled.ReceiptLong),
        ClipArtItem("ship_mail", "Mail", ClipArtCategory.SHIPPING, listOf("mail", "envelope", "address", "letter"), Icons.Filled.Email),
        ClipArtItem("ship_location", "Location", ClipArtCategory.SHIPPING, listOf("location", "pin", "shelf", "aisle"), Icons.Filled.LocationOn),
        ClipArtItem("ship_person", "Name / Owner", ClipArtCategory.SHIPPING, listOf("person", "name", "owner", "belongs"), Icons.Filled.Person),
        ClipArtItem("ship_calendar", "Date", ClipArtCategory.SHIPPING, listOf("date", "calendar", "month", "year"), Icons.Filled.CalendarMonth),
        ClipArtItem("ship_clock", "Time", ClipArtCategory.SHIPPING, listOf("clock", "time", "hour", "shift"), Icons.Filled.AccessTime)
    )

    private val itemsById = items.associateBy { it.id }

    fun findById(id: String?): ClipArtItem? = id?.let { itemsById[it] }

    fun filter(query: String, category: ClipArtCategory?): List<ClipArtItem> {
        val q = query.trim().lowercase()
        return items.filter { item ->
            val categoryMatch = category == null || item.category == category
            val queryMatch = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.category.displayName.lowercase().contains(q) ||
                item.keywords.any { it.contains(q) }
            categoryMatch && queryMatch
        }
    }
}
