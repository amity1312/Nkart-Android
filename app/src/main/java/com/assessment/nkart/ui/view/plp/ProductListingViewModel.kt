package com.assessment.nkart.ui.view.plp

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseViewModel
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.ProductDetailsModel
import com.assessment.nkart.data.models.ProductModel
import com.assessment.nkart.utils.Logger
import com.assessment.nkart.data.api.ApiHelper
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject


class ProductListingViewModel @Inject constructor(val appPreferences: com.assessment.nkart.base.AppPreferences, val application: BaseApplication, private val apiRepository: APIRepository) : BaseViewModel(application) {

    val productDetailsResponse = MutableLiveData<Event<ProductDetailsModel?>>()
    val productListReponse = MutableLiveData<Event<List<ProductModel>?>>()
    val isLogin = MutableLiveData<Boolean>().apply { this.value = appPreferences.isUserLogin() }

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

    fun fetchProductList(subCategoryId: Int) {
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .getProductListForSubCategory(subCategoryId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ productList ->
                    productListReponse.postValue(Event(productList))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("fetchProductList", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                    productListReponse.postValue(Event(null))
                })
        )
    }

    class Factory @Inject
    constructor(private val appPreferences: com.assessment.nkart.base.AppPreferences, private val application: BaseApplication, private val apiHelper: ApiHelper) : ViewModelProvider.AndroidViewModelFactory(application) {

        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProductListingViewModel::class.java)) {
                return ProductListingViewModel(appPreferences, application, APIRepository(apiHelper)) as T
            }
            throw IllegalArgumentException("Unknown class name")
        }
    }
}

