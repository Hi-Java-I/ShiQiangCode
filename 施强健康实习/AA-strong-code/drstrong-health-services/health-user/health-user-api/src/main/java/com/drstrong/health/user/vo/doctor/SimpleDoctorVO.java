package com.drstrong.health.user.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author xialiang
 * @Description
 * @date Created in 9:58 2021/9/11
 */
@Data
@ApiModel("简单的医生用户 VO类")
public class SimpleDoctorVO {

    @ApiModelProperty("业务医生id列表")
    private Long id;

    @ApiModelProperty("业务医生名称")
    private String name;

    @ApiModelProperty("用户中心id")
    private Long ucUserId;

    /**
     * 医院ID，0代表其他
     */
    private Integer hospitalId;
}
