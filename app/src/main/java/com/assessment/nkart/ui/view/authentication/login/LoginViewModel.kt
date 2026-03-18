package com.assessment.nkart.ui.view.authentication.login

import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.R
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseViewModel
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.UserModel
import com.assessment.nkart.data.requestModels.LoginRequestModel
import com.assessment.nkart.navigation.NavigationTarget
import com.assessment.nkart.utils.Logger
import com.assessment.nkart.utils.StringUtils
import com.assessment.nkart.data.api.ApiHelper
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject

class LoginViewModel @Inject constructor(val appPreferences: com.assessment.nkart.base.AppPreferences, val application: BaseApplication, private val apiRepository: APIRepository) : BaseViewModel(application) {

    val loginResponse = MutableLiveData<Event<UserModel?>>()
    val doLoginEvent = MutableLiveData<Event<LoginRequestModel>>()
    val emailText = MutableLiveData<String>().apply { value = "" }
    val passwordText = MutableLiveData<String>().apply { value = "" }

    private fun doLogin(loginRequestModel: LoginRequestModel) {
        compositeDisposable.add(
            apiRepository
                .doLogin(loginRequestModel)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ userList ->
                    if(userList.email!=null) {
                        appPreferences.saveuserCredential(loginRequestModel.getJSON())
                        loginResponse.postValue(Event(userList))
                    }else{
                        loginResponse.postValue(Event(null))
                    }
                }, { throwable ->
                    Logger.e("Login", "Error" + throwable.message)
                    loginResponse.postValue(Event(null))
                })
        )
    }

    fun emailTextChanged(s: CharSequence, start: kotlin.Int, before: kotlin.Int, count: kotlin.Int) {
        emailText.value = s.toString()
    }

    fun passwordTextChanged(s: CharSequence, start: kotlin.Int, before: kotlin.Int, count: kotlin.Int) {
        passwordText.value = s.toString()
    }

    fun loginClick() {
        var errorMessage: String? = null
        if (isEmpty(emailText)) {
            errorMessage = getString(R.string.error_email_empty)
        } else if (!StringUtils.isEmailValid(emailText.value ?: "")) {
            errorMessage = getString(R.string.error_email_invalid)
        } else if (isEmpty(passwordText)) {
            errorMessage = getString(R.string.error_password_empty)
        } else if (passwordText.value?.length!! < 6) {
            errorMessage = getString(R.string.error_password_length)
        }
        if (errorMessage != null) {
            Toast.makeText(application.baseContext, errorMessage, Toast.LENGTH_SHORT).show()
        } else {
            var requestModel = LoginRequestModel(emailText.value, passwordText.value)
            doLogin(requestModel)
        }
    }

    private fun getString(resourceId: Int): String {
        return application.resources.getString(resourceId)
    }

    private fun isEmpty(field: MutableLiveData<String>): Boolean {
        return StringUtils.isEmpty(field.value)
    }


    fun signUpClicked() {
        navigationToEvent.postValue(Event(NavigationTarget.REGISTRATION_SCREEN))
    }

    fun forgotPasswordClicked() {
        //navigationToEvent.postValue(Event(NavigationTarget.FORGOT_PASSWORD_SCREEN))
    }

    class Factory @Inject
    constructor(private val appPreferences: com.assessment.nkart.base.AppPreferences, private val application: BaseApplication, private val apiHelper: ApiHelper) : ViewModelProvider.AndroidViewModelFactory(application) {

        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                return LoginViewModel(appPreferences, application, APIRepository(apiHelper)) as T
            }
            throw IllegalArgumentException("Unknown class name")
        }
    }
}

