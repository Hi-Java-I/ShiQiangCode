package cn.strong.letao.work.order.facade.oaworkflow.processor;

import cn.strong.letao.work.order.facade.oaworkflow.model.OaWorkflowCompleteProcessContext;
import cn.strong.letao.work.order.facade.oaworkflow.model.OaWorkflowCreateProcessContext;

/**
 * oa 流程处理器
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/13 上午9:58
 */
public interface OaWorkflowProcessor {

    default boolean match(String workflowCode) {
        return false;
    }

    /**
     * 创建
     */
    default void create(OaWorkflowCreateProcessContext context) {
    }

    /**
     * 完成
     */
    default boolean complete(OaWorkflowCompleteProcessContext context) {
        return true;
    }

}
