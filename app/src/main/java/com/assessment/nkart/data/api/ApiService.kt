package com.assessment.nkart.data.api

import com.assessment.nkart.data.models.ArticleInfo
import com.assessment.nkart.data.models.*
import com.assessment.nkart.data.requestModels.LoginRequestModel
import io.reactivex.Observable

interface ApiService {

    fun getArticles(): Observable<List<ArticleInfo>>
    fun doLogin(bodyData : LoginRequestModel): Observable<UserModel>
    fun doRegister(bodyData : String): Observable<UserModel>
    fun getCategory() : Observable<List<CategoryModel>>
    fun getProductList(pageNumber:Int) : Observable<List<ProductModel>>
    fun getProductListForSubCategory(subCategoryId:Int) : Observable<List<ProductModel>>
    fun getAddressList(userID: Int): Observable<List<AddressModel>>
    fun getProductDetails(productId: Int): Observable<ProductDetailsModel>
    fun getDashboardData(userID: Int):Observable<DashboardModel>
    fun getCartList(userID: Int):Observable<List<CartModel>>
    fun getWishList(userID: Int):Observable<List<WishListModel>>
    fun addToCart(productId: Int, userId: Int, sizeId: Int, colorId: Int, quantity: Int):Observable<Boolean>
    fun deleteFromCart(productId: Int, userId: Int):Observable<Boolean>
    fun addToWishlist(productId: Int, userId: Int):Observable<Boolean>
    fun deleteFromWishlist(productId: Int, userId: Int):Observable<Boolean>



}