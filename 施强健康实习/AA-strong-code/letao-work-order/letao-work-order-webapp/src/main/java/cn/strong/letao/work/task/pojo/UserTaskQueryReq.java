package cn.strong.letao.work.task.pojo;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName: UserTaskQueryReq
 * @Description:
 * @Author: yaofeng
 * @create: 2023-03-30 13:50
 **/
@Data
@ApiModel("用户任务列表请求体")
public class UserTaskQueryReq extends Page {

    @ApiModelProperty("发起人员")
    private List<Long> createdBy;

    @ApiModelProperty("负责人员")
    private List<Long> responsibleBy;

    @ApiModelProperty("执行人员")
    private List<Long> executeBy;

    @ApiModelProperty("1:待分配 100:待处理;101:处理中 200:已完成;")
    private Integer state=0;//查询全部

    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;

}
