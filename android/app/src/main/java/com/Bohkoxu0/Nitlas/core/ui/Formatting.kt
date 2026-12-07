package com.Bohkoxu0.Nitlas.core.ui

fun formatCount(value: Int): String {
    val raw = value.toString()
    if (raw.length <= 3) return raw
    val builder = StringBuilder()
    for (index in raw.indices) {
        if (index > 0 && (raw.length - index) % 3 == 0) {
            builder.append(',')
        }
        builder.append(raw[index])
    }
    return builder.toString()
}
