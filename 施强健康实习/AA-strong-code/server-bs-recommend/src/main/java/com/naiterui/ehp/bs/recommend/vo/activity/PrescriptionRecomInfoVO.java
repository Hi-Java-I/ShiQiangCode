package com.naiterui.ehp.bs.recommend.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @author zws
 * 活动推荐处方
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class PrescriptionRecomInfoVO implements Serializable {

    private Long id;

    @ApiModelProperty("活动模板id")
    private Long activityTemplateId;

    @ApiModelProperty("推荐处方id")
    private Long relationId;

    @ApiModelProperty("活动关联类型:0-推荐处方,1-推荐套餐")
    private Integer relationType;

    @ApiModelProperty("推荐处方/活动套餐名称")
    private String name;

    @ApiModelProperty("推荐处方药品")
    private List<PrescriptionRecomDetailInfoVO> prescriptionRecomDetailInfoVoList;

}
