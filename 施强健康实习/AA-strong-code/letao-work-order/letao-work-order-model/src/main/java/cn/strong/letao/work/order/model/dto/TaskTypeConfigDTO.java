package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 存workorder_info：task_extra_info，task_type_config
 * @author szz
 * @date 2023/6/1 9:39
 */
@Data
@ApiModel("任务类型配置")
public class TaskTypeConfigDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("任务类型配置id")
    private Long id;

    @ApiModelProperty("任务跳转路由配置地址")
    private String url;

    @ApiModelProperty("多端任务跳转路由配置地址")
    private String urls;

    @ApiModelProperty("类型名称")
    private String name;

    @ApiModelProperty("图标路由")
    private String iconUrl;

    @ApiModelProperty("任务跳转路由目标地址")
    private String targetUrl;

    @ApiModelProperty("多端任务跳转路由目标地址")
    private List<UrlDTO> targetUrls;

    @ApiModelProperty("额外参数，供原生端处理")
    private Map<String, String> extraConfigs;

    @ApiModelProperty("业务编码")
    private String businessCode;
}
