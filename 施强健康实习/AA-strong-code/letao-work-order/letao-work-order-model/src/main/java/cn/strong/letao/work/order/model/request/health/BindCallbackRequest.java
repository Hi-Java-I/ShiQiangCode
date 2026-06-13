package cn.strong.letao.work.order.model.request.health;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 销售换绑/解绑回调 请求
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/14 下午2:36
 */
@EqualsAndHashCode
@Accessors(chain = true)
@Data
@ApiModel("销售换绑回调 请求")
public class BindCallbackRequest implements Serializable {

    private static final long serialVersionUID = -8280923455762009743L;

    /**
     * 业务 id
     */
    private Long businessId;
    /**
     * 审批结果
     *
     * @see SuccessFlagEnum
     */
    private Integer successFlag;
    /**
     * oa 流程表单 id
     */
    private Long oaWorkflowId;

    @AllArgsConstructor
    @Getter
    public enum SuccessFlagEnum {

        APPROVAL(1),
        REJECT(2),
        ;
        private final int code;
    }
}
