package cn.strong.letao.work.order.facade.oaworkflow.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Collections;
import java.util.Map;

/**
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/13 上午10:20
 */
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
public class OaWorkflowCompleteProcessContext extends OaWorkflowProcessContext {

    /**
     * 是否成功
     */
    private boolean isApproval;
    /**
     * 附加参数
     */
    private Map<String, Object> extraParams;

    public Map<String, Object> getExtraParams() {
        return null == extraParams ? Collections.emptyMap() : extraParams;
    }
}
