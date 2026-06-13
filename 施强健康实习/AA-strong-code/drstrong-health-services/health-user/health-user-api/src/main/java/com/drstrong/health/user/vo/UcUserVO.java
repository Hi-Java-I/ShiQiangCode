package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @author zws
 */
@Data
@ApiModel("用户中心的VO类")
public class UcUserVO {
    private List<Long> ucPatientIdList;

    private List<Long> ucDoctorIdList;
}
