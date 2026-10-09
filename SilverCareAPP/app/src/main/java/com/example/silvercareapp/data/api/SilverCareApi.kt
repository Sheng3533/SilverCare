package com.example.silvercareapp.data.api

import com.example.silvercareapp.data.model.AiInterpretRequest
import com.example.silvercareapp.data.model.Alert
import com.example.silvercareapp.data.model.AlertRequest
import com.example.silvercareapp.data.model.ApiResponse
import com.example.silvercareapp.data.model.CheckInRequest
import com.example.silvercareapp.data.model.CheckInStatus
import com.example.silvercareapp.data.model.CognitiveRecord
import com.example.silvercareapp.data.model.CognitiveRecordRequest
import com.example.silvercareapp.data.model.CognitiveSummary
import com.example.silvercareapp.data.model.Device
import com.example.silvercareapp.data.model.DeviceRequest
import com.example.silvercareapp.data.model.DeviceSettingsRequest
import com.example.silvercareapp.data.model.DeviceStatusRequest
import com.example.silvercareapp.data.model.ElderProfile
import com.example.silvercareapp.data.model.FirmwareInfo
import com.example.silvercareapp.data.model.ElderProfileRequest
import com.example.silvercareapp.data.model.FamilyMember
import com.example.silvercareapp.data.model.FamilyAlertSettingsRequest
import com.example.silvercareapp.data.model.FamilyMemberRequest
import com.example.silvercareapp.data.model.FamilyOverviewItem
import com.example.silvercareapp.data.model.Feedback
import com.example.silvercareapp.data.model.SafeZone
import com.example.silvercareapp.data.model.SafeZoneRequest
import com.example.silvercareapp.data.model.FeedbackRequest
import com.example.silvercareapp.data.model.HealthData
import com.example.silvercareapp.data.model.HealthDataRequest
import com.example.silvercareapp.data.model.LoginRequest
import com.example.silvercareapp.data.model.AdherenceStats
import com.example.silvercareapp.data.model.Medication
import com.example.silvercareapp.data.model.MedicationLog
import com.example.silvercareapp.data.model.MedicationLogRequest
import com.example.silvercareapp.data.model.MedicationRequest
import com.example.silvercareapp.data.model.MedicalRecord
import com.example.silvercareapp.data.model.MedicalRecordRequest
import com.example.silvercareapp.data.model.Message
import com.example.silvercareapp.data.model.MessageRequest
import com.example.silvercareapp.data.model.RegisterRequest
import com.example.silvercareapp.data.model.TimelineItem
import com.example.silvercareapp.data.model.User
import com.example.silvercareapp.data.model.UserUpdateRequest
import com.example.silvercareapp.data.model.LocationRequest
import com.example.silvercareapp.data.model.WeeklyReport
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SilverCareApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<User>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<User>

    @GET("auth/me")
    suspend fun getMe(): ApiResponse<User>

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: Long, @Body request: UserUpdateRequest): ApiResponse<User>

    @GET("users/{id}/profile")
    suspend fun getElderProfile(@Path("id") id: Long): ApiResponse<ElderProfile>

    @PUT("users/{id}/profile")
    suspend fun updateElderProfile(@Path("id") id: Long, @Body request: ElderProfileRequest): ApiResponse<ElderProfile>

    @GET("family")
    suspend fun getFamilyMembers(): ApiResponse<List<FamilyMember>>

    @POST("family")
    suspend fun addFamilyMember(@Body request: FamilyMemberRequest): ApiResponse<FamilyMember>

    @DELETE("family/{id}")
    suspend fun removeFamilyMember(@Path("id") id: Long): ApiResponse<Unit>

    @PUT("family/{id}/alert-settings")
    suspend fun updateAlertSettings(@Path("id") id: Long, @Body request: FamilyAlertSettingsRequest): ApiResponse<FamilyMember>

    /** 多老人健康总览（子女端首页） */
    @GET("family/overview")
    suspend fun getOverview(): ApiResponse<List<FamilyOverviewItem>>

    /** 健康异常 AI 解读（后端转发本地 ollama 模型，免费） */
    @POST("ai/interpret")
    suspend fun interpret(@Body request: AiInterpretRequest): ApiResponse<String>

    // ========== 电子围栏（安全区域） ==========
    @GET("safe-zones")
    suspend fun getSafeZones(@Query("elderId") elderId: Long? = null): ApiResponse<List<SafeZone>>

    @POST("safe-zones")
    suspend fun addSafeZone(@Body request: SafeZoneRequest): ApiResponse<SafeZone>

    @PUT("safe-zones/{id}")
    suspend fun updateSafeZone(@Path("id") id: Long, @Body request: SafeZoneRequest): ApiResponse<SafeZone>

    @DELETE("safe-zones/{id}")
    suspend fun deleteSafeZone(@Path("id") id: Long): ApiResponse<Unit>

    @GET("devices")
    suspend fun getDevices(@Query("elderId") elderId: Long? = null): ApiResponse<List<Device>>

    @GET("devices/{id}")
    suspend fun getDevice(@Path("id") id: Long): ApiResponse<Device>

    @POST("devices")
    suspend fun bindDevice(@Body request: DeviceRequest): ApiResponse<Device>

    @DELETE("devices/{id}")
    suspend fun unbindDevice(@Path("id") id: Long): ApiResponse<Unit>

    @PUT("devices/{id}/replace")
    suspend fun replaceDevice(@Path("id") id: Long, @Body request: DeviceRequest): ApiResponse<Device>

    @GET("devices/{id}/firmware")
    suspend fun checkFirmware(@Path("id") id: Long): ApiResponse<FirmwareInfo>

    @PUT("devices/{id}/firmware")
    suspend fun updateFirmware(@Path("id") id: Long, @Body request: DeviceStatusRequest): ApiResponse<Device>

    @POST("devices/{id}/restart")
    suspend fun restartDevice(@Path("id") id: Long): ApiResponse<Unit>

    @PUT("devices/{id}/settings")
    suspend fun updateDeviceSettings(@Path("id") id: Long, @Body request: DeviceSettingsRequest): ApiResponse<Device>

    /** 跌倒事件上报（由手环/设备网关调用，生成 FALL 告警） */
    @POST("devices/{id}/fall")
    suspend fun reportFall(@Path("id") id: Long): ApiResponse<Unit>

    /** 位置上报（由手环 GPS 上报，自动触发电子围栏越界检测） */
    @PUT("devices/{id}/location")
    suspend fun updateLocation(@Path("id") id: Long, @Body request: LocationRequest): ApiResponse<Device>

    @GET("medications")
    suspend fun getMedications(@Query("userId") userId: Long?): ApiResponse<List<Medication>>

    @POST("medications")
    suspend fun addMedication(@Body request: MedicationRequest): ApiResponse<Medication>

    @PUT("medications/{id}")
    suspend fun updateMedication(@Path("id") id: Long, @Body request: MedicationRequest): ApiResponse<Medication>

    @DELETE("medications/{id}")
    suspend fun deleteMedication(@Path("id") id: Long): ApiResponse<Unit>

    @GET("medications/adherence")
    suspend fun getAdherence(
        @Query("userId") userId: Long?,
        @Query("days") days: Int? = 7
    ): ApiResponse<AdherenceStats>

    @GET("medications/logs/today")
    suspend fun getTodayMedicationLogs(@Query("userId") userId: Long?): ApiResponse<List<MedicationLog>>

    @POST("medications/{id}/logs")
    suspend fun logMedicationDose(
        @Path("id") id: Long,
        @Body request: MedicationLogRequest
    ): ApiResponse<MedicationLog>

    @GET("health/latest")
    suspend fun getLatestHealth(@Query("elderId") elderId: Long): ApiResponse<HealthData>

    @GET("health/history")
    suspend fun getHealthHistory(@Query("elderId") elderId: Long): ApiResponse<List<HealthData>>

    @POST("health")
    suspend fun recordHealth(@Body request: HealthDataRequest): ApiResponse<HealthData>

    /** 手环/设备网关自动上报健康数据（后端按 deviceId 解析归属老人，生成阈值告警） */
    @POST("health/device-report")
    suspend fun deviceReport(
        @Query("deviceId") deviceId: Long,
        @Body request: HealthDataRequest
    ): ApiResponse<HealthData>

    @GET("health/weekly")
    suspend fun getWeeklyReport(@Query("elderId") elderId: Long): ApiResponse<WeeklyReport>

    @GET("timeline")
    suspend fun getTimeline(
        @Query("elderId") elderId: Long,
        @Query("limit") limit: Int? = 20
    ): ApiResponse<List<TimelineItem>>

    @GET("alerts")
    suspend fun getAlerts(): ApiResponse<List<Alert>>

    @GET("alerts/{id}")
    suspend fun getAlert(@Path("id") id: Long): ApiResponse<Alert>

    @PUT("alerts/{id}/read")
    suspend fun markAlertRead(@Path("id") id: Long): ApiResponse<Alert>

    @PUT("alerts/{id}/handle")
    suspend fun markAlertHandled(@Path("id") id: Long): ApiResponse<Alert>

    @POST("alerts")
    suspend fun createAlert(@Body request: AlertRequest): ApiResponse<Alert>

    @GET("messages")
    suspend fun getMessages(): ApiResponse<List<Message>>

    @POST("messages")
    suspend fun sendMessage(@Body request: MessageRequest): ApiResponse<Message>

    @GET("feedbacks")
    suspend fun getMyFeedbacks(): ApiResponse<List<Feedback>>

    @POST("feedbacks")
    suspend fun submitFeedback(@Body request: FeedbackRequest): ApiResponse<Feedback>

    @PUT("messages/{id}/read")
    suspend fun markMessageRead(@Path("id") id: Long): ApiResponse<Message>

    // ========== 每日平安打卡 ==========

    /** 平安打卡（当天幂等，重复打卡只更新留言） */
    @POST("check-ins")
    suspend fun checkIn(@Body request: CheckInRequest): ApiResponse<CheckInStatus>

    /** 当前用户今日打卡状态 */
    @GET("check-ins/today")
    suspend fun getMyCheckInToday(): ApiResponse<CheckInStatus>

    /** 指定老人今日打卡状态（子女端查看） */
    @GET("check-ins/{userId}/today")
    suspend fun getCheckInToday(@Path("userId") userId: Long): ApiResponse<CheckInStatus>

    // ========== 就医 / 复诊记录 ==========
    @GET("medical-records")
    suspend fun getMedicalRecords(@Query("elderId") elderId: Long): ApiResponse<List<MedicalRecord>>

    @POST("medical-records")
    suspend fun createMedicalRecord(@Body request: MedicalRecordRequest): ApiResponse<MedicalRecord>

    @PUT("medical-records/{id}")
    suspend fun updateMedicalRecord(@Path("id") id: Long, @Body request: MedicalRecordRequest): ApiResponse<MedicalRecord>

    @DELETE("medical-records/{id}")
    suspend fun deleteMedicalRecord(@Path("id") id: Long): ApiResponse<Unit>

    // ========== 认知训练（记忆配对 / 算数达人 / 数字记忆） ==========

    /** 上报一局认知训练成绩（elderUserId 可空，缺省取当前登录用户） */
    @POST("cognitive-records")
    suspend fun createCognitiveRecord(@Body request: CognitiveRecordRequest): ApiResponse<CognitiveRecord>

    /** 认知训练历史（elderId 可空，缺省取当前登录用户） */
    @GET("cognitive-records")
    suspend fun getCognitiveRecords(@Query("elderId") elderId: Long? = null): ApiResponse<List<CognitiveRecord>>

    /** 认知训练汇总（总局数 / 今日局数 / 各游戏最佳成绩） */
    @GET("cognitive-records/summary")
    suspend fun getCognitiveSummary(@Query("elderId") elderId: Long? = null): ApiResponse<CognitiveSummary>
}
