package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2022/12/15 17:51
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("保存合作医院医生信息的入参")
public class SaveConfigureInfoRequest implements Serializable {
    private static final long serialVersionUID = 5562359006356357566L;

    @ApiModelProperty("调用密钥,写死的,避免任意调用插入接口")
    private String secretKey;

    @ApiModelProperty("区域id")
    @NotNull(message = "区域id不能为空")
    private Long areaId;

    @ApiModelProperty("医院id")
    @NotNull(message = "医院id不能为空")
    private Long hospitalId;

    @ApiModelProperty("部门Id")
    @NotNull(message = "部门Id不能为空")
    @Size(min = 1, message = "部门Id不能为空")
    private Set<Long> departmentIdList;

    @ApiModelProperty("医生基本信息")
    @NotNull(message = "医生基本信息不能为空")
    @Size(min = 1, message = "医生基本信息不能为空")
    private List<DoctorBaseInfoRequest> doctorBaseInfoList;

    @ApiModelProperty("医院信息")
    @NotNull(message = "医院信息不能为空")
    private HospitalConfigureBO hospitalConfigureBO;

    @ApiModelProperty("科室信息")
    @NotNull(message = "科室信息不能为空")
    @Size(min = 1, message = "科室信息不能为空")
    private List<DepartmentConfigureBO> departmentConfigureBOList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("医生基本信息")
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DoctorBaseInfoRequest implements Serializable {
        private static final long serialVersionUID = -7574430384727021413L;

        /**
         * 医院id
         */
        private Long hospitalId;

        /**
         * 部门id
         */
        private Long departmentId;

        /**
         * 医生id
         */
        private Long doctorId;

        /**
         * 排序
         */
        private Integer sort;

        /**
         * 全局排序字段
         */
        private Integer globalSort;

        /**
         * 真实科室名称
         */
        private String departmentName;

        /**
         * 医生名称
         */
        private String doctorName;

        /**
         * 医生电话
         */
        private String phone;

    }
}
