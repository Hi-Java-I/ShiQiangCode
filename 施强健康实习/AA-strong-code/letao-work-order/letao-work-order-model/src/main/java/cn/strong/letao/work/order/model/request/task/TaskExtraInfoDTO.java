package cn.strong.letao.work.order.model.request.task;

import cn.strong.letao.work.order.model.dto.UrlContentDTO;
import cn.strong.letao.work.order.model.dto.UrlDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 存workorder_info：task_extra_info，task_type_config
 * @author szz
 * @date 2023/6/1 9:39
 */
@Data
@ApiModel("任务拓展信息；与业务无关")
public class TaskExtraInfoDTO {

    @ApiModelProperty("任务跳转路由参数Map")
    private List<UrlContentDTO> urlContentDTOList;

    @ApiModelProperty("自定义的跳转路径")
    private String targetUrl;

    @ApiModelProperty("自定义的多端跳转路径")
    private List<UrlDTO> targetUrls;

    @ApiModelProperty("自定义的信息文案")
    private String msgText;

    @ApiModelProperty("自定义的超时信息文案")
    private String timeoutText;

    @ApiModelProperty("标签文案")
    private String labelText;

    @ApiModelProperty("自定义的信息标题")
    private String msgTitle;

    @ApiModelProperty("完成时回调地址")
    private String finishCallbackUrl;

    @ApiModelProperty("状态变更回调地址")
    private String stateChangeCallbackUrl;

    @ApiModelProperty("健康待办ID")
    private Long healthTodoId;

    @ApiModelProperty(value = "额外参数，供原生端处理")
    private Map<String, String> extraConfigs;
}
