package com.naiterui.ehp.bs.emr.entity.mongo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bs.emr.vo.offlinecase.OfflineMedicalRecordVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 线下病历
 *
 * @author lichaopi
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "patient_disease")
public class PatientDisease implements Serializable {

    @Id
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String id;

    //@ApiModelProperty(value = "患者ID")
    private Long patientId;
    //@ApiModelProperty(value = "患者姓名")
    private String patientName;
    //@ApiModelProperty(value = "患者年龄")
    private Integer patientAge;
    //@ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;
    //@ApiModelProperty(value = "患者性别，0:女，1:男，2:未知")
    private Integer patientGender;
    //@ApiModelProperty(value = "医生ID")
    private Long doctorId;
    //@ApiModelProperty(value = "就诊人ID")
    private Long patientProfileId;
    //@ApiModelProperty(value = "医生名")
    private String offlineDoctor;
    //@ApiModelProperty(value = "医院名")
    private String offlineHospital;
    /**
     * 科室名称
     */
    private String offlineDepartment;

    /**
     * 诊断名称(，拼接)
     */
    private String offlineDiagnosis;

    private List<Diagnosis> diagnosisList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Diagnosis {

        /**
         * 诊断ID
         */
        private Long diagnosisId;

        /**
         * 诊断名称
         */
        private String diagnosisName;
        /**
         * fix：诊断类型统一处理，和中西药处方保持一致
         * 诊断类型：1-西医诊断，2-中医诊断
         */

        public static final int DIAGNOSIS = 1;

        public static final int CHINESE_DIAGNOSIS = 2;
        @ApiModelProperty(value = "诊断类型 1-西医 2-中医 3-自定义")
        private Integer diagnosisType;
    }


    /**
     * 病情描述
     */
    private String description;

    /**
     * 科室 id
     */
    private Long departmentId;

    /**
     * 就诊时间
     */
    private String inquiryTime;

    /**
     * 病历图片
     */
    private List<String> imgUrls;

    /**
     * 病历图片文件
     */
    private List<FileVO> imgUrlList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "图片文件")
    public static class FileVO implements Serializable {
        @ApiModelProperty(value = "图片关联的业务id")
        private Long businessId;

        @ApiModelProperty(value = "图片路径")
        private String filePath;

        @ApiModelProperty(value = "图片名")
        private String fileName;
    }

    /**
     * 患者用户中心Id
     */
    private Long ucPatientId;

    /**
     * 医生用户中心Id
     */
    private Long ucDoctorId;


    /**
     * 上传人类型
     */
    private Integer uploaderType;

    /**
     * 上传人名
     */
    private String uploader;

    /**
     * 上传人 id
     */
    private Long uploaderId;

    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private Date createAt;
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private String createBy;
    private Long createId;
    private Integer createType;
    private String createName;
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private Date changeAt;
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private String changeBy;
    private String changeName;

    /**
     * 检查单
     */
    private List<String> checkList;

    /**
     * 检查单文件
     */
    private List<FileVO> checklistFileList;

    /**
     * 是否临观 1-是 0-否
     */
    private Integer isFollowup;

    /**
     * 是否包含处方
     */
    private Integer isPrescription;

    /**
     * 处方信息
     */
    private PrescriptionInfo prescriptionInfo;

    /**
     * 科室信息
     */
    private DepartmentInfo departmentInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentInfo implements Serializable {

        private Long departmentId;

        private String departmentName;

        private Long parentDepartmentId;

        private String parentDepartmentName;
    }

    /**
     * 处方药品
     */
    private List<String> medicationNames;

    /**
     * @see com.naiterui.ehp.bs.emr.enums.NoMedicationEnum
     * <p>
     * 暂无用药 1-是 0-否
     */
    private Integer noMedication;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrescriptionInfo implements Serializable {

        /**
         * 活动Id
         */
        private Long activityId;

        @ApiModelProperty(value = "处方药品spuIds列表", required = true)
        private List<Long> spuIds;

        /**
         * 活动名称
         */
        private String activityName;


        /**
         * 处方药品
         */
        private List<String> medicationNames;

        @ApiModelProperty("处方药品skuCode 和medicationNames一一对应 数量相同  没有默认值为空字符串")
        private List<String> skuCodeList;

        @ApiModelProperty("处方药品ID  和medicationNames一一对应 数量相同  没有默认值为 0")
        private List<Long> skuIdList;

        /**
         * 用药周期，单位 天
         */
        private Integer medicineCycle;

        /**
         * 开始时间
         */
        @JsonInclude(JsonInclude.Include.NON_DEFAULT)
        private Date beginTime;

        /**
         * 结束时间
         */
        @JsonInclude(JsonInclude.Include.NON_DEFAULT)
        private Date endTime;

        /**
         * 处方图片
         */
        private List<String> prescriptionImages;

        /**
         * 活动处方id
         */
        private Long prescriptionRecommendId;

        /**
         * 活动处方名
         */
        private String prescriptionRecommendName;

        /**
         * 临观药品
         */
        private List<OfflineMedicalRecordVO.PrescriptionRecomDetailInfo> prescriptionRecomDetailInfoList;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrescriptionRecomDetailInfo implements Serializable {

        private Long id;

        /**
         * 药品Id
         */
        private Long medicineId;

        /**
         * 药品spuId
         */
        private Long spuId;

        /**
         * 药品CODE
         * 药品CODE
         */
        private String medicineCode;

        /**
         * 药品名称
         */
        private String medicineName;

        /**
         * 药品数量
         */
        private Integer medicineNum;

        /**
         * 用药周期
         */
        private Double medicineCycle;

        /**
         * 用药周期单位
         */
        private String medicineCycleUnit;
    }

    /**
     * 各个角色权限 1表示此角色有权限 0表示无权限
     * <p>
     * 患者上传全部为 1
     * 医生上传（上传、线下观察） doctor 固定为 1，patient、assistant、DoctorAssistant可自定义
     * 销售上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 销售建档 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 固定为 0
     * 医助上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 辅助账号上传 doctor固定为 1，DoctorAssistant为1，assistant、patient、可自定义
     */
    private Integer doctorPermission;
    private Integer patientPermission;
    private Integer assistPermission;
    private Integer doctorAssistantPermission;
    private Integer doctorHelperPermission;

    /**
     * 操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-医助上传线下病历 5-销售上传线下病历 6-销售建档  7-销售建档 8-医生上传临观病历 9销售上传临观病历
     */
    private Integer operateType;

    /**
     * 消息id
     */
    private String msgId;

    /**
     * 图片量表发送记录id
     */
    private Long surveySendId;

    /**
     * 图片量表文件
     */
    private List<FileVO> surveySendAnswerList;

    /**
     * 关联预线下病历id
     */
    private String preOfflineCaseId;

    /**
     * 复诊预约单ID
     */
    private Long reserveId;

    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "预约日期")
    private Date reserveDate;

    @ApiModelProperty(value = "是否无需复诊：0-否 1-是")
    private Integer notNeedReserve;

    @ApiModelProperty("工单id，为需求跟踪设计")
    private Long requireFollowWorkOrderId;

    @ApiModelProperty("合作医院患者pid")
    private String pid;

    /**
     * 是否编辑过 0-否 1-是
     */
    private Integer updateFlag = 0;

    @ApiModelProperty("医院id")
    private Long hospitalId;
}
