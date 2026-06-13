package com.naiterui.ehp.bs.cms.modules.oms.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author Mars
 * @description 中药处方物流信息
 * @createDate 2022/5/5 16:38
 */
@ApiModel("中药处方物流处理结果对象")
@Data
public class ChineseMedicineDeliveryResultVO {

    @ApiModelProperty("成功处理数")
    private Integer successNum;

    @ApiModelProperty("失败处理数")
    private Integer failNum;

    @ApiModelProperty("失败处理结果列表")
    List<ChineseMedicineDeliveryErrorVO> errorVOList;

}
