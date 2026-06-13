package com.drstrong.health.common.vo;

import com.drstrong.health.common.enums.WorkOrderInspectionEnum;
import com.drstrong.health.common.vo.im.WorkOrderGroupVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2024/11/27 16:45
 * @ClassName: WorkOrderQualityInspectionExtendInfo
 * @Description : 工单质检额外参数
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderQualityInspectionExtendInfo {

    @ApiModelProperty("子待办ID")
    private Long adSubTaskId;

    @ApiModelProperty("行为枚举")
    private WorkOrderInspectionEnum workOrderInspectionEnum;

    /**
     * 防止MQ，UserUtil拿不到
     */
    @ApiModelProperty("当前登录用户角色")
    private Integer userRole;

    /**
     * 每个工单下的每个子待办都有三个群
     */
    @ApiModelProperty("群组信息")
    private WorkOrderGroupVO workOrderGroupVO;

    @ApiModelProperty("工单信息")
    private WorkOrderInfoVO workOrderInfoVO;
}
