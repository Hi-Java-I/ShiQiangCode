package com.naiterui.ehp.bs.doctor.dto.cooperation.hospital;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zhangwenshe
 * 合作医院配置扩展表查询
 */
@Data
public class HospitalConfigSearchDTO {

    @ApiModelProperty("医院合作")
    private List<Long> hospitalIdList;

    @ApiModelProperty("科室合作")
    private List<Long> hospitalIdByDepartmentList;

    @ApiModelProperty("个人合作")
    private List<Long> doc;

}
