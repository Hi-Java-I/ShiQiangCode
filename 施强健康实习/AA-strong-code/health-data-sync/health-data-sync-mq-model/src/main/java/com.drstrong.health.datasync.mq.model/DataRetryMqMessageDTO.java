package com.drstrong.health.datasync.mq.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2024/1/19 14:30
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("数据重试的消息体")
public class DataRetryMqMessageDTO implements Serializable {
    private static final long serialVersionUID = 864931091697928801L;

    @ApiModelProperty("表名称,这个必须有")
    @NotEmpty(message = "表名称不能为空")
    private String tableName;

    @ApiModelProperty("表的操作类型,这个必须有,和tableName字段一起区分业务操作")
    @NotEmpty(message = "表的操作类型不能为空")
    private String businessUniqueType;

    @ApiModelProperty("自定义的唯一键,用于日志打印时进行区分,非必须")
    private String customUniqueId;

    @ApiModelProperty("唯一键,可以是 id,也可以是 code,看业务")
    @NotEmpty(message = "业务唯一键不能为空")
    private String uniqueKey;
}
