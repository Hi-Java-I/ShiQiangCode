package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/7/9 17:37
 * @ClassName: CustomMessageAndExtDTO
 * @Description : 常用信息+额外信息DTO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("常用信息+额外信息DTO类")
public class CustomMessageAndExtDTO {

    @ApiModelProperty("群组ID")
    private String groupId;

    @ApiModelProperty("消息类型")
    private String msgType;

    @ApiModelProperty("自定义消息体")
    private Map<String, Object> bodyMap;

    @ApiModelProperty("自定义额外消息体")
    private Map<String, Object> extMap;
}
