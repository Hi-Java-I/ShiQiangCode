package com.drstrong.health.common.request;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/4 10:08
 * @ClassName: QueryHabitualMedicationReq
 * @Description : 习惯用药查询Req
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryHabitualMedicationReq extends PageRequestDTO {

    @ApiModelProperty(value = "skuCode的集合")
    private List<String> skuCodeList;

    @ApiModelProperty(value = "互联网医院ID")
    private Integer agencyId;

    @ApiModelProperty(value = "关键字查询")
    private String keyStr;

    @ApiModelProperty(value = "账户中心医生Id")
    private Long ucDoctorId;
}
