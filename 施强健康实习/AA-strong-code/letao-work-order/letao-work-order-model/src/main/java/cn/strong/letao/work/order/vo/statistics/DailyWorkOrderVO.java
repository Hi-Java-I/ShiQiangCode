package cn.strong.letao.work.order.vo.statistics;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author Mars
 * @date 2022/9/22 23:42
 */
@ApiModel("每日工单处理情况 VO")
@Data
public class DailyWorkOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("统计日期，格式：MM/dd")
    @JsonFormat(pattern = "MM/dd", timezone = "GMT+8")
    private Date statDate;

    @ApiModelProperty("新增工单数量")
    private Integer createWorkOrderCnt = 0;

    @ApiModelProperty("已完成工单数量")
    private Integer completedWorkOrderCnt = 0;

    @ApiModelProperty("已失效工单数量")
    private Integer invalidWorkOrderCnt = 0;


}
