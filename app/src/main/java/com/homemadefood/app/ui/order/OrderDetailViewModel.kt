package com.homemadefood.app.ui.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homemadefood.app.data.local.SessionManager
import com.homemadefood.app.data.model.OrderStatus
import com.homemadefood.app.data.repository.OrderRepository
import com.homemadefood.app.data.repository.ReviewRepository
import com.homemadefood.app.data.remote.ApiErrorParser
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class OrderDetailViewModel(
    private val orderId: Int,
    private val orderRepository: OrderRepository,
    private val reviewRepository: ReviewRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private var loadOrderJob: Job? = null
    private var submitReviewJob: Job? = null

    private val _uiState =
        MutableStateFlow(
            OrderDetailUiState()
        )

    val uiState: StateFlow<OrderDetailUiState> =
        _uiState.asStateFlow()

    fun loadOrder(silent: Boolean = false) {
        if (silent && (loadOrderJob?.isActive == true || _uiState.value.isCancelling || _uiState.value.isSubmittingReview || _uiState.value.isReviewFormVisible)) return
        loadOrderJob?.cancel()

        loadOrderJob =
            viewModelScope.launch {

                if (!silent) _uiState.value =
                    _uiState.value.copy(
                        isLoading = true,
                        isReviewStatusLoading = false,
                        hasCheckedReview = false,
                        existingReview = null,
                        isReviewFormVisible = false,
                        selectedRating = 0,
                        reviewComment = "",
                        errorMessage = null,
                        actionMessage = null
                    )

                val isLoggedIn =
                    sessionManager
                        .isLoggedIn
                        .first()

                if (!isLoggedIn) {
                    showError(
                        "Oturum bilgisi bulunamadı."
                    )

                    return@launch
                }

                try {
                    val response =
                        orderRepository
                            .getOrderById(
                                orderId = orderId
                            )

                    val responseBody =
                        response.body()

                    if (
                        response.isSuccessful &&
                        responseBody?.success == true &&
                        responseBody.data != null
                    ) {
                        val loadedOrder =
                            responseBody.data

                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                order = loadedOrder,
                                errorMessage = null
                            )

                        /*
                         * Yalnızca teslim edilmiş
                         * siparişlerde mevcut
                         * değerlendirme kontrol edilir.
                         */
                        if (
                            loadedOrder.orderStatus ==
                            OrderStatus.DELIVERED && (!silent || !_uiState.value.hasCheckedReview)
                        ) {
                            loadExistingReview(
                                targetOrderId =
                                    loadedOrder.orderId
                            )
                        }
                    } else {
                        showError(
                            parseErrorMessage(
                                response.errorBody()
                                    ?.string()
                            )
                                ?: "Sipariş detayı alınamadı."
                        )
                    }

                } catch (e: CancellationException) { throw e
                } catch (_: IOException) {
                    showError(
                        "Sunucuya bağlanılamadı."
                    )

                } catch (_: Exception) {
                    showError(
                        "Sipariş detayı yüklenirken bir hata oluştu."
                    )
                }
            }
    }

    private suspend fun loadExistingReview(
        targetOrderId: Int
    ) {
        val isLoggedIn =
            sessionManager
                .isLoggedIn
                .first()

        if (!isLoggedIn) {
            _uiState.value =
                _uiState.value.copy(
                    isReviewStatusLoading = false,
                    hasCheckedReview = false,
                    errorMessage =
                        "Oturum bilgisi bulunamadı."
                )

            return
        }

        _uiState.value =
            _uiState.value.copy(
                isReviewStatusLoading = true,
                hasCheckedReview = false
            )

        try {
            /*
             * JWT artık ViewModel veya Repository
             * üzerinden taşınmaz.
             *
             * AuthorizationInterceptor tokenı
             * Keystore üzerinden otomatik ekler.
             */
            val response =
                reviewRepository
                    .getMyReviews()

            val responseBody =
                response.body()

            if (
                response.isSuccessful &&
                responseBody?.success == true &&
                responseBody.data != null
            ) {
                val existingReview =
                    responseBody.data
                        .firstOrNull { review ->
                            review.orderId ==
                                    targetOrderId
                        }

                _uiState.value =
                    _uiState.value.copy(
                        isReviewStatusLoading = false,
                        hasCheckedReview = true,
                        existingReview =
                            existingReview,
                        errorMessage = null
                    )
            } else {
                _uiState.value =
                    _uiState.value.copy(
                        isReviewStatusLoading = false,
                        hasCheckedReview = false,

                        errorMessage =
                            parseErrorMessage(
                                response.errorBody()
                                    ?.string()
                            )
                                ?: "Değerlendirme durumu alınamadı."
                    )
            }

        } catch (e: CancellationException) { throw e
        } catch (_: IOException) {
            _uiState.value =
                _uiState.value.copy(
                    isReviewStatusLoading = false,
                    hasCheckedReview = false,

                    errorMessage =
                        "Değerlendirme bilgisi için sunucuya bağlanılamadı."
                )

        } catch (_: Exception) {
            _uiState.value =
                _uiState.value.copy(
                    isReviewStatusLoading = false,
                    hasCheckedReview = false,

                    errorMessage =
                        "Değerlendirme bilgisi yüklenirken bir hata oluştu."
                )
        }
    }

    fun cancelOrder() {
        if (_uiState.value.isCancelling) {
            return
        }

        val currentOrder =
            _uiState.value.order

        if (currentOrder == null) {
            showError(
                "Sipariş bilgisi bulunamadı."
            )

            return
        }

        if (
            currentOrder.orderStatus !=
            OrderStatus.PENDING
        ) {
            showError(
                "Yalnızca onay bekleyen siparişler iptal edilebilir."
            )

            return
        }

        viewModelScope.launch {
            val isLoggedIn =
                sessionManager
                    .isLoggedIn
                    .first()

            if (!isLoggedIn) {
                showError(
                    "Oturum bilgisi bulunamadı."
                )

                return@launch
            }

            _uiState.value =
                _uiState.value.copy(
                    isCancelling = true,
                    errorMessage = null,
                    actionMessage = null
                )

            try {
                val response =
                    orderRepository
                        .cancelOrder(
                            orderId = orderId
                        )

                val responseBody =
                    response.body()

                if (
                    response.isSuccessful &&
                    responseBody?.success == true &&
                    responseBody.data != null
                ) {
                    _uiState.value =
                        _uiState.value.copy(
                            order =
                                responseBody.data,

                            isCancelling =
                                false,

                            actionMessage =
                                responseBody.message
                                    .ifBlank {
                                        "Sipariş iptal edildi."
                                    },

                            errorMessage =
                                null
                        )
                } else {
                    showError(
                        parseErrorMessage(
                            response.errorBody()
                                ?.string()
                        )
                            ?: "Sipariş iptal edilemedi."
                    )
                }

            } catch (e: CancellationException) { throw e
            } catch (_: IOException) {
                showError(
                    "Sunucuya bağlanılamadı."
                )

            } catch (_: Exception) {
                showError(
                    "Sipariş iptal edilirken bir hata oluştu."
                )
            }
        }
    }

    fun showReviewForm() {
        val currentOrder =
            _uiState.value.order

        when {
            currentOrder == null -> {
                showError(
                    "Sipariş bilgisi bulunamadı."
                )
            }

            currentOrder.orderStatus !=
                    OrderStatus.DELIVERED -> {

                showError(
                    "Yalnızca teslim edilmiş siparişler değerlendirilebilir."
                )
            }

            !_uiState.value
                .hasCheckedReview -> {

                showError(
                    "Değerlendirme durumu henüz doğrulanmadı."
                )
            }

            _uiState.value
                .existingReview != null -> {

                showError(
                    "Bu sipariş daha önce değerlendirilmiş."
                )
            }

            else -> {
                _uiState.value =
                    _uiState.value.copy(
                        isReviewFormVisible =
                            true,

                        errorMessage =
                            null,

                        actionMessage =
                            null
                    )
            }
        }
    }

    fun hideReviewForm() {
        if (
            _uiState.value
                .isSubmittingReview
        ) {
            return
        }

        _uiState.value =
            _uiState.value.copy(
                isReviewFormVisible =
                    false,

                errorMessage =
                    null
            )
    }

    fun selectRating(
        rating: Int
    ) {
        if (
            rating !in 1..5 ||
            _uiState.value
                .isSubmittingReview
        ) {
            return
        }

        _uiState.value =
            _uiState.value.copy(
                selectedRating = rating,
                errorMessage = null
            )
    }

    fun updateReviewComment(
        value: String
    ) {
        if (
            value.length > 1000 ||
            _uiState.value
                .isSubmittingReview
        ) {
            return
        }

        _uiState.value =
            _uiState.value.copy(
                reviewComment = value,
                errorMessage = null
            )
    }

    fun submitReview() {
        if (
            _uiState.value.isSubmittingReview ||
            _uiState.value.isLoading
        ) {
            return
        }

        val currentOrder =
            _uiState.value.order

        val rating =
            _uiState.value
                .selectedRating

        val comment =
            _uiState.value
                .reviewComment
                .trim()

        when {
            currentOrder == null -> {
                showError(
                    "Sipariş bilgisi bulunamadı."
                )

                return
            }

            currentOrder.orderStatus !=
                    OrderStatus.DELIVERED -> {

                showError(
                    "Yalnızca teslim edilmiş siparişler değerlendirilebilir."
                )

                return
            }

            _uiState.value
                .existingReview != null -> {

                showError(
                    "Bu sipariş daha önce değerlendirilmiş."
                )

                return
            }

            rating !in 1..5 -> {
                showError(
                    "Lütfen 1 ile 5 arasında bir puan seçin."
                )

                return
            }

            comment.length > 1000 -> {
                showError(
                    "Yorum en fazla 1000 karakter olabilir."
                )

                return
            }
        }

        submitReviewJob?.cancel()

        submitReviewJob =
            viewModelScope.launch {

                val isLoggedIn =
                    sessionManager
                        .isLoggedIn
                        .first()

                if (!isLoggedIn) {
                    showError(
                        "Oturum bilgisi bulunamadı."
                    )

                    return@launch
                }

                _uiState.value =
                    _uiState.value.copy(
                        isSubmittingReview =
                            true,

                        errorMessage =
                            null,

                        actionMessage =
                            null
                    )

                try {
                    /*
                     * Token parametresi artık yok.
                     * JWT AuthorizationInterceptor
                     * tarafından eklenir.
                     */
                    val response =
                        reviewRepository
                            .createReview(
                                orderId =
                                    currentOrder
                                        .orderId,

                                rating =
                                    rating,

                                comment =
                                    comment
                            )

                    val responseBody =
                        response.body()

                    if (
                        response.isSuccessful &&
                        responseBody?.success == true &&
                        responseBody.data != null
                    ) {
                        _uiState.value =
                            _uiState.value.copy(
                                isSubmittingReview =
                                    false,

                                isReviewFormVisible =
                                    false,

                                hasCheckedReview =
                                    true,

                                existingReview =
                                    responseBody.data,

                                actionMessage =
                                    responseBody.message
                                        .ifBlank {
                                            "Değerlendirmeniz kaydedildi."
                                        },

                                errorMessage =
                                    null
                            )
                    } else {
                        showError(
                            parseErrorMessage(
                                response.errorBody()
                                    ?.string()
                            )
                                ?: "Değerlendirme gönderilemedi."
                        )
                    }

                } catch (e: CancellationException) { throw e
                } catch (_: IOException) {
                    showError(
                        "Sunucuya bağlanılamadı."
                    )

                } catch (_: Exception) {
                    showError(
                        "Değerlendirme gönderilirken bir hata oluştu."
                    )
                }
            }
    }

    fun clearMessages() {
        _uiState.value =
            _uiState.value.copy(
                errorMessage = null,
                actionMessage = null
            )
    }

    private fun showError(
        message: String
    ) {
        _uiState.value =
            _uiState.value.copy(
                isLoading = false,
                isCancelling = false,
                isSubmittingReview = false,
                errorMessage = message
            )
    }

    private fun parseErrorMessage(
        errorJson: String?
    ): String? {
        return ApiErrorParser
            .parse(
                errorJson
            )
            .message
    }
}
