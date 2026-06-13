package com.drstrong.health.common.request.prescription;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * @author huangpeng
 * @description QueryPrescriptionReq
 * @since 2024/9/19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryPrescriptionReq extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("搜索关键词")
    private String key;

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;

    @ApiModelProperty("医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty("分类id")
    private Long categoryId;

    @ApiModelProperty(value = "合作协定方白名单", hidden = true)
    private Set<String> cooperationXdfSnWhitelist;
}
