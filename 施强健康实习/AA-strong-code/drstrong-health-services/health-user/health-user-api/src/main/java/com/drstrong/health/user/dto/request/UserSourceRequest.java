package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;


@Data
public class UserSourceRequest {
    @ApiModelProperty("受邀请者ID")
    private List<Long> inviteeIds;
    @ApiModelProperty("邀请者ID")
    private List<Long> inviterIds;
    @ApiModelProperty("受邀请者用户类型 1 患者 2 医生 3医助 4销售")
    private Integer inviteeAccountType;
    @ApiModelProperty("邀请者用户类型 1 患者 2 医生 3医助 4销售")
    private Integer inviterAccountType;

    private Integer userSource;

    private List<String> remark;

}
