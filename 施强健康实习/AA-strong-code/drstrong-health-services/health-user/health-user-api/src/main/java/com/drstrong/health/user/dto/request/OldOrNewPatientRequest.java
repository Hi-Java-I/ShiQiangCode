package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/28 9:18
 * @ClassName: OldOrNewPatientRequest
 * @Description : 新老患者Request类
 */
@Data
public class OldOrNewPatientRequest {

    @ApiModelProperty("手机号列表")
    private List<String> phoneList;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("手机号")
    private String phone;
}
