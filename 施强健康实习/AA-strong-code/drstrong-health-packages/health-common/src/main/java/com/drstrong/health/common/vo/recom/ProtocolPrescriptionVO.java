package com.drstrong.health.common.vo.recom;

import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
@ApiModel("协定方详情VO")
public class ProtocolPrescriptionVO implements Serializable {

    private static final long serialVersionUID = 4027619983770377854L;
    @ApiModelProperty("协定方ID")
    private Long id;
    @ApiModelProperty("协定方编码")
    private String prescriptionSn;
    @ApiModelProperty("协定方名称")
    private String prescriptionName;
    @ApiModelProperty("协定方业务类型(RecommendPrescriptionBussinessTypeEnum)")
    private Integer prescriptionBusinessType;
    @ApiModelProperty("处方来源类型:1:平台,3:合作")
    private Integer sourceType;
    @ApiModelProperty("使用次数")
    private Integer frequency;
    @ApiModelProperty("后台配置的基础使用次数")
    private Integer baseFrequencyNum;
    @ApiModelProperty("医生使用次数")
    private Integer doctorUseNum;
    @ApiModelProperty("剂型")
    private Integer dosageType;
    @ApiModelProperty("剂量类型名称")
    private String dosageTypeStr;
    @ApiModelProperty("自荐医生ID【对应协定方的self_recommend_doctor_info字段】")
    private List<Integer> selfRecommendDoctorUcId;
    @ApiModelProperty("功效")
    private String efficacy;
    @ApiModelProperty("价格(元)")
    private BigDecimal price;
    @ApiModelProperty("有效率")
    private String effectiveRate;
    @ApiModelProperty("有效率是否展示:true为展示")
    private Boolean effectiveRateFlag;
    @ApiModelProperty("来源人ucId")
    private Long sourceUcId;
    @ApiModelProperty("推荐排序权重")
    private Integer suggestWeight;
    @ApiModelProperty("创建时间")
    private Date createTime;
    @ApiModelProperty("处方用药周期")
    private UsageDosageVO usageDosage;
    @ApiModelProperty("用药周期")
    private ChineseUsageDosageVO chineseUsageDosage;
    @ApiModelProperty("用药周期")
    private String medicalCycle;
    @ApiModelProperty("协定方发货提示信息")
    private String deliveryPromptMessage;
    /** @deprecated */
    @Deprecated
    @ApiModelProperty("协定方本批单数信息")
    private Integer thisBatchOrderCountInfo;
    /** @deprecated */
    @Deprecated
    @ApiModelProperty("协定方起做数量")
    private Integer agreementStartMakingQuantity;
}
