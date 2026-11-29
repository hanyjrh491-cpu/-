package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object CompanyCatalog {
    const val HR_ADMIN_EMAIL = "hanyjrh491@gmail.com"

    val BRANCHES = listOf(
        "الفرع الرئيسي",
        "فرع المذاق 2",
        "فرع المذاق 3",
        "فرع المذاق 4"
    )

    val DEPARTMENTS = listOf(
        "قسم الإنتاج والمطبخ",
        "قسم المشويات والمندي",
        "قسم الصالة والضيافة",
        "قسم التوصيل والطلبات",
        "قسم المحاسبة والمالية",
        "قسم المشتريات والمستودعات",
        "قسم الجودة والنظافة",
        "إدارة الموارد البشرية"
    )
}

enum class ManagerPermission(val key: String, val labelAr: String, val descAr: String) {
    VIEW_EMPLOYEES(
        key = "VIEW_EMPLOYEES",
        labelAr = "عرض سجل الموظفين",
        descAr = "الاطلاع على بيانات موظفي القسم"
    ),
    MANAGE_EMPLOYEES(
        key = "MANAGE_EMPLOYEES",
        labelAr = "إضافة وتعديل الموظفين",
        descAr = "إضافة موظفين جدد وتحديث بياناتهم"
    ),
    MANAGE_ATTENDANCE(
        key = "MANAGE_ATTENDANCE",
        labelAr = "إدارة الحضور والانصراف",
        descAr = "تسجيل الحضور والتأخير وساعات العمل"
    ),
    APPROVE_LEAVES(
        key = "APPROVE_LEAVES",
        labelAr = "اعتماد الإجازات والطلبات",
        descAr = "مراجعة وقبول أو رفض طلبات الإجازة"
    ),
    VIEW_SALARIES(
        key = "VIEW_SALARIES",
        labelAr = "الاطلاع على الرواتب",
        descAr = "عرض تفاصيل الرواتب ومسيرات القسم"
    ),
    USE_AI_ASSISTANT(
        key = "USE_AI_ASSISTANT",
        labelAr = "المساعد الصوتي الذكي",
        descAr = "استخدام مساعد الموارد البشرية بالذكاء الاصطناعي"
    );

    companion object {
        fun fromKey(key: String): ManagerPermission? =
            entries.firstOrNull { it.key == key }
    }
}

enum class RequestStatus(val labelAr: String) {
    PENDING("قيد المراجعة"),
    APPROVED("معتمد"),
    REJECTED("مرفوض");

    companion object {
        fun safeValueOf(raw: String?): RequestStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class EmployeeStatus(val labelAr: String) {
    ACTIVE("على رأس العمل"),
    ON_LEAVE("في إجازة"),
    INACTIVE("متوقف");

    companion object {
        fun safeValueOf(raw: String?): EmployeeStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class HrRecordType(val labelAr: String) {
    ATTENDANCE_PRESENT("حضور منتظم"),
    ATTENDANCE_ABSENT("غياب"),
    ATTENDANCE_LATE("تأخير"),
    LEAVE_REQUEST("طلب إجازة"),
    OVERTIME("عمل إضافي"),
    ADVANCE("سلفة مالية");

    companion object {
        fun safeValueOf(raw: String?): HrRecordType =
            entries.firstOrNull { it.name == raw } ?: ATTENDANCE_PRESENT
    }
}

@Keep
@IgnoreExtraProperties
data class ManagerRequest(
    @DocumentId val id: String = "",
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val branchName: String = "",
    val departmentName: String = "",
    val notes: String = "",
    val status: String = RequestStatus.PENDING.name,
    val permissions: List<String> = emptyList(),
    val rejectionReason: String = "",
    val reviewedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedStatus(): RequestStatus = RequestStatus.safeValueOf(status)
    fun hasPermission(perm: ManagerPermission): Boolean = permissions.contains(perm.key)
}

@Keep
@IgnoreExtraProperties
data class Employee(
    @DocumentId val id: String = "",
    val fullName: String = "",
    val jobTitle: String = "",
    val branchName: String = "",
    val departmentName: String = "",
    val phone: String = "",
    val monthlySalary: Double = 0.0,
    val status: String = EmployeeStatus.ACTIVE.name,
    val ownerUid: String = "",
    val authorizedUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedStatus(): EmployeeStatus = EmployeeStatus.safeValueOf(status)
}

@Keep
@IgnoreExtraProperties
data class HrRecord(
    @DocumentId val id: String = "",
    val employeeId: String = "",
    val employeeName: String = "",
    val branchName: String = "",
    val departmentName: String = "",
    val recordType: String = HrRecordType.ATTENDANCE_PRESENT.name,
    val notes: String = "",
    val dateLabel: String = "",
    val status: String = RequestStatus.PENDING.name,
    val ownerUid: String = "",
    val authorizedUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedType(): HrRecordType = HrRecordType.safeValueOf(recordType)
    fun parsedStatus(): RequestStatus = RequestStatus.safeValueOf(status)
}
