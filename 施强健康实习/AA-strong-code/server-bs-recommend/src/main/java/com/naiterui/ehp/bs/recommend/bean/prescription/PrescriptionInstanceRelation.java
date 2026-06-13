package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <p>
 * 处方实例关联表
 * dr_medication_recom(处方实例表)
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-21
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "prescription_instance_relation", autoResultMap = true)
public class PrescriptionInstanceRelation implements Serializable {


    private static final long serialVersionUID = -4451678480703045013L;

    /**
     * 联合处方编码前缀
     */
    public static final String UNITE_PRESCRIPTION_SERIAL_NUMBER = "L";

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 处方实例id(处方实例表(dr_medication_recom)id)
     */
    private Long instanceId;

    /**
     * 处方实例编号(处方实例表(dr_medication_recom)serial_number)
     */
    private String instanceSn;

    /**
     * 处方实例类型 1:西医处方 2:中医处方 3:健康辅助方(暂不使用) 4:推荐处方
     */
    private Integer instanceType;

    /**
     * 处方实例业务类型 0:普通方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方
     */
    private Integer instanceBusinessType;

    /**
     * 处方编号
     */
    private String prescriptionSn;

    /**
     * 关联父编号(处方实例无父子关系默认-1)
     */
    private String parentSn;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生uc_id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者uc_id
     */
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    /**
     * 修改状态 0：未修改  1：已修改
     */
    private Integer modifyState;

    /**
     * 医生团队id
     */
    private Long doctorTeamId;

    /**
     * 处方实例推送状态0：未推送 1：已推送
     */
    private Integer sendState;

    /**
     * 开方实例数量
     */
    private Integer instanceNum;

    /**
     * 购买状态 0:未购 1:部分购买 2:全部购买
     */
    private Integer buyState;

    /**
     * 售后状态 0:无售后 1:部分售后 2:全部售后
     */
    private Integer postsaleState;

    /**
     * 退款时间
     */
    private LocalDateTime refundAt;

    /**
     * 机构id
     */
    private Integer agencyId;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private LocalDateTime changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    private Integer delFlag;

    /**
     * 版本号
     */
    private Integer version;
}
