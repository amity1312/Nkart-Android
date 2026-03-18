package com.assessment.nkart.ui.view.cart

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseViewModel
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.CartModel
import com.assessment.nkart.navigation.NavigationRouter
import com.assessment.nkart.navigation.NavigationTarget
import com.assessment.nkart.utils.Logger
import com.assessment.nkart.data.api.ApiHelper
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject


class CartViewModel @Inject constructor(val navigationRouter: NavigationRouter, val appPreferences: com.assessment.nkart.base.AppPreferences, val application: BaseApplication, private val apiRepository: APIRepository) : BaseViewModel(application) {

    val cartListResponse = MutableLiveData<Event<List<CartModel>?>>()
    val deleteFromcartResponse = MutableLiveData<Event<Int>>()
    val modeToWishList = MutableLiveData<Event<Int>>()
    val isLogin = MutableLiveData<Boolean>().apply {
        this.value = appPreferences.isUserLogin() }
    var selectedSize = -1
    var selectColor = -1
    var quantity = 1

    fun getCartList(userID: Int) {
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .getCartList(userID)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ cartList ->
                    com.assessment.nkart.base.AppMemory.cartListIds.clear()
                    if (!cartList.isNullOrEmpty()) {
                        com.assessment.nkart.base.AppMemory.cartListIds.clear()
                        cartList.forEach { it -> com.assessment.nkart.base.AppMemory.cartListIds.add(it.productId) }
                    }
                    cartListResponse.postValue(Event(cartList))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("getCartList", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                    cartListResponse.postValue(Event(null))
                })
        )
    }

    fun deleteFromCart(model: CartModel, position: Int) {
        var productId = model.productId
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .deleteFromCart(productId, com.assessment.nkart.base.AppMemory.userModel.userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ cartmodel ->
                    com.assessment.nkart.base.AppMemory.cartListIds.remove(model.productId)
                    deleteFromcartResponse.postValue(Event(position))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("deleteFromCart", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                    deleteFromcartResponse.postValue(Event(-1))
                })
        )
    }

    fun moveToWishList(model: CartModel, position: Int) {
        var productId = model.productId
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .addToWishlist(productId, com.assessment.nkart.base.AppMemory.userModel.userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ sucess ->
                    com.assessment.nkart.base.AppMemory.cartListIds.remove(model.productId)
                    com.assessment.nkart.base.AppMemory.wishListIds.add(model.productId)
                    deleteFromCart(model, position)
                }, { throwable ->
                    Logger.e("deleteFromCart", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                    modeToWishList.postValue(Event(-1))
                })
        )
    }

    class Factory @Inject
    constructor(private  val navigationRouter: NavigationRouter, private val appPreferences: com.assessment.nkart.base.AppPreferences, private val application: BaseApplication, private val apiHelper: ApiHelper) : ViewModelProvider.AndroidViewModelFactory(application) {

        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CartViewModel::class.java)) {
                return CartViewModel(navigationRouter, appPreferences, application, APIRepository(apiHelper)) as T
            }
            throw IllegalArgumentException("Unknown class name")
        }
    }

    fun navigateToDashboard(){
        navigationRouter.navigateTo(NavigationTarget.to(NavigationTarget.DASHBOARD_SCREEN).withIntentFlagClearTopSingleTop(true))
    }
}

