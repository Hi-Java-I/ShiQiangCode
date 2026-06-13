package cn.strong.letao.work.order.model.request.eventTrace;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: zsy
 * @Date: 2024/8/1 11:21
 */
@Data
@ApiModel("工单埋点请求实体类")
public class BusinessEventRecordReq implements Serializable {

    /**
     *  事件分类
     */
    @ApiModelProperty("事件分类 工单-workorder")
    private String eventCategory;

    /**
     *  业务ID
     */
    @ApiModelProperty("业务ID")
    private String businessId;

    /**
     *  业务类型
     */
    @ApiModelProperty("业务类型")
    private String businessType;

    /**
     *  事件类型(埋点事件类型)
     */
    @ApiModelProperty("事件类型")
    private String eventType;

    /**
     *  业务描述
     */
    @ApiModelProperty("业务描述")
    private String eventReason;

    /**
     *  业务内容扩展字段
     */
    @ApiModelProperty("业务内容扩展字段")
    private String eventContent;

    /**
     *  事件所属人
     */
    @ApiModelProperty("事件所属人")
    private Long eventUser;

    /**
     *  事件所属人类型
     */
    @ApiModelProperty("事件所属人类型")
    private Integer eventUserType;

    /**
     *  事件发生时间
     */
    @ApiModelProperty("事件发生时间")
    private LocalDateTime eventTime;

}