package cn.strong.letao.work.order.consts;

/**
 * 工单常量类
 *
 * @author Mars
 * @date 2023/11/23 9:56
 */
public class WorkOrderConst {
    private WorkOrderConst() {}

    public static final String UC_PATIENT_ID = "extra_info_ucPatientId";

    public static final String UC_DOCTOR_ID = "extra_info_ucDoctorId";

    public static final String DOCTOR_PATIENT_GROUP_ID = "extra_info_doctorPatientGroupId";

    public static final String ASSISTANT_PATIENT_GROUP_ID = "extra_info_assistantPatientGroupId";

    public static final String EXTRA_INFO_ALLOCATE_TAG = "extra_info->'$.allocateTag'";

    public static final String EXTRA_INFO_TRANSFER_FLAG = "extra_info->'$.transferFlag'";

    public static final String EXTRA_INFO_GUIDE_CONSULT_GROUP_ID = "extra_info->'$.guideConsultGroupId'";

    public static final String PATIENT_MEDICATION_SCHEDULE_ID = "extra_info->'$.patientMedicationScheduleId'";

    public static final String EXTRA_INFO_PRESCRIPTIONID = "extra_info->'$.prescriptionId'";

    public static final String EXTRA_INFO_SERIALNUMBER = "extra_info->'$.serialNumber'";

    public static final Integer PRIVATGROUP_LOCK_TIME = 3;

    public static final Long LOCK_WAIT_SECONDS = 3L;

    public static final Long LOCK_LEASE_SECONDS = 30L;
}
