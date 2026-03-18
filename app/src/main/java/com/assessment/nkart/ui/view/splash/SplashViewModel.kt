package com.assessment.nkart.ui.view.splash

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseViewModel
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.UserModel
import com.assessment.nkart.data.requestModels.LoginRequestModel
import com.assessment.nkart.utils.Logger
import com.google.gson.Gson
import com.assessment.nkart.data.api.ApiHelper
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject


class SplashViewModel @Inject constructor(val appPreferences: com.assessment.nkart.base.AppPreferences, val application: BaseApplication, private val apiRepository: APIRepository) : BaseViewModel(application) {

    val loginResponse = MutableLiveData<Event<UserModel?>>()

    fun doLogin(loginRequest: String) {
        compositeDisposable.add(
            apiRepository
                .doLogin(Gson().fromJson(loginRequest, LoginRequestModel::class.java))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ user ->
                    if (user.email != null) {
                        loginResponse.postValue(Event(user))
                    } else {
                        loginResponse.postValue(Event(null))
                    }
                }, { throwable ->
                    Logger.e("Splash Login", "Error" + throwable.message)
                    loginResponse.postValue(Event(null))
                })
        )
    }

    class Factory @Inject
    constructor(private val appPreferences: com.assessment.nkart.base.AppPreferences, private val application: BaseApplication, private val apiHelper: ApiHelper) : ViewModelProvider.AndroidViewModelFactory(application) {

        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SplashViewModel::class.java)) {
                return SplashViewModel(appPreferences, application, APIRepository(apiHelper)) as T
            }
            throw IllegalArgumentException("Unknown class name")
        }
    }
}

