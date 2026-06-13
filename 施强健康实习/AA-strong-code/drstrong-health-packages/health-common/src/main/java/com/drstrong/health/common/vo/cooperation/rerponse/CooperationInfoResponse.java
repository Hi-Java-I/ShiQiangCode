package com.drstrong.health.common.vo.cooperation.rerponse;

import com.drstrong.health.common.enums.CooperationStatusEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/4/14
 */
@Data
@ApiModel("合作商列表")
public class CooperationInfoResponse {

    @ApiModelProperty("合作商Id")
    private Long cooperationId;

    @ApiModelProperty("合作商名称")
    private String cooperationName;

    @ApiModelProperty("合作商描述信息")
    private String remark;

    @ApiModelProperty("合作商状态：0-未启用，1-已启用")
    private Integer cooperationStatus;

    @ApiModelProperty("合作商状态：0-未启用，1-已启用")
    private String cooperationStatusStr;

    public String getCooperationStatusStr() {
        return CooperationStatusEnum.getMsgByCode(cooperationStatus);
    }
}
