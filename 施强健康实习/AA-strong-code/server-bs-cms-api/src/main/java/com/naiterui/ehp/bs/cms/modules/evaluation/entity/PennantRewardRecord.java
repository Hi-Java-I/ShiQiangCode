package com.naiterui.ehp.bs.cms.modules.evaluation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * <p>
 * 赠送锦旗记录表
 * </p>
 *
 * @author xushaohua
 * @since 2022-08-08
 */
@Data
public class PennantRewardRecord {

    private static final long serialVersionUID = 1L;

    /**
     * 目前用的自增id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 赠送人姓名
     */
    private String rewardName;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 互联网医院：0：无  1：海南互联网医院 2：桐庐互联网医院
     */
    private Integer agencyId;

    /**
     * 赠送内容
     */
    private String rewardContent;

    /**
     * 锦旗id：pennant_info表id
     */
    private Long pennantInfoId;

    /**
     * 金额  单位分
     */
    private Integer pennantAmount;

    /**
     * 0：无效（未支付）1：有效
     */
    private Integer rewardPennantStatus;

    /**
     * 支付时间（支付回调时间）
     */
    private Date payTime;

    /**
     * 屏蔽状态：0：未屏蔽   1：屏蔽
     */
    private Integer shieldingStatus;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 流水编号
     */
    private String tradeNo;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 修改时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记  1表示已删除
     */
    @TableLogic
    private Boolean deleteFlag;

}
