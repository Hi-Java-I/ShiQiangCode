package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@Accessors(chain = true)
@TableName(value = "prescription_effectiveness_extra")
public class PrescriptionEffectivenessExtra {
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;


    /**
     * 关联父编号
     */
    private String parentSn;

    /**
     * 被判定的处方笺编号
     */
    private String serialNumber;


    /**
     * 判定类型：1-推荐方 2-协定方 3-药品/药材
     */
    private Integer decideType;

    /**
     * 推荐方编号
     */
    private String prescriptionRecomSn;

    /**
     * 协定方编号
     */
    private String prescriptionSn;

    /**
     * 药品类型 1西药 2中药
     */
    private Integer medicationType;

    /**
     * 药品/药材code
     */
    private String medicineCode;

    /**
     * 诊断类型 1诊断 2中医证型
     */
    private Integer diagnosisType;

    /**
     * 诊断ID
     */
    private Long diagnosisId;


    /**
     * 人工判定结果：0-未判定 2-治愈 3-失访 4-无效 5-有效
     */
    private Integer manualResult;

    /**
     * 系统判定结果：0-未判定 2-治愈 3-失访 4-无效 5-有效
     */
    private Integer systemResult;

    /**
     * 最终判定结果：0-未判定 2-治愈 3-失访 4-无效 5-有效
     */
    private Integer finalResult;


    /**
     * 版本号
     */
    @Version
    private Integer version;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    @TableLogic
    private Boolean deleteFlag;

}
