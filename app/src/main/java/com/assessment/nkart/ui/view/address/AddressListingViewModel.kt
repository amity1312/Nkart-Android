package com.assessment.nkart.ui.view.address

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.data.api.ApiHelper
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseViewModel
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.AddressModel
import com.assessment.nkart.utils.Logger
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject


class AddressListingViewModel @Inject constructor(val application: BaseApplication, private val apiRepository: APIRepository) : BaseViewModel(application) {

    val addressResponse = MutableLiveData<Event<List<AddressModel>>>()

    fun getAddress() {
        compositeDisposable.add(
            apiRepository
                .getAddressList(com.assessment.nkart.base.AppMemory.userModel.userId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ addressList ->
                    addressResponse.postValue(Event(addressList))
                }, { throwable ->
                    Logger.e("getAddress", "Error" + throwable.message)
                })
        )
    }

    class Factory @Inject
    constructor(private val application: BaseApplication, private val apiHelper: ApiHelper) : ViewModelProvider.AndroidViewModelFactory(application) {

        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AddressListingViewModel::class.java)) {
                return AddressListingViewModel(application, APIRepository(apiHelper)) as T
            }
            throw IllegalArgumentException("Unknown class name")
        }
    }

}

