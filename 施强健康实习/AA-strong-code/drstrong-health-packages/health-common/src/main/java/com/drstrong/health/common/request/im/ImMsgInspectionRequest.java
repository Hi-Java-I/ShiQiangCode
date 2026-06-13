package com.drstrong.health.common.request.im;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Author Zan
 * @Create 2024/11/14 10:40
 * @ClassName: ImMsgInspectionRequest
 * @Description : IM消息痕迹/触达Request
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("IM消息痕迹/触达Request")
public class ImMsgInspectionRequest {

    @ApiModelProperty("群聊Id（三方、医生私聊、患者私聊）")
    private String groupId;

    @ApiModelProperty("当前登录的用户中心ID，查找该用户在群里的所有消息")
    private Long ucUserId;

    @ApiModelProperty("当前登录的用户角色")
    private Integer userRole;

    @ApiModelProperty("筛选开始时间")
    private Date startTime;

    @ApiModelProperty("筛选结束时间")
    private Date endTime;
}
