package com.drstrong.health.common.request.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("医患AI服务场景扩展信息")
public class SceneInfoRequest {

    private String businessId;

    private Integer businessType;

    private String groupId;

    private Date prePushTime;
}
