package com.naiterui.ehp.bs.recommend.controller.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.common.repository.page.PageParamVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2024/9/12 21:32
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorRecommendListRequest extends PageParamVO implements Serializable {

    @ApiModelProperty("查询关键字")
    private String key;

    @ApiModelProperty("0-未购买,1-已购买")
    private Integer queryType;

    private Long ucDoctorId;

    private Long ucPatientId;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    @ApiModelProperty("处方状态")
    private List<Integer> recomStatusList;

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;
}

