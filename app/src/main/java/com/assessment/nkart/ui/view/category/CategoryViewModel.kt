package com.assessment.nkart.ui.view.category

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.BaseViewModel
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.CategoryModel
import com.assessment.nkart.utils.Logger
import com.assessment.nkart.data.api.ApiHelper
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject


class CategoryViewModel @Inject constructor(val application: BaseApplication, private val apiRepository: APIRepository) : BaseViewModel(application) {

    val categoryResponse = MutableLiveData<Event<List<CategoryModel>>>()

    fun getCategory() {
        progressEvent.postValue(Event(true))
        compositeDisposable.add(
            apiRepository
                .getCategory()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ categoryList ->
                    categoryResponse.postValue(Event(categoryList))
                    progressEvent.postValue(Event(false))
                }, { throwable ->
                    Logger.e("Login", "Error" + throwable.message)
                    progressEvent.postValue(Event(false))
                })
        )
    }

    class Factory @Inject
    constructor(private val application: BaseApplication, private val apiHelper: ApiHelper) : ViewModelProvider.AndroidViewModelFactory(application) {

        override fun <T : ViewModel?> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CategoryViewModel::class.java)) {
                return CategoryViewModel(application, APIRepository(apiHelper)) as T
            }
            throw IllegalArgumentException("Unknown class name")
        }
    }
}

