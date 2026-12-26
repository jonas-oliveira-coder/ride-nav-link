package com.custom.ridenavlink

/**
 * Auto-generated 32x32 normalized bitmask catalog of official Google Maps APK icons.
 * Source: docs/icon_mapper.html (maneuver + aux navigation icons).
 */
object MapsApkTemplateCatalog {

    data class Entry(
        val name: String,
        val maneuverCode: Byte,
        val roundaboutExit: Int,
        val isRoundabout: Boolean,
        val fullRows: IntArray,
        val primaryRows: IntArray
    )

    val entries: List<Entry> = listOf(
        Entry(
            name = "arrive_left",
            maneuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00600000.toInt(), 0x03FC0000.toInt(), 0x07FE0000.toInt(), 0x0F0F0000.toInt(), 0x1E070000.toInt(), 0x1C038000.toInt(), 0x38618000.toInt(), 0x38F18000.toInt(), 0x38F1C000.toInt(), 0x38618000.toInt(), 0x18018000.toInt(), 0x1C038000.toInt(), 0x1C030000.toInt(), 0x0E0731E0.toInt(), 0x0E0731E0.toInt(), 0x070E71E0.toInt(), 0x071EFFE0.toInt(), 0x039CFFF0.toInt(), 0x01F9FFF0.toInt(), 0x01F1FFF0.toInt(), 0x00E3FFF8.toInt(), 0x0063FFF8.toInt(), 0x0003FFF8.toInt(), 0x0007FFFC.toInt(), 0x0007F1FC.toInt(), 0x0007F1FC.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00600000.toInt(), 0x03FC0000.toInt(), 0x07FE0000.toInt(), 0x0F0F0000.toInt(), 0x1E070000.toInt(), 0x1C038000.toInt(), 0x38618000.toInt(), 0x38F18000.toInt(), 0x38F1C000.toInt(), 0x38618000.toInt(), 0x18018000.toInt(), 0x1C038000.toInt(), 0x1C030000.toInt(), 0x0E0731E0.toInt(), 0x0E0731E0.toInt(), 0x070E71E0.toInt(), 0x071EFFE0.toInt(), 0x039CFFF0.toInt(), 0x01F9FFF0.toInt(), 0x01F1FFF0.toInt(), 0x00E3FFF8.toInt(), 0x0063FFF8.toInt(), 0x0003FFF8.toInt(), 0x0007FFFC.toInt(), 0x0007F1FC.toInt(), 0x0007F1FC.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "da_generic_exit_left",
            maneuverCode = BajajProtocol.ARROW_RAMP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x1FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x33E00004.toInt(), 0x33FC0004.toInt(), 0x33FC0004.toInt(), 0x33FC0004.toInt(), 0x33F80004.toInt(), 0x31F00004.toInt(), 0x31F00004.toInt(), 0x31F80004.toInt(), 0x31FC0004.toInt(), 0x31BE0004.toInt(), 0x319E0004.toInt(), 0x311F0004.toInt(), 0x310E0004.toInt(), 0x300E0004.toInt(), 0x30040004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x33C00004.toInt(), 0x33FC0004.toInt(), 0x33FC0004.toInt(), 0x31F80004.toInt(), 0x31F00004.toInt(), 0x31F00004.toInt(), 0x31F00004.toInt(), 0x31F80004.toInt(), 0x31BC0004.toInt(), 0x31BE0004.toInt(), 0x319E0004.toInt(), 0x311E0004.toInt(), 0x300E0004.toInt(), 0x300C0004.toInt(), 0x30040004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "da_generic_exit_right",
            maneuverCode = BajajProtocol.ARROW_RAMP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x1FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x300003C4.toInt(), 0x30003FC4.toInt(), 0x30003FC4.toInt(), 0x30001FC4.toInt(), 0x30000FC4.toInt(), 0x300007C4.toInt(), 0x30000FC4.toInt(), 0x30001FC4.toInt(), 0x30001FC4.toInt(), 0x30003DC4.toInt(), 0x30007CC4.toInt(), 0x30007CC4.toInt(), 0x30003804.toInt(), 0x30003004.toInt(), 0x30001004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x300001C4.toInt(), 0x30003FC4.toInt(), 0x30003FC4.toInt(), 0x30001FC4.toInt(), 0x30000FC4.toInt(), 0x300007C4.toInt(), 0x30000FC4.toInt(), 0x30000FC4.toInt(), 0x30001FC4.toInt(), 0x30003CC4.toInt(), 0x30003CC4.toInt(), 0x300078C4.toInt(), 0x30003804.toInt(), 0x30003004.toInt(), 0x30001004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "destination_pin",
            maneuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x000FF000.toInt(), 0x007FFE00.toInt(), 0x01FFFFC0.toInt(), 0x03FFFFE0.toInt(), 0x07FFFFF0.toInt(), 0x0FFFFFF8.toInt(), 0x1FFF7FF8.toInt(), 0x1FF00FFC.toInt(), 0x3FF007FC.toInt(), 0x3FE007FC.toInt(), 0x3FE007FC.toInt(), 0x3FF007FC.toInt(), 0x1FF00FFC.toInt(), 0x1FFE3FFC.toInt(), 0x0FFFFFF8.toInt(), 0x0FFFFFF8.toInt(), 0x07FFFFF0.toInt(), 0x03FFFFE0.toInt(), 0x01FFFFC0.toInt(), 0x00FFFF00.toInt(), 0x007FFE00.toInt(), 0x001FFC00.toInt(), 0x000FF800.toInt(), 0x000FF000.toInt(), 0x0007E000.toInt(), 0x0003E000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0007F000.toInt(), 0x003FFE00.toInt(), 0x01FFFFC0.toInt(), 0x03FFFFE0.toInt(), 0x07FFFFF0.toInt(), 0x0FFFFFF8.toInt(), 0x0FFE3FF8.toInt(), 0x1FF007FC.toInt(), 0x1FF007FC.toInt(), 0x3FE003FC.toInt(), 0x3FE003FC.toInt(), 0x1FE007FC.toInt(), 0x1FF007FC.toInt(), 0x1FFC3FF8.toInt(), 0x0FFFFFF8.toInt(), 0x0FFFFFF8.toInt(), 0x07FFFFE0.toInt(), 0x03FFFFC0.toInt(), 0x01FFFFC0.toInt(), 0x00FFFF00.toInt(), 0x007FFE00.toInt(), 0x001FFC00.toInt(), 0x000FF800.toInt(), 0x0007F000.toInt(), 0x0007E000.toInt(), 0x0003E000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "generic_exit_left",
            maneuverCode = BajajProtocol.ARROW_RAMP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x1FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x33E00004.toInt(), 0x33FC0004.toInt(), 0x33FC0004.toInt(), 0x33FC0004.toInt(), 0x33F80004.toInt(), 0x31F00004.toInt(), 0x31F00004.toInt(), 0x31F80004.toInt(), 0x31FC0004.toInt(), 0x31BE0004.toInt(), 0x319E0004.toInt(), 0x311F0004.toInt(), 0x310E0004.toInt(), 0x300E0004.toInt(), 0x30040004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x33C00004.toInt(), 0x33FC0004.toInt(), 0x33FC0004.toInt(), 0x31F80004.toInt(), 0x31F00004.toInt(), 0x31F00004.toInt(), 0x31F00004.toInt(), 0x31F80004.toInt(), 0x31BC0004.toInt(), 0x31BE0004.toInt(), 0x319E0004.toInt(), 0x311E0004.toInt(), 0x300E0004.toInt(), 0x300C0004.toInt(), 0x30040004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "generic_exit_right",
            maneuverCode = BajajProtocol.ARROW_RAMP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x1FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x300003C4.toInt(), 0x30003FC4.toInt(), 0x30003FC4.toInt(), 0x30001FC4.toInt(), 0x30000FC4.toInt(), 0x300007C4.toInt(), 0x30000FC4.toInt(), 0x30001FC4.toInt(), 0x30001FC4.toInt(), 0x30003DC4.toInt(), 0x30007CC4.toInt(), 0x30007CC4.toInt(), 0x30003804.toInt(), 0x30003004.toInt(), 0x30001004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x300001C4.toInt(), 0x30003FC4.toInt(), 0x30003FC4.toInt(), 0x30001FC4.toInt(), 0x30000FC4.toInt(), 0x300007C4.toInt(), 0x30000FC4.toInt(), 0x30000FC4.toInt(), 0x30001FC4.toInt(), 0x30003CC4.toInt(), 0x30003CC4.toInt(), 0x300078C4.toInt(), 0x30003804.toInt(), 0x30003004.toInt(), 0x30001004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x30000004.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "ic_arrive_left",
            maneuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x03F80000.toInt(), 0x07FE0000.toInt(), 0x0F0F0000.toInt(), 0x1C078000.toInt(), 0x1C038000.toInt(), 0x18618000.toInt(), 0x38F1C000.toInt(), 0x38F1C000.toInt(), 0x38F1C000.toInt(), 0x1C038000.toInt(), 0x1C038000.toInt(), 0x1C038000.toInt(), 0x0E0731E0.toInt(), 0x0E0731E0.toInt(), 0x070E71E0.toInt(), 0x039C7FE0.toInt(), 0x03F8FFF0.toInt(), 0x01F9F1F0.toInt(), 0x00F3F1F0.toInt(), 0x0063F1F8.toInt(), 0x0063FFF8.toInt(), 0x0007FFF8.toInt(), 0x0007FFFC.toInt(), 0x0007F1FC.toInt(), 0x0007F1FC.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x03F80000.toInt(), 0x07FE0000.toInt(), 0x0F0F0000.toInt(), 0x1C078000.toInt(), 0x1C038000.toInt(), 0x18618000.toInt(), 0x38F1C000.toInt(), 0x38F1C000.toInt(), 0x38F1C000.toInt(), 0x1C038000.toInt(), 0x1C038000.toInt(), 0x1C038000.toInt(), 0x0E0731E0.toInt(), 0x0E0731E0.toInt(), 0x070E71E0.toInt(), 0x039C7FE0.toInt(), 0x03F8FFF0.toInt(), 0x01F9F1F0.toInt(), 0x00F3F1F0.toInt(), 0x0063F1F8.toInt(), 0x0063FFF8.toInt(), 0x0007FFF8.toInt(), 0x0007FFFC.toInt(), 0x0007F1FC.toInt(), 0x0007F1FC.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "ic_arrive_pin",
            maneuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0003E000.toInt(), 0x003FFE00.toInt(), 0x01FFFFC0.toInt(), 0x07FFFFE0.toInt(), 0x0FFFFFF8.toInt(), 0x0FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x0FFFFFF8.toInt(), 0x07FFFFF0.toInt(), 0x03FFFFE0.toInt(), 0x01FFFFC0.toInt(), 0x00FFFF80.toInt(), 0x007FFF00.toInt(), 0x003FFE00.toInt(), 0x001FFC00.toInt(), 0x000FF800.toInt(), 0x0007F000.toInt(), 0x0007E000.toInt(), 0x0003C000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001C000.toInt(), 0x003FFE00.toInt(), 0x01FFFFC0.toInt(), 0x07FFFFE0.toInt(), 0x0FFFFFF0.toInt(), 0x0FFFFFF8.toInt(), 0x1FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x3FFFFFFC.toInt(), 0x1FFFFFFC.toInt(), 0x1FFFFFF8.toInt(), 0x0FFFFFF8.toInt(), 0x07FFFFF0.toInt(), 0x03FFFFE0.toInt(), 0x01FFFFC0.toInt(), 0x00FFFF80.toInt(), 0x007FFF00.toInt(), 0x003FFC00.toInt(), 0x001FFC00.toInt(), 0x000FF800.toInt(), 0x0007F000.toInt(), 0x0003E000.toInt(), 0x0003C000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x00018000.toInt(), 0x00018000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "ic_arrive_right",
            maneuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00001FC0.toInt(), 0x00003FE0.toInt(), 0x00007878.toInt(), 0x0000E038.toInt(), 0x0000E01C.toInt(), 0x0001C31C.toInt(), 0x0001C78C.toInt(), 0x0001C78C.toInt(), 0x0001C71C.toInt(), 0x0001C01C.toInt(), 0x0000E01C.toInt(), 0x0000E018.toInt(), 0x03C47038.toInt(), 0x03C67070.toInt(), 0x03C63870.toInt(), 0x07FF38E0.toInt(), 0x07FF9DC0.toInt(), 0x07C78FC0.toInt(), 0x0FC7CF80.toInt(), 0x0FC7E700.toInt(), 0x0FFFE200.toInt(), 0x1FFFE000.toInt(), 0x1FFFF000.toInt(), 0x1FC7F000.toInt(), 0x3FC7F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00001FC0.toInt(), 0x00003FE0.toInt(), 0x00007878.toInt(), 0x0000E038.toInt(), 0x0000E01C.toInt(), 0x0001C31C.toInt(), 0x0001C78C.toInt(), 0x0001C78C.toInt(), 0x0001C71C.toInt(), 0x0001C01C.toInt(), 0x0000E01C.toInt(), 0x0000E018.toInt(), 0x03C47038.toInt(), 0x03C67070.toInt(), 0x03C63870.toInt(), 0x07FF38E0.toInt(), 0x07FF9DC0.toInt(), 0x07C78FC0.toInt(), 0x0FC7CF80.toInt(), 0x0FC7E700.toInt(), 0x0FFFE200.toInt(), 0x1FFFE000.toInt(), 0x1FFFF000.toInt(), 0x1FC7F000.toInt(), 0x3FC7F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_depart",
            maneuverCode = BajajProtocol.ARROW_STRAIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_destination",
            maneuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0003C000.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x00FC1F00.toInt(), 0x00F00780.toInt(), 0x01E003C0.toInt(), 0x01C001C0.toInt(), 0x038000E0.toInt(), 0x078000E0.toInt(), 0x0703C0E0.toInt(), 0x0703E070.toInt(), 0x0703E070.toInt(), 0x0703E070.toInt(), 0x0703C070.toInt(), 0x070000E0.toInt(), 0x038000E0.toInt(), 0x038001C0.toInt(), 0x01C001C0.toInt(), 0x01C003C0.toInt(), 0x00E00380.toInt(), 0x00F00700.toInt(), 0x00781E00.toInt(), 0x003C3E00.toInt(), 0x001E7C00.toInt(), 0x000FF800.toInt(), 0x0007F000.toInt(), 0x0003E000.toInt(), 0x00018000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0003C000.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x00FC1F00.toInt(), 0x00F00780.toInt(), 0x01E003C0.toInt(), 0x01C001C0.toInt(), 0x038000E0.toInt(), 0x078000E0.toInt(), 0x0703C0E0.toInt(), 0x0703E070.toInt(), 0x0703E070.toInt(), 0x0703E070.toInt(), 0x0703C070.toInt(), 0x070000E0.toInt(), 0x038000E0.toInt(), 0x038001C0.toInt(), 0x01C001C0.toInt(), 0x01C003C0.toInt(), 0x00E00380.toInt(), 0x00F00700.toInt(), 0x00781E00.toInt(), 0x003C3E00.toInt(), 0x001E7C00.toInt(), 0x000FF800.toInt(), 0x0007F000.toInt(), 0x0003E000.toInt(), 0x00018000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_destination_left",
            maneuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x03F80000.toInt(), 0x07FE0000.toInt(), 0x0F0F0000.toInt(), 0x1C078000.toInt(), 0x1C038000.toInt(), 0x18618000.toInt(), 0x38F1C000.toInt(), 0x38F1C000.toInt(), 0x38F1C000.toInt(), 0x1C038000.toInt(), 0x1C038000.toInt(), 0x1C038000.toInt(), 0x0E0731E0.toInt(), 0x0E0731E0.toInt(), 0x070E71E0.toInt(), 0x039C7FE0.toInt(), 0x03F8FFF0.toInt(), 0x01F9F1F0.toInt(), 0x00F3F1F0.toInt(), 0x0063F1F8.toInt(), 0x0063FFF8.toInt(), 0x0007FFF8.toInt(), 0x0007FFFC.toInt(), 0x0007F1FC.toInt(), 0x0007F1FC.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x03F80000.toInt(), 0x07FE0000.toInt(), 0x0F0F0000.toInt(), 0x1C078000.toInt(), 0x1C038000.toInt(), 0x18618000.toInt(), 0x38F1C000.toInt(), 0x38F1C000.toInt(), 0x38F1C000.toInt(), 0x1C038000.toInt(), 0x1C038000.toInt(), 0x1C038000.toInt(), 0x0E0731E0.toInt(), 0x0E0731E0.toInt(), 0x070E71E0.toInt(), 0x039C7FE0.toInt(), 0x03F8FFF0.toInt(), 0x01F9F1F0.toInt(), 0x00F3F1F0.toInt(), 0x0063F1F8.toInt(), 0x0063FFF8.toInt(), 0x0007FFF8.toInt(), 0x0007FFFC.toInt(), 0x0007F1FC.toInt(), 0x0007F1FC.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_destination_right",
            maneuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00001FC0.toInt(), 0x00003FE0.toInt(), 0x00007878.toInt(), 0x0000E038.toInt(), 0x0000E01C.toInt(), 0x0001C31C.toInt(), 0x0001C78C.toInt(), 0x0001C78C.toInt(), 0x0001C71C.toInt(), 0x0001C01C.toInt(), 0x0000E01C.toInt(), 0x0000E018.toInt(), 0x03C47038.toInt(), 0x03C67070.toInt(), 0x03C63870.toInt(), 0x07FF38E0.toInt(), 0x07FF9DC0.toInt(), 0x07C78FC0.toInt(), 0x0FC7CF80.toInt(), 0x0FC7E700.toInt(), 0x0FFFE200.toInt(), 0x1FFFE000.toInt(), 0x1FFFF000.toInt(), 0x1FC7F000.toInt(), 0x3FC7F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00001FC0.toInt(), 0x00003FE0.toInt(), 0x00007878.toInt(), 0x0000E038.toInt(), 0x0000E01C.toInt(), 0x0001C31C.toInt(), 0x0001C78C.toInt(), 0x0001C78C.toInt(), 0x0001C71C.toInt(), 0x0001C01C.toInt(), 0x0000E01C.toInt(), 0x0000E018.toInt(), 0x03C47038.toInt(), 0x03C67070.toInt(), 0x03C63870.toInt(), 0x07FF38E0.toInt(), 0x07FF9DC0.toInt(), 0x07C78FC0.toInt(), 0x0FC7CF80.toInt(), 0x0FC7E700.toInt(), 0x0FFFE200.toInt(), 0x1FFFE000.toInt(), 0x1FFFF000.toInt(), 0x1FC7F000.toInt(), 0x3FC7F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_destination_straight",
            maneuverCode = BajajProtocol.ARROW_DESTINATION_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0003C000.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x00FC1F00.toInt(), 0x00F00780.toInt(), 0x01E003C0.toInt(), 0x01C001C0.toInt(), 0x038000E0.toInt(), 0x078000E0.toInt(), 0x0703C0E0.toInt(), 0x0703E070.toInt(), 0x0703E070.toInt(), 0x0703E070.toInt(), 0x0703C070.toInt(), 0x070000E0.toInt(), 0x038000E0.toInt(), 0x038001C0.toInt(), 0x01C001C0.toInt(), 0x01C003C0.toInt(), 0x00E00380.toInt(), 0x00F00700.toInt(), 0x00781E00.toInt(), 0x003C3E00.toInt(), 0x001E7C00.toInt(), 0x000FF800.toInt(), 0x0007F000.toInt(), 0x0003E000.toInt(), 0x00018000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0003C000.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x00FC1F00.toInt(), 0x00F00780.toInt(), 0x01E003C0.toInt(), 0x01C001C0.toInt(), 0x038000E0.toInt(), 0x078000E0.toInt(), 0x0703C0E0.toInt(), 0x0703E070.toInt(), 0x0703E070.toInt(), 0x0703E070.toInt(), 0x0703C070.toInt(), 0x070000E0.toInt(), 0x038000E0.toInt(), 0x038001C0.toInt(), 0x01C001C0.toInt(), 0x01C003C0.toInt(), 0x00E00380.toInt(), 0x00F00700.toInt(), 0x00781E00.toInt(), 0x003C3E00.toInt(), 0x001E7C00.toInt(), 0x000FF800.toInt(), 0x0007F000.toInt(), 0x0003E000.toInt(), 0x00018000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_fork_left",
            maneuverCode = BajajProtocol.ARROW_FORK_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00070.toInt(), 0x0FF800F8.toInt(), 0x0FFC01F8.toInt(), 0x0F7E03F0.toInt(), 0x0F3F07E0.toInt(), 0x0F1F0FC0.toInt(), 0x0F0F8F80.toInt(), 0x0F07DF00.toInt(), 0x0F03FE00.toInt(), 0x0001FC00.toInt(), 0x0001FC00.toInt(), 0x0001FC00.toInt(), 0x0000F800.toInt(), 0x0000F800.toInt(), 0x0000F800.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00000.toInt(), 0x0FF80000.toInt(), 0x0FFC0000.toInt(), 0x0F7E0000.toInt(), 0x0F3F0000.toInt(), 0x0F1F0000.toInt(), 0x0F0F8000.toInt(), 0x0F07C000.toInt(), 0x0F03C000.toInt(), 0x0001E000.toInt(), 0x0001E000.toInt(), 0x0001F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_fork_right",
            maneuverCode = BajajProtocol.ARROW_FORK_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x070007F8.toInt(), 0x0F000FF8.toInt(), 0x0F801FF8.toInt(), 0x07E03E78.toInt(), 0x03E07E78.toInt(), 0x01F0FC78.toInt(), 0x00F9F878.toInt(), 0x007DF078.toInt(), 0x007FE078.toInt(), 0x003FC000.toInt(), 0x001FC000.toInt(), 0x001F8000.toInt(), 0x001F8000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x000007F8.toInt(), 0x00000FF8.toInt(), 0x00001FF8.toInt(), 0x00003E78.toInt(), 0x00007E78.toInt(), 0x0000FC78.toInt(), 0x0001F878.toInt(), 0x0001F078.toInt(), 0x0003E078.toInt(), 0x0003C000.toInt(), 0x0007C000.toInt(), 0x00078000.toInt(), 0x00078000.toInt(), 0x00070000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_keep_left",
            maneuverCode = BajajProtocol.ARROW_KEEP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00070.toInt(), 0x0FF800F8.toInt(), 0x0FFC01F8.toInt(), 0x0F7E03F0.toInt(), 0x0F3F07E0.toInt(), 0x0F1F0FC0.toInt(), 0x0F0F8F80.toInt(), 0x0F07DF00.toInt(), 0x0F03FE00.toInt(), 0x0001FC00.toInt(), 0x0001FC00.toInt(), 0x0001FC00.toInt(), 0x0000F800.toInt(), 0x0000F800.toInt(), 0x0000F800.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00000.toInt(), 0x0FF80000.toInt(), 0x0FFC0000.toInt(), 0x0F7E0000.toInt(), 0x0F3F0000.toInt(), 0x0F1F0000.toInt(), 0x0F0F8000.toInt(), 0x0F07C000.toInt(), 0x0F03C000.toInt(), 0x0001E000.toInt(), 0x0001E000.toInt(), 0x0001F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_keep_right",
            maneuverCode = BajajProtocol.ARROW_KEEP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x070007F8.toInt(), 0x0F000FF8.toInt(), 0x0F801FF8.toInt(), 0x07E03E78.toInt(), 0x03E07E78.toInt(), 0x01F0FC78.toInt(), 0x00F9F878.toInt(), 0x007DF078.toInt(), 0x007FE078.toInt(), 0x003FC000.toInt(), 0x001FC000.toInt(), 0x001F8000.toInt(), 0x001F8000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x000007F8.toInt(), 0x00000FF8.toInt(), 0x00001FF8.toInt(), 0x00003E78.toInt(), 0x00007E78.toInt(), 0x0000FC78.toInt(), 0x0001F878.toInt(), 0x0001F078.toInt(), 0x0003E078.toInt(), 0x0003C000.toInt(), 0x0007C000.toInt(), 0x00078000.toInt(), 0x00078000.toInt(), 0x00070000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_merge",
            maneuverCode = BajajProtocol.ARROW_MERGE,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003E000.toInt(), 0x0003E000.toInt(), 0x0007E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001F7C00.toInt(), 0x003F7C00.toInt(), 0x007C3E00.toInt(), 0x007C1F00.toInt(), 0x00F80F00.toInt(), 0x00F00780.toInt(), 0x01F00780.toInt(), 0x01E007C0.toInt(), 0x01E003C0.toInt(), 0x01E003C0.toInt(), 0x01C003C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003E000.toInt(), 0x0003E000.toInt(), 0x0007E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001F7C00.toInt(), 0x003F7C00.toInt(), 0x007C3E00.toInt(), 0x007C1F00.toInt(), 0x00F80F00.toInt(), 0x00F00780.toInt(), 0x01F00780.toInt(), 0x01E007C0.toInt(), 0x01E003C0.toInt(), 0x01E003C0.toInt(), 0x01C003C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_merge_left",
            maneuverCode = BajajProtocol.ARROW_MERGE,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003E000.toInt(), 0x0003E000.toInt(), 0x0007E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001F7C00.toInt(), 0x003F7C00.toInt(), 0x007C3E00.toInt(), 0x007C1F00.toInt(), 0x00F80F00.toInt(), 0x00F00780.toInt(), 0x01F00780.toInt(), 0x01E007C0.toInt(), 0x01E003C0.toInt(), 0x01E003C0.toInt(), 0x01C003C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003E000.toInt(), 0x0003E000.toInt(), 0x0007E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001F7C00.toInt(), 0x003F7C00.toInt(), 0x007C3E00.toInt(), 0x007C1F00.toInt(), 0x00F80F00.toInt(), 0x00F00780.toInt(), 0x01F00780.toInt(), 0x01E007C0.toInt(), 0x01E003C0.toInt(), 0x01E003C0.toInt(), 0x01C003C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_merge_right",
            maneuverCode = BajajProtocol.ARROW_MERGE,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003E000.toInt(), 0x0003E000.toInt(), 0x0007E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001F7C00.toInt(), 0x003F7C00.toInt(), 0x007C3E00.toInt(), 0x007C1F00.toInt(), 0x00F80F00.toInt(), 0x00F00780.toInt(), 0x01F00780.toInt(), 0x01E007C0.toInt(), 0x01E003C0.toInt(), 0x01E003C0.toInt(), 0x01C003C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003E000.toInt(), 0x0003E000.toInt(), 0x0007E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001F7C00.toInt(), 0x003F7C00.toInt(), 0x007C3E00.toInt(), 0x007C1F00.toInt(), 0x00F80F00.toInt(), 0x00F00780.toInt(), 0x01F00780.toInt(), 0x01E007C0.toInt(), 0x01E003C0.toInt(), 0x01E003C0.toInt(), 0x01C003C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_name_change",
            maneuverCode = BajajProtocol.ARROW_STRAIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_keep_left",
            maneuverCode = BajajProtocol.ARROW_KEEP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00070.toInt(), 0x0FF800F8.toInt(), 0x0FFC01F8.toInt(), 0x0F7E03F0.toInt(), 0x0F3F07E0.toInt(), 0x0F1F0FC0.toInt(), 0x0F0F8F80.toInt(), 0x0F07DF00.toInt(), 0x0F03FE00.toInt(), 0x0001FC00.toInt(), 0x0001FC00.toInt(), 0x0001FC00.toInt(), 0x0000F800.toInt(), 0x0000F800.toInt(), 0x0000F800.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00000.toInt(), 0x0FF80000.toInt(), 0x0FFC0000.toInt(), 0x0F7E0000.toInt(), 0x0F3F0000.toInt(), 0x0F1F0000.toInt(), 0x0F0F8000.toInt(), 0x0F07C000.toInt(), 0x0F03C000.toInt(), 0x0001E000.toInt(), 0x0001E000.toInt(), 0x0001F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_keep_right",
            maneuverCode = BajajProtocol.ARROW_KEEP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x070007F8.toInt(), 0x0F000FF8.toInt(), 0x0F801FF8.toInt(), 0x07E03E78.toInt(), 0x03E07E78.toInt(), 0x01F0FC78.toInt(), 0x00F9F878.toInt(), 0x007DF078.toInt(), 0x007FE078.toInt(), 0x003FC000.toInt(), 0x001FC000.toInt(), 0x001F8000.toInt(), 0x001F8000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x000007F8.toInt(), 0x00000FF8.toInt(), 0x00001FF8.toInt(), 0x00003E78.toInt(), 0x00007E78.toInt(), 0x0000FC78.toInt(), 0x0001F878.toInt(), 0x0001F078.toInt(), 0x0003E078.toInt(), 0x0003C000.toInt(), 0x0007C000.toInt(), 0x00078000.toInt(), 0x00078000.toInt(), 0x00070000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_normal_left",
            maneuverCode = BajajProtocol.ARROW_RAMP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x000F0038.toInt(), 0x001F0038.toInt(), 0x007F0038.toInt(), 0x01FC0038.toInt(), 0x07F80038.toInt(), 0x0FE00038.toInt(), 0x0FF80038.toInt(), 0x0FFF0038.toInt(), 0x0FFFE038.toInt(), 0x07FFFC38.toInt(), 0x07C7FE38.toInt(), 0x03E07F38.toInt(), 0x01E01FB8.toInt(), 0x01F007F8.toInt(), 0x00F003F8.toInt(), 0x00F801F8.toInt(), 0x006001F8.toInt(), 0x000000F8.toInt(), 0x00000078.toInt(), 0x00000078.toInt(), 0x00000078.toInt(), 0x00000078.toInt(), 0x00000038.toInt(), 0x00000038.toInt(), 0x00000038.toInt(), 0x00000038.toInt(), 0x00000038.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x000F0000.toInt(), 0x001F0000.toInt(), 0x007F0000.toInt(), 0x01FC0000.toInt(), 0x07F80000.toInt(), 0x0FE00000.toInt(), 0x0FF80000.toInt(), 0x0FFF0000.toInt(), 0x0FFFE000.toInt(), 0x07FFFC00.toInt(), 0x07C7FE00.toInt(), 0x03E07F00.toInt(), 0x01E01F80.toInt(), 0x01F007C0.toInt(), 0x00F003C0.toInt(), 0x00F801E0.toInt(), 0x006001F0.toInt(), 0x000000F0.toInt(), 0x00000078.toInt(), 0x00000078.toInt(), 0x00000078.toInt(), 0x00000078.toInt(), 0x00000038.toInt(), 0x00000038.toInt(), 0x00000038.toInt(), 0x00000038.toInt(), 0x00000038.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_normal_right",
            maneuverCode = BajajProtocol.ARROW_RAMP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00002000.toInt(), 0x1E007800.toInt(), 0x1E007C00.toInt(), 0x1E007F00.toInt(), 0x1E003FC0.toInt(), 0x1E000FE0.toInt(), 0x1E0003F8.toInt(), 0x1E001FF8.toInt(), 0x1E007FF8.toInt(), 0x1E07FFF0.toInt(), 0x1E1FFFF0.toInt(), 0x1E3FF1E0.toInt(), 0x1EFF03C0.toInt(), 0x1FF803C0.toInt(), 0x1FF00780.toInt(), 0x1FE00F80.toInt(), 0x1FC00F00.toInt(), 0x1F800200.toInt(), 0x1F800000.toInt(), 0x1F000000.toInt(), 0x1F000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00002000.toInt(), 0x00007800.toInt(), 0x00007C00.toInt(), 0x00007F00.toInt(), 0x00003FC0.toInt(), 0x00000FE0.toInt(), 0x000003F8.toInt(), 0x00001FF8.toInt(), 0x00007FF8.toInt(), 0x0007FFF0.toInt(), 0x001FFFF0.toInt(), 0x003FF1E0.toInt(), 0x00FF03C0.toInt(), 0x01F803C0.toInt(), 0x01F00780.toInt(), 0x03E00F80.toInt(), 0x07C00F00.toInt(), 0x07800200.toInt(), 0x0F800000.toInt(), 0x0F000000.toInt(), 0x0F000000.toInt(), 0x0E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x1E000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_sharp_left",
            maneuverCode = BajajProtocol.ARROW_SHARP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000380.toInt(), 0x00000FF0.toInt(), 0x00001FF8.toInt(), 0x00007FFC.toInt(), 0x00007EFC.toInt(), 0x0000F83C.toInt(), 0x0003F03C.toInt(), 0x0003E03C.toInt(), 0x3C0FC03C.toInt(), 0x3C0F803C.toInt(), 0x3C3F003C.toInt(), 0x3C3F003C.toInt(), 0x3C7C003C.toInt(), 0x3DF8003C.toInt(), 0x3DF0003C.toInt(), 0x3FE0003C.toInt(), 0x3FC0003C.toInt(), 0x3F80003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000380.toInt(), 0x00000FF0.toInt(), 0x00001FF8.toInt(), 0x00007FFC.toInt(), 0x00007EFC.toInt(), 0x0000F83C.toInt(), 0x0003F03C.toInt(), 0x0003E03C.toInt(), 0x3C0FC03C.toInt(), 0x3C0F803C.toInt(), 0x3C3F003C.toInt(), 0x3C3F003C.toInt(), 0x3C7C003C.toInt(), 0x3DF8003C.toInt(), 0x3DF0003C.toInt(), 0x3FE0003C.toInt(), 0x3FC0003C.toInt(), 0x3F80003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_sharp_right",
            maneuverCode = BajajProtocol.ARROW_SHARP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x01C00000.toInt(), 0x07F80000.toInt(), 0x0FFC0000.toInt(), 0x1FFE0000.toInt(), 0x1F3F0000.toInt(), 0x3E1F8000.toInt(), 0x3C0FC000.toInt(), 0x3C07E000.toInt(), 0x3C03F03C.toInt(), 0x3C01F83C.toInt(), 0x3C00FC3C.toInt(), 0x3C007E3C.toInt(), 0x3C003F3C.toInt(), 0x3C001FBC.toInt(), 0x3C000FFC.toInt(), 0x3C0007FC.toInt(), 0x3C0003FC.toInt(), 0x3C0001FC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C007FFC.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x01C00000.toInt(), 0x07F80000.toInt(), 0x0FFC0000.toInt(), 0x1FFE0000.toInt(), 0x1F3F0000.toInt(), 0x3E1F8000.toInt(), 0x3C0FC000.toInt(), 0x3C07E000.toInt(), 0x3C03F03C.toInt(), 0x3C01F83C.toInt(), 0x3C00FC3C.toInt(), 0x3C007E3C.toInt(), 0x3C003F3C.toInt(), 0x3C001FBC.toInt(), 0x3C000FFC.toInt(), 0x3C0007FC.toInt(), 0x3C0003FC.toInt(), 0x3C0001FC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C007FFC.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_slight_left",
            maneuverCode = BajajProtocol.ARROW_SLIGHT_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03F80000.toInt(), 0x03FC0000.toInt(), 0x03FE0000.toInt(), 0x03FF0000.toInt(), 0x03CF8000.toInt(), 0x03CFC000.toInt(), 0x03C3E000.toInt(), 0x03C3F000.toInt(), 0x03C0F800.toInt(), 0x03C0FC00.toInt(), 0x00007E00.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x00000780.toInt(), 0x000007C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03F80000.toInt(), 0x03FC0000.toInt(), 0x03FE0000.toInt(), 0x03FF0000.toInt(), 0x03CF8000.toInt(), 0x03CFC000.toInt(), 0x03C3E000.toInt(), 0x03C3F000.toInt(), 0x03C0F800.toInt(), 0x03C0FC00.toInt(), 0x00007E00.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x00000780.toInt(), 0x000007C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_slight_right",
            maneuverCode = BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0007FFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x00001FC0.toInt(), 0x00003FC0.toInt(), 0x00007FC0.toInt(), 0x0000FDC0.toInt(), 0x0001F9C0.toInt(), 0x0003F1C0.toInt(), 0x0007E1C0.toInt(), 0x000FC1C0.toInt(), 0x001F81C0.toInt(), 0x001F01C0.toInt(), 0x003E0000.toInt(), 0x007C0000.toInt(), 0x00780000.toInt(), 0x00F00000.toInt(), 0x01F00000.toInt(), 0x01E00000.toInt(), 0x01E00000.toInt(), 0x01C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0007FFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x00001FC0.toInt(), 0x00003FC0.toInt(), 0x00007FC0.toInt(), 0x0000FDC0.toInt(), 0x0001F9C0.toInt(), 0x0003F1C0.toInt(), 0x0007E1C0.toInt(), 0x000FC1C0.toInt(), 0x001F81C0.toInt(), 0x001F01C0.toInt(), 0x003E0000.toInt(), 0x007C0000.toInt(), 0x00780000.toInt(), 0x00F00000.toInt(), 0x01F00000.toInt(), 0x01E00000.toInt(), 0x01E00000.toInt(), 0x01C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_u_turn_left",
            maneuverCode = BajajProtocol.ARROW_UTURN_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0000FF00.toInt(), 0x0003FFC0.toInt(), 0x0007FFE0.toInt(), 0x000FE7F0.toInt(), 0x001F81F8.toInt(), 0x001E0078.toInt(), 0x003C007C.toInt(), 0x003C003C.toInt(), 0x007C003C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0878601C.toInt(), 0x1C78F01C.toInt(), 0x3F79F01C.toInt(), 0x1F7BF01C.toInt(), 0x0FFFE01C.toInt(), 0x07FFC01C.toInt(), 0x03FF801C.toInt(), 0x01FF001C.toInt(), 0x00FE001C.toInt(), 0x007C001C.toInt(), 0x0038001C.toInt(), 0x0010001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0000FF00.toInt(), 0x0003FFC0.toInt(), 0x0007FFE0.toInt(), 0x000FE7F0.toInt(), 0x001F81F8.toInt(), 0x001E0078.toInt(), 0x003C007C.toInt(), 0x003C003C.toInt(), 0x007C003C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0878601C.toInt(), 0x1C78F01C.toInt(), 0x3F79F01C.toInt(), 0x1F7BF01C.toInt(), 0x0FFFE01C.toInt(), 0x07FFC01C.toInt(), 0x03FF801C.toInt(), 0x01FF001C.toInt(), 0x00FE001C.toInt(), 0x007C001C.toInt(), 0x0038001C.toInt(), 0x0010001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_off_ramp_u_turn_right",
            maneuverCode = BajajProtocol.ARROW_UTURN_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00FF8000.toInt(), 0x01FFE000.toInt(), 0x03FFF000.toInt(), 0x07E3F800.toInt(), 0x0F80FC00.toInt(), 0x1F007C00.toInt(), 0x1E003E00.toInt(), 0x1E001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C021E18.toInt(), 0x3C071E3C.toInt(), 0x3C0F9E7C.toInt(), 0x3C07DEFC.toInt(), 0x3C03FFF8.toInt(), 0x3C01FFF0.toInt(), 0x3C00FFE0.toInt(), 0x3C007FC0.toInt(), 0x3C003F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000C00.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00FF8000.toInt(), 0x01FFE000.toInt(), 0x03FFF000.toInt(), 0x07E3F800.toInt(), 0x0F80FC00.toInt(), 0x1F007C00.toInt(), 0x1E003E00.toInt(), 0x1E001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C021E18.toInt(), 0x3C071E3C.toInt(), 0x3C0F9E7C.toInt(), 0x3C07DEFC.toInt(), 0x3C03FFF8.toInt(), 0x3C01FFF0.toInt(), 0x3C00FFE0.toInt(), 0x3C007FC0.toInt(), 0x3C003F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000C00.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_keep_left",
            maneuverCode = BajajProtocol.ARROW_KEEP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00070.toInt(), 0x0FF800F8.toInt(), 0x0FFC01F8.toInt(), 0x0F7E03F0.toInt(), 0x0F3F07E0.toInt(), 0x0F1F0FC0.toInt(), 0x0F0F8F80.toInt(), 0x0F07DF00.toInt(), 0x0F03FE00.toInt(), 0x0001FC00.toInt(), 0x0001FC00.toInt(), 0x0001FC00.toInt(), 0x0000F800.toInt(), 0x0000F800.toInt(), 0x0000F800.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00000.toInt(), 0x0FF80000.toInt(), 0x0FFC0000.toInt(), 0x0F7E0000.toInt(), 0x0F3F0000.toInt(), 0x0F1F0000.toInt(), 0x0F0F8000.toInt(), 0x0F07C000.toInt(), 0x0F03C000.toInt(), 0x0001E000.toInt(), 0x0001E000.toInt(), 0x0001F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_keep_right",
            maneuverCode = BajajProtocol.ARROW_KEEP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x070007F8.toInt(), 0x0F000FF8.toInt(), 0x0F801FF8.toInt(), 0x07E03E78.toInt(), 0x03E07E78.toInt(), 0x01F0FC78.toInt(), 0x00F9F878.toInt(), 0x007DF078.toInt(), 0x007FE078.toInt(), 0x003FC000.toInt(), 0x001FC000.toInt(), 0x001F8000.toInt(), 0x001F8000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x000007F8.toInt(), 0x00000FF8.toInt(), 0x00001FF8.toInt(), 0x00003E78.toInt(), 0x00007E78.toInt(), 0x0000FC78.toInt(), 0x0001F878.toInt(), 0x0001F078.toInt(), 0x0003E078.toInt(), 0x0003C000.toInt(), 0x0007C000.toInt(), 0x00078000.toInt(), 0x00078000.toInt(), 0x00070000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_normal_left",
            maneuverCode = BajajProtocol.ARROW_RAMP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00300000.toInt(), 0x00780000.toInt(), 0x00F80000.toInt(), 0x01F00000.toInt(), 0x03E00000.toInt(), 0x07C00000.toInt(), 0x0F800000.toInt(), 0x1FFFFFE0.toInt(), 0x3FFFFFF0.toInt(), 0x1FFFFFF8.toInt(), 0x0F8000FC.toInt(), 0x07C0003C.toInt(), 0x03E0003C.toInt(), 0x01F0001C.toInt(), 0x00F8001C.toInt(), 0x0078001C.toInt(), 0x0030001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00300000.toInt(), 0x00780000.toInt(), 0x00F80000.toInt(), 0x01F00000.toInt(), 0x03E00000.toInt(), 0x07C00000.toInt(), 0x0F800000.toInt(), 0x1FFFFFE0.toInt(), 0x3FFFFFF0.toInt(), 0x1FFFFFF8.toInt(), 0x0F8000FC.toInt(), 0x07C0003C.toInt(), 0x03E0003C.toInt(), 0x01F0001C.toInt(), 0x00F8001C.toInt(), 0x0078001C.toInt(), 0x0030001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_normal_right",
            maneuverCode = BajajProtocol.ARROW_RAMP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000600.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x000007C0.toInt(), 0x000003F0.toInt(), 0x000001F8.toInt(), 0x03FFFFFC.toInt(), 0x0FFFFFFC.toInt(), 0x0FFFFFFC.toInt(), 0x1F0001F8.toInt(), 0x1E0003F0.toInt(), 0x3C0007C0.toInt(), 0x3C000F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000600.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000600.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x000007C0.toInt(), 0x000003F0.toInt(), 0x000001F8.toInt(), 0x03FFFFFC.toInt(), 0x0FFFFFFC.toInt(), 0x0FFFFFFC.toInt(), 0x1F0001F8.toInt(), 0x1E0003F0.toInt(), 0x3C0007C0.toInt(), 0x3C000F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000600.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_sharp_left",
            maneuverCode = BajajProtocol.ARROW_SHARP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000380.toInt(), 0x00000FF0.toInt(), 0x00001FF8.toInt(), 0x00007FFC.toInt(), 0x00007EFC.toInt(), 0x0000F83C.toInt(), 0x0003F03C.toInt(), 0x0003E03C.toInt(), 0x3C0FC03C.toInt(), 0x3C0F803C.toInt(), 0x3C3F003C.toInt(), 0x3C3F003C.toInt(), 0x3C7C003C.toInt(), 0x3DF8003C.toInt(), 0x3DF0003C.toInt(), 0x3FE0003C.toInt(), 0x3FC0003C.toInt(), 0x3F80003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000380.toInt(), 0x00000FF0.toInt(), 0x00001FF8.toInt(), 0x00007FFC.toInt(), 0x00007EFC.toInt(), 0x0000F83C.toInt(), 0x0003F03C.toInt(), 0x0003E03C.toInt(), 0x3C0FC03C.toInt(), 0x3C0F803C.toInt(), 0x3C3F003C.toInt(), 0x3C3F003C.toInt(), 0x3C7C003C.toInt(), 0x3DF8003C.toInt(), 0x3DF0003C.toInt(), 0x3FE0003C.toInt(), 0x3FC0003C.toInt(), 0x3F80003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_sharp_right",
            maneuverCode = BajajProtocol.ARROW_SHARP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x01C00000.toInt(), 0x07F80000.toInt(), 0x0FFC0000.toInt(), 0x1FFE0000.toInt(), 0x1F3F0000.toInt(), 0x3E1F8000.toInt(), 0x3C0FC000.toInt(), 0x3C07E000.toInt(), 0x3C03F03C.toInt(), 0x3C01F83C.toInt(), 0x3C00FC3C.toInt(), 0x3C007E3C.toInt(), 0x3C003F3C.toInt(), 0x3C001FBC.toInt(), 0x3C000FFC.toInt(), 0x3C0007FC.toInt(), 0x3C0003FC.toInt(), 0x3C0001FC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C007FFC.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x01C00000.toInt(), 0x07F80000.toInt(), 0x0FFC0000.toInt(), 0x1FFE0000.toInt(), 0x1F3F0000.toInt(), 0x3E1F8000.toInt(), 0x3C0FC000.toInt(), 0x3C07E000.toInt(), 0x3C03F03C.toInt(), 0x3C01F83C.toInt(), 0x3C00FC3C.toInt(), 0x3C007E3C.toInt(), 0x3C003F3C.toInt(), 0x3C001FBC.toInt(), 0x3C000FFC.toInt(), 0x3C0007FC.toInt(), 0x3C0003FC.toInt(), 0x3C0001FC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C007FFC.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_slight_left",
            maneuverCode = BajajProtocol.ARROW_SLIGHT_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03F80000.toInt(), 0x03FC0000.toInt(), 0x03FE0000.toInt(), 0x03FF0000.toInt(), 0x03CF8000.toInt(), 0x03CFC000.toInt(), 0x03C3E000.toInt(), 0x03C3F000.toInt(), 0x03C0F800.toInt(), 0x03C0FC00.toInt(), 0x00007E00.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x00000780.toInt(), 0x000007C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03F80000.toInt(), 0x03FC0000.toInt(), 0x03FE0000.toInt(), 0x03FF0000.toInt(), 0x03CF8000.toInt(), 0x03CFC000.toInt(), 0x03C3E000.toInt(), 0x03C3F000.toInt(), 0x03C0F800.toInt(), 0x03C0FC00.toInt(), 0x00007E00.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x00000780.toInt(), 0x000007C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_slight_right",
            maneuverCode = BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0007FFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x00001FC0.toInt(), 0x00003FC0.toInt(), 0x00007FC0.toInt(), 0x0000FDC0.toInt(), 0x0001F9C0.toInt(), 0x0003F1C0.toInt(), 0x0007E1C0.toInt(), 0x000FC1C0.toInt(), 0x001F81C0.toInt(), 0x001F01C0.toInt(), 0x003E0000.toInt(), 0x007C0000.toInt(), 0x00780000.toInt(), 0x00F00000.toInt(), 0x01F00000.toInt(), 0x01E00000.toInt(), 0x01E00000.toInt(), 0x01C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0007FFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x00001FC0.toInt(), 0x00003FC0.toInt(), 0x00007FC0.toInt(), 0x0000FDC0.toInt(), 0x0001F9C0.toInt(), 0x0003F1C0.toInt(), 0x0007E1C0.toInt(), 0x000FC1C0.toInt(), 0x001F81C0.toInt(), 0x001F01C0.toInt(), 0x003E0000.toInt(), 0x007C0000.toInt(), 0x00780000.toInt(), 0x00F00000.toInt(), 0x01F00000.toInt(), 0x01E00000.toInt(), 0x01E00000.toInt(), 0x01C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_u_turn_left",
            maneuverCode = BajajProtocol.ARROW_UTURN_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0000FF00.toInt(), 0x0003FFC0.toInt(), 0x0007FFE0.toInt(), 0x000FE7F0.toInt(), 0x001F81F8.toInt(), 0x001E0078.toInt(), 0x003C007C.toInt(), 0x003C003C.toInt(), 0x007C003C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0878601C.toInt(), 0x1C78F01C.toInt(), 0x3F79F01C.toInt(), 0x1F7BF01C.toInt(), 0x0FFFE01C.toInt(), 0x07FFC01C.toInt(), 0x03FF801C.toInt(), 0x01FF001C.toInt(), 0x00FE001C.toInt(), 0x007C001C.toInt(), 0x0038001C.toInt(), 0x0010001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0000FF00.toInt(), 0x0003FFC0.toInt(), 0x0007FFE0.toInt(), 0x000FE7F0.toInt(), 0x001F81F8.toInt(), 0x001E0078.toInt(), 0x003C007C.toInt(), 0x003C003C.toInt(), 0x007C003C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0878601C.toInt(), 0x1C78F01C.toInt(), 0x3F79F01C.toInt(), 0x1F7BF01C.toInt(), 0x0FFFE01C.toInt(), 0x07FFC01C.toInt(), 0x03FF801C.toInt(), 0x01FF001C.toInt(), 0x00FE001C.toInt(), 0x007C001C.toInt(), 0x0038001C.toInt(), 0x0010001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_on_ramp_u_turn_right",
            maneuverCode = BajajProtocol.ARROW_UTURN_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00FF8000.toInt(), 0x01FFE000.toInt(), 0x03FFF000.toInt(), 0x07E3F800.toInt(), 0x0F80FC00.toInt(), 0x1F007C00.toInt(), 0x1E003E00.toInt(), 0x1E001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C021E18.toInt(), 0x3C071E3C.toInt(), 0x3C0F9E7C.toInt(), 0x3C07DEFC.toInt(), 0x3C03FFF8.toInt(), 0x3C01FFF0.toInt(), 0x3C00FFE0.toInt(), 0x3C007FC0.toInt(), 0x3C003F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000C00.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00FF8000.toInt(), 0x01FFE000.toInt(), 0x03FFF000.toInt(), 0x07E3F800.toInt(), 0x0F80FC00.toInt(), 0x1F007C00.toInt(), 0x1E003E00.toInt(), 0x1E001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C021E18.toInt(), 0x3C071E3C.toInt(), 0x3C0F9E7C.toInt(), 0x3C07DEFC.toInt(), 0x3C03FFF8.toInt(), 0x3C01FFF0.toInt(), 0x3C00FFE0.toInt(), 0x3C007FC0.toInt(), 0x3C003F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000C00.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_ccw",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000600.toInt(), 0x001E0F00.toInt(), 0x00FFDF80.toInt(), 0x03FFFFC0.toInt(), 0x07FFFFE0.toInt(), 0x0FC1FFE0.toInt(), 0x0F81FFF8.toInt(), 0x1F03EFFC.toInt(), 0x1E07CF7C.toInt(), 0x1C038F3C.toInt(), 0x3C010F18.toInt(), 0x3C000F00.toInt(), 0x3C000F00.toInt(), 0x3C000F00.toInt(), 0x1E001E00.toInt(), 0x1E001E00.toInt(), 0x1F003E00.toInt(), 0x0F807C00.toInt(), 0x0FC1F800.toInt(), 0x03FFF000.toInt(), 0x01FFE000.toInt(), 0x007F8000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000600.toInt(), 0x00000F00.toInt(), 0x00001F80.toInt(), 0x00003FC0.toInt(), 0x00007FE0.toInt(), 0x0000FFE0.toInt(), 0x0001FFF8.toInt(), 0x0003EFFC.toInt(), 0x0007CF7C.toInt(), 0x00038F3C.toInt(), 0x00010F18.toInt(), 0x00000F00.toInt(), 0x00000F00.toInt(), 0x00000F00.toInt(), 0x00001E00.toInt(), 0x00001E00.toInt(), 0x00003E00.toInt(), 0x00007C00.toInt(), 0x0001F800.toInt(), 0x001FF000.toInt(), 0x001FE000.toInt(), 0x001F8000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_ccw_normal_left",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 6,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00700380.toInt(), 0x00F01FE0.toInt(), 0x01F03FF0.toInt(), 0x03E07FF8.toInt(), 0x07C0783C.toInt(), 0x0F80F03C.toInt(), 0x1FFFE01C.toInt(), 0x3FFFE01C.toInt(), 0x1FFFF01C.toInt(), 0x0F80F03C.toInt(), 0x07C0783C.toInt(), 0x03E07FF8.toInt(), 0x01F03FF0.toInt(), 0x00F01FE0.toInt(), 0x00700380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00700380.toInt(), 0x00F01FE0.toInt(), 0x01F03FF0.toInt(), 0x03E07FF8.toInt(), 0x07C0783C.toInt(), 0x0F80F03C.toInt(), 0x1FFFE01C.toInt(), 0x3FFFE01C.toInt(), 0x1FFFE01C.toInt(), 0x0F80003C.toInt(), 0x07C0003C.toInt(), 0x03E003F8.toInt(), 0x01F003F0.toInt(), 0x00F003E0.toInt(), 0x00700380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_ccw_normal_right",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 2,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00E00700.toInt(), 0x03F80F80.toInt(), 0x0FFE07C0.toInt(), 0x0FFE03C0.toInt(), 0x1E0F01E0.toInt(), 0x1C0700F0.toInt(), 0x3C07FFFC.toInt(), 0x3C07FFFC.toInt(), 0x3C07FFF8.toInt(), 0x1C0700F0.toInt(), 0x1E0F01E0.toInt(), 0x0FFE03C0.toInt(), 0x0FFE07C0.toInt(), 0x03F80F80.toInt(), 0x00E00700.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000700.toInt(), 0x00000F80.toInt(), 0x000007C0.toInt(), 0x000003C0.toInt(), 0x000001E0.toInt(), 0x000000F0.toInt(), 0x0007FFFC.toInt(), 0x0007FFFC.toInt(), 0x0007FFF8.toInt(), 0x000700F0.toInt(), 0x000F01E0.toInt(), 0x00FE03C0.toInt(), 0x00FE07C0.toInt(), 0x00F80F80.toInt(), 0x00E00700.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_ccw_sharp_left",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 7,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00001E00.toInt(), 0x00007F80.toInt(), 0x0001FFE0.toInt(), 0x0003FFF0.toInt(), 0x0007F3F8.toInt(), 0x0007C0F8.toInt(), 0x0007807C.toInt(), 0x000F803C.toInt(), 0x000F003C.toInt(), 0x000F003C.toInt(), 0x000F003C.toInt(), 0x0007803C.toInt(), 0x0007C07C.toInt(), 0x1C07E0F8.toInt(), 0x3C07FFF8.toInt(), 0x3C0FFFF0.toInt(), 0x3C1FFFE0.toInt(), 0x3C3F7FC0.toInt(), 0x3C7E03C0.toInt(), 0x3CFC03C0.toInt(), 0x3DF803C0.toInt(), 0x3FF003C0.toInt(), 0x3FE003C0.toInt(), 0x3FC003C0.toInt(), 0x3FFF83C0.toInt(), 0x3FFF83C0.toInt(), 0x3FFF83C0.toInt(), 0x3FFF83C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00001E00.toInt(), 0x00007F80.toInt(), 0x0001FFE0.toInt(), 0x0003FFF0.toInt(), 0x0007F3F8.toInt(), 0x0007C0F8.toInt(), 0x0007807C.toInt(), 0x000F803C.toInt(), 0x000F003C.toInt(), 0x000F003C.toInt(), 0x000F003C.toInt(), 0x0007803C.toInt(), 0x0007C07C.toInt(), 0x1C07C0F8.toInt(), 0x3C07E3F8.toInt(), 0x3C0FC3F0.toInt(), 0x3C1F83E0.toInt(), 0x3C3F03C0.toInt(), 0x3C7E03C0.toInt(), 0x3CFC03C0.toInt(), 0x3DF803C0.toInt(), 0x3FF003C0.toInt(), 0x3FE003C0.toInt(), 0x3FC003C0.toInt(), 0x3FFF83C0.toInt(), 0x3FFF83C0.toInt(), 0x3FFF83C0.toInt(), 0x3FFF83C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_ccw_sharp_right",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 1,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00780000.toInt(), 0x01FE0000.toInt(), 0x07FFC000.toInt(), 0x0FFFC000.toInt(), 0x0FC7E000.toInt(), 0x1F03F000.toInt(), 0x1E01F000.toInt(), 0x3E00F000.toInt(), 0x3C00F000.toInt(), 0x3C00F000.toInt(), 0x3C00F000.toInt(), 0x1E00F000.toInt(), 0x1F01F000.toInt(), 0x0F87E01C.toInt(), 0x0FFFF03C.toInt(), 0x0FFFF03C.toInt(), 0x03FFFC3C.toInt(), 0x01FEFC3C.toInt(), 0x00F03F3C.toInt(), 0x00F03FBC.toInt(), 0x00F00FFC.toInt(), 0x00F00FFC.toInt(), 0x00F007FC.toInt(), 0x00F003FC.toInt(), 0x00F0FFFC.toInt(), 0x00F1FFFC.toInt(), 0x00F1FFFC.toInt(), 0x00F1FFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0001C000.toInt(), 0x0007E01C.toInt(), 0x00FFF03C.toInt(), 0x00FFF03C.toInt(), 0x00FFFC3C.toInt(), 0x00FEFC3C.toInt(), 0x00F03F3C.toInt(), 0x00F03FBC.toInt(), 0x00F00FFC.toInt(), 0x00F00FFC.toInt(), 0x00F007FC.toInt(), 0x00F003FC.toInt(), 0x00F0FFFC.toInt(), 0x00F1FFFC.toInt(), 0x00F1FFFC.toInt(), 0x00F1FFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_ccw_slight_left",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 5,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00000.toInt(), 0x0FF80000.toInt(), 0x0FFC0000.toInt(), 0x0F7E7E00.toInt(), 0x0F3FFF80.toInt(), 0x0F1FFFC0.toInt(), 0x0F0FFFE0.toInt(), 0x0F07C1F0.toInt(), 0x0F0F81F0.toInt(), 0x000F00F0.toInt(), 0x000F0078.toInt(), 0x000F0078.toInt(), 0x000F0078.toInt(), 0x000F00F8.toInt(), 0x000F80F0.toInt(), 0x000F81F0.toInt(), 0x0007FFE0.toInt(), 0x0003FFC0.toInt(), 0x0001FF80.toInt(), 0x00007E00.toInt(), 0x00003C00.toInt(), 0x00003C00.toInt(), 0x00003C00.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0FFF8000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FFFC000.toInt(), 0x0FE00000.toInt(), 0x0FF00000.toInt(), 0x0FF80000.toInt(), 0x0FFC0000.toInt(), 0x0F7E7E00.toInt(), 0x0F3FFF80.toInt(), 0x0F1FFFC0.toInt(), 0x0F0FFFE0.toInt(), 0x0F07C1F0.toInt(), 0x0F0381F0.toInt(), 0x000000F0.toInt(), 0x00000078.toInt(), 0x00000078.toInt(), 0x00000078.toInt(), 0x000000F8.toInt(), 0x000000F0.toInt(), 0x000001F0.toInt(), 0x00001FE0.toInt(), 0x00003FC0.toInt(), 0x00003F80.toInt(), 0x00003E00.toInt(), 0x00003C00.toInt(), 0x00003C00.toInt(), 0x00003C00.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_ccw_slight_right",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 3,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0003FFF0.toInt(), 0x0003FFF0.toInt(), 0x0003FFF0.toInt(), 0x0003FFF0.toInt(), 0x000007F0.toInt(), 0x000007F0.toInt(), 0x00000FF0.toInt(), 0x00001FF0.toInt(), 0x003F3EF0.toInt(), 0x007FFCF0.toInt(), 0x01FFF8F0.toInt(), 0x01FFF8F0.toInt(), 0x03E0F8F0.toInt(), 0x07C0F8F0.toInt(), 0x07807800.toInt(), 0x07803C00.toInt(), 0x07803C00.toInt(), 0x07803C00.toInt(), 0x07807C00.toInt(), 0x07C07800.toInt(), 0x07C0F800.toInt(), 0x03FFF000.toInt(), 0x01FFE000.toInt(), 0x00FFC000.toInt(), 0x003F0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0003FFF0.toInt(), 0x0003FFF0.toInt(), 0x0003FFF0.toInt(), 0x0003FFF0.toInt(), 0x000007F0.toInt(), 0x000007F0.toInt(), 0x00000FF0.toInt(), 0x00001FF0.toInt(), 0x00003EF0.toInt(), 0x00007CF0.toInt(), 0x0000F8F0.toInt(), 0x0000F8F0.toInt(), 0x0000F8F0.toInt(), 0x0000F8F0.toInt(), 0x00007800.toInt(), 0x00003C00.toInt(), 0x00003C00.toInt(), 0x00003C00.toInt(), 0x00007C00.toInt(), 0x00007800.toInt(), 0x0000F800.toInt(), 0x000FF000.toInt(), 0x001FE000.toInt(), 0x001FC000.toInt(), 0x001F0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_ccw_straight",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 4,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007DDF00.toInt(), 0x00F9CF00.toInt(), 0x0071C700.toInt(), 0x0021C200.toInt(), 0x0007F000.toInt(), 0x001FF800.toInt(), 0x001FFC00.toInt(), 0x003C3E00.toInt(), 0x003C1E00.toInt(), 0x00780E00.toInt(), 0x00700F00.toInt(), 0x00700F00.toInt(), 0x00780F00.toInt(), 0x00780E00.toInt(), 0x003C1E00.toInt(), 0x003FFC00.toInt(), 0x001FFC00.toInt(), 0x000FF000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007DDF00.toInt(), 0x00F9CF00.toInt(), 0x0071C700.toInt(), 0x0021C200.toInt(), 0x0001F000.toInt(), 0x0001F800.toInt(), 0x0001FC00.toInt(), 0x00003E00.toInt(), 0x00001E00.toInt(), 0x00000E00.toInt(), 0x00000F00.toInt(), 0x00000F00.toInt(), 0x00000F00.toInt(), 0x00000E00.toInt(), 0x00001E00.toInt(), 0x0001FC00.toInt(), 0x0001FC00.toInt(), 0x0001F000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_ccw_u_turn",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 7,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0000F000.toInt(), 0x0003FE00.toInt(), 0x0007FF00.toInt(), 0x000FFF00.toInt(), 0x001F0F80.toInt(), 0x003E07C0.toInt(), 0x003C03C0.toInt(), 0x003C01C0.toInt(), 0x003C01C0.toInt(), 0x003C01C0.toInt(), 0x003C03C0.toInt(), 0x001E07C0.toInt(), 0x001F8F80.toInt(), 0x000F9F00.toInt(), 0x00079F00.toInt(), 0x00079800.toInt(), 0x00079000.toInt(), 0x01C78600.toInt(), 0x03E78F00.toInt(), 0x03F79F00.toInt(), 0x01FFBE00.toInt(), 0x00FFFC00.toInt(), 0x007FF800.toInt(), 0x003FF200.toInt(), 0x001FE600.toInt(), 0x000FCE00.toInt(), 0x00079E00.toInt(), 0x00031E00.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0000F000.toInt(), 0x0003FE00.toInt(), 0x0007FF00.toInt(), 0x000FFF00.toInt(), 0x001F0F80.toInt(), 0x003E07C0.toInt(), 0x003C03C0.toInt(), 0x003C01C0.toInt(), 0x003C01C0.toInt(), 0x003C01C0.toInt(), 0x003C03C0.toInt(), 0x001E07C0.toInt(), 0x001F8F80.toInt(), 0x000F9F00.toInt(), 0x00079F00.toInt(), 0x00079800.toInt(), 0x00079000.toInt(), 0x01C78600.toInt(), 0x03E78F00.toInt(), 0x03F79F00.toInt(), 0x01FFBE00.toInt(), 0x00FFFC00.toInt(), 0x007FF800.toInt(), 0x003FF200.toInt(), 0x001FE600.toInt(), 0x000FCE00.toInt(), 0x00079E00.toInt(), 0x00031E00.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_cw",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00300000.toInt(), 0x00783C00.toInt(), 0x00FDFF80.toInt(), 0x01FFFFC0.toInt(), 0x03FFFFE0.toInt(), 0x07FF83F0.toInt(), 0x0FFFC0F8.toInt(), 0x1F7FE078.toInt(), 0x3E7BE03C.toInt(), 0x1C79E03C.toInt(), 0x0878C01C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0078003C.toInt(), 0x0078003C.toInt(), 0x003C003C.toInt(), 0x003C0078.toInt(), 0x003E00F8.toInt(), 0x001F83F0.toInt(), 0x000FFFE0.toInt(), 0x0003FFC0.toInt(), 0x0001FF00.toInt(), 0x00003C00.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00300000.toInt(), 0x00780000.toInt(), 0x00FC0000.toInt(), 0x01FE0000.toInt(), 0x03FF0000.toInt(), 0x07FF0000.toInt(), 0x0FFFC000.toInt(), 0x1F7FE000.toInt(), 0x3E7BE000.toInt(), 0x1C79E000.toInt(), 0x0878C000.toInt(), 0x00780000.toInt(), 0x00780000.toInt(), 0x00780000.toInt(), 0x00780000.toInt(), 0x003C0000.toInt(), 0x003C0000.toInt(), 0x003E0000.toInt(), 0x001F8000.toInt(), 0x000FF800.toInt(), 0x0003F800.toInt(), 0x0001F800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_cw_normal_left",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 2,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00700380.toInt(), 0x00F01FE0.toInt(), 0x01F03FF0.toInt(), 0x03E07FF8.toInt(), 0x07C0783C.toInt(), 0x0F80F03C.toInt(), 0x1FFFE01C.toInt(), 0x3FFFE01C.toInt(), 0x1FFFF01C.toInt(), 0x0F80F03C.toInt(), 0x07C0783C.toInt(), 0x03E07FF8.toInt(), 0x01F03FF0.toInt(), 0x00F01FE0.toInt(), 0x00700380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00700000.toInt(), 0x00F00000.toInt(), 0x01F00000.toInt(), 0x03E00000.toInt(), 0x07C00000.toInt(), 0x0F800000.toInt(), 0x1FFFE000.toInt(), 0x3FFFE000.toInt(), 0x1FFFF000.toInt(), 0x0F80F000.toInt(), 0x07C07800.toInt(), 0x03E07F80.toInt(), 0x01F03F80.toInt(), 0x00F01F80.toInt(), 0x00700380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000380.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_cw_normal_right",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 6,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00E00700.toInt(), 0x03F80F80.toInt(), 0x0FFE07C0.toInt(), 0x0FFE03C0.toInt(), 0x1E0F01E0.toInt(), 0x1C0700F0.toInt(), 0x3C07FFFC.toInt(), 0x3C07FFFC.toInt(), 0x3C07FFF8.toInt(), 0x1C0700F0.toInt(), 0x1E0F01E0.toInt(), 0x0FFE03C0.toInt(), 0x0FFE07C0.toInt(), 0x03F80F80.toInt(), 0x00E00700.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00E00700.toInt(), 0x03F80F80.toInt(), 0x0FFE07C0.toInt(), 0x0FFE03C0.toInt(), 0x1E0F01E0.toInt(), 0x1C0700F0.toInt(), 0x3C07FFFC.toInt(), 0x3C07FFFC.toInt(), 0x3C07FFF8.toInt(), 0x1C0000F0.toInt(), 0x1E0001E0.toInt(), 0x0FE003C0.toInt(), 0x0FE007C0.toInt(), 0x03E00F80.toInt(), 0x00E00700.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00E00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_cw_sharp_left",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 1,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00001E00.toInt(), 0x00007F80.toInt(), 0x0001FFE0.toInt(), 0x0003FFF0.toInt(), 0x0007F3F8.toInt(), 0x0007C0F8.toInt(), 0x0007807C.toInt(), 0x000F803C.toInt(), 0x000F003C.toInt(), 0x000F003C.toInt(), 0x000F003C.toInt(), 0x0007803C.toInt(), 0x0007C07C.toInt(), 0x1C07E0F8.toInt(), 0x3C07FFF8.toInt(), 0x3C0FFFF0.toInt(), 0x3C1FFFE0.toInt(), 0x3C3F7F80.toInt(), 0x3C7E0F80.toInt(), 0x3CFC0F80.toInt(), 0x3DF80F80.toInt(), 0x3FF00F80.toInt(), 0x3FE00F80.toInt(), 0x3FC00F80.toInt(), 0x3FFF8F80.toInt(), 0x3FFF8F80.toInt(), 0x3FFF8F80.toInt(), 0x3FFF8F80.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0001C000.toInt(), 0x1C03E000.toInt(), 0x3C07FF00.toInt(), 0x3C0FFF80.toInt(), 0x3C1FFF80.toInt(), 0x3C3F7F80.toInt(), 0x3C7E0F80.toInt(), 0x3CFC0F80.toInt(), 0x3DF80F80.toInt(), 0x3FF00F80.toInt(), 0x3FE00F80.toInt(), 0x3FC00F80.toInt(), 0x3FFF8F80.toInt(), 0x3FFF8F80.toInt(), 0x3FFF8F80.toInt(), 0x3FFF8F80.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_cw_sharp_right",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 7,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00780000.toInt(), 0x01FE0000.toInt(), 0x07FFC000.toInt(), 0x0FFFC000.toInt(), 0x0FC7E000.toInt(), 0x1F03F000.toInt(), 0x1E01F000.toInt(), 0x3E00F000.toInt(), 0x3C00F000.toInt(), 0x3C00F000.toInt(), 0x3C00F000.toInt(), 0x1E01F000.toInt(), 0x1F01F000.toInt(), 0x0F83E01C.toInt(), 0x0FFFF03C.toInt(), 0x0FFFF03C.toInt(), 0x03FFFC3C.toInt(), 0x01FEFC3C.toInt(), 0x01E03F3C.toInt(), 0x01E03FBC.toInt(), 0x01E00FFC.toInt(), 0x01E00FFC.toInt(), 0x01E007FC.toInt(), 0x01E003FC.toInt(), 0x01E0FFFC.toInt(), 0x01E1FFFC.toInt(), 0x01E1FFFC.toInt(), 0x01E1FFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00780000.toInt(), 0x01FE0000.toInt(), 0x07FFC000.toInt(), 0x0FFFC000.toInt(), 0x0FC7E000.toInt(), 0x1F03F000.toInt(), 0x1E01F000.toInt(), 0x3E00F000.toInt(), 0x3C00F000.toInt(), 0x3C00F000.toInt(), 0x3C00F000.toInt(), 0x1E01F000.toInt(), 0x1F01F000.toInt(), 0x0F83E01C.toInt(), 0x0FE3F03C.toInt(), 0x0FE3F03C.toInt(), 0x03E1FC3C.toInt(), 0x01E0FC3C.toInt(), 0x01E03F3C.toInt(), 0x01E03FBC.toInt(), 0x01E00FFC.toInt(), 0x01E00FFC.toInt(), 0x01E007FC.toInt(), 0x01E003FC.toInt(), 0x01E0FFFC.toInt(), 0x01E1FFFC.toInt(), 0x01E1FFFC.toInt(), 0x01E1FFFC.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_cw_slight_left",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 3,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x07FFC000.toInt(), 0x07FFE000.toInt(), 0x07FFE000.toInt(), 0x07FFE000.toInt(), 0x07E00000.toInt(), 0x07F00000.toInt(), 0x07F80000.toInt(), 0x07FC0000.toInt(), 0x07BEFE00.toInt(), 0x07BFFF00.toInt(), 0x079FFFC0.toInt(), 0x078FFFC0.toInt(), 0x078F83E0.toInt(), 0x078F01E0.toInt(), 0x001E00F0.toInt(), 0x001E00F0.toInt(), 0x001E00F0.toInt(), 0x001E00F0.toInt(), 0x001E00F0.toInt(), 0x001F01F0.toInt(), 0x000F83E0.toInt(), 0x000FFFC0.toInt(), 0x0007FFC0.toInt(), 0x0003FF00.toInt(), 0x0000FE00.toInt(), 0x00007800.toInt(), 0x00007800.toInt(), 0x00007800.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x07FFC000.toInt(), 0x07FFE000.toInt(), 0x07FFE000.toInt(), 0x07FFE000.toInt(), 0x07E00000.toInt(), 0x07F00000.toInt(), 0x07F80000.toInt(), 0x07FC0000.toInt(), 0x07BE0000.toInt(), 0x07BF0000.toInt(), 0x079F8000.toInt(), 0x078F8000.toInt(), 0x078F8000.toInt(), 0x078F0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001F0000.toInt(), 0x000F8000.toInt(), 0x000FF800.toInt(), 0x0007F800.toInt(), 0x0003F800.toInt(), 0x0000F800.toInt(), 0x00007800.toInt(), 0x00007800.toInt(), 0x00007800.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_cw_slight_right",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 5,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x000007F8.toInt(), 0x00000FF8.toInt(), 0x00001F78.toInt(), 0x007F7E78.toInt(), 0x00FFFE78.toInt(), 0x03FFF878.toInt(), 0x03FFF878.toInt(), 0x07C3F078.toInt(), 0x0780F078.toInt(), 0x0F007800.toInt(), 0x0F007800.toInt(), 0x0F007800.toInt(), 0x0F007800.toInt(), 0x0F007800.toInt(), 0x0F80F800.toInt(), 0x07C1F000.toInt(), 0x07FFE000.toInt(), 0x03FFE000.toInt(), 0x01FF8000.toInt(), 0x007F0000.toInt(), 0x003C0000.toInt(), 0x003C0000.toInt(), 0x003C0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x0001FFF8.toInt(), 0x000003F8.toInt(), 0x000007F8.toInt(), 0x00000FF8.toInt(), 0x00001F78.toInt(), 0x007F7E78.toInt(), 0x00FFFE78.toInt(), 0x03FFF878.toInt(), 0x03FFF878.toInt(), 0x07C3E078.toInt(), 0x0780E078.toInt(), 0x0F000000.toInt(), 0x0F000000.toInt(), 0x0F000000.toInt(), 0x0F000000.toInt(), 0x0F000000.toInt(), 0x0F800000.toInt(), 0x07C00000.toInt(), 0x07FC0000.toInt(), 0x03FC0000.toInt(), 0x01FC0000.toInt(), 0x007C0000.toInt(), 0x003C0000.toInt(), 0x003C0000.toInt(), 0x003C0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_cw_straight",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 4,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007DDF00.toInt(), 0x00F9CF00.toInt(), 0x0071C700.toInt(), 0x0021C200.toInt(), 0x0007F000.toInt(), 0x001FF800.toInt(), 0x001FFC00.toInt(), 0x003C3E00.toInt(), 0x003C1E00.toInt(), 0x00780E00.toInt(), 0x00700F00.toInt(), 0x00700F00.toInt(), 0x00780F00.toInt(), 0x00780E00.toInt(), 0x003C1E00.toInt(), 0x003FFC00.toInt(), 0x001FFC00.toInt(), 0x000FF000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007DDF00.toInt(), 0x00F9CF00.toInt(), 0x0071C700.toInt(), 0x0021C200.toInt(), 0x0007C000.toInt(), 0x001FC000.toInt(), 0x001FC000.toInt(), 0x003C0000.toInt(), 0x003C0000.toInt(), 0x00780000.toInt(), 0x00700000.toInt(), 0x00700000.toInt(), 0x00780000.toInt(), 0x00780000.toInt(), 0x003C0000.toInt(), 0x003FC000.toInt(), 0x001FC000.toInt(), 0x000FC000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x0001C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_and_exit_cw_u_turn",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 7,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00070000.toInt(), 0x003FE000.toInt(), 0x007FF000.toInt(), 0x00FFF800.toInt(), 0x01F07800.toInt(), 0x01E03C00.toInt(), 0x01C01C00.toInt(), 0x03C01E00.toInt(), 0x03C01E00.toInt(), 0x03C01E00.toInt(), 0x01C01C00.toInt(), 0x01F07C00.toInt(), 0x01F8F800.toInt(), 0x00F8F800.toInt(), 0x0078F000.toInt(), 0x0008E000.toInt(), 0x0000E000.toInt(), 0x0070E180.toInt(), 0x0078E3C0.toInt(), 0x007CE7C0.toInt(), 0x007EEFC0.toInt(), 0x003FFF00.toInt(), 0x000FFE00.toInt(), 0x000FFE00.toInt(), 0x0037F800.toInt(), 0x003BF000.toInt(), 0x0038E000.toInt(), 0x0038E000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00070000.toInt(), 0x003FE000.toInt(), 0x007FF000.toInt(), 0x00FFF800.toInt(), 0x01F07800.toInt(), 0x01E03C00.toInt(), 0x01C01C00.toInt(), 0x03C01E00.toInt(), 0x03C01E00.toInt(), 0x03C01E00.toInt(), 0x01C01C00.toInt(), 0x01F07C00.toInt(), 0x01F8F800.toInt(), 0x00F8F800.toInt(), 0x0078F000.toInt(), 0x0008E000.toInt(), 0x0000E000.toInt(), 0x0070E180.toInt(), 0x0078E3C0.toInt(), 0x007CE7C0.toInt(), 0x007EEFC0.toInt(), 0x003FFF00.toInt(), 0x000FFE00.toInt(), 0x000FFE00.toInt(), 0x0037F800.toInt(), 0x003BF000.toInt(), 0x0038E000.toInt(), 0x0038E000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_ccw",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000600.toInt(), 0x001E0F00.toInt(), 0x00FFDF80.toInt(), 0x03FFFFC0.toInt(), 0x07FFFFE0.toInt(), 0x0FC1FFE0.toInt(), 0x0F81FFF8.toInt(), 0x1F03EFFC.toInt(), 0x1E07CF7C.toInt(), 0x1C038F3C.toInt(), 0x3C010F18.toInt(), 0x3C000F00.toInt(), 0x3C000F00.toInt(), 0x3C000F00.toInt(), 0x1E001E00.toInt(), 0x1E001E00.toInt(), 0x1F003E00.toInt(), 0x0F807C00.toInt(), 0x0FC1F800.toInt(), 0x03FFF000.toInt(), 0x01FFE000.toInt(), 0x007F8000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000600.toInt(), 0x00000F00.toInt(), 0x00001F80.toInt(), 0x00003FC0.toInt(), 0x00007FE0.toInt(), 0x0000FFE0.toInt(), 0x0001FFF8.toInt(), 0x0003EFFC.toInt(), 0x0007CF7C.toInt(), 0x00038F3C.toInt(), 0x00010F18.toInt(), 0x00000F00.toInt(), 0x00000F00.toInt(), 0x00000F00.toInt(), 0x00001E00.toInt(), 0x00001E00.toInt(), 0x00003E00.toInt(), 0x00007C00.toInt(), 0x0001F800.toInt(), 0x001FF000.toInt(), 0x001FE000.toInt(), 0x001F8000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x001E0000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_enter_cw",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00300000.toInt(), 0x00783C00.toInt(), 0x00FDFF80.toInt(), 0x01FFFFC0.toInt(), 0x03FFFFE0.toInt(), 0x07FF83F0.toInt(), 0x0FFFC0F8.toInt(), 0x1F7FE078.toInt(), 0x3E7BE03C.toInt(), 0x1C79E03C.toInt(), 0x0878C01C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0078003C.toInt(), 0x0078003C.toInt(), 0x003C003C.toInt(), 0x003C0078.toInt(), 0x003E00F8.toInt(), 0x001F83F0.toInt(), 0x000FFFE0.toInt(), 0x0003FFC0.toInt(), 0x0001FF00.toInt(), 0x00003C00.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00300000.toInt(), 0x00780000.toInt(), 0x00FC0000.toInt(), 0x01FE0000.toInt(), 0x03FF0000.toInt(), 0x07FF0000.toInt(), 0x0FFFC000.toInt(), 0x1F7FE000.toInt(), 0x3E7BE000.toInt(), 0x1C79E000.toInt(), 0x0878C000.toInt(), 0x00780000.toInt(), 0x00780000.toInt(), 0x00780000.toInt(), 0x00780000.toInt(), 0x003C0000.toInt(), 0x003C0000.toInt(), 0x003E0000.toInt(), 0x001F8000.toInt(), 0x000FF800.toInt(), 0x0003F800.toInt(), 0x0001F800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00003800.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_exit_ccw",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00004000.toInt(), 0x0000E000.toInt(), 0x0001F000.toInt(), 0x0003F800.toInt(), 0x0007FC00.toInt(), 0x000FFE00.toInt(), 0x001FFF00.toInt(), 0x003FFF80.toInt(), 0x007EE7C0.toInt(), 0x007CE7C0.toInt(), 0x0078E3C0.toInt(), 0x0030E180.toInt(), 0x0000E000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x003FF800.toInt(), 0x00FFF800.toInt(), 0x01FFFC00.toInt(), 0x07FFFE00.toInt(), 0x07C03F00.toInt(), 0x03801F80.toInt(), 0x000007C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000001E0.toInt(), 0x000001E0.toInt(), 0x000001F0.toInt(), 0x000000F0.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00004000.toInt(), 0x0000E000.toInt(), 0x0001F000.toInt(), 0x0003F800.toInt(), 0x0007FC00.toInt(), 0x000FFE00.toInt(), 0x001FFF00.toInt(), 0x003FFF80.toInt(), 0x007EE7C0.toInt(), 0x007CE7C0.toInt(), 0x0078E3C0.toInt(), 0x0030E180.toInt(), 0x0000E000.toInt(), 0x0000F000.toInt(), 0x0000F000.toInt(), 0x0000F800.toInt(), 0x00007800.toInt(), 0x00007C00.toInt(), 0x00003E00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x000007C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000001E0.toInt(), 0x000001E0.toInt(), 0x000001F0.toInt(), 0x000000F0.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_roundabout_exit_cw",
            maneuverCode = BajajProtocol.ARROW_ROUNDABOUT_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = true,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00030000.toInt(), 0x00078000.toInt(), 0x000FC000.toInt(), 0x001FE000.toInt(), 0x007FF800.toInt(), 0x007FF800.toInt(), 0x00FFFC00.toInt(), 0x01F7BE00.toInt(), 0x03E79F00.toInt(), 0x01C78E00.toInt(), 0x00878400.toInt(), 0x00078000.toInt(), 0x00078000.toInt(), 0x000F0000.toInt(), 0x000FFC00.toInt(), 0x001FFF00.toInt(), 0x003FFFC0.toInt(), 0x007FFFE0.toInt(), 0x00FC03E0.toInt(), 0x00F801C0.toInt(), 0x01F00000.toInt(), 0x03E00000.toInt(), 0x03C00000.toInt(), 0x07800000.toInt(), 0x07800000.toInt(), 0x07800000.toInt(), 0x07800000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00030000.toInt(), 0x00078000.toInt(), 0x000FC000.toInt(), 0x001FE000.toInt(), 0x007FF800.toInt(), 0x007FF800.toInt(), 0x00FFFC00.toInt(), 0x01F7BE00.toInt(), 0x03E79F00.toInt(), 0x01C78E00.toInt(), 0x00878400.toInt(), 0x00078000.toInt(), 0x00078000.toInt(), 0x000F0000.toInt(), 0x000F0000.toInt(), 0x001F0000.toInt(), 0x003E0000.toInt(), 0x007C0000.toInt(), 0x00FC0000.toInt(), 0x00F80000.toInt(), 0x01F00000.toInt(), 0x03E00000.toInt(), 0x03C00000.toInt(), 0x07800000.toInt(), 0x07800000.toInt(), 0x07800000.toInt(), 0x07800000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_straight",
            maneuverCode = BajajProtocol.ARROW_STRAIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00008000.toInt(), 0x0001C000.toInt(), 0x0003E000.toInt(), 0x0007F000.toInt(), 0x000FF800.toInt(), 0x001FFC00.toInt(), 0x003FFE00.toInt(), 0x007FFF00.toInt(), 0x00FFDF80.toInt(), 0x01FBCFC0.toInt(), 0x01F3C7C0.toInt(), 0x00E3C380.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x0003C000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_turn_normal_left",
            maneuverCode = BajajProtocol.ARROW_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00300000.toInt(), 0x00780000.toInt(), 0x00F80000.toInt(), 0x01F00000.toInt(), 0x03E00000.toInt(), 0x07C00000.toInt(), 0x0F800000.toInt(), 0x1FFFFFE0.toInt(), 0x3FFFFFF0.toInt(), 0x1FFFFFF8.toInt(), 0x0F8000FC.toInt(), 0x07C0003C.toInt(), 0x03E0003C.toInt(), 0x01F0001C.toInt(), 0x00F8001C.toInt(), 0x0078001C.toInt(), 0x0030001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00300000.toInt(), 0x00780000.toInt(), 0x00F80000.toInt(), 0x01F00000.toInt(), 0x03E00000.toInt(), 0x07C00000.toInt(), 0x0F800000.toInt(), 0x1FFFFFE0.toInt(), 0x3FFFFFF0.toInt(), 0x1FFFFFF8.toInt(), 0x0F8000FC.toInt(), 0x07C0003C.toInt(), 0x03E0003C.toInt(), 0x01F0001C.toInt(), 0x00F8001C.toInt(), 0x0078001C.toInt(), 0x0030001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_turn_normal_right",
            maneuverCode = BajajProtocol.ARROW_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000600.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x000007C0.toInt(), 0x000003F0.toInt(), 0x000001F8.toInt(), 0x03FFFFFC.toInt(), 0x0FFFFFFC.toInt(), 0x0FFFFFFC.toInt(), 0x1F0001F8.toInt(), 0x1E0003F0.toInt(), 0x3C0007C0.toInt(), 0x3C000F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000600.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000600.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x000007C0.toInt(), 0x000003F0.toInt(), 0x000001F8.toInt(), 0x03FFFFFC.toInt(), 0x0FFFFFFC.toInt(), 0x0FFFFFFC.toInt(), 0x1F0001F8.toInt(), 0x1E0003F0.toInt(), 0x3C0007C0.toInt(), 0x3C000F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000600.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_turn_sharp_left",
            maneuverCode = BajajProtocol.ARROW_SHARP_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000380.toInt(), 0x00000FF0.toInt(), 0x00001FF8.toInt(), 0x00007FFC.toInt(), 0x00007EFC.toInt(), 0x0000F83C.toInt(), 0x0003F03C.toInt(), 0x0003E03C.toInt(), 0x3C0FC03C.toInt(), 0x3C0F803C.toInt(), 0x3C3F003C.toInt(), 0x3C3F003C.toInt(), 0x3C7C003C.toInt(), 0x3DF8003C.toInt(), 0x3DF0003C.toInt(), 0x3FE0003C.toInt(), 0x3FC0003C.toInt(), 0x3F80003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000380.toInt(), 0x00000FF0.toInt(), 0x00001FF8.toInt(), 0x00007FFC.toInt(), 0x00007EFC.toInt(), 0x0000F83C.toInt(), 0x0003F03C.toInt(), 0x0003E03C.toInt(), 0x3C0FC03C.toInt(), 0x3C0F803C.toInt(), 0x3C3F003C.toInt(), 0x3C3F003C.toInt(), 0x3C7C003C.toInt(), 0x3DF8003C.toInt(), 0x3DF0003C.toInt(), 0x3FE0003C.toInt(), 0x3FC0003C.toInt(), 0x3F80003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x3FFF003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x0000003C.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_turn_sharp_right",
            maneuverCode = BajajProtocol.ARROW_SHARP_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x01C00000.toInt(), 0x07F80000.toInt(), 0x0FFC0000.toInt(), 0x1FFE0000.toInt(), 0x1F3F0000.toInt(), 0x3E1F8000.toInt(), 0x3C0FC000.toInt(), 0x3C07E000.toInt(), 0x3C03F03C.toInt(), 0x3C01F83C.toInt(), 0x3C00FC3C.toInt(), 0x3C007E3C.toInt(), 0x3C003F3C.toInt(), 0x3C001FBC.toInt(), 0x3C000FFC.toInt(), 0x3C0007FC.toInt(), 0x3C0003FC.toInt(), 0x3C0001FC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C007FFC.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x01C00000.toInt(), 0x07F80000.toInt(), 0x0FFC0000.toInt(), 0x1FFE0000.toInt(), 0x1F3F0000.toInt(), 0x3E1F8000.toInt(), 0x3C0FC000.toInt(), 0x3C07E000.toInt(), 0x3C03F03C.toInt(), 0x3C01F83C.toInt(), 0x3C00FC3C.toInt(), 0x3C007E3C.toInt(), 0x3C003F3C.toInt(), 0x3C001FBC.toInt(), 0x3C000FFC.toInt(), 0x3C0007FC.toInt(), 0x3C0003FC.toInt(), 0x3C0001FC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C00FFFC.toInt(), 0x3C007FFC.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_turn_slight_left",
            maneuverCode = BajajProtocol.ARROW_SLIGHT_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03F80000.toInt(), 0x03FC0000.toInt(), 0x03FE0000.toInt(), 0x03FF0000.toInt(), 0x03CF8000.toInt(), 0x03CFC000.toInt(), 0x03C3E000.toInt(), 0x03C3F000.toInt(), 0x03C0F800.toInt(), 0x03C0FC00.toInt(), 0x00007E00.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x00000780.toInt(), 0x000007C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03FFF000.toInt(), 0x03F80000.toInt(), 0x03FC0000.toInt(), 0x03FE0000.toInt(), 0x03FF0000.toInt(), 0x03CF8000.toInt(), 0x03CFC000.toInt(), 0x03C3E000.toInt(), 0x03C3F000.toInt(), 0x03C0F800.toInt(), 0x03C0FC00.toInt(), 0x00007E00.toInt(), 0x00001F00.toInt(), 0x00001F00.toInt(), 0x00000F80.toInt(), 0x00000780.toInt(), 0x000007C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000003C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x000001C0.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_turn_slight_right",
            maneuverCode = BajajProtocol.ARROW_SLIGHT_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0007FFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x00001FC0.toInt(), 0x00003FC0.toInt(), 0x00007FC0.toInt(), 0x0000FDC0.toInt(), 0x0001F9C0.toInt(), 0x0003F1C0.toInt(), 0x0007E1C0.toInt(), 0x000FC1C0.toInt(), 0x001F81C0.toInt(), 0x001F01C0.toInt(), 0x003E0000.toInt(), 0x007C0000.toInt(), 0x00780000.toInt(), 0x00F00000.toInt(), 0x01F00000.toInt(), 0x01E00000.toInt(), 0x01E00000.toInt(), 0x01C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x0007FFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x000FFFC0.toInt(), 0x00001FC0.toInt(), 0x00003FC0.toInt(), 0x00007FC0.toInt(), 0x0000FDC0.toInt(), 0x0001F9C0.toInt(), 0x0003F1C0.toInt(), 0x0007E1C0.toInt(), 0x000FC1C0.toInt(), 0x001F81C0.toInt(), 0x001F01C0.toInt(), 0x003E0000.toInt(), 0x007C0000.toInt(), 0x00780000.toInt(), 0x00F00000.toInt(), 0x01F00000.toInt(), 0x01E00000.toInt(), 0x01E00000.toInt(), 0x01C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x03C00000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_u_turn_left",
            maneuverCode = BajajProtocol.ARROW_UTURN_LEFT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0000FF00.toInt(), 0x0003FFC0.toInt(), 0x0007FFE0.toInt(), 0x000FE7F0.toInt(), 0x001F81F8.toInt(), 0x001E0078.toInt(), 0x003C007C.toInt(), 0x003C003C.toInt(), 0x007C003C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0878601C.toInt(), 0x1C78F01C.toInt(), 0x3F79F01C.toInt(), 0x1F7BF01C.toInt(), 0x0FFFE01C.toInt(), 0x07FFC01C.toInt(), 0x03FF801C.toInt(), 0x01FF001C.toInt(), 0x00FE001C.toInt(), 0x007C001C.toInt(), 0x0038001C.toInt(), 0x0010001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x0000FF00.toInt(), 0x0003FFC0.toInt(), 0x0007FFE0.toInt(), 0x000FE7F0.toInt(), 0x001F81F8.toInt(), 0x001E0078.toInt(), 0x003C007C.toInt(), 0x003C003C.toInt(), 0x007C003C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0078001C.toInt(), 0x0878601C.toInt(), 0x1C78F01C.toInt(), 0x3F79F01C.toInt(), 0x1F7BF01C.toInt(), 0x0FFFE01C.toInt(), 0x07FFC01C.toInt(), 0x03FF801C.toInt(), 0x01FF001C.toInt(), 0x00FE001C.toInt(), 0x007C001C.toInt(), 0x0038001C.toInt(), 0x0010001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x0000001C.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        ),
        Entry(
            name = "maneuver_u_turn_right",
            maneuverCode = BajajProtocol.ARROW_UTURN_RIGHT_SOLID,
            roundaboutExit = 0,
            isRoundabout = false,
            fullRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00FF8000.toInt(), 0x01FFE000.toInt(), 0x03FFF000.toInt(), 0x07E3F800.toInt(), 0x0F80FC00.toInt(), 0x1F007C00.toInt(), 0x1E003E00.toInt(), 0x1E001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C021E18.toInt(), 0x3C071E3C.toInt(), 0x3C0F9E7C.toInt(), 0x3C07DEFC.toInt(), 0x3C03FFF8.toInt(), 0x3C01FFF0.toInt(), 0x3C00FFE0.toInt(), 0x3C007FC0.toInt(), 0x3C003F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000C00.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt()),
            primaryRows = intArrayOf(0x00000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt(), 0x00FF8000.toInt(), 0x01FFE000.toInt(), 0x03FFF000.toInt(), 0x07E3F800.toInt(), 0x0F80FC00.toInt(), 0x1F007C00.toInt(), 0x1E003E00.toInt(), 0x1E001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C001E00.toInt(), 0x3C021E18.toInt(), 0x3C071E3C.toInt(), 0x3C0F9E7C.toInt(), 0x3C07DEFC.toInt(), 0x3C03FFF8.toInt(), 0x3C01FFF0.toInt(), 0x3C00FFE0.toInt(), 0x3C007FC0.toInt(), 0x3C003F80.toInt(), 0x3C001F00.toInt(), 0x3C000E00.toInt(), 0x3C000C00.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x3C000000.toInt(), 0x00000000.toInt(), 0x00000000.toInt())
        )
    )
}
