package com.assessment.nkart.ui.view.authentication.login

import android.os.Bundle
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.R
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseActivity
import com.assessment.nkart.dagger.CoreDI
import com.assessment.nkart.data.api.ApiServiceImpl
import com.assessment.nkart.databinding.ActivityLoginBinding
import com.assessment.nkart.navigation.NavigationRouter
import com.assessment.nkart.navigation.NavigationTarget
import com.assessment.nkart.data.api.ApiHelper
import javax.inject.Inject

class LoginActivity : BaseActivity() {

    @Inject
    lateinit var navigationRouter: NavigationRouter
    @Inject
    lateinit var appPreferences: com.assessment.nkart.base.AppPreferences
    internal lateinit var LoginViewModelFactory: LoginViewModel.Factory
    private lateinit var binding: ActivityLoginBinding
    private lateinit var loginViewModel: LoginViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CoreDI.getActivityComponent(this).inject(this)
        setUpViewModel()
        setUpBinding()
        setUpObserver()
    }

    private fun setUpViewModel() {
        LoginViewModelFactory = LoginViewModel.Factory(appPreferences, this.application as BaseApplication, ApiHelper(ApiServiceImpl()))
        loginViewModel = ViewModelProvider(this, LoginViewModelFactory).get(LoginViewModel::class.java)
        registerGoBack(loginViewModel)
    }

    private fun setUpBinding() {
        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)
        binding.loginViewModel = loginViewModel
    }

    private fun setUpObserver() {
        loginViewModel.doLoginEvent.observe(this, Observer { event ->
            event?.getContentIfNotHandled()?.let {
            }
        })
        loginViewModel.loginResponse.observe(this, Observer { event ->
            var response = event?.getContentIfNotHandled()
                if (response != null) {
                    var response = response
                    com.assessment.nkart.base.AppMemory.userModel = response
                    appPreferences.setUserLogin(true)
                    setResult(RESULT_OK)
                    finish()
                } else {
                    showToast(getString(R.string.invalid_email_or_password))
                }
        })
        loginViewModel.progressEvent.observe(this, Observer { event ->
            event?.getContentIfNotHandled()?.let {
                if (it) {

                } else {

                }
            }
        })
        loginViewModel.navigationToEvent.observe(this, Observer { event ->
            event?.getContentIfNotHandled()?.let {
                var screenName = it
                navigationRouter.navigateTo(NavigationTarget.to(screenName))
            }
        })
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

