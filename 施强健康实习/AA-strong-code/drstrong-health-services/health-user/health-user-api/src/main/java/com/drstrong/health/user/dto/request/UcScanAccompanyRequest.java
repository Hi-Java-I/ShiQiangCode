package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UcScanAccompanyRequest {

    @ApiModelProperty("unionId")
    private String unionId;

    @ApiModelProperty("来源列表")
    private List<Integer> sources;
}
