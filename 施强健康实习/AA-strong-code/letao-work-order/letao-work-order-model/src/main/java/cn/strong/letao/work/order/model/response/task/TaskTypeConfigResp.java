package cn.strong.letao.work.order.model.response.task;

import cn.strong.letao.work.order.constants.task.TaskConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 类型配置树节点
 * @author szz
 * @date 2023/6/1 17:08
 */
@Data
@ApiModel("任务类型配置")
public class TaskTypeConfigResp {

    /**
     * ID
     */
    @ApiModelProperty("类型配置Id")
    private Long id;

    /**
     * 任务类型名称
     */
    @ApiModelProperty("任务类型名称")
    private String name;

    /**
     * 任务主类别（待办、日程）
     */
    @ApiModelProperty("任务主类别（待办、日程）")
    private Integer tagType;

    /**
     * 路由信息
     */
    @ApiModelProperty("路由信息")
    private String url;

    /**
     * 机构ID
     */
    @ApiModelProperty("机构ID")
    private Long orgRootId;

    @ApiModelProperty("子配置节点")
    private List<TaskTypeConfigResp> subTaskTypeList;

    @ApiModelProperty("业务编码")
    private String businessCode;

    @ApiModelProperty("应用id")
    private String appId;

    public String getKey() {
        if (TaskConstants.PERSON_SCHEDULE_GROUP.equals(businessCode)) {
            return TaskConstants.PERSON_SCHEDULE_GROUP_PREFIX + id;
        }
        return id + "";
    }
}
