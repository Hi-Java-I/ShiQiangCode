package com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DynamicConfigurationBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2022/12/15 15:11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("合作医院首页医生信息和科室概要信息")
public class AreaDoctorInfoVO implements Serializable {
    private static final long serialVersionUID = 6724826955290224699L;

    @ApiModelProperty("区域id")
    private Long areaId;

    @ApiModelProperty("区域名称")
    private String areaName;

    @ApiModelProperty("医院id")
    private Long hospitalId;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("是否展示合作图标")
    private Boolean showCooperationIcon;

    @ApiModelProperty("动态配置项")
    private List<DynamicConfigurationBO> dynamicConfigurationItems;

    @ApiModelProperty("科室概要信息")
    private List<DepartmentInfoOutlineVO> departmentInfoList;

    @ApiModelProperty("科室医生信息")
    private List<DoctorInfoVO> doctorInfoList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("科室概要信息")
    public static class DepartmentInfoOutlineVO implements Serializable {
        private static final long serialVersionUID = -5138449826749220209L;

        @ApiModelProperty("科室id")
        private Long id;

        @ApiModelProperty("科室icon")
        private String icon;

        @ApiModelProperty("科室名称")
        private String name;

        @ApiModelProperty("科室概要")
        private String outline;
    }
}
