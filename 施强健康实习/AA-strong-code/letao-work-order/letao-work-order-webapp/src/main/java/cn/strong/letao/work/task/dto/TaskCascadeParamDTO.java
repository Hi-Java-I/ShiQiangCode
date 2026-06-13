package cn.strong.letao.work.task.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/7/17 16:34
 */
@Data
public class TaskCascadeParamDTO implements Serializable {

    private String cascadeStrategy;

    private Long taskId;

    private Integer type;

    private String parentPath;

    private Integer state;

    private Long modifiedBy;

    private Integer eventType;

    private Long tenantId;

    private Integer cascadeUpdateState;

    private List<Integer> ignoreUpdateStates;

    private Boolean hasNoProcess;
}
