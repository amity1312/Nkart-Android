package com.assessment.nkart.base.core

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.assessment.nkart.base.BaseApplication
import io.reactivex.disposables.CompositeDisposable

open class BaseViewModel(application: BaseApplication): AndroidViewModel(application) {
    protected val compositeDisposable = CompositeDisposable()
    open val backEvent = MutableLiveData<Boolean>()
    val progressEvent = MutableLiveData<Event<Boolean>>()
    val navigationToEvent = MutableLiveData<Event<String>>()
    val goBack: () -> Unit = {
        backEvent.postValue(true)
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.dispose()
    }
}