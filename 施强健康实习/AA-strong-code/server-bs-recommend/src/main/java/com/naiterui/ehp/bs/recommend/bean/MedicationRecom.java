package com.naiterui.ehp.bs.recommend.bean;

// default package

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.bo.b2c.VirtualGoodsDTO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

import static javax.persistence.GenerationType.IDENTITY;

/**
 * DocMedicationRecom entity. @author MyEclipse Persistence Tools
 */
@Entity
@Table(name = "dr_medication_recom")
@TableName("dr_medication_recom")
@DynamicUpdate
public class MedicationRecom implements java.io.Serializable {

    /** 推荐类型-普通推荐 */
    public static final int RECOM_TYPE_MANNUL = 1;
    /** 推荐类型-求药推荐 */
    public static final int RECOM_TYPE_REQUIRE = 2;
    /** 推荐类型-系统推荐 */
    public static final int RECOM_TYPE_SYSTEM = 3;

    /** 强制推荐标识 0:推荐未发送 */
    public static final int FORCE_RECOM_STATUS_NOT_SEND = 0;
    /** 强制推荐标识 1:非强制推荐发送 */
    public static final int FORCE_RECOM_STATUS_SEND = 1;
    /** 强制推荐标识 2:强制推荐(不进行电子签名)发送 */
    public static final int FORCE_RECOM_STATUS_FORCE_SEND = 2;
    // Fields

    /**同意病历数据收集：非阳光化医生和老版app医生数据默认同意**/
    public static final int COLLECT_STATUS_AGREE = 1;
    /**不同意同意病历数据收集**/
    public static final int COLLECT_STATUS_AGREE_NOT = 2;
    /**不提示病历数据收集**/
    public static final int COLLECT_STATUS_NOT_TIPS = 3;
    /**暂不同意病历数据收集**/
    public static final int COLLECT_STATUS_AGREE_NEVER = 4;
    /**
     * 作废状态：0 未作废（默认） 1 已作废
     */
    public static final int INVALID_DEFAULT = 0;
    /**
     * 作废状态：0 未作废（默认） 1 已作废
     */
    public static final int INVALID_YES = 1;
    /**
     * 数据来源：0 app(默认)
     */
    public static final int DATA_SOURCE_DEFAULT = 0;
    /**
     * 安全限购发送状态：0 未强制发送（默认） 1 触发安全限购仍然发送
     */
    public static final int SAFE_STATUS_DEFAULT = 0;
    /**
     * 安全限购发送状态：0 未强制发送（默认） 1 触发安全限购仍然发送
     */
    public static final int SAFE_STATUS_FORCE = 1;

    /** 处方类型：1 西药处方 2 中药处方 */
    public static final int RECOM_TYPE_WESTERN = 1;
    /** 处方类型：1 西药处方 2 中药处方 */
    public static final int RECOM_TYPE_CHINESE = 2;
    /** 处方类型：健康辅助*/
    public static final int RECOM_TYPE_HEALTH = 3;
    /** 处方类型：线下处方*/
    public static final int RECOM_TYPE_OUTLINE = 4;
    /** 处方来源：5续方处方 */
    public static final int RECOM_SOURCE_REQUIRE = 5;
    /** 处方来源：1推荐方 */
    public static final int RECOM_SOURCE_RECOMMEND = 1;
    /** 处方来源：2常用方 */
    public static final int RECOM_SOURCE_COMMON = 2;
    /** 处方来源：4新建处方 */
    public static final int RECOM_SOURCE_NEW = 4;
    /** 处方来源：8预约挂号 */
    public static final int RECOM_SOURCE_REGISTER = 8;
    /** 处方来源：9权重最大推荐方 */
    public static final int RECOM_SOURCE_MAX_SUGGEST_REGISTER = 9;

    /** 是否预约挂号：1是，0否 */
    public static final int IS_REGISTER = 1;


    public static final String STATUS_BUY = "Buy";
    public static final String STATUS_NOBUY = "NoBuy";

    /**
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    public static final Integer STATUS_NO_BUY = 0;
    /**
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    public static final Integer STATUS_ALL_BUY = 1;
    /**
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    public static final Integer STATUS_BUY_NO_INVOKE = 2;
    /**
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    public static final Integer STATUS_APART_BUY = 3;
    /**
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    public static final Integer STATUS_CANCEL= 4;

    /**
     * 售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款
     */
    public static final Integer REFUND_STATUS_NO = 0;

    /**
     * 售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款
     */
    public static final Integer REFUND_STATUS_ING = 1;

    /**
     * 售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款
     */
    public static final Integer REFUND_STATUS_APART =2;

    /**
     * 售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款
     */
    public static final Integer REFUND_STATUS_ALL = 3;

    /**
     * 售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款
     */
    public static final Integer REFUND_STATUS_NO_REFUND = 4;

    /**
     * 已购状态
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    public static final List<Integer> REFUND_STATUS_YES_LIST = Arrays.asList(REFUND_STATUS_APART,REFUND_STATUS_ALL);

    /**
     * 已购状态
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    public static final List<Integer> REFUND_STATUS_NO_LIST = Arrays.asList(REFUND_STATUS_NO,REFUND_STATUS_ING,REFUND_STATUS_NO_REFUND);

    /**
     * 已购状态
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    public static final List<Integer> STATUS_BUY_SET = Arrays.asList(STATUS_ALL_BUY,STATUS_BUY_NO_INVOKE,STATUS_APART_BUY);

    /**
     *
     */
    private static final long serialVersionUID = -207725987946355840L;
    private Long id;
    private Long doctorId;
    private Long patientId;
    private String orderId;
    /**
     * 问诊会话id：<code>sessionId</code>
     */
    private Long sessionId;
    private Integer orderAmount;
    /**
     * 推荐类型：<code>type</code>
     * 1普通推荐,2求药推荐,3系统推荐
     */
    private Integer type;
    private Long requireId;
    /**
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    private Integer status;
    private String extId;
    private Date createdAt;
    private Date changedAt;
    private Date expireAt;
    /**
     * 处方笺流水号：<code>serialNumber</code>
     */
    private String serialNumber;
    /**
     * 处方笺临床诊断：<code>diagnosis</code>
     */
    private String diagnosis;
    /**
     * 强制推荐标识 0:推荐未发送, 1:非强制推荐,2:强制推荐(不进行电子签名)：<code>forceRecom</code>
     */
    private Integer forceRecom;

    /**
     * 续方列表是否已删除(0-否,1-是)
     */
    private Byte visiable;
    /**
     *   售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款
     */
    private  Byte refundStatus;
    /**
     *   退款金额
     */
    private Long  refundAmount;
    @Column(name = "refund_status" , columnDefinition = "bit" )
    public Byte getRefundStatus() {
        return refundStatus;
    }
    @Column(name = "refund_amount" )
    public Long getRefundAmount() {
        return refundAmount;
    }

    public void setRefundStatus(Byte refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setRefundAmount(Long refundAmount) {
        this.refundAmount = refundAmount;
    }
    /**
     * 病历数据收集状态：1：同意收集，2：不同意收集， 3：未提示是否同意，4：暂不同意
     */
    private Integer collectStatus;

    /**
     * 续方来源推荐Id 【医生端V3.4.0-by gongbaoqiang】
     */
    private Long originRecom;
    /**
     * 数据来源渠道： 0 app(默认)，以后可扩展该字段值【医生端V3.4.0-by gongbaoqiang】
     */
    private Integer dataSource;

    /**
     * 触发安全用药发送标记：0 正常  1 非安全用药强制发送【医生端V3.4.0-by gongbaoqiang】
     */
    private Integer safeStatus;

    /**
     * 作废状态：0 正常  1 作废【医生端V3.4.0-by gongbaoqiang】
     */
    private Integer invalid;

    /**
     * 作废时间【医生端V3.4.0-by gongbaoqiang】
     */
    private Date invalidAt;
    /**
     * 上次申请购药时间
     */
    private Date lastRequireAt;

    /**
     * 处方类型：1 西药处方 2 中药处方 --中药需求添加字段
     */
    private Integer recomType;
    /**
     * 剂量类型：1 配方颗粒  2 饮片剂量 --中药需求添加字段
     */
    private Integer dosageType;
    /**
     * 药品详情 --中药需求添加字段
     */
    private String medicineDetail;
    /**
     * 小计 --中药需求添加字段
     */
    private String summation;
    /**
     * 用法用量 --中药需求添加字段
     */
    private String usageDosage;
    /**
     * 医嘱 --中药需求添加字段
     */
    private String advice;

    /**
     * 药房备注 --中药需求添加字段
     */
    private String pharmacyRemark;
    /**
     * 复诊提醒 --中药需求添加字段
     */
    private Integer consultReminder;
    /**
     * 服用禁忌 --中药需求添加字段
     */
    private String taboo;
    /**
     * 贴数 --中药需求添加字段
     */
    private Integer postsNum;
    /**
     * 开方金额 --中药需求添加字段
     */
    private Long prescriptionAmount;
    /**
     * 海南互联网医院
     */
    public static final int HAINAN_AGENCY = 1;
    /**
     * 桐庐互联网医院
     */
    public static final int TONGLU_AGENCY = 2;
    /**
     * 机构id，关联cms_record_agency表 1:海南 2：桐庐
     */
    private Integer agencyId;

    /**
     * 代表id
     */
    private Long businessId;

    /**
     * 处方名称
     */
    private String recomName;

    /**
     * 处方开具入口：1推荐方 2常用方 3历史处方 4新建处方 5续方处方 6续方开方（医生）7续方开方（患者）
     */
    private Integer recomSource;

    /**
     * 处方ID
     */
    private Long prescriptionId;

    /**
     * 处方来源：1推荐方 2常用方
     */
    private Integer prescriptionSource;


    /**
     * 用户中心的医生用户id
     */
    private Long ucDoctorId;

    /**
     * 用户中心的患者用户id
     */
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    /**
     * 处方模板是否被修改0：否，1：是
     */
    private Integer isModify;

    /**
     * 主诉
     */
    private String mainComplaint = "";

    /**
     * 虚拟商品
     */
    @Transient
    @TableField(exist = false)
    private VirtualGoodsDTO virtualGoodsDTO;

    @Transient
    @TableField(exist = false)
    private String prescriptionSn;

    /**
     * 患者认领
     */
    @Transient
    @TableField(exist = false)
    private Boolean patientReceive;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "plan_end_date" , columnDefinition = "timestamp" )
    @ApiModelProperty("复诊提醒时间")
    private LocalDateTime planEndDate;

    /**
     * 开方备注
     */
    private String remark;

    /**
     * 是否无需复诊：否，1：是
     */
    private Integer notNeedReserve;

    @Column(name = "plan_end_date" , columnDefinition = "timestamp" )
    public LocalDateTime getPlanEndDate() {
        return planEndDate;
    }

    public void setPlanEndDate(LocalDateTime planEndDate) {
        this.planEndDate = planEndDate;
    }

    public MedicationRecom(Long id, Long doctorId, Long patientId, String orderId, Long sessionId, Integer orderAmount, Integer type, Long requireId, Integer status, String extId, Date createdAt, Date changedAt, Date expireAt, String serialNumber, String diagnosis, Integer forceRecom, Byte visiable, Byte refundStatus, Long refundAmount, Integer collectStatus, Long originRecom, Integer dataSource, Integer safeStatus, Integer invalid, Date invalidAt, Date lastRequireAt, Integer recomType, Integer dosageType, String medicineDetail, String summation, String usageDosage, String advice, String pharmacyRemark, Integer consultReminder, String taboo, Integer postsNum, Long prescriptionAmount, Integer agencyId, Long businessId, String recomName, Integer recomSource, Long prescriptionId, Integer prescriptionSource, Long ucDoctorId, Long ucPatientId, Integer isModify, String mainComplaint, VirtualGoodsDTO virtualGoodsDTO, LocalDateTime planEndDate,String prescriptionSn) {
        this.id = id;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.orderId = orderId;
        this.sessionId = sessionId;
        this.orderAmount = orderAmount;
        this.type = type;
        this.requireId = requireId;
        this.status = status;
        this.extId = extId;
        this.createdAt = createdAt;
        this.changedAt = changedAt;
        this.expireAt = expireAt;
        this.serialNumber = serialNumber;
        this.diagnosis = diagnosis;
        this.forceRecom = forceRecom;
        this.visiable = visiable;
        this.refundStatus = refundStatus;
        this.refundAmount = refundAmount;
        this.collectStatus = collectStatus;
        this.originRecom = originRecom;
        this.dataSource = dataSource;
        this.safeStatus = safeStatus;
        this.invalid = invalid;
        this.invalidAt = invalidAt;
        this.lastRequireAt = lastRequireAt;
        this.recomType = recomType;
        this.dosageType = dosageType;
        this.medicineDetail = medicineDetail;
        this.summation = summation;
        this.usageDosage = usageDosage;
        this.advice = advice;
        this.pharmacyRemark = pharmacyRemark;
        this.consultReminder = consultReminder;
        this.taboo = taboo;
        this.postsNum = postsNum;
        this.prescriptionAmount = prescriptionAmount;
        this.agencyId = agencyId;
        this.businessId = businessId;
        this.recomName = recomName;
        this.recomSource = recomSource;
        this.prescriptionId = prescriptionId;
        this.prescriptionSource = prescriptionSource;
        this.ucDoctorId = ucDoctorId;
        this.ucPatientId = ucPatientId;
        this.isModify = isModify;
        this.mainComplaint = mainComplaint;
        this.virtualGoodsDTO = virtualGoodsDTO;
        this.planEndDate = planEndDate;
        this.prescriptionSn = prescriptionSn;
    }

    /**
     * 创建MedicationRecom实例
     * @throws 异常信息
     */
    public MedicationRecom() {
        super();
    }

    @Transient
    public VirtualGoodsDTO getVirtualGoodsDTO() {
        return virtualGoodsDTO;
    }

    public void setVirtualGoodsDTO(VirtualGoodsDTO virtualGoodsDTO) {
        this.virtualGoodsDTO = virtualGoodsDTO;
    }

    @Transient
    public String getPrescriptionSn() {
        return prescriptionSn;
    }

    public void setPrescriptionSn(String prescriptionSn) {
        this.prescriptionSn = prescriptionSn;
    }

    @Transient
    public Boolean getPatientReceive() {
        return patientReceive;
    }

    public void setPatientReceive(Boolean patientReceive) {
        this.patientReceive = patientReceive;
    }

    /**
     * 创建MedicationRecom实例
     * @param doctorId
     * @param patientId
     * @throws 异常信息
     */
    public MedicationRecom(Long doctorId, Long patientId, String extId, Long expiration, Integer type, Long requireId, Integer forceRecom,
                           String diagnosis,Integer recomType,Integer agencyId,String recomName, Integer recomSource) {
        super();
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.status = CommonConstant.DOCTOR_RECOM_STATUS_NOT_BUY;
        this.extId = extId;
        this.type = type;
        this.requireId = requireId;
        Date date = new Date();
        this.createdAt = date;
        this.changedAt = date;
        this.expireAt = new Date(date.getTime() + expiration);
        this.diagnosis = diagnosis;
        this.forceRecom = forceRecom;
        this.recomType = recomType;
        this.agencyId = agencyId;
        this.recomName = recomName;
        this.recomSource = recomSource;
    }

    public MedicationRecom(Long doctorId, Long patientId, String extId, Long expiration, Integer type, Long requireId, Integer forceRecom,
                           String diagnosis,Integer recomType,Integer dosageType,String medicineDetail,String summation,String usageDosage,
                           String advice,Integer consultReminder,String taboo,Integer postsNum,Long prescriptionAmount,Integer orderAmount,
                           Integer agencyId,String recomName, Integer recomSource) {
        super();
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.status = CommonConstant.DOCTOR_RECOM_STATUS_NOT_BUY;
        this.extId = extId;
        this.type = type;
        this.requireId = requireId;
        Date date = new Date();
        this.createdAt = date;
        this.changedAt = date;
        this.expireAt = new Date(date.getTime() + expiration);
        this.diagnosis = diagnosis;
        this.forceRecom = forceRecom;
        this.recomType=recomType;
        this.dosageType=dosageType;
        this.medicineDetail=medicineDetail;
        this.summation=summation;
        this.usageDosage=usageDosage;
        this.advice=advice;
        this.consultReminder=consultReminder;
        this.taboo=taboo;
        this.postsNum=postsNum;
        this.prescriptionAmount=prescriptionAmount;
        this.orderAmount=orderAmount;
        this.agencyId = agencyId;
        this.recomName = recomName;
        this.recomSource = recomSource;
    }

    // Property accessors
    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Column(name = "doctor_id")
    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    @Column(name = "patient_id")
    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    @Column(name = "order_id")
    public String getOrderId() {
        return this.orderId;
    }

    /**
     * @return Long 取得域 sessionId 的方法。
     */
    @Column(name = "session_id")
    public Long getSessionId() {
        return sessionId;
    }

    /**
     * @param sessionId 对域 sessionId 的设置方法.
     */
    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    @Column(name = "order_amount")
    public Integer getOrderAmount() {
        return this.orderAmount;
    }

    public void setOrderAmount(Integer orderAmount) {
        this.orderAmount = orderAmount;
    }

    @Column(name = "status")
    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Column(name = "ext_id")
    public String getExtId() {
        return extId;
    }

    public void setExtId(String extId) {
        this.extId = extId;
    }

    @Column(name = "created_at", length = 19)
    public Date getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Column(name = "changed_at", length = 19)
    public Date getChangedAt() {
        return this.changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    /**
     * @return Date 取得域 expireAt 的方法。
     */
    @Column(name = "expire_at", length = 19)
    public Date getExpireAt() {
        return expireAt;
    }

    /**
     * @param expireAt 对域 expireAt 的设置方法.
     */
    public void setExpireAt(Date expireAt) {
        this.expireAt = expireAt;
    }

    /**
     * @return Integer 取得域 type 的方法。
     */
    @Column(name = "type")
    public Integer getType() {
        return type;
    }

    /**
     * @param type 对域 type 的设置方法.
     */
    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * @return Long 取得域 requireId 的方法。
     */
    @Column(name = "require_id")
    public Long getRequireId() {
        return requireId;
    }

    /**
     * @param requireId 对域 requireId 的设置方法.
     */
    public void setRequireId(Long requireId) {
        this.requireId = requireId;
    }

    /**
     * @return String 取得域 diagnosis 的方法。
     */
    @Column(name = "diagnosis")
    public String getDiagnosis() {
        return diagnosis;
    }

    /**
     * @param diagnosis 对域 diagnosis 的设置方法.
     */
    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    /**
     * @return String 取得域 serialNumber 的方法。
     */
    @Column(name = "serial_number")
    public String getSerialNumber() {
        return serialNumber;
    }

    /**
     * @param serialNumber 对域 serialNumber 的设置方法.
     */
    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    @Column(name = "force_recom")
    public Integer getForceRecom() {
        return forceRecom;
    }

    public void setForceRecom(Integer forceRecom) {
        this.forceRecom = forceRecom;
    }

    @Column(name = "visiable", columnDefinition = "bit")
    public Byte getVisiable() {
        return visiable;
    }

    public void setVisiable(Byte visiable) {
        this.visiable = visiable;
    }

    @Column(name = "last_require_at")
    public Date getLastRequireAt() {
        return lastRequireAt;
    }

    public void setLastRequireAt(Date lastRequireAt) {
        this.lastRequireAt = lastRequireAt;
    }

    @Column(name = "collect_status", columnDefinition="INT default 1")
    public Integer getCollectStatus() {
        return collectStatus;
    }

    public void setCollectStatus(Integer collectStatus) {
        this.collectStatus = collectStatus;
    }

    @Column(name = "data_source", columnDefinition = "int default 0")
    public Integer getDataSource() {
        return dataSource;
    }

    public void setDataSource(Integer dataSource) {
        this.dataSource = dataSource;
    }

    @Column(name = "safe_status", columnDefinition = "int default 0")
    public Integer getSafeStatus() {
        return safeStatus;
    }

    public void setSafeStatus(Integer safeStatus) {
        this.safeStatus = safeStatus;
    }

    @Column(name = "invalid", columnDefinition = "int default 0")
    public Integer getInvalid() {
        return invalid;
    }

    public void setInvalid(Integer invalid) {
        this.invalid = invalid;
    }

    @Column(name = "invalid_at")
    public Date getInvalidAt() {
        return invalidAt;
    }

    public void setInvalidAt(Date invalidAt) {
        this.invalidAt = invalidAt;
    }

    @Column(name = "origin_recom", columnDefinition = "int default 0")
    public Long getOriginRecom() {
        return originRecom;
    }

    public void setOriginRecom(Long originRecom) {
        this.originRecom = originRecom;
    }


    @Column(name = "recom_type", nullable = false)
    public Integer getRecomType() {
        return recomType;
    }

    public void setRecomType(Integer recomType) {
        this.recomType = recomType;
    }


    @Column(name = "dosage_type", nullable = false)
    public Integer getDosageType() {
        return dosageType;
    }

    public void setDosageType(Integer dosageType) {
        this.dosageType = dosageType;
    }


    @Column(name = "medicine_detail",columnDefinition = "text")
    public String getMedicineDetail() {
        return medicineDetail;
    }

    public void setMedicineDetail(String medicineDetail) {
        this.medicineDetail = medicineDetail;
    }


    @Column(name = "summation", nullable = false, length = 1000)
    public String getSummation() {
        return summation;
    }

    public void setSummation(String summation) {
        this.summation = summation;
    }


    @Column(name = "usage_dosage", nullable = false, length = 1000)
    public String getUsageDosage() {
        return usageDosage;
    }

    public void setUsageDosage(String usageDosage) {
        this.usageDosage = usageDosage;
    }


    @Column(name = "advice", nullable = false, length = 1000)
    public String getAdvice() {
        return advice;
    }

    public void setAdvice(String advice) {
        this.advice = advice;
    }

    @Column(name = "pharmacy_remark", nullable = false)
    public String getPharmacyRemark() {
        return pharmacyRemark;
    }

    public void setPharmacyRemark(String pharmacyRemark) {
        this.pharmacyRemark = pharmacyRemark;
    }

    @Column(name = "consult_reminder", nullable = false)
    public Integer getConsultReminder() {
        return consultReminder;
    }

    public void setConsultReminder(Integer consultReminder) {
        this.consultReminder = consultReminder;
    }


    @Column(name = "taboo", nullable = false, length = 1000)
    public String getTaboo() {
        return taboo;
    }

    public void setTaboo(String taboo) {
        this.taboo = taboo;
    }


    @Column(name = "posts_num", nullable = false)
    public Integer getPostsNum() {
        return postsNum;
    }

    public void setPostsNum(Integer postsNum) {
        this.postsNum = postsNum;
    }


    @Column(name = "prescription_amount", nullable = false)
    public Long getPrescriptionAmount() {
        return prescriptionAmount;
    }

    public void setPrescriptionAmount(Long prescriptionAmount) {
        this.prescriptionAmount = prescriptionAmount;
    }

    @Column(name = "business_id")
    public Long getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    @Column(name = "agency_id", nullable = false)
    public Integer getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(Integer agencyId) {
        this.agencyId = agencyId;
    }

    @Column(name = "recom_name")
    public String getRecomName() {
        return recomName;
    }

    public void setRecomName(String recomName) {
        this.recomName = recomName;
    }

    @Column(name = "recom_source")
    public Integer getRecomSource() {
        return recomSource;
    }

    public void setRecomSource(Integer recomSource) {
        this.recomSource = recomSource;
    }

    @Column(name = "prescription_id")
    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(Long prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    @Column(name = "prescription_source",columnDefinition = "tinyint")
    public Integer getPrescriptionSource() {
        return prescriptionSource;
    }

    public void setPrescriptionSource(Integer prescriptionSource) {
        this.prescriptionSource = prescriptionSource;
    }
    @Column(name = "uc_doctor_id")
    public Long getUcDoctorId() {
        return ucDoctorId;
    }

    public void setUcDoctorId(Long ucDoctorId) {
        this.ucDoctorId = ucDoctorId;
    }

    @Column(name = "uc_patient_id")
    public Long getUcPatientId() {
        return ucPatientId;
    }

    public void setUcPatientId(Long ucPatientId) {
        this.ucPatientId = ucPatientId;
    }

    @Column(name = "is_modify", columnDefinition = "tinyint")
    public Integer getIsModify() {
        return isModify;
    }

    public void setIsModify(Integer isModify) {
        this.isModify = isModify;
    }

    @Column(name = "main_complaint")
    public String getMainComplaint() {
        return mainComplaint;
    }

    public void setMainComplaint(String mainComplaint) {
        this.mainComplaint = Optional.ofNullable(mainComplaint).orElse("");
    }

    @Column(name = "remark")
    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Column(name = "not_need_reserve")
    public Integer getNotNeedReserve() {
        return notNeedReserve;
    }

    public void setNotNeedReserve(Integer notNeedReserve) {
        this.notNeedReserve = notNeedReserve;
    }

    @Column(name = "patient_profile_id")
    public Long getPatientProfileId() {
        return patientProfileId;
    }

    public void setPatientProfileId(Long patientProfileId) {
        this.patientProfileId = patientProfileId;
    }

    @Override
    public String toString() {
        return "MedicationRecom{" +
                "id=" + id +
                ", doctorId=" + doctorId +
                ", patientId=" + patientId +
                ", orderId='" + orderId + '\'' +
                ", sessionId=" + sessionId +
                ", orderAmount=" + orderAmount +
                ", type=" + type +
                ", requireId=" + requireId +
                ", status=" + status +
                ", extId='" + extId + '\'' +
                ", createdAt=" + createdAt +
                ", changedAt=" + changedAt +
                ", expireAt=" + expireAt +
                ", serialNumber='" + serialNumber + '\'' +
                ", diagnosis='" + diagnosis + '\'' +
                ", forceRecom=" + forceRecom +
                ", visiable=" + visiable +
                ", refundStatus=" + refundStatus +
                ", refundAmount=" + refundAmount +
                ", collectStatus=" + collectStatus +
                ", originRecom=" + originRecom +
                ", dataSource=" + dataSource +
                ", safeStatus=" + safeStatus +
                ", invalid=" + invalid +
                ", invalidAt=" + invalidAt +
                ", lastRequireAt=" + lastRequireAt +
                ", recomType=" + recomType +
                ", dosageType=" + dosageType +
                ", medicineDetail='" + medicineDetail + '\'' +
                ", summation='" + summation + '\'' +
                ", usageDosage='" + usageDosage + '\'' +
                ", advice='" + advice + '\'' +
                ", pharmacyRemark='" + pharmacyRemark + '\'' +
                ", consultReminder=" + consultReminder +
                ", taboo='" + taboo + '\'' +
                ", postsNum=" + postsNum +
                ", prescriptionAmount=" + prescriptionAmount +
                ", agencyId=" + agencyId +
                ", businessId=" + businessId +
                ", recomName='" + recomName + '\'' +
                ", recomSource=" + recomSource +
                ", prescriptionId=" + prescriptionId +
                ", prescriptionSource=" + prescriptionSource +
                ", ucDoctorId=" + ucDoctorId +
                ", ucPatientId=" + ucPatientId +
                ", isModify=" + isModify +
                ", mainComplaint='" + mainComplaint + '\'' +
                ", virtualGoodsDTO=" + virtualGoodsDTO +
                ", planEndDate=" + planEndDate +
                ", remark=" + remark +
                ", notNeedReserve=" + notNeedReserve +
                ", prescriptionSn=" + prescriptionSn +
                ", patientProfileId=" + patientProfileId +
                '}';
    }
}