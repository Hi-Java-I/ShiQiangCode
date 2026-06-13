package cn.strong.letao.work.order.vo.statistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2022/9/22 23:42
 */
@ApiModel("处理时长维度的统计 VO")
@Data
public class TaskDurationStatVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("区间ID")
    private Long sectionId;

    @ApiModelProperty("区间名称，如：0.5小时以内，0.5小时-2小时，2小时以上")
    private String sectionName;

    @ApiModelProperty("该区间对应的任务数量")
    private Integer taskCnt;
}
