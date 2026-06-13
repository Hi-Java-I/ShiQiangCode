package cn.strong.letao.work.order.facade.oaworkflow.api.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/13 下午8:39
 */
@EqualsAndHashCode
@Accessors(chain = true)
@Data
public class BaseOaParam implements Serializable {

    private static final long serialVersionUID = -4126040650203087307L;

    /**
     * 机构 Id
     */
    private Long orgId;
}
