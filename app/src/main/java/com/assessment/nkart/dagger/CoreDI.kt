package com.assessment.nkart.dagger

import android.app.Application
import com.assessment.nkart.base.core.BaseActivity
import com.assessment.nkart.dagger.component.ActivityComponent
import com.assessment.nkart.dagger.component.AppComponent
import com.assessment.nkart.dagger.component.DaggerAppComponent
import com.assessment.nkart.dagger.module.ActivityModule
import com.assessment.nkart.dagger.module.AppModule

//@Singleton
class CoreDI {

    companion object {
        private var applicationComponent: AppComponent? = null

        @JvmStatic
        fun getApplicationComponent(application: Application?): AppComponent {
            if (applicationComponent == null) {
                applicationComponent = DaggerAppComponent.builder().appModule(AppModule(application!!)).build()
            }
            return applicationComponent!!
        }

        @JvmStatic
        fun getActivityComponent(activity: BaseActivity) : ActivityComponent{
            return getApplicationComponent(activity.application).plus(ActivityModule(activity))
        }
    }
}