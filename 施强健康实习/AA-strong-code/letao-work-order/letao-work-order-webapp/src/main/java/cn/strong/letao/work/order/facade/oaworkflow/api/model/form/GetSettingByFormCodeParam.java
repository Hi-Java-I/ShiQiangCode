package cn.strong.letao.work.order.facade.oaworkflow.api.model.form;

import cn.strong.letao.work.order.facade.oaworkflow.api.model.BaseOaParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/13 下午8:38
 */
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
public class GetSettingByFormCodeParam extends BaseOaParam {

    private static final long serialVersionUID = -7497299037543874646L;

    /**
     * 表单 code
     */
    private String formCode;
}
