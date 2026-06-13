package cn.strong.letao.work.order.model.request.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@Data
@ApiModel("任务处理情况统计请求")
public class TaskHandlingStatReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "开始时间不能为空")
    @ApiModelProperty(value = "开始时间，格式：yyyy-MM-dd", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date startTime;

    @NotNull(message = "结束时间不能为空")
    @ApiModelProperty(value = "结束时间，格式：yyyy-MM-dd", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date endTime;

}