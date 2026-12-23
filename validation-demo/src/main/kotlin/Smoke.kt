package ru.adev.cinema.handbook.ads.presentation.components
import ru.adev.cinema.handbook.common.models.Experience
import ru.adev.cinema.handbook.common.models.enums.*
import ru.adev.cinema.handbook.domain.models.ads.*
import ru.adev.cinema.handbook.models.PortfolioImage
fun main() {
    check(validAdPrice("", "2147483647"))
    check(!validAdPrice("2147483648", ""))
    check(!validAdPrice("20", "10"))
    check(!validAdPrice("-1", ""))
    check(adPrice("", "") == null)
    val d1 = adDateToPicker("2027-01-21")
    val d2 = adDateToPicker("2027-01-23")
    check(adDateRange(d1, d2) == AdDateRange("2027-01-21", "2027-01-23"))
    check(adDateToPicker("invalid") == 0L)
    fun valid(location: Boolean = true, rules: Boolean = true, from: Long = d1, to: Long = d2) =
        canSubmitAd("Demo listing", "fixture", Experience.FROM_1_TO_3, AdEmploymentType.FULL_TIME, AdPaymentPeriod.PROJECT, location, rules, "", "", from, to)
    check(valid()); check(!valid(location = false)); check(!valid(rules = false)); check(!valid(from = d2, to = d1))
    val photos = listOf(PortfolioImage(1, "fixture-a", UploadingStatus.Success), PortfolioImage(2, "fixture-b", UploadingStatus.Success))
    check(photos.canSaveAdPhotos()); check(!listOf(photos[0].copy(uploadingStatus = UploadingStatus.Progress)).canSaveAdPhotos())
    check(!listOf(photos[0].copy(id = "")).canSaveAdPhotos())
    check(listOf(AdImageData(2, "b"), AdImageData(1, "a"), AdImageData(3, "removed")).orderedAdPhotos(photos).map { it.fakeName } == listOf("a", "b"))
    println("PASS: 15 deterministic form validation assertions (demo model fixture)")
}
