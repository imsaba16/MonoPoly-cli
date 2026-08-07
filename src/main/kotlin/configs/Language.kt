package configs

import java.util.Locale
import java.util.ResourceBundle

object Language {
    lateinit var bundle: ResourceBundle
    fun init(locale: Locale) {
        bundle = ResourceBundle.getBundle("strings", locale)
    }

    fun t(value: String) =
        bundle.getString(value)
}