package com.example.billing

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.Immutable
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.example.R
import com.example.data.local.CoinPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SupporterProductIds {
  const val KEEPER_OF_FATE = "tip_celestial_299"
  const val MASTER_OF_FATE = "tip_super_499"
  const val THEME_KOI_POND = "theme_koi_pond"
  const val THEME_BLOOD_ECLIPSE = "theme_blood_eclipse"

  val TIP_TIERS = listOf(KEEPER_OF_FATE, MASTER_OF_FATE)
  val THEME_PRODUCTS = listOf(THEME_KOI_POND, THEME_BLOOD_ECLIPSE)
  val ALL = TIP_TIERS + THEME_PRODUCTS
}

@Immutable
data class BillingMessageEvent(
  val id: Long,
  val message: String,
)

@Immutable
data class SupporterBillingUiState(
  val isConnected: Boolean = false,
  val isPurchasing: Boolean = false,
  val formattedPrices: Map<String, String> = emptyMap(),
  val messageEvent: BillingMessageEvent? = null,
)

class SupporterBillingManager(
  context: Context,
  private val preferencesRepository: CoinPreferencesRepository,
) {
  private val appContext = context.applicationContext
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _uiState = MutableStateFlow(SupporterBillingUiState())
  val uiState: StateFlow<SupporterBillingUiState> = _uiState.asStateFlow()

  private var productDetailsMap: Map<String, ProductDetails> = emptyMap()
  private var nextMessageId = 1L

  private val purchasesUpdatedListener =
    PurchasesUpdatedListener { billingResult, purchases ->
      _uiState.update { it.copy(isPurchasing = false) }
      when (billingResult.responseCode) {
        BillingClient.BillingResponseCode.OK -> {
          if (!purchases.isNullOrEmpty()) {
            scope.launch { handlePurchases(purchases, notifySuccess = true) }
          }
        }
        BillingClient.BillingResponseCode.USER_CANCELED -> Unit
        else -> {
          emitMessage(appContext.getString(R.string.billing_unavailable))
        }
      }
    }

  private val billingClient: BillingClient =
    BillingClient.newBuilder(appContext)
      .setListener(purchasesUpdatedListener)
      .enablePendingPurchases(
        PendingPurchasesParams.newBuilder().enableOneTimeProducts().build(),
      )
      .build()

  init {
    connectAndSync()
  }

  fun connectAndSync() {
    if (billingClient.isReady) {
      scope.launch {
        queryProducts()
        queryOwnedPurchases(notifyIfNone = false)
      }
      return
    }

    billingClient.startConnection(
      object : BillingClientStateListener {
        override fun onBillingSetupFinished(billingResult: BillingResult) {
          val ok = billingResult.responseCode == BillingClient.BillingResponseCode.OK
          _uiState.update { it.copy(isConnected = ok) }
          if (ok) {
            scope.launch {
              queryProducts()
              queryOwnedPurchases(notifyIfNone = false)
            }
          }
        }

        override fun onBillingServiceDisconnected() {
          _uiState.update { it.copy(isConnected = false) }
        }
      },
    )
  }

  fun refreshPurchasesOnResume() {
    if (billingClient.isReady) {
      scope.launch { queryOwnedPurchases(notifyIfNone = false) }
    } else {
      connectAndSync()
    }
  }

  fun restorePurchases() {
    if (!billingClient.isReady) {
      connectAndSync()
      emitMessage(appContext.getString(R.string.billing_unavailable))
      return
    }
    scope.launch {
      queryProducts()
      queryOwnedPurchases(notifyIfNone = true)
    }
  }

  fun launchTipPurchase(activity: Activity?, productId: String) {
    if (activity == null) return
    val details = productDetailsMap[productId]
    if (!billingClient.isReady || details == null) {
      connectAndSync()
      emitMessage(appContext.getString(R.string.billing_unavailable))
      return
    }

    val offerToken =
      details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.offerToken
        ?: @Suppress("DEPRECATION") details.oneTimePurchaseOfferDetails?.offerToken

    val paramsBuilder =
      BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(details)
    if (!offerToken.isNullOrEmpty()) {
      paramsBuilder.setOfferToken(offerToken)
    }

    val flowParams =
      BillingFlowParams.newBuilder()
        .setProductDetailsParamsList(listOf(paramsBuilder.build()))
        .build()

    _uiState.update { it.copy(isPurchasing = true) }
    val result = billingClient.launchBillingFlow(activity, flowParams)
    if (result.responseCode != BillingClient.BillingResponseCode.OK) {
      _uiState.update { it.copy(isPurchasing = false) }
      emitMessage(appContext.getString(R.string.billing_unavailable))
    }
  }

  fun clearMessage(eventId: Long) {
    _uiState.update { state ->
      if (state.messageEvent?.id == eventId) state.copy(messageEvent = null) else state
    }
  }

  fun destroy() {
    runCatching { billingClient.endConnection() }
  }

  private suspend fun queryProducts() {
    val products =
      SupporterProductIds.ALL.map { id ->
        QueryProductDetailsParams.Product.newBuilder()
          .setProductId(id)
          .setProductType(BillingClient.ProductType.INAPP)
          .build()
      }
    val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
    val result = withContext(Dispatchers.IO) { billingClient.queryProductDetails(params) }
    if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
      val list = result.productDetailsList ?: emptyList()
      productDetailsMap = list.associateBy { it.productId }
      val prices =
        list.mapNotNull { details ->
          val price =
            details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.formattedPrice
              ?: @Suppress("DEPRECATION") details.oneTimePurchaseOfferDetails?.formattedPrice
          if (price != null) details.productId to price else null
        }.toMap()
      _uiState.update { it.copy(formattedPrices = prices) }
    }
  }

  private suspend fun queryOwnedPurchases(notifyIfNone: Boolean) {
    val params =
      QueryPurchasesParams.newBuilder()
        .setProductType(BillingClient.ProductType.INAPP)
        .build()
    val result = withContext(Dispatchers.IO) { billingClient.queryPurchasesAsync(params) }
    if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
      val granted = handlePurchases(result.purchasesList, notifySuccess = notifyIfNone)
      if (!granted && notifyIfNone) {
        emitMessage(appContext.getString(R.string.billing_restore_none))
      }
    } else if (notifyIfNone) {
      emitMessage(appContext.getString(R.string.billing_unavailable))
    }
  }

  private suspend fun handlePurchases(
    purchases: List<Purchase>,
    notifySuccess: Boolean,
  ): Boolean {
    val unlockedIds = mutableSetOf<String>()
    var hasPending = false

    for (purchase in purchases) {
      val matchingIds = purchase.products.filter { it in SupporterProductIds.ALL }
      if (matchingIds.isEmpty()) continue

      when (purchase.purchaseState) {
        Purchase.PurchaseState.PURCHASED -> {
          if (!purchase.isAcknowledged) {
            val ackParams =
              AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            val ackResult =
              withContext(Dispatchers.IO) { billingClient.acknowledgePurchase(ackParams) }
            if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
              continue
            }
          }
          unlockedIds.addAll(matchingIds)
        }
        Purchase.PurchaseState.PENDING -> {
          hasPending = true
        }
      }
    }

    if (unlockedIds.isNotEmpty()) {
      preferencesRepository.recordSupporterUnlock(unlockedIds)
      if (notifySuccess) {
        emitMessage(appContext.getString(R.string.billing_thank_you))
      }
      return true
    }

    if (hasPending) {
      emitMessage(appContext.getString(R.string.billing_pending))
    }
    return false
  }

  private fun emitMessage(text: String) {
    _uiState.update { state ->
      state.copy(messageEvent = BillingMessageEvent(id = nextMessageId++, message = text))
    }
  }
}
