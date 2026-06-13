package com.naiterui.ehp.bs.emr.vo.offlinecase;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zws
 * 线下病历入组提醒
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Slf4j
@JsonIgnoreProperties(ignoreUnknown = true)
public class OfflineMedicalRecordGroupVO {

    @ApiModelProperty("线下病历id")
    private String id;

    @ApiModelProperty("临观活动组id")
    private Long groupId;

    @ApiModelProperty("线下处方id")
    private Long recommendId;

    @ApiModelProperty("处方笺编号")
    private String serialNumber;
}
