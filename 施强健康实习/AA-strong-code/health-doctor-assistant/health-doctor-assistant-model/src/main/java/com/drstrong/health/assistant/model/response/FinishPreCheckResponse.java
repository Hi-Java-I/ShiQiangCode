package com.drstrong.health.assistant.model.response;

import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author qjf
 * @Date 2025/01/02/14:19
 */
@Data
public class FinishPreCheckResponse {
    @ApiModelProperty("弹窗返回提示语")
    private String message;
    @ApiModelProperty("未读消息群")
    private List<GroupBaseInfoVO> groups;
}
