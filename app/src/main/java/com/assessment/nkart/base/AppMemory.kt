package com.assessment.nkart.base

import com.assessment.nkart.data.models.CategoryModel
import com.assessment.nkart.data.models.ProductModel
import com.assessment.nkart.data.models.UserModel

object AppMemory {
    var categoryList: List<CategoryModel>? = null
    var wishList: ArrayList<ProductModel> = ArrayList()
    var wishListIds: ArrayList<Int> = ArrayList()
    var cartListIds: ArrayList<Int> = ArrayList()
    var userModel: UserModel = UserModel()

    fun resetMemory() {
        com.assessment.nkart.base.AppMemory.cartListIds.clear()
        com.assessment.nkart.base.AppMemory.wishList.clear()
        com.assessment.nkart.base.AppMemory.wishListIds.clear()
        com.assessment.nkart.base.AppMemory.userModel = UserModel()
    }
}