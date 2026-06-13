package cn.strong.letao.work.order.facade.oaworkflow.api.model.form;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 表单配置
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/13 下午8:38
 */
@EqualsAndHashCode
@Accessors(chain = true)
@Data
public class FormSettingDTO implements Serializable {

    private static final long serialVersionUID = 4217302307873938014L;

    /**
     * 部门
     */
    private List<Department> dptList;

    /**
     * 表单 code
     */
    private String formCode;
    /**
     * 表单权限
     */
    private String formControlPermission;
    /**
     * 表单名称
     */
    private String formTemplateName;
    /**
     * 表单配置
     */
    private String formTemplateValue;
    /**
     * 表单 id
     */
    private String templateId;

    @EqualsAndHashCode
    @Accessors(chain = true)
    @Data
    public static class Department implements Serializable {
        private static final long serialVersionUID = 4605633340672431652L;
        /**
         * 部门 id
         */
        private Long dptId;
        /**
         * 部门名称
         */
        private String dptName;
    }
}
