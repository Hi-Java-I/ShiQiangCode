package com.drstrong.health.user.vo;

import com.drstrong.health.user.vo.doctor.SimpleDoctorVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author xialiang
 * @Description
 * @date Created in 10:00 2021/9/11
 */
@Data
@ApiModel("业务用户 VO类")
public class BusinessUserVO {
    @ApiModelProperty("业务简单患者列表")
    private List<SimplePatientVO> patientVOS;

    @ApiModelProperty("业务简单医生")
    private SimpleDoctorVO doctorVO;
}
