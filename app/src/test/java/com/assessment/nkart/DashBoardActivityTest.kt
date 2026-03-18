package com.assessment.nkart

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.assessment.nkart.base.AppMemory
import com.assessment.nkart.base.AppPreferences
import com.assessment.nkart.base.BaseApplication
import com.assessment.nkart.base.core.Event
import com.assessment.nkart.data.api.APIRepository
import com.assessment.nkart.data.models.*
import com.assessment.nkart.navigation.NavigationRouter
import com.assessment.nkart.ui.view.dashboard.DashboardViewModel
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.android.plugins.RxAndroidPlugins
import io.reactivex.schedulers.Schedulers
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import java.util.concurrent.Callable

@RunWith(JUnit4::class)
class DashBoardActivityTest {

    @Mock
    lateinit var navigationRouter: NavigationRouter
    @Mock
    lateinit var appPreferences: AppPreferences
    @Mock
    lateinit var apiRepository: APIRepository
    @Mock
    lateinit var application: BaseApplication
    @Mock
    lateinit var appMemory: AppMemory
    @Mock
    lateinit var userModel: UserModel
    @Mock
    lateinit var categoryResponseObserver :Observer<Event<List<CategoryModel>>>
    @Mock
    lateinit var cartListResponseObserver: Observer<Event<Int>>
    @Mock
    lateinit var errorHandlerObserver: Observer<Event<String?>>
    @Mock
    lateinit var dashboardResponseObserver: Observer<Event<DashboardModel>>
    @Mock
    lateinit var productResponseObserver: Observer<Event<List<ProductModel>>>
    @get:Rule
    var rule: TestRule = InstantTaskExecutorRule()
    lateinit var dashboardViewModel : DashboardViewModel

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
        RxAndroidPlugins.setInitMainThreadSchedulerHandler { scheduler: Callable<Scheduler?>? -> Schedulers.trampoline() }
        dashboardViewModel = DashboardViewModel(navigationRouter, appPreferences, application, apiRepository)
        dashboardViewModel.categoryResponse.observeForever(categoryResponseObserver)
        dashboardViewModel.cartListResponse.observeForever(cartListResponseObserver)
        dashboardViewModel.errorHandler.observeForever(errorHandlerObserver)
        dashboardViewModel.dashboardResponse.observeForever(dashboardResponseObserver)
        dashboardViewModel.productResponse.observeForever(productResponseObserver)
    }

    @Test
    fun getCategoryTest() {
        val categoryModel = CategoryModel()
        val categoryList : List<CategoryModel> = arrayListOf(categoryModel)
        Mockito.`when`(apiRepository.getCategory()).thenReturn(Observable.just(categoryList))
        dashboardViewModel.getCategory()
        Mockito.verify(apiRepository).getCategory()
        Mockito.verify(categoryResponseObserver).onChanged(Mockito.any())
    }

    @Test
    fun getCartListTest() {
        val cartModel = CartModel( )
        val cartList: List<CartModel> = arrayListOf(cartModel)
        Mockito.`when`(apiRepository.getCartList(1)).thenReturn(Observable.just(cartList))
        dashboardViewModel.getCartList(1)
        Mockito.verify(apiRepository).getCartList(1)
        Mockito.verify(cartListResponseObserver).onChanged(Mockito.any())
    }

    @Test
    fun getProductTest(){
        val productModel = ProductModel( )
        val productList: List<ProductModel> = arrayListOf(productModel)
        Mockito.`when`(apiRepository.getProductList(1)).thenReturn(Observable.just(productList))
        dashboardViewModel.getProduct()
        Mockito.verify(apiRepository).getProductList(1)
        Mockito.verify(productResponseObserver).onChanged(Mockito.any())
    }
/*
    @Test
    fun getDashboardDataTest(){
        val dashboardModel = DashboardModel( )
        Mockito.`when`(apiRepository.getDashboardData(1)).thenReturn(Observable.just(dashboardModel))
        Mockito.`when`(appMemory.userModel).thenReturn(userModel)
        Mockito.`when`(userModel.userId).thenReturn(1)
        dashboardViewModel.getDashboardData()
        Mockito.verify(apiRepository).getDashboardData(1)
        Mockito.verify(cartListResponseObserver).onChanged(Mockito.any())
    }

     @Test
     fun getCartListFailureTest() {
         Mockito.`when`(apiRepository.getCartList(1)).thenReturn(Observable.error(Throwable("Error")))
         dashboardViewModel.getCartList(1)
         Mockito.verify(apiRepository).getCartList(1)
         Mockito.verify(errorHandlerObserver).onChanged(Mockito.any())
     }

     @Test
     fun getCategoryFailureTest() {
         Mockito.`when`(apiRepository.getCategory()).thenReturn(Observable.error(Throwable("Error")))
         dashboardViewModel.getCategory()
         Mockito.verify(apiRepository).getCategory()
         Mockito.verify(errorHandlerObserver).onChanged(Mockito.any())
     }*/
}