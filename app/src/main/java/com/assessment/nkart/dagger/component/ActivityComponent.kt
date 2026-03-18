package com.assessment.nkart.dagger.component

import com.assessment.nkart.base.core.BaseActivity
import com.assessment.nkart.dagger.module.ActivityModule
import com.assessment.nkart.ui.view.address.AddressListingActivity
import com.assessment.nkart.ui.view.authentication.login.LoginActivity
import com.assessment.nkart.ui.view.authentication.registeration.RegistrationActivity
import com.assessment.nkart.ui.view.cart.CartActivity
import com.assessment.nkart.ui.view.category.CategoryActivity
import com.assessment.nkart.ui.view.dashboard.DashBoardActivity
import com.assessment.nkart.ui.view.pdp.ProductDetailsActivity
import com.assessment.nkart.ui.view.plp.ProductListActivity
import com.assessment.nkart.ui.view.splash.SplashActivity
import com.assessment.nkart.ui.view.wishlist.WishListActivity
import dagger.Subcomponent

@com.assessment.nkart.dagger.scopes.ActivityScope
@Subcomponent(modules = [ActivityModule::class])
interface ActivityComponent {

    fun inject(activity: BaseActivity?)
    fun inject(activity: DashBoardActivity)
    fun inject(activity: SplashActivity)
    fun inject(activity: LoginActivity)
    fun inject(activity: RegistrationActivity)
    fun inject(activity: CategoryActivity)
    fun inject(activity: ProductListActivity)
    fun inject(activity: ProductDetailsActivity)
    fun inject(activity: CartActivity)
    fun inject(activity: AddressListingActivity)
    fun inject(activity: WishListActivity)
}