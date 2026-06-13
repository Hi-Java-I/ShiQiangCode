package com.naiterui.ehp.bs.doctor.request.pharmacy;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/12/24 15:01
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者端-意向用药搜索入参")
public class IntentionalDrugSearchRequest extends PageRequestDTO implements Serializable {
    private static final long serialVersionUID = 703463435773926924L;

    @ApiModelProperty("患者id")
    private Long ucPatientId;

    @ApiModelProperty("医生id")
    @NotNull(message = "医生id不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("搜索关键字")
    @NotNull(message = "搜索关键字不能为空")
    private String searchKey;
}
