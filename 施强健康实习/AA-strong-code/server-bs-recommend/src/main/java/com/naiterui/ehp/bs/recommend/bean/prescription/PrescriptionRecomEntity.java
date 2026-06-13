package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 处方推荐表
 */
@Data
@TableName("prescription_recom")
public class PrescriptionRecomEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 推荐处方名称
     */
    private String name;

    /**
     * 审核状态(0:待审核,1:通过,2:不通过)
     */
    private Integer auditStatus;

    /**
     * 处方种类：1 西药处方 2 中药处方
     */
    private Integer recomType;

    /**
     * 编码
     */
    private String prescriptionSn;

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

    @Version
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
     * 后台配置的基础使用次数
     */
    private Integer baseFrequencyNum;

    /**
     * 图片地址,逗号分割
     */
    @TableField("imageUrl")
    private String imageUrl;

    /**
     * 推荐排序权重
     */
    private Integer suggestWeight;

    /**
     * 医生使用人数
     */
    private Integer doctorUseNum;

    @ApiModelProperty(value = "建议周期开始")
    private Integer suggestionCycleBegin;

    @ApiModelProperty(value = "建议周期结束")
    private Integer suggestionCycleEnd;

    @ApiModelProperty(value = "疗程")
    private String treatmentCourse;

    @ApiModelProperty(value = "单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("是否使用过：1:使用过 0：未使用")
    private Integer used;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 关联业务ID
     */
    private String associatedBusinessId;

    /**
     * 自荐医生id
     */
    private String selfRecommendDoctorInfo;

    @ApiModelProperty(value = "参考文献(json)")
    private String recommendReference;

    /**
     * 药品类型 jsonArry
     */
    private String medicineTypeInfo;


    /**
     * 首次上架时间
     */
    private Date firstUseTime;

    /**
     * 最新上架使用时间
     */
    @ApiModelProperty("最新上架使用时间")
    private Date lastUseTime;

    /**
     * 政策类型：401-推荐处方有政策    402-推荐处方无政策
     * @see com.drstrong.health.finance.model.enums.policy.PolicySkuTypeEnum
     */
    @ApiModelProperty("政策类型：401-推荐处方有政策    402-推荐处方无政策")
    private Integer policyType;

}
