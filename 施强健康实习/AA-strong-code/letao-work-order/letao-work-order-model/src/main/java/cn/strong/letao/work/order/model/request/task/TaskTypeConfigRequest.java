package cn.strong.letao.work.order.model.request.task;

import cn.strong.letao.work.order.model.dto.UrlDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 类型配置树节点
 * @author szz
 * @date 2023/6/1 17:08
 */
@Data
@ApiModel("任务类型配置")
public class TaskTypeConfigRequest {

    @ApiModelProperty("类型配置Id")
    private Long id;

    @ApiModelProperty("父任务类型")
    private Long parentId;

    @NotBlank(message = "任务类型名称不能为空")
    @ApiModelProperty("任务类型名称")
    private String name;

    @NotNull(message = "任务类别不能为空")
    @ApiModelProperty("任务类别（待办、日程）")
    private Integer tagType;

    @ApiModelProperty("路由信息")
    private String url;

    @ApiModelProperty("多端路由信息")
    private List<UrlDTO> urlDTOList;

    @NotNull(message = "机构ID不能为空")
    @ApiModelProperty("机构ID")
    private Long orgRootId;

    @ApiModelProperty("业务编码")
    private String businessCode;

    @NotNull(message = "应用ID不能为空")
    @ApiModelProperty("应用ID")
    private String appId;

    @ApiModelProperty("图标地址")
    private String iconUrl;
}
