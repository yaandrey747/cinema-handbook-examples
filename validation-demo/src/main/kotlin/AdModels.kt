package ru.adev.cinema.handbook.domain.models.ads
import ru.adev.cinema.handbook.common.models.enums.CurrencyType
data class AdDateRange(val from:String?, val to:String?)
data class AdPrice(val min:Int?, val max:Int?, val currency:CurrencyType)
data class AdImageData(val index:Int, val fakeName:String)
