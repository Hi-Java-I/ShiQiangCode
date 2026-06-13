package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(value = "批量操作推荐处方VO")
@Accessors(chain = true)
@Builder
public class BatchOperaPrescriptionRecomVO {

    @ApiModelProperty(value = "全部数量")
    private Integer total;

    @ApiModelProperty(value = "成功数量")
    private Integer successCnt;

    @ApiModelProperty(value = "推荐处方失败信息")
    private List<OperationPrescriptionFailVO> failInfoList;

}
