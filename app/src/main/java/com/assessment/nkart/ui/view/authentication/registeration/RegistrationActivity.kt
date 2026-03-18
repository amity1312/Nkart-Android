package com.assessment.nkart.ui.view.authentication.registeration

import android.os.Bundle
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.R
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseActivity
import com.assessment.nkart.dagger.CoreDI
import com.assessment.nkart.data.api.ApiServiceImpl
import com.assessment.nkart.databinding.ActivityRegistrationBinding
import com.assessment.nkart.navigation.NavigationRouter
import com.assessment.nkart.navigation.NavigationTarget
import com.assessment.nkart.data.api.ApiHelper
import javax.inject.Inject

class RegistrationActivity : BaseActivity() {

    internal lateinit var registrationViewModelFactory: RegistrationViewModel.Factory
    @Inject
    lateinit var navigationRouter: NavigationRouter
    @Inject
    lateinit var appPreferences: com.assessment.nkart.base.AppPreferences
    private lateinit var viewModel: RegistrationViewModel
    private lateinit var binding: ActivityRegistrationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CoreDI.getActivityComponent(this).inject(this)
        setUpViewModel()
        setUpBinding()
        setUpObserver()
    }

    private fun setUpViewModel() {
        registrationViewModelFactory = RegistrationViewModel.Factory(this.application as BaseApplication, ApiHelper(ApiServiceImpl()))
        viewModel = ViewModelProvider(this, registrationViewModelFactory).get(RegistrationViewModel::class.java)
        registerGoBack(viewModel)
    }

    private fun setUpBinding() {
        binding = DataBindingUtil.setContentView(this, R.layout.activity_registration)
        binding.signUpViewModel = viewModel
    }

    private fun setUpObserver() {
        viewModel.progressEvent.observe(this, Observer { event ->
            event?.getContentIfNotHandled()?.let {
                if (it) {

                } else {

                }
            }
        })
        viewModel.registerResponse.observe(this, Observer { event ->
            event?.getContentIfNotHandled()?.let {
                val response = it
                appPreferences.setUserLogin(true)
                navigationRouter.navigateTo(NavigationTarget.to(NavigationTarget.DASHBOARD_SCREEN)
                    .withIntentFlagClearTopSingleTop(true))
            }
        })
    }
}