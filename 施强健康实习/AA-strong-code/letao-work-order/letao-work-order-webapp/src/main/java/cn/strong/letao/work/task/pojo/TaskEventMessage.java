package cn.strong.letao.work.task.pojo;

import cn.strong.letao.work.order.core.observer.event.TaskEvent;
import cn.strong.letao.work.order.model.dto.MessageInfoDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class TaskEventMessage extends TaskEvent {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String title;

    private Integer businessType;

    private Integer type;

    private Integer priority;

    private Integer state;

    private String subState;

    private Long parentId;

    private String remark;

    private Long belongUserId;

    private LocalDateTime startTime;

    private LocalDateTime timeoutTime;

    private LocalDateTime completeTime;

    private LocalDateTime dealTime;

    private String extraInfo;

    private LocalDateTime createdOn;

    private Long createdBy;

    private LocalDateTime modifiedOn;

    private Long modifiedBy;

    private Long tenantId;

    private Integer systemSource;

    private MessageInfoDTO messageInfoDTO;

    private String parentPath;

    private String upCascadeUpdateStrategy;

    private Integer upCascadeUpdateState;

    private String downCascadeUpdateStrategy;

    private Integer downCascadeUpdateState;

    private List<Integer> downIgnoreUpdateStates;

    private String brotherCascadeUpdateStrategy;

    private Integer brotherCascadeUpdateState;

    private String alignInfoStrategy;

    private List<String> alignInfoFields;

    private Boolean hasNoProcess;

    private String bizId;

    private String taskExtraInfo;

    private Boolean hasCreateHealthTodo;

    private String healthTodoUrl;

    private Long taskTypeId;

}
