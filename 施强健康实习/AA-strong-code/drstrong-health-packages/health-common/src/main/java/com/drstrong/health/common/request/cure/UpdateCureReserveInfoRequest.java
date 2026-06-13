package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data
@Accessors(chain = true)
public class UpdateCureReserveInfoRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "需要更新的预约单ID")
    @NotNull(message = "待更新的预约单ID不能为空")
    private Long updateReserveId;

    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "预约日期")
    private Date reserveDate;

    @ApiModelProperty(value = "修改人")
    @NotNull(message = "修改人不能为空")
    private Long updateBy;

    @ApiModelProperty(value = "修改人角色")
    private Integer updateRole;

    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private Integer reserveState;

    @ApiModelProperty("是否修改复诊日 0-未修改 1-已修改  -1-未更新版本 未填写")
    private Integer modifyReserveDateFlag;

    @ApiModelProperty("复诊预约入口  1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约")
    private Integer reserveEntry;

    @ApiModelProperty(value = "业务id 病历时为病历的mongoId")
    private String businessSourceId;

}
