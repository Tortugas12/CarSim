package com.tortugas12.carsim.app

/** Screen shapes the game must fit, as Robolectric qualifiers. */
object Devices {
    const val SMALL_PHONE = "w360dp-h740dp-xhdpi"
    const val FOLD_INNER = "w884dp-h980dp-xhdpi"
    const val HANDHELD = "w780dp-h360dp-land-xhdpi"
    const val TABLET = "w1280dp-h800dp-land-mdpi"

    val all = mapOf(
        "phone" to SMALL_PHONE,
        "fold" to FOLD_INNER,
        "handheld" to HANDHELD,
        "tablet" to TABLET,
    )
}
