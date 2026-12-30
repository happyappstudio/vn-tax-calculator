package com.happyappstudio.vntax.core.monetization

import android.app.Activity
import android.content.Context
import android.widget.Toast
import com.android.billingclient.api.*

class BillingManager(
    private val context: Context
) : PurchasesUpdatedListener {

    private lateinit var billingClient: BillingClient

    private val productId = "taxvn_remove_ads_lifetime"

    private var isReady = false

    fun startConnection() {

        billingClient =
            BillingClient.newBuilder(context)
                .setListener(this)
                .enablePendingPurchases(
                    PendingPurchasesParams.newBuilder()
                        .enableOneTimeProducts()
                        .build()
                )
                .build()

        billingClient.startConnection(
            object : BillingClientStateListener {

                override fun onBillingSetupFinished(
                    billingResult: BillingResult
                ) {

                    if (billingResult.responseCode ==
                        BillingClient.BillingResponseCode.OK
                    ) {

                        isReady = true

                        queryPurchases()

                    }

                }

                override fun onBillingServiceDisconnected() {

                    isReady = false

                }

            }
        )
    }

    // ================= RESTORE PURCHASE =================

    private fun queryPurchases() {

        if (!isReady) return

        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        ) { billingResult, purchases ->

            if (billingResult.responseCode ==
                BillingClient.BillingResponseCode.OK
            ) {

                purchases.forEach { purchase ->

                    if (purchase.products.contains(productId)) {

                        PremiumState.setPremium(true)

                    }

                }

            }

        }

    }

    // ================= PURCHASE FLOW =================

    fun launchPurchaseFlow(activity: Activity) {

        if (!isReady) {
            showUnavailable(activity)
            return
        }

        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(
            params
        ) { billingResult, result ->

            if (billingResult.responseCode !=
                BillingClient.BillingResponseCode.OK
            ) {
                showUnavailable(activity)
                return@queryProductDetailsAsync
            }

            val productDetailsList = result.productDetailsList

            if (productDetailsList.isNullOrEmpty()) {
                showUnavailable(activity)
                return@queryProductDetailsAsync
            }

            val productDetails = productDetailsList.first()

            val productDetailsParams =
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)
                    .build()

            val flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(productDetailsParams)
                )
                .build()

            billingClient.launchBillingFlow(activity, flowParams)

        }

    }

    private fun showUnavailable(activity: Activity) {
        activity.runOnUiThread {
            Toast.makeText(
                activity,
                "Chưa kết nối được Google Play. Vui lòng thử lại sau.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // ================= PURCHASE CALLBACK =================

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {

        if (billingResult.responseCode ==
            BillingClient.BillingResponseCode.OK &&
            purchases != null
        ) {

            purchases.forEach { purchase ->

                handlePurchase(purchase)

            }

        }

    }

    // ================= HANDLE PURCHASE =================

    private fun handlePurchase(purchase: Purchase) {

        if (!purchase.products.contains(productId)) return

        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {

            if (!purchase.isAcknowledged) {

                val acknowledgeParams =
                    AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()

                billingClient.acknowledgePurchase(
                    acknowledgeParams
                ) { billingResult ->

                    if (billingResult.responseCode ==
                        BillingClient.BillingResponseCode.OK
                    ) {

                        PremiumState.setPremium(true)

                    }

                }

            } else {

                PremiumState.setPremium(true)

            }

        }

    }

}