package cn.strong.letao.work.order.facade.oaworkflow.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/13 上午10:17
 */
@EqualsAndHashCode
@Accessors(chain = true)
@Data
public class OaWorkflowProcessContext {

    /**
     * 工作流 code
     */
    private String workflowCode;
    /**
     * oa 流程表单 id
     */
    private Long oaWorkflowId;
    private String templateId;

    /**
     * 操作人员 id(作为审批发起节点)
     */
    private Long operateId;
    /**
     * 操作人员 erp 工号(作为审批发起节点)
     */
    private String operateErpSn;

    /**
     * 是否成功
     */
    private boolean success = true;
    private String errorMessage;
    /**
     * 返回结果
     */
    private Object response;
}
