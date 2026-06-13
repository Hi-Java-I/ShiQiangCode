package com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat;

import com.drstrong.health.assistant.model.request.docking.prviatechat.WorkOrderEventRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 绑定医助事件
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/21 17:11.
 */
@Data
public class BindDaRequest implements WorkOrderEventRequest, Serializable {
    @ApiModelProperty("工单ID")
    private Long workOrderId;
    @ApiModelProperty("事件类型")
    private Integer eventType;
    @ApiModelProperty("医助用户信息")
    private DaUserInfo daUser;


    @Data
    public static class DaUserInfo {

        @ApiModelProperty("用户id")
        private Long userId;
        @ApiModelProperty("用户名")
        private String username;
        @ApiModelProperty("erp账号")
        private String erpSn;
    }

}
