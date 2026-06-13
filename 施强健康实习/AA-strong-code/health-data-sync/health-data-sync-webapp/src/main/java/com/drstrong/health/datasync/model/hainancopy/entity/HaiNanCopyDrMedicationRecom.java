package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecom;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 用药推荐
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dr_medication_recom")
@SourceTable(DrMedicationRecom.class)
public class HaiNanCopyDrMedicationRecom extends Model<HaiNanCopyDrMedicationRecom> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 订单ID
     */
    private String orderId;

    /**
     * 问诊记录id（对应表consult_session）
     */
    private Long sessionId;

    /**
     * 订单金额，单位分
     */
    private Integer orderAmount;

    /**
     * 推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 部批次ID，用于标记区分同一次请求
     */
    private String extId;

    /**
     * 荐类型：1:普通推荐,2:求药推荐,3系统推荐
     */
    private Integer type;

    /**
     * 求药ID
     */
    private Long requireId;

    /**
     * 推荐有效期
     */
    private Date expireAt;

    /**
     * 方笺临床诊断 V2.5.0
     */
    private String diagnosis;

    /**
     * 方笺流水编号 V2.5.0
     */
    private String serialNumber;

    /**
     * 主诉
     */
    private String mainComplaint;

    /**
     * 强制推荐标识 0:推荐未发送, 1:非强制推荐,2:强制推荐(不进行电子签名)
     */
    private Integer forceRecom;

    /**
     * 是否在续方列表中删除(0-否,1-是)
     */
    private Integer visiable;

    /**
     * 上次患者求药时间
     */
    private Date lastRequireAt;

    /**
     * 病历数据收集状态：1:同意收集,2:不同意收集,3未达到提示标准（不通知） 4 暂不同意
     */
    private Integer collectStatus;

    /**
     * 推荐来源Id（续方的推荐）
     */
    private Long originRecom;

    /**
     * 数据来源渠道：0 app（默认）
     */
    private Integer dataSource;

    /**
     * 触发安全用药发送标记：0 正常  1 非安全用药强制发送
     */
    private Integer safeStatus;

    /**
     * 作废状态：0 正常  1 作废
     */
    private Integer invalid;

    /**
     * 作废时间
     */
    private Date invalidAt;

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
     * 药房备注 --中医需求添加字段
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
     * 机构id，关联cms_record_agency表
     */
    private Integer agencyId;

    /**
     * 医药代表id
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
     * 处方来源ID
     */
    private Long prescriptionId;

    /**
     * 售后操作状态：0：未售后，1：售后中，2：部分退款，3 全部退款 ，4 未退款 
     */
    private Integer refundStatus;

    /**
     * 退款金额
     */
    private Long refundAmount;

    /**
     * 用户中心的医生用户ID
     */
    private Long ucDoctorId;

    /**
     * 用户中心的患者用户ID
     */
    private Long ucPatientId;

    /**
     * 处方来源：1推荐方 2常用方 4新建处方
     */
    private Integer prescriptionSource;

    /**
     * 推荐方是否修改 0否 1是 2不记修改
     */
    private Integer isModify;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
