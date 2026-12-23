package ru.adev.cinema.handbook.ads.presentation.screens.creating

import androidx.compose.ui.text.input.TextFieldValue
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.compose.util.toImageBitmap
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import ru.adev.cinema.handbook.ads.api.domain.usecase.SaveAdImageUseCase
import ru.adev.cinema.handbook.ads.api.domain.usecase.SaveAdUseCase
import ru.adev.cinema.handbook.ads.presentation.components.adDateRange
import ru.adev.cinema.handbook.ads.presentation.components.adPrice
import ru.adev.cinema.handbook.ads.presentation.components.canSaveAdPhotos
import ru.adev.cinema.handbook.ads.presentation.components.canSubmitAd
import ru.adev.cinema.handbook.ads.presentation.components.orderedAdPhotos
import ru.adev.cinema.handbook.ads.presentation.components.validAdPrice
import ru.adev.cinema.handbook.ads.navigation.AdCreatingScreenRouter
import ru.adev.cinema.handbook.common.models.City
import ru.adev.cinema.handbook.common.models.Experience
import ru.adev.cinema.handbook.common.models.Profession
import ru.adev.cinema.handbook.common.models.enums.AdEmploymentType
import ru.adev.cinema.handbook.common.models.enums.AdPaymentPeriod
import ru.adev.cinema.handbook.common.models.enums.AdStatus
import ru.adev.cinema.handbook.common.models.enums.AdType
import ru.adev.cinema.handbook.common.models.enums.UploadingStatus
import ru.adev.cinema.handbook.domain.models.ads.AdData
import ru.adev.cinema.handbook.domain.models.ads.AdImageData
import ru.adev.cinema.handbook.domain.models.uploadfiles.UploadFile
import ru.adev.cinema.handbook.models.PortfolioImage
import ru.adev.cinema.handbook.presentation.BaseViewModel
import ru.adev.cinema.handbook.data.datasource.upload_files.readPublicPhotoPreview
import ru.adev.cinema.handbook.presentation.components.images_block.createThumbnail

internal data class AdCreatingState(
    val isLoading: Boolean = false,
    val adId: Long = 0L,
    val type: AdType = AdType.SERVICE,
    val adName: TextFieldValue = TextFieldValue(),
    val profession: Profession = Profession.Empty,
    val experience: Experience = Experience.Empty,
    val employmentType: AdEmploymentType = AdEmploymentType.EMPTY,
    val projectPeriodFrom: Long = 0L,
    val projectPeriodTo: Long = 0L,
    val cities: List<City> = emptyList(),
    val isRemote: Boolean = false,
    val description: TextFieldValue = TextFieldValue(),
    val photos: List<PortfolioImage> = emptyList(),
    val photosLocal: List<AdImageData> = emptyList(),
    val priceFrom: TextFieldValue = TextFieldValue(),
    val priceTo: TextFieldValue = TextFieldValue(),
    val period: AdPaymentPeriod = AdPaymentPeriod.EMPTY,
    val agreeRules: Boolean = false,
    val isPreparingPhotos: Boolean = false,
    val saveFailed: Boolean = false,
    val isSubmitted: Boolean = false,
) {
    val hasDraftContent: Boolean
        get() = adName.text.isNotBlank() || description.text.isNotBlank() ||
            profession != Profession.Empty || experience != Experience.Empty || employmentType != AdEmploymentType.EMPTY ||
            projectPeriodFrom != 0L || projectPeriodTo != 0L || cities.isNotEmpty() || isRemote ||
            photos.isNotEmpty() || photosLocal.isNotEmpty() || priceFrom.text.isNotBlank() || priceTo.text.isNotBlank() ||
            period != AdPaymentPeriod.EMPTY

    val canSaveDraft: Boolean
        get() = hasDraftContent && !isSubmitted && !isLoading && !isPreparingPhotos && photos.canSaveAdPhotos() &&
            validAdPrice(priceFrom.text, priceTo.text)

    val canSend: Boolean
        get() = canSaveDraft && canSubmitAd(
            title = adName.text,
            professionId = profession.id,
            experience = experience,
            employmentType = employmentType,
            paymentPeriod = period,
            hasLocation = cities.isNotEmpty() || isRemote,
            agreedToRules = agreeRules,
            priceFrom = priceFrom.text,
            priceTo = priceTo.text,
            dateFrom = projectPeriodFrom,
            dateTo = projectPeriodTo,
        )
}

internal sealed interface AdCreatingAction {
    data class OpenImage(val index: Int) : AdCreatingAction
    data object ShowSelectProfessionBottomSheet : AdCreatingAction
    data object ShowSelectExperienceBottomSheet : AdCreatingAction
    data object ShowSelectEmploymentBottomSheet : AdCreatingAction
    data object ShowSelectCityBottomSheet : AdCreatingAction
    data object ShowSelectPeriodPaymentBottomSheet : AdCreatingAction
}

internal sealed interface AdCreatingEvent {
    data object OnBack : AdCreatingEvent
    data class AdNameChanged(val value: TextFieldValue) : AdCreatingEvent
    data object ProfessionSelectClick : AdCreatingEvent
    data class SetProfession(val profession: Profession) : AdCreatingEvent
    data object ExperienceSelectClick : AdCreatingEvent
    data class SetExperience(val experience: Experience) : AdCreatingEvent
    data object EmploymentSelectClick : AdCreatingEvent
    data class SetEmployment(val employmentType: AdEmploymentType) : AdCreatingEvent
    data class ProjectPeriodDateFrom(val value: Long) : AdCreatingEvent
    data class ProjectPeriodDateTo(val value: Long) : AdCreatingEvent
    data object CitySelectClick : AdCreatingEvent
    data class SetCities(val cities: List<City>) : AdCreatingEvent
    data object IsRemoteClick : AdCreatingEvent
    data class DescriptionChanged(val value: TextFieldValue) : AdCreatingEvent

    data class SetPhotos(val images: List<PlatformFile>) : AdCreatingEvent
    data class DeleteUploadPhoto(val image: PortfolioImage) : AdCreatingEvent
    data class CancelUploadPhoto(val image: PortfolioImage) : AdCreatingEvent
    data class OpenImage(val index: Int) : AdCreatingEvent
    data class RetryUploadPhoto(val image: PortfolioImage) : AdCreatingEvent

    data class PaymentPriceFrom(val value: TextFieldValue) : AdCreatingEvent
    data class PaymentPriceTo(val value: TextFieldValue) : AdCreatingEvent
    data object PeriodPaymentSelectClick : AdCreatingEvent
    data class SetPaymentPeriod(val period: AdPaymentPeriod) : AdCreatingEvent
    data object ImAgreeRulesCheckedClick : AdCreatingEvent
    data object PaymentAndPost : AdCreatingEvent
    data object SavedToDraft : AdCreatingEvent
}

internal class AdCreatingScreenViewModel(
    adType: AdType,
    override val router: AdCreatingScreenRouter,
    private val saveAdImageUseCase: SaveAdImageUseCase,
    private val saveAdUseCase: SaveAdUseCase,
) : BaseViewModel<AdCreatingState, AdCreatingAction, AdCreatingEvent>(
    defaultState = AdCreatingState(type = adType)
) {

    private val imagesJobs = mutableMapOf<Int, Job>()
    private var nextImageIndex = 0

    override fun obtainEvent(event: AdCreatingEvent) {
        if (viewState.isLoading) return
        when (event) {
            AdCreatingEvent.SavedToDraft -> {
                saveAdToDatabase()
            }

            AdCreatingEvent.OnBack -> {
                onBackPressed()
            }

            is AdCreatingEvent.AdNameChanged -> {
                updateState { copy(adName = event.value) }
            }

            is AdCreatingEvent.DescriptionChanged -> {
                updateState { copy(description = event.value) }
            }

            AdCreatingEvent.CitySelectClick -> {
                sendAction { AdCreatingAction.ShowSelectCityBottomSheet }
            }

            AdCreatingEvent.EmploymentSelectClick -> {
                sendAction { AdCreatingAction.ShowSelectEmploymentBottomSheet }
            }

            AdCreatingEvent.ExperienceSelectClick -> {
                sendAction { AdCreatingAction.ShowSelectExperienceBottomSheet }
            }

            AdCreatingEvent.IsRemoteClick -> {
                val isRemote = !viewState.isRemote
                updateState { copy(isRemote = isRemote) }
            }

            AdCreatingEvent.ProfessionSelectClick -> {
                sendAction { AdCreatingAction.ShowSelectProfessionBottomSheet }
            }

            is AdCreatingEvent.ProjectPeriodDateFrom -> {
                updateState { copy(projectPeriodFrom = event.value) }
            }

            is AdCreatingEvent.ProjectPeriodDateTo -> {
                updateState { copy(projectPeriodTo = event.value) }
            }

            is AdCreatingEvent.OpenImage -> {
                sendAction { AdCreatingAction.OpenImage(event.index) }
            }

            is AdCreatingEvent.CancelUploadPhoto -> deleteImage(event.image)

            is AdCreatingEvent.DeleteUploadPhoto -> deleteImage(event.image)

            is AdCreatingEvent.RetryUploadPhoto -> uploadImage(event.image)

            is AdCreatingEvent.SetPhotos -> {
                setImages(event.images)
            }

            is AdCreatingEvent.SetCities -> {
                updateState { copy(cities = event.cities) }
            }

            is AdCreatingEvent.SetEmployment -> {
                updateState { copy(employmentType = event.employmentType) }
            }

            is AdCreatingEvent.SetExperience -> {
                updateState { copy(experience = event.experience) }
            }

            is AdCreatingEvent.SetProfession -> {
                updateState { copy(profession = event.profession) }
            }

            AdCreatingEvent.ImAgreeRulesCheckedClick -> {
                val agreeRules = !viewState.agreeRules
                updateState { copy(agreeRules = agreeRules) }
            }

            is AdCreatingEvent.PaymentPriceFrom -> {
                updateState { copy(priceFrom = event.value) }
            }

            is AdCreatingEvent.PaymentPriceTo -> {
                updateState { copy(priceTo = event.value) }
            }

            AdCreatingEvent.PeriodPaymentSelectClick -> {
                sendAction { AdCreatingAction.ShowSelectPeriodPaymentBottomSheet }
            }

            AdCreatingEvent.PaymentAndPost -> {
                saveAd()
            }

            is AdCreatingEvent.SetPaymentPeriod -> {
                updateState { copy(period = event.period) }
            }
        }
    }

    private fun getAdDataFromState(): AdData = with(viewState) {
        AdData(
            localId = adId,
            serverId = null,
            type = type,
            title = adName.text,
            description = description.text,
            profession = profession,
            experience = experience,
            employmentType = employmentType,
            cities = cities,
            isRemote = isRemote,
            price = adPrice(priceFrom.text, priceTo.text),
            dateRange = adDateRange(projectPeriodFrom, projectPeriodTo),
            status = AdStatus.DRAFT,
            paymentPeriod = period,
            adImages = photosLocal.orderedAdPhotos(photos),
            author = null,
        )
    }

    private fun saveAdToDatabase() {
        if (!viewState.canSaveDraft) return
        val data = getAdDataFromState()
        runMethodResult(
            method = { saveAdUseCase.saveToDatabase(data) },
            onSuccess = { onBackPressed() },
            onError = { updateState { copy(saveFailed = true) } },
            onLoading = { updateState { copy(isLoading = it, saveFailed = if (it) false else saveFailed) } },
        )
    }

    private fun saveAd() {
        if (!viewState.canSend) return
        val data = getAdDataFromState()
        runMethod(
            method = { saveAdUseCase.saveToServer(data) },
            onSuccess = { updateState { copy(isSubmitted = true) } },
            onError = { updateState { copy(saveFailed = true) } },
            onFailure = { updateState { copy(saveFailed = true) } },
            onLoading = { updateState { copy(isLoading = it, saveFailed = if (it) false else saveFailed) } },
        )
    }

    private fun setImages(files: List<PlatformFile>) {
        if (files.isEmpty() || viewState.isPreparingPhotos) return
        updateState { copy(isPreparingPhotos = true, saveFailed = false) }
        launchViewModelScope {
            try {
                val newImages = withContext(Dispatchers.Default) {
                    files.map { file ->
                        PortfolioImage(
                            id = "",
                            index = -1,
                            url = "",
                            imageCompressed = createThumbnail(file).toImageBitmap(),
                            imageOriginal = requireNotNull(file.readPublicPhotoPreview()),
                            file = file,
                            uploadingStatus = UploadingStatus.Progress,
                        )
                    }
                }.map { image -> image.copy(index = nextImageIndex++) }
                updateState { copy(photos = photos + newImages) }
                newImages.forEach(::uploadImage)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                updateState { copy(saveFailed = true) }
            } finally {
                updateState { copy(isPreparingPhotos = false) }
            }
        }
    }

    private fun deleteImage(image: PortfolioImage) {
        imagesJobs.remove(image.index)?.cancel()
        updateState {
            copy(
                photos = photos.filterNot { it.index == image.index },
                photosLocal = photosLocal.filterNot { it.index == image.index },
            )
        }
    }

    private fun uploadImage(image: PortfolioImage) {
        val file = image.file ?: return
        if (imagesJobs[image.index]?.isActive == true || viewState.photos.none { it.index == image.index }) return
        updateUploadStatus(image.index, UploadingStatus.Progress)
        imagesJobs[image.index] = runMethod(
            method = { saveAdImageUseCase.execute(index = image.index, file = file) },
            onSuccess = { response ->
                if (viewState.photos.any { it.index == image.index }) {
                    val uploaded = UploadFile(
                        id = response.key,
                        url = response.url,
                        name = response.name,
                        mime = response.mime,
                        size = response.size.toInt(),
                    )
                    updateState {
                        copy(
                            photos = photos.map {
                                if (it.index == image.index) {
                                    it.copy(id = uploaded.id, url = uploaded.url, uploadingStatus = UploadingStatus.Success)
                                } else {
                                    it
                                }
                            },
                            photosLocal = photosLocal.filterNot { it.index == image.index } + AdImageData(
                                index = image.index,
                                imageFile = uploaded,
                                imageStatus = UploadingStatus.Success,
                                path = file.path,
                            ),
                        )
                    }
                }
            },
            onError = { updateUploadStatus(image.index, UploadingStatus.Error) },
            onFailure = { updateUploadStatus(image.index, UploadingStatus.Error) },
        )
    }

    private fun updateUploadStatus(index: Int, status: UploadingStatus) {
        updateState {
            copy(photos = photos.map { if (it.index == index) it.copy(uploadingStatus = status) else it })
        }
    }

}
