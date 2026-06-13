package cn.strong.letao.work.order.vo.statistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 处理
 * @date 2022/9/23 0:17
 */
@ApiModel("处理时长 VO")
@Data
public class DurationStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("区间ID")
    private Long sectionId;

    @ApiModelProperty("区间名称，如：0.5小时以内，0.5小时-2小时，2小时以上")
    private String sectionName;

    @ApiModelProperty("处理完成工单数量")
    private Integer workOrderCnt;
}
