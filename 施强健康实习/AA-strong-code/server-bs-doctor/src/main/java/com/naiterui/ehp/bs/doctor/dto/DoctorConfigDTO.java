package com.naiterui.ehp.bs.doctor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author lsx
 * @date 2024/03/21 17:51
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("个人合作医生信息")
public class DoctorConfigDTO implements Serializable {
    private static final long serialVersionUID = 5562359006356357566L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 宣广部门id
     */
    @NotBlank(message = "宣广部门ID不能为空")
    private String promotionDepartmentId;

    /**
     * 宣广部门名称
     */
    @NotBlank(message = "宣广部门名称不能为空")
    private String promotionDepartmentName;

    /**
     * 公众号名称
     */
    @NotBlank(message = "公众号名称不能为空")
    private String officialAccountName;


    /**
     * 真实医院 id
     */
    @NotNull(message = "医院ID不能为空")
    private Long realHospitalId;

    /**
     * 医院名称
     */
    @NotBlank(message = "医院名称不能为空")
    private String hospitalName;

    /**
     * 医生id
     */
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    /**
     * 医生名称
     */
    @NotBlank(message = "医生名称不能为空")
    private String doctorName;

    /**
     * 医生电话
     */
    @NotBlank(message = "医生电话不能为空")
    private String phone;



}
