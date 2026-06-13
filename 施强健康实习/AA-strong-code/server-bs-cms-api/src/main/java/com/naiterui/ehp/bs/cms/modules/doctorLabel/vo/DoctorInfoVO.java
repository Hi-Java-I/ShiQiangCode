package com.naiterui.ehp.bs.cms.modules.doctorLabel.vo;

import com.drstrong.health.common.sensitive.annotation.SensitiveMobile;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author liping
 * @since 2022/1/12
 */
@ApiModel(value = "医生信息VO")
@Data
public class DoctorInfoVO {

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("执业医院名称")
    private String hospitalName;

    // @SensitiveMobile
    @ApiModelProperty("手机号")
    private String doctorPhone;

    @ApiModelProperty("添加人")
    private String createdBy;

    @ApiModelProperty("添加时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
