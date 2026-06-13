package cn.strong.letao.work.order.facade.oaworkflow;

import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.Result;
import cn.strong.common.enums.DeviceType;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.facade.oaworkflow.api.OaFormApi;
import cn.strong.letao.work.order.facade.oaworkflow.api.OaUserApi;
import cn.strong.letao.work.order.facade.oaworkflow.api.model.form.CreateFormParam;
import cn.strong.letao.work.order.facade.oaworkflow.api.model.form.FormSettingDTO;
import cn.strong.letao.work.order.facade.oaworkflow.api.model.form.GetSettingByFormCodeParam;
import cn.strong.letao.work.order.facade.oaworkflow.api.model.user.OaUserInfoDTO;
import cn.strong.letao.work.order.facade.oaworkflow.common.util.OaWorkflowUtil;
import cn.strong.letao.work.order.facade.oaworkflow.model.OaWorkflowCompleteProcessContext;
import cn.strong.letao.work.order.facade.oaworkflow.model.OaWorkflowCreateProcessContext;
import cn.strong.letao.work.order.facade.oaworkflow.processor.OaWorkflowProcessor;
import cn.strong.user.account.common.model.CommonUserInfo;
import cn.strong.user.account.common.model.request.DirectLoginRequest;
import cn.strong.user.account.common.model.response.LoginResponse;
import cn.strong.user.remote.dubbo.api.LoginRemoteService;
import com.alibaba.fastjson.JSON;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/13 上午9:56
 */
@Slf4j
@Component
public class OaWorkflowFacade {

    @Resource
    private List<OaWorkflowProcessor> oaWorkflowProcessors;
    @Resource
    private UserSelectFacade userSelectFacade;
    @DubboReference(version = "1.0.0", group = "strong-account")
    private LoginRemoteService loginRemoteService;

    /**
     * 创建
     *
     * @param context 上下文
     */
    public void create(OaWorkflowCreateProcessContext context) {
        OaUserInfoDTO loginInfo = mockLogin(context.getOperateId(), context.getOperateErpSn());
        if (null == loginInfo) {
            context.setSuccess(false).setErrorMessage("获取用户信息失败");
            return;
        }
        context.setOperateId(loginInfo.getUserId());

        OaUserInfoDTO oaUserInfo = getOaUserInfo(loginInfo);
        if (null == oaUserInfo) {
            context.setSuccess(false).setErrorMessage("获取OA用户信息失败");
            return;

        }
        oaUserInfo.setTicket(loginInfo.getTicket());

        FormSettingDTO formSetting = getFormSetting(context, oaUserInfo);
        if (null == formSetting) {
            context.setSuccess(false).setErrorMessage("获取流程表单信息失败");
            return;
        }
        if (CollUtil.isEmpty(formSetting.getDptList())) {
            context.setSuccess(false).setErrorMessage("机构信息为空");
            return;
        }
        context.setDptId(formSetting.getDptList().get(0).getDptId())
                .setTitleFormItemMap(formSetting.getFormTemplateValue())
                .setTemplateId(formSetting.getTemplateId());

        // 处理
        String workflowCode = context.getWorkflowCode();
        context.setSuccess(false).setErrorMessage("无对应流程处理器");
        if (CollUtil.isEmpty(oaWorkflowProcessors)) {
            return;
        }
        for (OaWorkflowProcessor oaWorkflowProcessor : oaWorkflowProcessors) {
            if (oaWorkflowProcessor.match(workflowCode)) {
                oaWorkflowProcessor.create(context);
                break;
            }
        }
        if (!context.isSuccess()) {
            return;
        }
        Long workflowId = submitWorkflow(context, oaUserInfo);
        if (null == workflowId) {
            context.setSuccess(false).setErrorMessage("创建流程表单失败");
            return;
        }
        context.setSuccess(true).setResponse(buildCreateResponse(oaUserInfo, workflowId));
    }

    /**
     * 完成
     *
     * @param context 上下文
     */
    public boolean complete(OaWorkflowCompleteProcessContext context) {
        String workflowCode = context.getWorkflowCode();
        for (OaWorkflowProcessor oaWorkflowProcessor : oaWorkflowProcessors) {
            if (oaWorkflowProcessor.match(workflowCode)) {
                return oaWorkflowProcessor.complete(context);
            }
        }
        return true;
    }

    /**
     * 转换结果
     *
     * @param workflowId 流程 id
     */
    private Map<String, Object> buildCreateResponse(OaUserInfoDTO oaUserInfo, Long workflowId) {
        Map<String, Object> result = new HashMap<>();
        result.put("oaOrgId", oaUserInfo.getOrgId());
        result.put("workflowId", workflowId);
        return result;
    }

    /**
     * 模拟登录
     *
     * @param userId 用户 id
     * @param erpSn  erp 工号
     */
    private OaUserInfoDTO mockLogin(Long userId, String erpSn) {
        if (null == userId && StringUtils.isBlank(erpSn)) {
            log.error("获取 ticket 失败: userId, erpSn 为空");
            return null;
        }
        if (null == userId) {
            CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(erpSn);
            if (null == userInfo) {
                log.error("获取 ticket 失败: 根据 erpSn({}) 获取用户信息为空", erpSn);
                return null;
            }
            userId = userInfo.getUserId();
        }
        DirectLoginRequest request = new DirectLoginRequest();
        request.setUserId(userId);
        request.setDeviceType(DeviceType.UNKNOWN);
        Result<LoginResponse> loginResponseResult = loginRemoteService.directLogin(request);
        if (!Boolean.TRUE.equals(loginResponseResult.getSuccess())) {
            log.error("获取 ticket 失败: 模拟用户登录失败, param={}, result={}", JSON.toJSONString(request), JSON.toJSONString(loginResponseResult));
            return null;
        }
        LoginResponse data = loginResponseResult.getData();
        if (null == data) {
            log.error("获取 ticket 失败: 模拟用户登录返回为空, param={}, result={}", JSON.toJSONString(request), JSON.toJSONString(loginResponseResult));
            return null;
        }
        return new OaUserInfoDTO()
                .setUserId(userId)
                .setTicket(data.getTicket());
    }

    /**
     * 获取OA用户信息
     */
    private OaUserInfoDTO getOaUserInfo(OaUserInfoDTO loginInfo) {
        OaUserApi target = OaWorkflowUtil.buildFeignApi(OaUserApi.class, loginInfo.getTicket());
        Result<OaUserInfoDTO> userInfoDTOResult = target.getUserInfo();
        if (null == userInfoDTOResult || !Boolean.TRUE.equals(userInfoDTOResult.getSuccess())) {
            log.error("获取OA用户信息失败: param={}, result={}", JSON.toJSONString(loginInfo), JSON.toJSONString(userInfoDTOResult));
            return null;
        }
        return userInfoDTOResult.getData();
    }

    /**
     * 获取表单配置
     */
    private FormSettingDTO getFormSetting(OaWorkflowCreateProcessContext context, OaUserInfoDTO oaUserInfo) {
        GetSettingByFormCodeParam param = new GetSettingByFormCodeParam()
                .setFormCode(context.getWorkflowCode());
        param.setOrgId(oaUserInfo.getOrgId());
        OaFormApi target = OaWorkflowUtil.buildFeignApi(OaFormApi.class, oaUserInfo.getTicket());
        Result<FormSettingDTO> formSettingDTOResult = target.getSettingByFormCode(param);
        if (null == formSettingDTOResult || !Boolean.TRUE.equals(formSettingDTOResult.getSuccess())) {
            log.error("获取表单配置失败: workflowCode={}, oaUserInfo={}", context.getWorkflowCode(), JSON.toJSONString(oaUserInfo));
            return null;
        }
        return formSettingDTOResult.getData();
    }

    /**
     * 提交流程表单
     */
    private Long submitWorkflow(OaWorkflowCreateProcessContext context, OaUserInfoDTO oaUserInfo) {
        OaFormApi target = OaWorkflowUtil.buildFeignApi(OaFormApi.class, oaUserInfo.getTicket());
        CreateFormParam param = new CreateFormParam()
                .setLekeUserId(oaUserInfo.getUserId())
                .setTemplateId(context.getTemplateId())
                .setSuiteData("{}")
                .setFormContent(null == context.getSubmitForms() ? null : JSON.toJSONString(context.getSubmitForms()))
                .setDptId(context.getDptId());
        param.setOrgId(oaUserInfo.getOrgId());
        Result<Long> createFormResult = target.create(param);
        if (null == createFormResult || !Boolean.TRUE.equals(createFormResult.getSuccess())) {
            log.error("创建流程失败: context={}, oaUserInfo={}", JSON.toJSONString(context), JSON.toJSONString(oaUserInfo));
            return null;
        }
        return createFormResult.getData();
    }

    /**
     * 授权认证拦截器
     */
    @Accessors(chain = true)
    @Data
    private static class AuthInterceptor implements RequestInterceptor {

        private String ticket;

        @Override
        public void apply(RequestTemplate template) {
            if (StringUtils.isBlank(ticket)) {
                throw new ParamValiateException("认证信息为空");
            }

            // 设置 cookie
            template.header(HttpHeaders.COOKIE, "ticket=" + ticket);
        }
    }

}
