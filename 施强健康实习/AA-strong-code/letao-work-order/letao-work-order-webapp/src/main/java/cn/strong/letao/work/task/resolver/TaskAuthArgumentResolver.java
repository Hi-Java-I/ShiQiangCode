package cn.strong.letao.work.task.resolver;

import cn.strong.common.devkit.transfer.service.DevKitTransferOrgSchoolService;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.letao.work.order.core.task.annotation.TaskAuth;
import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * header中的应用参数注入TaskAuthInfo中
 *
 * @author Mars
 * @date 2023/3/31 11:39
 */
@Slf4j
public class TaskAuthArgumentResolver implements HandlerMethodArgumentResolver {

    @Resource
    private DevKitTransferOrgSchoolService devKitTransferOrgSchoolService;

    /**
     * 入参筛选
     *
     * @param methodParameter 参数集合
     * @return 格式化后的参数
     */
    @Override
    public boolean supportsParameter(MethodParameter methodParameter) {
        return methodParameter.hasParameterAnnotation(TaskAuth.class) && methodParameter.getParameterType().equals(HeaderMessage.class);
    }

    /**
     * @param methodParameter       入参集合
     * @param modelAndViewContainer model 和 view
     * @param nativeWebRequest      web相关
     * @param webDataBinderFactory  入参解析
     * @return 包装对象
     */
    @Override
    public Object resolveArgument(MethodParameter methodParameter,
                                  ModelAndViewContainer modelAndViewContainer,
                                  NativeWebRequest nativeWebRequest,
                                  WebDataBinderFactory webDataBinderFactory) {
        HttpServletRequest request = nativeWebRequest.getNativeRequest(HttpServletRequest.class);
        if (Objects.isNull(request)) {
            return null;
        }
        String operatorId = request.getHeader("operator-id");
        String orgRootId = request.getHeader("org-root-id");
        if (StringUtils.isBlank(orgRootId)) {
            String schoolId = request.getHeader("school-id");
            if (StringUtils.isBlank(schoolId)) {
                throw new ParamValiateException("请求头未设置机构ID");
            }

            Long infraId = devKitTransferOrgSchoolService.getInfraIdByLekeId(Long.valueOf(schoolId));
            if (Objects.nonNull(infraId)) {
                log.info("通过schoolId获取到中台机构id, schoolId={}, infraId={}", schoolId, infraId);
                orgRootId = infraId + "";
            } else {
                log.error("通过schoolId获取不到中台机构id, schoolId={}", schoolId);
            }
        }
        String systemId = request.getHeader("system-id");
        if (StringUtils.isAnyBlank(operatorId, orgRootId, systemId)) {
            throw new ParamValiateException("缺少必要的请求头参数");
        }

        HeaderMessage headerMessage = new HeaderMessage();
        TaskAuthInfo taskAuthInfo = TaskAuthInfo.builder()
                .operatorId(Long.valueOf(operatorId))
                .orgRootId(Long.valueOf(orgRootId))
                .systemId(Long.valueOf(systemId))
                .build();
        headerMessage.setTaskAuthInfo(taskAuthInfo);
        TaskConfig taskConfig = new TaskConfig();
        String checkConfigType = request.getHeader("check-config-type");
        String targetState = request.getHeader("target-state");

        if (StringUtils.isNotBlank(checkConfigType)) {
            taskConfig.setTaskCheckConfigType(Integer.valueOf(checkConfigType));
        }
        if (StringUtils.isNotBlank(targetState)) {
            taskConfig.setTaskTargetState(Integer.valueOf(targetState));
        }
        headerMessage.setTaskConfig(taskConfig);
        return headerMessage;
    }
}
