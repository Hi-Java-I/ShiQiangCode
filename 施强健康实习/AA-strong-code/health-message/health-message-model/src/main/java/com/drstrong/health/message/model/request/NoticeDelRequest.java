package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 批量删除消息
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/2
 */
@Data
public class NoticeDelRequest implements Serializable {

    private static final long serialVersionUID = 2405795187325205169L;

    @ApiModelProperty(value = "批量唯一对外关联key集合")
    private List<String> msgKeys;

    @ApiModelProperty(value = "healthDoctorApp（医生端） healthAssistantApp (医助端)")
    private String terminalCode;
}
