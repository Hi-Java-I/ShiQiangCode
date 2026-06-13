package cn.strong.letao.work.order.model.response.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * @Author zsc
 * @Description 个人日程分组返回值
 * @Date 2023/9/6 下午 04:12
 */
@ApiModel("个人日程分组返回值")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonScheduleGroupResponse implements Serializable {

    private static final long serialVersionUID = 5920727321764282739L;

    @ApiModelProperty("分组id")
    private Long id;

    @ApiModelProperty("分组名称")
    private String groupName;

    @ApiModelProperty("分组标记（颜色）")
    private String groupRemark;

    @ApiModelProperty("是否不可编辑/删除")
    private Boolean hasFixed;

}
