package cn.strong.letao.work.order.facade.oaworkflow.api.model.form;

import cn.strong.letao.work.order.facade.oaworkflow.api.model.BaseOaParam;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/13 下午8:38
 */
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
public class CreateFormParam extends BaseOaParam {

    private static final long serialVersionUID = -7497299037543874646L;

    private Long lekeUserId;
    /**
     * 部门 id
     */
    private Long dptId;
    /**
     * 表单内容
     */
    private String formContent;
    private String suiteData;
    private String templateId;
    /**
     * 提交来源
     *
     * @see SubmitFromEnum
     */
    private String submitFrom = SubmitFromEnum.SERVER.getCode();

    @Getter
    @AllArgsConstructor
    public enum SubmitFromEnum {
        /**
         * 用户提交
         */
        USER("0"),
        /**
         * 服务端提交
         */
        SERVER("1"),
        ;

        private final String code;
    }
}

