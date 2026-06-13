package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/9 14:32
 * @ClassName: InvalidHealthTaskBacklogRequest
 * @Description : 失效三方待办CMS入参
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvalidHealthTaskBacklogRequest {

    @ApiModelProperty("待办类型")
    private Integer backlogBusinessType;

    @ApiModelProperty("医生ID列表")
    private List<Long> ucDoctorIdList;
}
