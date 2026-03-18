package com.assessment.nkart.ui.view.address

import android.os.Bundle
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.assessment.nkart.data.api.ApiHelper
import com.assessment.nkart.R
import com.assessment.nkart.base.AppPreferences
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseActivity
import com.assessment.nkart.dagger.CoreDI
import com.assessment.nkart.data.api.ApiServiceImpl
import com.assessment.nkart.databinding.ActivityAddressListBinding
import com.assessment.nkart.navigation.NavigationRouter
import com.assessment.nkart.ui.common.IRecyclerItemClickListener
import com.assessment.nkart.ui.view.adapter.AddressListAdapter
import javax.inject.Inject

class AddressListingActivity : BaseActivity() {

    internal lateinit var addressListingViewModelFactory: AddressListingViewModel.Factory


    @Inject
    lateinit var navigationRouter: NavigationRouter

    @Inject
    lateinit var appPreferences: com.assessment.nkart.base.AppPreferences

    private lateinit var viewModel: AddressListingViewModel
    private lateinit var binding: ActivityAddressListBinding

    lateinit var addressListAdapter: AddressListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CoreDI.getActivityComponent(this).inject(this)
        setUpViewModel()
        setUpBinding()
        setUpObserver()
        init()
    }

    private fun setUpViewModel() {
        addressListingViewModelFactory = AddressListingViewModel.Factory(this.application as BaseApplication, ApiHelper(ApiServiceImpl()))
        viewModel = ViewModelProvider(this, addressListingViewModelFactory).get(AddressListingViewModel::class.java)
        registerGoBack(viewModel)
    }

    private fun setUpBinding() {
        binding = DataBindingUtil.setContentView(this, R.layout.activity_address_list)
        binding.viewModel = viewModel
    }


    private fun setUpObserver() {
        viewModel.progressEvent.observe(this, Observer { event ->
            event?.getContentIfNotHandled()?.let {
                if (it) {
                    progressDialog.show(this@AddressListingActivity, getString(R.string.pelase_wait))
                } else {
                    progressDialog.dialog.dismiss()
                }
            }
        })
        viewModel.addressResponse.observe(this, Observer { event ->
            event?.getContentIfNotHandled()?.let {
                if (it != null && it.isNotEmpty()) {
                    addressListAdapter.setData(it)
                } else {
                    binding.btnDefault.visibility = View.GONE
                }
            }
        })
    }

    private fun init() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        addressListAdapter = AddressListAdapter(this@AddressListingActivity, object : IRecyclerItemClickListener {
            override fun onItemClick(data: Any?, position: Int) {
                var list = (addressListAdapter.addressList as ArrayList)
                list.removeAt(position)
                addressListAdapter.setData(list)
            }
        })
        binding.recyclerView.adapter = addressListAdapter
        viewModel.getAddress()
    }

}