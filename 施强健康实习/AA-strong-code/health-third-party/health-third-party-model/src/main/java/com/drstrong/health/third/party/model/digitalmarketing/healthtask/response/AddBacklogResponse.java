package com.drstrong.health.third.party.model.digitalmarketing.healthtask.response;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/3/25 10:30
 * @ClassName: AddBacklogResponse
 * @Description : 添加医生待办返回类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("添加医生待办返回类")
public class AddBacklogResponse {

    @ApiModelProperty(value = "生成的待办唯一ID")
    private String backlogId;

    @ApiModelProperty(value = "系统自动生成的时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
