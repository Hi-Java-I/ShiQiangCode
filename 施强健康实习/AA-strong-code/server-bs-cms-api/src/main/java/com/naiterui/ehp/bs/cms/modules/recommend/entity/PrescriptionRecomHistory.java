package com.naiterui.ehp.bs.cms.modules.recommend.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
* 处方推荐修改历史记录表
*
* @author zzw
* @date 2021-11-02 15:35:19
*/
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("prescription_recom_history")
public class PrescriptionRecomHistory{
    /**
    * 主键
    */
    private Long id;

    /**
    * 处方推荐模板ID
    */
    private Long prescriptionRecomId;

    /**
    * 推荐处方名称
    */
    private String name;

    /**
    * 处方种类：1 西药处方 2 中药处方
    */
    private Integer recomType;

    /**
    * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
    */
    private Integer agencyId;

    /**
    * 用法用量
    */
    private String usageDosage;

    /**
    * 处方禁忌
    */
    private String prescriptionTaboo;

    /**
    * 推荐理由
    */
    private String recomReason;

    /**
    * 创建时间
    */
    private Date createdAt;

    /**
    * 创建人
    */
    private String createdBy;

    /**
    * 修改时间
    */
    private Date changedAt;

    /**
    * 修改人
    */
    private String changedBy;

    /**
    * 乐观锁
    */
    private Integer version;

    /**
    * 作废状态：0 正常 1 作废
    */
    private Integer invalid;

    /**
    * 有效状态：0 无效 1 有效
    */
    private Integer effective;

    /**
    * 来源 1：平台 ， 2：医生
    */
    private Integer prescriptionSource;

    /**
    * 医生ID
    */
    private Long doctorId;

    /**
    * 来源备注
    */
    private String sourceRemark;

    /**
    * 使用次数
    */
    private Integer frequency;

    /**
    * 历史记录版本
    */
    private Integer historyVersion;

    /**
     * 后台配置的基础使用次数
     */
    private Integer baseFrequencyNum;

    /**
     * 图片地址,逗号分割
     */
    @TableField("imageUrl")
    private String imageUrl;



}