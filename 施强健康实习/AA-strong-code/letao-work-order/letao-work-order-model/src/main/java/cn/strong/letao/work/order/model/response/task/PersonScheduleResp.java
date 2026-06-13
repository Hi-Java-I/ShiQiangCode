package cn.strong.letao.work.order.model.response.task;

import cn.strong.letao.work.order.model.dto.TaskTypeConfigDTO;
import cn.strong.letao.work.order.model.request.task.ExtraInfoDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel("个人日程信息返回")
public class PersonScheduleResp {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 标题
     */
    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("任务类型")
    private Integer type;

    @ApiModelProperty("任务类型名称")
    private String typeName;

    @ApiModelProperty("等级，10:低;20:中;30:高;")
    private Integer priority;

    @ApiModelProperty("任务状态，1:待分配，100:待处理,101:处理中 200:已完成;400:已失效;")
    private Integer state;

    @ApiModelProperty("子状态:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6过期")
    private String subState;

    @ApiModelProperty("父任务ID")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long parentId;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("所属用户id")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long belongUserId;

    @ApiModelProperty("完成用户id")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long completeUserId;

    @ApiModelProperty("开始时间(分配时间)")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("超时时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty("完成时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @ApiModelProperty("处理时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dealTime;

    @ApiModelProperty("完成耗时")
    private Long duration;

    @ApiModelProperty("扩展信息,json格式")
    private ExtraInfoDTO extraInfo;

    @ApiModelProperty("创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;

    @ApiModelProperty("创建人")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long createdBy;

    @ApiModelProperty("修改时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime modifiedOn;

    @ApiModelProperty("修改人")
    private Long modifiedBy;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    private Boolean isDeleted;

    @ApiModelProperty("任务子状态")
    private Integer subStateSecondState;

    @ApiModelProperty("业务编码")
    private String businessCode;

    @ApiModelProperty("是否已读")
    private Boolean hasRead;

    @ApiModelProperty("任务类型配置")
    private TaskTypeConfigDTO taskTypeConfigDTO;

    @ApiModelProperty("所属机构ID")
    private Long orgRootId;

    @ApiModelProperty("所属机构名称")
    private String orgRootName;

    @ApiModelProperty("标签文案")
    private String labelText;

    @ApiModelProperty("跳转应用id")
    private String appId;

}
