package com.assessment.nkart.ui.view.pdp

import android.view.View
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseViewModel
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.ProductDetailsModel
import com.assessment.nkart.utils.Logger
import com.assessment.nkart.data.api.ApiHelper
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject


class ProductDetailsViewModel @Inject constructor(val appPreferences: com.assessment.nkart.base.AppPreferences, val application: BaseApplication, private val apiRepository: APIRepository) : BaseViewModel(application) {

    val productDetailsResponse = MutableLiveData<Event<ProductDetailsModel?>>()
    val addToCardResponse = MutableLiveData<Event<Boolean?>>()
    val wishListUpdate = MutableLiveData<Event<Boolean>>()
    val isLogin = MutableLiveData<Boolean>().apply {
        this.value = appPreferences.isUserLogin() }
    var selectedSize = -1
    var selectColor = -1
    var quantity = 1


    fun getProductDetails(productId: Int) {
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .getProductDetails(productId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ productDetails ->
                    productDetailsResponse.postValue(Event(productDetails))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("getProductDetails", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                    productDetailsResponse.postValue(Event(null))
                })
        )
    }

    fun wishlist(v: View) {
        var productId = v.tag  as Int
        progressEvent.postValue(Event(true))
        if(com.assessment.nkart.base.AppMemory.wishListIds.contains(productId)){
            removeFromWishList(productId)
        }else{
            addToWishList(productId)
        }

    }

    private fun removeFromWishList(productId :Int ){
        compositeDisposable.add(
            apiRepository
                .addToWishlist(productId, com.assessment.nkart.base.AppMemory.userModel.userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ sucess ->
                    com.assessment.nkart.base.AppMemory.wishListIds.remove(productId)
                    wishListUpdate.postValue(Event(false))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("wishlist", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                })
        )
    }

    private fun addToWishList(productId :Int ){
        compositeDisposable.add(
            apiRepository
                .addToWishlist(productId, com.assessment.nkart.base.AppMemory.userModel.userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ sucess ->
                    com.assessment.nkart.base.AppMemory.wishListIds.add(productId)
                    wishListUpdate.postValue(Event(true))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("wishlist", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                })
        )
    }

    fun addToCart(v: View) {
        var productId = v.tag  as Int
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .addToCart(productId, com.assessment.nkart.base.AppMemory.userModel.userId, selectedSize, selectColor,1)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ success ->
                    addToCardResponse.postValue(Event(success))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("addToCart", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                    addToCardResponse.postValue(Event(false))
                })
        )
    }

    class Factory @Inject
    constructor(private val appPreferences: com.assessment.nkart.base.AppPreferences, private val application: BaseApplication, private val apiHelper: ApiHelper) : ViewModelProvider.AndroidViewModelFactory(application) {

        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProductDetailsViewModel::class.java)) {
                return ProductDetailsViewModel(appPreferences, application, APIRepository(apiHelper)) as T
            }
            throw IllegalArgumentException("Unknown class name")
        }
    }
}

