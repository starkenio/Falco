package app.falco.util

import app.falco.currentTimeMillis

private var counter = 0L

/** 
    Same scheme as the original: `uniqueId('name-') + Date.now()`. 
*/
fun generateId(name: String): String {
    counter += 1

    return "$name-$counter${currentTimeMillis()}"
}
