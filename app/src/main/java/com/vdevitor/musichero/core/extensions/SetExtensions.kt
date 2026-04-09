package com.vdevitor.musichero.core.extensions

fun <T> Set<T>.toggle(item: T): Set<T> {
    return if (contains(item)) this - item else this + item
}
