package cn.strong.letao.work.order.core.mq.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 健康换绑/解绑回调
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/14 下午2:40
 */
@Accessors(chain = true)
@EqualsAndHashCode
@Data
public class OaWorkflowOrderCompleteDto implements Serializable {
    private static final long serialVersionUID = 3371174436027485479L;

    /**
     * 最大重试次数
     */
    private static final int MAX_RETRY_TIME = 5;

    /**
     * 工作流 code
     */
    private String workflowCode;
    /**
     * oa 流程表单 id
     */
    private Long oaWorkflowId;
    /**
     * 是否成功
     */
    private boolean isApproval;
    /**
     * 附加参数
     */
    private Map<String, Object> extraParams;
    /**
     * 重试次数
     */
    private Integer retryNum;
    /**
     * 上次重试时间
     */
    private Date lastRetryTime;

    public OaWorkflowOrderCompleteDto() {
        this.retryNum = 0;
        this.lastRetryTime = new Date();
    }

    public void updateRetryInfo() {
        if (null == retryNum) {
            retryNum = 0;
        }
        retryNum += 1;
        lastRetryTime = new Date();
    }

    public boolean stopRetry() {
        return (null == retryNum || retryNum < 0 ? 0 : retryNum)
                >=
                MAX_RETRY_TIME;
    }
}
