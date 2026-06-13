package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description BdModifyInvalidAgreementAuditReq
 * @since 2024/10/17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class BdModifyInvalidAgreementAuditReq implements Serializable {

    private static final long serialVersionUID = -1810811025667086825L;

    @ApiModelProperty(value = "换绑的医生ID")
    private List<Long> doctorIdList;

    @ApiModelProperty(value = "换绑前员工茴茴编号")
    private Long oldRepresentId;

    @ApiModelProperty(value = "换绑后员工ERP编号")
    private String newRepresentErpId;

    @ApiModelProperty(value = "为true表示换绑,反之解绑")
    private Boolean bindFlag;


}
