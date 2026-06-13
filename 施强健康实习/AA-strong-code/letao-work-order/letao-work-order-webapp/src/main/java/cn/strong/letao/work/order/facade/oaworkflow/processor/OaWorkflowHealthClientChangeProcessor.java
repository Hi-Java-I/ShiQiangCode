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
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 健康-销售端-客户(医生)资源换绑
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/13 上午10:09
 */
@Slf4j
@Component
public class OaWorkflowHealthClientChangeProcessor implements OaWorkflowProcessor {

    @Resource
    private UserSelectFacade userSelectFacade;
    @Resource
    private HealthAssistantClient healthAssistantClient;

    @Override
    public boolean match(String workflowCode) {
        return "healthClientChange".equals(workflowCode);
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
        boolean bind = OaWorkflowCreateEventReq.BizTypeEnum.BIND.getCode().equals(createEventReq.getBizType());
        // 调整类型
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("调整类型"), bind ? "换绑" : "解绑");
        // 原负责人
        // 空白绑定
        if (StringUtils.isBlank(createEventReq.getManagerBeforeErpSn())) {
            OaFormComponent.processForm(submitForms, titleFormItemMap.get("原负责人"), null, null);
        }
        // 换绑
        else {
            if (processPerson(context, "原负责人", createEventReq.getManagerBeforeErpSn(), titleFormItemMap, submitForms)) {
                return;
            }
        }

        // 目标负责人
        if (bind) {
            if (processPerson(context, "目标负责人", createEventReq.getManagerAfterErpSn(), titleFormItemMap, submitForms)) {
                return;
            }
        }
        // 资源信息
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("资源信息"),
                Joiner.on("\n").join(createEventReq.getResources())
        );

        // 附加参数
        Map<String, Object> extraParams = new HashMap<>();
        extraParams.put("bizId", createEventReq.getBizId());
        OaFormComponent.processForm(submitForms, titleFormItemMap.get("extraParams"), JSON.toJSONString(extraParams));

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
