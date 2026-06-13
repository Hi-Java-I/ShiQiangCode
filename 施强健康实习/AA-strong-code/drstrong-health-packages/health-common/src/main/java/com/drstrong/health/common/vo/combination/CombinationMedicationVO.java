package com.drstrong.health.common.vo.combination;

import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import com.drstrong.health.common.vo.recom.UsageDetailDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2024/12/31 11:50
 * @ClassName: CombinationMedicationVO
 * @Description : 组合方药品详情VO类
 */
@ApiModel("组合方药品详情VO类")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CombinationMedicationVO {

    @ApiModelProperty("药品类型")
    private Integer medicationType;

    @ApiModelProperty("药品编码")
    private String medicationCode;

    @ApiModelProperty("药品名称")
    private String medicationName;

    @ApiModelProperty("药品用药数量")
    private Integer medicationNum;

    @ApiModelProperty("协定方用法用量")
    private UsageDosageVO usageDosage;

    @ApiModelProperty("药品用法用量")
    private UsageDetailDTO medicineUsageDetail;

    @ApiModelProperty("用法拼接str")
    private String usageInfo;

    @ApiModelProperty("来源")
    private Integer sourceType;

    @ApiModelProperty("来源ucId")
    private Long sourceUcId;

    @ApiModelProperty("来源+ucId")
    private String sourceTypeDesc;

    @ApiModelProperty("有效率/治愈率")
    private EffectiveRateVO effectiveRateVO;

    @ApiModelProperty("校验状态, false未通过，true通过")
    private Boolean checkStatus;

    @ApiModelProperty("校验不通过文本")
    private String checkErrorStr;
}
