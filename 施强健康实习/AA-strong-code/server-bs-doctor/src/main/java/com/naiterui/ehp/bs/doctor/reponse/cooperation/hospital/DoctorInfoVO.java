package com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2022/12/15 15:16
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("医生信息")
public class DoctorInfoVO implements Serializable {
    private static final long serialVersionUID = 5839804800577646009L;

    @ApiModelProperty("互联网医院id")
    private Long agencyId;

    @ApiModelProperty("科室id")
    private Long departmentId;

    @ApiModelProperty("科室名称")
    private String departmentName;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生电话")
    private String phone;

    @ApiModelProperty("医生名称")
    private String doctorName;

    @ApiModelProperty("医生擅长")
    private String expertise;

    @ApiModelProperty("头像地址")
    private String headUrl;

    @ApiModelProperty("医生头衔")
    private String titleName;

    @ApiModelProperty("账户中心id")
    private Long ucUserId;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("备案时间")
    private Date recordTime;
}
