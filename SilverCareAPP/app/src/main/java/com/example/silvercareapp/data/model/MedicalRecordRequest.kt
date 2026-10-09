package com.example.silvercareapp.data.model

data class MedicalRecordRequest(
    val elderUserId: Long,
    val hospital: String,
    val department: String? = null,
    val doctor: String? = null,
    val diagnosis: String? = null,
    /** 就诊日期 yyyy-MM-dd */
    val visitDate: String,
    /** 复诊日期 yyyy-MM-dd，可空 */
    val nextVisitDate: String? = null,
    val note: String? = null
)
