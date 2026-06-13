package com.drstrong.health.imapi.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import java.util.Map;

/**
 * @Author zkp
 * @Date 2022/7/1 13:43
 **/
@Data
@Accessors(chain = true)
public class MessageDadaDTO{
    @NotEmpty(message = "消息 id 不能为空")
    private String msgId;

    @NotEmpty(message = "病历 id 不能为空")
    private String caseId;

    @NotEmpty(message = "修改人 id 不能为空")
    private String ucUserId;

    @NotEmpty(message = "消息内容不能为空")
    private Map<String, Object> data;
}
