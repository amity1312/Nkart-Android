package com.assessment.nkart.ui.view.dashboard

import android.view.View
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.base.AppMemory
import com.assessment.nkart.base.AppPreferences
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.Constants
import com.assessment.nkart.base.core.BaseViewModel
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.CategoryModel
import com.assessment.nkart.data.models.DashboardModel
import com.assessment.nkart.data.models.ProductModel
import com.assessment.nkart.navigation.NavigationRouter
import com.assessment.nkart.navigation.NavigationTarget
import com.assessment.nkart.utils.Logger
import com.assessment.nkart.data.api.ApiHelper
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject

class DashboardViewModel @Inject constructor(val navigationRouter: NavigationRouter,
                                             val appPreferences: AppPreferences,
                                             val application: BaseApplication,
                                             val apiRepository: APIRepository) : BaseViewModel(application) {

    val cartListResponse = MutableLiveData<Event<Int>>()
    val categoryResponse = MutableLiveData<Event<List<CategoryModel>>>()
    val productResponse = MutableLiveData<Event<List<ProductModel>>>()
    val dashboardResponse = MutableLiveData<Event<DashboardModel>>()
    val drawerClose = MutableLiveData<Boolean>()
    val errorHandler = MutableLiveData<Event<String?>>()
    val nextScreen = MutableLiveData<Event<String>>()
    val isLogin = MutableLiveData<Boolean>().apply { this.value = appPreferences.isUserLogin() }
    var userName= MutableLiveData<String>().apply { this.value = com.assessment.nkart.base.AppMemory.userModel.getFullName() }
    var emailAddress= MutableLiveData<String>().apply { this.value = com.assessment.nkart.base.AppMemory.userModel.email }
    var pageNumber = 1
    var newCollection: List<ProductModel> = listOf()

    fun getCategory() {
        compositeDisposable.add(
            apiRepository
                .getCategory()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ categoryList ->
                    com.assessment.nkart.base.AppMemory.categoryList = categoryList
                    categoryResponse.postValue(Event(categoryList))
                }, { throwable ->
                    Logger.e("getCategory", "Error" + throwable.message)
                    errorHandler.postValue(Event(throwable.message))
                })
        )
    }


    fun getCartList(userID: Int) {
        compositeDisposable.add(
            apiRepository
                .getCartList(userID)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ cartList ->
                    com.assessment.nkart.base.AppMemory.cartListIds.clear()
                    if (!cartList.isNullOrEmpty()) {
                        cartList.forEach { it -> com.assessment.nkart.base.AppMemory.cartListIds.add(it.productId) }
                    }
                    cartListResponse.postValue(Event(com.assessment.nkart.base.AppMemory.cartListIds.size))
                }, { throwable ->
                    Logger.e("getCartList", "Error" + throwable.message)
                    errorHandler.postValue(Event(throwable.message))
                })
        )
    }

    fun getDashboardData() {
        compositeDisposable.add(
            apiRepository
                .getDashboardData(AppMemory.userModel.userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ dashboardData ->
                    dashboardResponse.postValue(Event(dashboardData))
                }, { throwable ->
                    Logger.e("dashboardData", "Error" + throwable.message)
                    errorHandler.postValue(Event(throwable.message))
                })
        )
    }

    fun getProduct() {
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .getProductList(pageNumber)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ productList ->
                    productResponse.postValue(Event(productList))
                }, { throwable ->
                    Logger.e("getProduct", "Error" + throwable.message)
                    errorHandler.postValue(Event(throwable.message))
                })
        )
    }

    class Factory @Inject
    constructor(private val navigationRouter: NavigationRouter, private val appPreferences: AppPreferences,
                private val application: BaseApplication, private val apiHelper: ApiHelper) :
        ViewModelProvider.AndroidViewModelFactory(application) {

        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                return DashboardViewModel(navigationRouter, appPreferences, application, APIRepository(apiHelper)) as T
            }
            throw IllegalArgumentException("Unknown class name")
        }
    }

    fun loginClick(view: View) {
        drawerClose()
        nextScreen.postValue(Event(NavigationTarget.LOGIN_SCREEN))
    }

    fun refreshLogin() {
        isLogin.value = appPreferences.isUserLogin()
        isLogin.postValue(isLogin.value)
        if (com.assessment.nkart.base.AppMemory.categoryList?.isEmpty() == true && isLogin.value == true) {
            getCartList(com.assessment.nkart.base.AppMemory.userModel.userId)
        }
        if(isLogin.value == true){
            userName.value = com.assessment.nkart.base.AppMemory.userModel.firstName
            emailAddress.value= com.assessment.nkart.base.AppMemory.userModel.email
            userName.postValue(userName.value)
            emailAddress.postValue(emailAddress.value)
        }
        getDashboardData()
    }

    fun crossButtonClick() {
        drawerClose()
    }

    fun newCollectionClick(view: View) {
        drawerClose()
        var navigationTarget = NavigationTarget.to(NavigationTarget.PLP_SCREEN)
        navigationTarget.withParam(Constants.BUNDLE_KEY_SUB_CATEGORY_NAME, "New Collection")
        navigationTarget.withParam(Constants.BUNDLE_KEY_PRODUCT_LIST, newCollection)
        navigationRouter.navigateTo(navigationTarget)
    }

    fun categoryClick(view: View) {
        drawerClose()
        nextScreen.postValue(Event(NavigationTarget.CATEGORY_SCREEN))
    }

    fun addressClick(view: View) {
        drawerClose()
        nextScreen.postValue(Event(NavigationTarget.ADDRESS_VIEW_SCREEN))
    }

    fun viewOrderClick(view: View) {
        drawerClose()
    }

    fun wishListClick(view: View) {
        drawerClose()
        nextScreen.postValue(Event(NavigationTarget.WISHLIST_SCREEN))
    }

    fun notificationClick(view: View) {
        drawerClose()
    }

    fun settingClick(view: View) {
        drawerClose()
    }

    fun helpClick(view: View) {
        drawerClose()
    }

    fun onLogoutClick() {
        drawerClose()
        appPreferences.logout()
        isLogin.value = false
        isLogin.postValue(false)
        com.assessment.nkart.base.AppMemory.resetMemory()
    }

    private fun drawerClose() {
        drawerClose.postValue(true)
    }
}

