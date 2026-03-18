package com.assessment.nkart.data.api

class APIConstants {
    companion object {
        const val GET_ARTICLE: String = "1"
        const val GET_LOGIN: String = "/nKart/authenticateUser"
        const val GET_REGISTRATION: String = "/nKart/registerUser"
        const val GET_CATEGORY: String = "/nKart/getProductCategories"
        const val GET_PRODUCT_LIST: String = "/nKart/products"
        const val GET_PRODUCT_DETAILS: String = "/nKart/productDetails"
        const val GET_ADDRESS: String = "/nKart/getAddress"
        const val GET_WISHLIST: String = "/nKart/getWishlistProducts"
        const val GET_CART_LIST: String = "/nKart/getCartlistProducts"
        const val GET_DASHBOARD: String = "/nKart/dashboardData"
        const val ADD_TO_CART :String  = "/nKart/addProductToCart"
        const val ADD_TO_WISHLIST :String  = "/nKart/addWishlistProducts"
        const val DELETE_FROM_CART :String  = "/nKart/deleteCartProduct"
        const val DELETE_FROM_WISHLIST :String  = "/nKart/deleteWishlistProduct"
        const val GET_PRODUCT_LIST_FOR_SUB_CATEGORY :String  = "/nKart/products"
    }
}
