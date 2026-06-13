package cn.strong.letao.work.order.model.request.query;

import cn.strong.letao.work.order.model.request.complete.CompleteEventReq;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Set;

/**
 * oa 流程状态查询事件
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/12 上午10:33
 */
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class OaWorkflowStatusQueryEventReq extends CompleteEventReq {

    private static final long serialVersionUID = 1L;

    /**
     * oa 流程 id
     */
    private Set<Long> workflowIds;
}
