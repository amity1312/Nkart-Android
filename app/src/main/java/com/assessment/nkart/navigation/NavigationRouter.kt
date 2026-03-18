/*
 * Copyright © 2017 Nedbank. All rights reserved.
 */
package com.assessment.nkart.navigation

import android.app.Activity
import com.assessment.nkart.utils.Logger
import io.reactivex.Observable
import java.util.*
import javax.inject.Inject

class NavigationRouter @Inject constructor(private val activity: Activity) {
    fun navigateTo(navigationTarget: NavigationTarget): Boolean {
        for (navigator in navigators) {
            if (navigator.navigateTo(navigationTarget, activity)) {
                return true
            }
        }
        Logger.e("NavigationRouter", "Don't know how to perform navigation to " + navigationTarget.target)
        return false
    }

    fun navigateWithResult(navigationTarget: NavigationTarget?): Observable<NavigationResult> {
        for (navigator in navigators) {
            val navigationResultObservable = navigator.navigateWithResult(navigationTarget, activity)
            if (navigationResultObservable != null) {
                return navigationResultObservable
            }
        }
        return Observable.just(NavigationResult())
    }

    companion object {
        private val navigators: MutableList<com.assessment.nkart.navigation.INavigator> = ArrayList()
        fun registerNavigator(navigator: com.assessment.nkart.navigation.INavigator) {
            navigators.add(navigator)
        }
    }
}