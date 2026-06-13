package cn.strong.letao.work.order.model.request.create;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * oa 流程触发事件
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/12 上午10:33
 */
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class OaWorkflowCreateEventReq extends CreateWorkOrderRequest<WorkOrderContent> {

    private static final long serialVersionUID = 1L;

    /**
     * 流程 code(OA中的表单 code)
     */
    private String workflowCode;
    /**
     * 发起人-erp 工号
     */
    private String operateErpSn;
    /**
     * 施强健康业务 id
     */
    private Long bizId;
    /**
     * 业务类型(0: 换绑; 1: 解绑)
     *
     * @see BizTypeEnum
     */
    private String bizType;

    /**
     * 负责人-变更前-erp 工号
     */
    private String managerBeforeErpSn;

    /**
     * 负责人-变更后-erp 工号
     */
    private String managerAfterErpSn;
    /**
     * 资源信息
     */
    private List<String> resources;


    /**
     * 客户进阶审批表单
     */
    // 客户姓名
    private String clientName;
    // 客户信息
    private String clientInfo;
    // 绑定BD
    private String bindBd;
    // 当前阶段
    private String currentStage;
    // 变更阶段
    private String changeStage;
    // 阶段标准
    private String stageStandard;
    // 证据材料
//    private String evidenceMaterial;
    // 证据材料链接
    private String evidenceMaterialUrl;
    // 补充说明
    private String additionalRemarks;


    @Getter
    @AllArgsConstructor
    public enum BizTypeEnum {

        /**
         * 换绑
         */
        BIND("0"),
        /**
         * 解绑
         */
        UNBIND("1"),
        ;
        private final String code;
    }
}
