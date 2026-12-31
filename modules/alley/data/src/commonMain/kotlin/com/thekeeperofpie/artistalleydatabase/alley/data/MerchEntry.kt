package com.thekeeperofpie.artistalleydatabase.alley.data

import com.thekeeperofpie.artistalleydatabase.alley.models.MerchInfo

fun MerchEntry.toMerchInfo() = MerchInfo(
    name = name,
    uuid = uuid,
    categories = categories?.split(",")?.map(String::trim)?.toSet(),
    notes = notes,
)
