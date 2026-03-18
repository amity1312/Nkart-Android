package com.assessment.nkart.dagger.component

import com.assessment.nkart.dagger.module.ActivityModule
import com.assessment.nkart.dagger.module.AppModule
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class])
interface AppComponent {

    fun plus(activityModule: ActivityModule): ActivityComponent

}