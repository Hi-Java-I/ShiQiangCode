package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/5/30 15:44
 * @ClassName: UpdateRevisitInfoAndPatientInfoVO
 * @Description : TODO 请用一句话描述该类的功能 
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateRevisitInfoAndPatientInfoVO {

    @ApiModelProperty("最终修改结果")
    private Boolean resultFlag;
}
