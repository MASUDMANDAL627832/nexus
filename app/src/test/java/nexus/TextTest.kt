package nexus

import org.junit.Assert.*
import org.junit.Test

class TextTest {
    @Test fun longTextIsSplit() = assertTrue(chunks("Hello there. ".repeat(200)).all { it.length <= 500 })
    @Test fun detectsLanguage() { assertTrue(isBengali("আমি ভালো আছি")); assertFalse(isBengali("I am fine")) }
}
