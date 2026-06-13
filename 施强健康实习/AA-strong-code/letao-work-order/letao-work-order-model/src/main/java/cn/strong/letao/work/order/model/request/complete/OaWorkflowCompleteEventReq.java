package cn.strong.letao.work.order.model.request.complete;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * oa 流程结束事件
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/12 上午10:33
 */
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class OaWorkflowCompleteEventReq extends CompleteEventReq {

    private static final long serialVersionUID = 1L;

    /**
     * 工作流 code
     */
    private String workflowCode;
    /**
     * oa 流程 id
     */
    private Long workflowId;
    /**
     * 是否同意
     */
    private Boolean isApproval;
    /**
     * 附加参数
     */
    private Map<String, Object> extraParams;
}
