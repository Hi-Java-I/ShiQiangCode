package com.drstrong.health.user.dto.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author wuheng
 */
@Data
public class DoctorJoinProjectInfoDTO implements Serializable {

    private static final long serialVersionUID = 7342685460711655465L;

    @ApiModelProperty("医生加入项目时间")
    private Date joinTime;

    @ApiModelProperty("项目结束时间")
    private Date projectEndTime;

}
