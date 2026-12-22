package com.example.leanmasscalculator

data class LBMHistory(
    val id : String = "",
    val weight : Double = 0.0,
    val height : Double = 0.0,
    val lbm : Double  = 0.0,
    val gender : String  = "",
    val isSatisfait : Boolean = false,
    val date : com.google.firebase.Timestamp? = null

)
