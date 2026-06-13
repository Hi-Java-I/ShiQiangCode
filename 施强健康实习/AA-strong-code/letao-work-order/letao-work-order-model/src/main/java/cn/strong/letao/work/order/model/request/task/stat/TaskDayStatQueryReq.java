package cn.strong.letao.work.order.model.request.task.stat;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author Mars
 * @date 2023/5/12 16:20
 */
@Data
@ApiModel("任务日统计数据查询 请求体")
public class TaskDayStatQueryReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("系统id")
    private Long systemId;

    @ApiModelProperty("机构ID")
    private Long tenantId;

    @ApiModelProperty("统计时间，格式：yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date statDateFrom;

    @ApiModelProperty("统计时间，格式：yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date statDateTo;

}
