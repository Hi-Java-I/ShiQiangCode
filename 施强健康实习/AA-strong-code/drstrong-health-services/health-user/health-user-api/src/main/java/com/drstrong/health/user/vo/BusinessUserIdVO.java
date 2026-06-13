package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author Mars
 * @description 业务用户ID VO类
 * @createDate 2021/9/2 19:47
 */
@Data
@ApiModel("业务用户id VO类")
public class BusinessUserIdVO {

    @ApiModelProperty("业务患者id列表")
    private List<Long> patientIds;

    @ApiModelProperty("业务医生id")
    private Long doctorId;
}
