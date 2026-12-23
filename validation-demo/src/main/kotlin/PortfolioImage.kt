package ru.adev.cinema.handbook.models
import ru.adev.cinema.handbook.common.models.enums.UploadingStatus
data class PortfolioImage(val index:Int, val id:String, val uploadingStatus:UploadingStatus)
