package com.assessment.nkart.ui.view.wishlist

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseViewModel
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.WishListModel
import com.assessment.nkart.utils.Logger
import com.assessment.nkart.data.api.ApiHelper
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject


class WishListViewModel @Inject constructor(val appPreferences: com.assessment.nkart.base.AppPreferences, val application: BaseApplication, private val apiRepository: APIRepository) : BaseViewModel(application) {

    val wishListResponse = MutableLiveData<Event<List<WishListModel>?>>()
    val deleteFromWishlistResponse = MutableLiveData<Event<Int>>()
    val addToCardResponse = MutableLiveData<Event<Int>>()
    val isLogin = MutableLiveData<Boolean>().apply { this.value = appPreferences.isUserLogin() }
    var quantity = 1

    fun getWishList(userID: Int) {
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .getWishList(userID)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ wishList ->
                    com.assessment.nkart.base.AppMemory.cartListIds.clear()
                    if (!wishList.isNullOrEmpty()) {
                        com.assessment.nkart.base.AppMemory.wishListIds.clear()
                        wishList.forEach { it -> com.assessment.nkart.base.AppMemory.wishListIds.add(it.productId) }
                    }
                    wishListResponse.postValue(Event(wishList))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("getWishList", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                    wishListResponse.postValue(Event(null))
                })
        )
    }

    fun addToCart(wishListModel: WishListModel, position: Int) {
        var productId = wishListModel.productId
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .addToCart(productId, com.assessment.nkart.base.AppMemory.userModel.userId, 1, 1,1)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ success ->
                    com.assessment.nkart.base.AppMemory.cartListIds.add(wishListModel.productId)
                    addToCardResponse.postValue(Event(position))
                    deleteFromWishList(wishListModel,position)
                }, { throwable ->
                    Logger.e("addToCart", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                    addToCardResponse.postValue(Event(-1))
                })
        )
    }

    fun deleteFromWishList(model: WishListModel, position: Int) {
        var productId = model.productId
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .deleteFromWishlist(productId, com.assessment.nkart.base.AppMemory.userModel.userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ success ->
                    deleteFromWishlistResponse.postValue(Event(position))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("deleteFromWishList", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                    deleteFromWishlistResponse.postValue(Event(-1))
                })
        )
    }

    class Factory @Inject
    constructor(private val appPreferences: com.assessment.nkart.base.AppPreferences, private val application: BaseApplication, private val apiHelper: ApiHelper) : ViewModelProvider.AndroidViewModelFactory(application) {

        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WishListViewModel::class.java)) {
                return WishListViewModel(appPreferences, application, APIRepository(apiHelper)) as T
            }
            throw IllegalArgumentException("Unknown class name")
        }
    }
}

