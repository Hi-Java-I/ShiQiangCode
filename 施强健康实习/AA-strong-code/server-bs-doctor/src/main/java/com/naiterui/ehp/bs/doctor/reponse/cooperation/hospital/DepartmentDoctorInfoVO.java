package com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital;

import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DynamicConfigurationBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2022/12/15 17:04
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("合作医院科室的医生信息")
public class DepartmentDoctorInfoVO implements Serializable {
    private static final long serialVersionUID = 6635250396795661459L;

    @ApiModelProperty("区域id")
    private Long areaId;

    @ApiModelProperty("区域名称")
    private String areaName;

    @ApiModelProperty("医院id")
    private Long hospitalId;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("部门id")
    private Long departmentId;

    @ApiModelProperty("部门名称")
    private String departmentName;

    @ApiModelProperty("是否展示合作图标")
    private Boolean showCooperationIcon;

    @ApiModelProperty("动态配置项")
    private List<DynamicConfigurationBO> dynamicConfigurationItems;

    @ApiModelProperty("医生信息")
    private List<DoctorInfoVO> doctorInfoList;
}
