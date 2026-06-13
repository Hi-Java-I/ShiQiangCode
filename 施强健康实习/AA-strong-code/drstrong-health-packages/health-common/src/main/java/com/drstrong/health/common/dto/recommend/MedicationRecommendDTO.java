package com.drstrong.health.common.dto.recommend;

import lombok.Data;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Data
public class MedicationRecommendDTO {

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
    private Integer visiable;
    /**
     *   售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款
     */
    private  Integer refundStatus;
    /**
     *   退款金额
     */
    private Long  refundAmount;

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
     * 剂量类型：1 颗粒剂量  2 饮片剂量 --中药需求添加字段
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

    /**
     * 处方模板是否被修改0：否，1：是
     */
    private Integer isModify;

    /**
     * 是否无需复诊：0-否，1-是
     */
    private Integer notNeedReserve = 0;

}
