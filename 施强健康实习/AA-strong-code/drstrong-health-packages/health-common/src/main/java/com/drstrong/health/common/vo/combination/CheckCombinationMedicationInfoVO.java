package com.drstrong.health.common.vo.combination;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/10 9:29
 * @ClassName: CheckCombinationMedicationInfoVO
 * @Description : 校验组合方药品VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("校验组合方药品VO类")
public class CheckCombinationMedicationInfoVO {

    @ApiModelProperty("校验结果, FALSE校验不通过，TRUE校验通过")
    private Boolean checkFlag = Boolean.FALSE;

    @ApiModelProperty("各个校验详情")
    private List<CheckMedicationDetailVO> checkMedicationDetailVOList;

}
