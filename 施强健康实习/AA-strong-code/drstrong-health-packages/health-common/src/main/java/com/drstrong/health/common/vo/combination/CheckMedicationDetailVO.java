package com.drstrong.health.common.vo.combination;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/1/10 10:14
 * @ClassName: CheckMedicationDetailVO
 * @Description : 校验药品详情VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("校验药品详情VO类")
public class CheckMedicationDetailVO {

    @ApiModelProperty("药品类型，1|5中西成药，4健康用品，7协定方")
    private Integer medicationType;

    @ApiModelProperty("药品编码")
    private String medicationCode;

    @ApiModelProperty("校验状态, false未通过，true通过")
    private Boolean checkStatus;

    @ApiModelProperty("校验不通过文本")
    private String checkErrorStr;
}
