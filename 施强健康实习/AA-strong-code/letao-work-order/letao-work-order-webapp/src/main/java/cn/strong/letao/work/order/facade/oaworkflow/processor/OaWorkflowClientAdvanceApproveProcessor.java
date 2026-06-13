package cn.strong.letao.work.order.facade.oaworkflow.processor;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.strong.letao.work.order.core.remote.HealthAssistantClient;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.facade.oaworkflow.model.OaWorkflowCompleteProcessContext;
import cn.strong.letao.work.order.facade.oaworkflow.model.OaWorkflowCreateProcessContext;
import cn.strong.letao.work.order.facade.oaworkflow.processor.formcomponent.OaFormComponent;
import cn.strong.letao.work.order.model.request.create.OaWorkflowCreateEventReq;
import cn.strong.letao.work.order.model.request.health.BindCallbackRequest;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 健康-客户进阶审批
 *
 * @author zsc
 * @since 2025/10/16 上午10:09
 */
@Slf4j
@Component
public class OaWorkflowClientAdvanceApproveProcessor implements OaWorkflowProcessor {

    private static final String CLIENT_ADVANCE_APPROVE = "clientAdvanceApprove";

    @Resource
    private UserSelectFacade userSelectFacade;
    @Resource
    private HealthAssistantClient healthAssistantClient;

    @Override
    public boolean match(String workflowCode) {
        return CLIENT_ADVANCE_APPROVE.equals(workflowCode);
    }

    @Override
    public void create(OaWorkflowCreateProcessContext context) {
        OaWorkflowCreateEventReq createEventReq = context.getCreateEventReq();
        Map<String, JSONObject> titleFormItemMap = context.getTitleFormItemMap();
        if (CollUtil.isEmpty(titleFormItemMap)) {
            log.error("表单配置为空: context={}", JSON.toJSONString(context));
            context.setSuccess(false).setErrorMessage("表单配置为空");
            return;
        }
        JSONArray submitForms = new JSONArray(titleFormItemMap.size());

        // 客户姓名     "widget": "input"
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("客户姓名"), createEventReq.getClientName());
        // 客户信息     "widget": "description" && "code": "CUSTOM_CONFIG"
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("客户信息"), "客户信息\n" + createEventReq.getClientInfo());
        // 绑定BD      "widget": "description" && "code": "CUSTOM_CONFIG"
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("绑定BD"), "绑定BD\n" + createEventReq.getBindBd());
        // 当前阶段     "widget": "input"
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("当前阶段"), createEventReq.getCurrentStage());
        // 变更阶段     "widget": "input"
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("变更阶段"), createEventReq.getChangeStage());
        // 阶段标准     "widget": "description" && "code": "CUSTOM_CONFIG"
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("阶段标准"), "阶段标准\n" + createEventReq.getStageStandard());
        // 证据材料     "widget": "description" && "code": "CUSTOM_CONFIG"
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("证据材料"), "证据材料【点击查看】", createEventReq.getEvidenceMaterialUrl());
        // 补充说明     "widget": "textarea"
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("补充说明"), createEventReq.getAdditionalRemarks());
        context.setSuccess(Boolean.TRUE);
        context.setSubmitForms(submitForms);
    }

    /**
     * 处理人员信息
     *
     * @param item  处理项
     * @param erpSn 人员 erpSn
     * @return {@code true}: 处理失败; {@code false}: 处理成功;
     */
    private boolean processPerson(OaWorkflowCreateProcessContext context,
                                  String item, String erpSn,
                                  Map<String, JSONObject> titleFormItemMap, JSONArray submitForms) {
        CommonUserInfo managerBefore = userSelectFacade.selectUserInfoByErpStaffSn(erpSn, Boolean.TRUE, Boolean.FALSE);
        if (null == managerBefore) {
            log.error("获取信息失败: {}, context={}, erpSn={}", item, JSON.toJSONString(context), erpSn);
            context.setSuccess(false).setErrorMessage("获取" + item + "(" + erpSn + ")信息失败");
            return true;
        }
        OaFormComponent.processForm(submitForms, titleFormItemMap.get(item), managerBefore.getUsername(), managerBefore.getUserId());
        return false;
    }

    @Override
    public boolean complete(OaWorkflowCompleteProcessContext context) {
        // 回调健康
        BindCallbackRequest param = new BindCallbackRequest()
                .setOaWorkflowId(context.getOaWorkflowId())
                .setSuccessFlag(Boolean.TRUE.equals(context.isApproval()) ?
                        BindCallbackRequest.SuccessFlagEnum.APPROVAL.getCode() :
                        BindCallbackRequest.SuccessFlagEnum.REJECT.getCode()
                );
        Map<String, Object> extraParams = context.getExtraParams();
        param.setBusinessId(MapUtil.getLong(extraParams, "bizId"));

        JSONObject callbackResult = healthAssistantClient.bindCallback(param);
        // 回调成功
        if (null != callbackResult && Boolean.TRUE.equals(callbackResult.getBoolean("success"))) {
            log.info("健康-绑定/换绑工单结束: 成功, context={}, callbackResult={}"
                    , JSON.toJSONString(context)
                    , callbackResult.toJSONString()
            );
            return true;
        }
        log.error("健康-绑定/换绑工单结束: 失败, context={}, callbackResult={}"
                , JSON.toJSONString(context)
                , null == callbackResult ? "" : callbackResult.toJSONString()
        );
        return false;
    }
}
