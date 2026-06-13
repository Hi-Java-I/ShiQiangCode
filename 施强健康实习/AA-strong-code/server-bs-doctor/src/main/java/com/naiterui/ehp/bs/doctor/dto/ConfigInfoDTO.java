package com.naiterui.ehp.bs.doctor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigPageDoctorBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

/**
 * @author lsx
 * @date 2024/03/21 17:51
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医院、科室合作配置实体")
public class ConfigInfoDTO implements Serializable {
    private static final long serialVersionUID = 5562359006356357566L;

    @ApiModelProperty("主表主键")
    private Long id;

    @ApiModelProperty("合作模式 0-医院合作 1-科室合作 2-个人合作")
    private Integer configType;

    @ApiModelProperty("宣广部门ID")
    private String promotionDepartmentId;

    @ApiModelProperty("宣广部门名称")
    private String promotionDepartmentName;

    @ApiModelProperty("真实医院 id")
    private Long realHospitalId;

    @ApiModelProperty("知情同意书地址")
    private String url;

    @ApiModelProperty("医院信息")
    private HospitalConfigureBO hospitalConfigureBO;

    @ApiModelProperty("首页医生列表信息")
    private List<ConfigPageDoctorBO> configPageDoctorBOS;

    @ApiModelProperty("科室信息")
    private List<DepartmentConfigBO> departmentConfigureBOList;

}
