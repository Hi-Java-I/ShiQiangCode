package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Set;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("查询日程分页请求")
public class SelectSchedulePageReq extends SelectTaskPageReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "个人日程分组id列表")
    private Set<Long> personScheduleGroupIds;

    @ApiModelProperty(value = "key列表")
    private Set<String> keys;

}