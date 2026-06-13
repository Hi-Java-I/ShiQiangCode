package cn.strong.letao.work.order.model.request.eventTrace;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/8/23 15:06
 */
@Data
public class EventUser {
    @ApiModelProperty("用户类型")
    private Integer userType;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("用户erpSn")
    private String userSn;
    @ApiModelProperty("领导erpID")
    private String leaderSn;
    @ApiModelProperty("领导姓名")
    private String leaderName;
    @ApiModelProperty("部门Id")
    private Long dptId;
    @ApiModelProperty("部门名称")
    private String dptName;
    @ApiModelProperty(value = "架构层级")
    private String content;
    @ApiModelProperty(value = "岗位类型")
    private Long jobType;
    @ApiModelProperty(value = "BD部门")
    private Integer bdDepart ;
}
