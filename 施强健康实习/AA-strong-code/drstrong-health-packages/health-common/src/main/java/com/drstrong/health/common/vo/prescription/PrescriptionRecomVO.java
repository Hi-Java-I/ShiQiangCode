package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 处方推荐VO
 * @author admin
 */
@Data
public class PrescriptionRecomVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("推荐处方名称")
    private String name;

    @ApiModelProperty("审核状态(0:待审核,1:通过,2:不通过)")
    private Integer auditStatus;

    @ApiModelProperty("处方种类：1 西药处方 2 中药处方")
    private Integer recomType;

    @ApiModelProperty("编码")
    private String prescriptionSn;

    @ApiModelProperty("互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;

    @ApiModelProperty("用法用量")
    private String usageDosage;

    @ApiModelProperty("用法用量")
    private String prescriptionTaboo;

    @ApiModelProperty("推荐理由")
    private String recomReason;

    @ApiModelProperty("作废状态：0 正常 1 作废")
    private Integer invalid;

    @ApiModelProperty("有效状态：0 无效 1 有效")
    private Integer effective;

    @ApiModelProperty("来源 1：平台 ， 2：医生")
    private Integer prescriptionSource;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("来源备注")
    private String sourceRemark;

    @ApiModelProperty("使用次数")
    private Integer frequency;

    @ApiModelProperty("后台配置的基础使用次数")
    private Integer baseFrequencyNum;

    @ApiModelProperty("图片地址")
    private String imageUrl;

    @ApiModelProperty("推荐排序权重")
    private Integer suggestWeight;

    @ApiModelProperty("医生使用人数")
    private Integer doctorUseNum;

    @ApiModelProperty("建议周期开始")
    private Integer suggestionCycleBegin;

    @ApiModelProperty("建议周期结束")
    private Integer suggestionCycleEnd;

    @ApiModelProperty("疗程")
    private String treatmentCourse;

    @ApiModelProperty("单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("是否使用过：1:使用过 0：未使用")
    private Integer used;

    @ApiModelProperty("关联业务ID")
    private String associatedBusinessId;

    @ApiModelProperty("自荐医生id")
    private String selfRecommendDoctorInfo;

    @ApiModelProperty(value = "参考文献(json)")
    private String recommendReference;

    @ApiModelProperty("药品类型 jsonArry")
    private String medicineTypeInfo;

    @ApiModelProperty("首次上架时间")
    private Date firstUseTime;

    @ApiModelProperty("最新上架使用时间")
    private Date lastUseTime;

}
