package cn.strong.letao.work.order.model.response.healthResponse;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("返回结果")
public class DealEventRespDto implements Serializable {

    @ApiModelProperty("状态 1:处理成功(工单待处理/处理中) 2:处理失败(工单已完成/已失效)")
    private Integer dealStatus;

    @ApiModelProperty("处理时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dealTime;
}


