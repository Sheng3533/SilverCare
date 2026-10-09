package com.example.silvercareapp.data.model

data class MedicalRecord(
    val id: Long,
    val elderUserId: Long,
    val hospital: String,
    val department: String?,
    val doctor: String?,
    val diagnosis: String?,
    /** 就诊日期 yyyy-MM-dd */
    val visitDate: String,
    /** 复诊日期 yyyy-MM-dd，可空 */
    val nextVisitDate: String?,
    val note: String?,
    val createdAt: String
)
