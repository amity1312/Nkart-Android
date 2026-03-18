package com.assessment.nkart.dagger.module

import android.app.Activity
import android.content.SharedPreferences
import androidx.annotation.NonNull
import com.assessment.nkart.navigation.NavigationRouter
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class ActivityModule(private var activity: Activity) {


    @Provides
    fun provideActivity(): Activity {
        return activity
    }

    @Provides
    @com.assessment.nkart.dagger.scopes.ActivityScope
    @NonNull
    fun providesNavigationRouter(): NavigationRouter {
        return NavigationRouter(activity)
    }


    @Singleton
    @NonNull
    open fun provideAppPreferences(sharedPreferences: SharedPreferences): com.assessment.nkart.base.AppPreferences {
        return com.assessment.nkart.base.AppPreferences(sharedPreferences)
    }
}