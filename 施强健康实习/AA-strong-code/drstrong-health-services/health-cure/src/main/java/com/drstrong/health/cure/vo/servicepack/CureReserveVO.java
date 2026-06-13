package com.drstrong.health.cure.vo.servicepack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author xialiang
 * @Description
 * @date Created in 19:37 2021/9/8
 */
@Data
@ApiModel
@Validated
@Builder
public class CureReserveVO {
    @ApiModelProperty("患者id")
    @NotNull(message = "patientId is null")
    private Long patientId;
    @ApiModelProperty("患者ucId ")
    @NotNull(message = "ucPatientId is null")
    private Long ucPatientId;
    @ApiModelProperty("患者姓名")
    @NotNull(message = "patientName is null")
    private String patientName;
    @ApiModelProperty("患者身份证号")
    @NotNull(message = "idCard is null")
    private String idCard;
    @ApiModelProperty("患者性别")
    @NotNull(message = "gender is null")
    private Integer gender;
    @ApiModelProperty("患者年龄")
    @NotNull(message = "age is null")
    private Integer age;
    @ApiModelProperty("患者手机号")
    @NotNull(message = "mobile is null")
    private String mobile;
    @ApiModelProperty("预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约")
    @NotNull(message = "reserveType is null")
    private Integer reserveType;
    @ApiModelProperty("预约时间")
    @NotNull(message = "reserveDate is null")
    private Date reserveDate;
    @ApiModelProperty("预约医院id")
    @NotNull(message = "hospitalId is null")
    private Long hospitalId;
    @ApiModelProperty("预约医院名称")
    @NotNull(message = "hospitalName is null")
    private String hospitalName;
    @ApiModelProperty("预约科室")
    @NotNull(message = "department is null")
    private String department;
    @ApiModelProperty("医生id")
    @NotNull(message = "doctorId is null")
    private Long doctorId;
    @ApiModelProperty("医生udId")
    @NotNull(message = "ucDoctorId is null")
    private Long ucDoctorId;
    @ApiModelProperty("医生姓名")
    @NotNull(message = "doctorName is null")
    private String doctorName;
    @ApiModelProperty("医生职称")
    @NotNull(message = "academicTitle is null")
    private String academicTitle;
    @ApiModelProperty("已购服务的id 用于更新服务次数")
    @NotNull(message = "id is null")
    private Long id;
}
