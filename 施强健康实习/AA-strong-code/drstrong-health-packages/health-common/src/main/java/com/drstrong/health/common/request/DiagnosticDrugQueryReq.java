package com.drstrong.health.common.request;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description DiagnosticDrugQueryReq
 * @since 2024/10/24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("医生端对症药品列表请求参数")
public class DiagnosticDrugQueryReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("诊断ID")
    private List<Integer> diagnoses;

    @ApiModelProperty("医生所在互联网医院的ID")
    private Integer agencyId;

    @ApiModelProperty("医生所在的cityId")
    private Integer cityId;

    @ApiModelProperty("医生所在医院ID")
    private Long hospitalId;

}
