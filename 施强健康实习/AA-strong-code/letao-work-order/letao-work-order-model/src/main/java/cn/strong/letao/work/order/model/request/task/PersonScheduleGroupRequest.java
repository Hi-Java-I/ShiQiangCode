package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @Author zsc
 * @Description 个人日程分组请求参数
 * @Date 2023/9/6 下午 04:12
 */
@ApiModel("个人日程分组请求参数")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonScheduleGroupRequest {

    @NotBlank(message = "分组名称不能为空")
    @ApiModelProperty("分组名称")
    private String groupName;

    @ApiModelProperty("分组标记（颜色）")
    private String groupRemark;

    @ApiModelProperty("分组id（编辑时必传）")
    private Long id;

}
