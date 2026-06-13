package com.drstrong.health.gateway.filter;

import cn.dev33.satoken.router.SaRouter;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.gateway.properties.GatewaySecurityProperties;
import com.drstrong.health.satoken.at.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * <p> Description : GlobalCertificationFilter </p>
 */
@Slf4j
@Component
public class GlobalPermissionFilter implements GlobalFilter, Ordered {
    @Resource
    private GatewaySecurityProperties gatewaySecurityProperties;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        if (Boolean.TRUE.equals(gatewaySecurityProperties.getUrlPermissionsEnable())) {
            Map<String, List<String>> urlPermissions = gatewaySecurityProperties.getUrlPermissions();
            Integer role = Optional.ofNullable(exchange)
                    .map(ServerWebExchange::getRequest).map(HttpMessage::getHeaders)
                    .map(x -> x.get(GlobalConstant.ROLE_HEADER))
                    .map(y -> y.get(0))
                    .map(Integer::parseInt)
                    .orElse(0);
            try {
                urlPermissions.keySet().forEach(perm -> {
                    if (AccountTypeEnum.isAssistant(role)) {
                        SaRouter.match(urlPermissions.get(perm), () -> StpAssistantUtil.checkPermission(perm));
                    } else if (AccountTypeEnum.isDoctor(role)) {
                        SaRouter.match(urlPermissions.get(perm), () -> StpDoctorUtil.checkPermission(perm));
                    } else if (AccountTypeEnum.isPatient(role)) {
                        SaRouter.match(urlPermissions.get(perm), () -> StpPatientUtil.checkPermission(perm));
                    } else if (AccountTypeEnum.isDoctorHelper(role)) {
                        SaRouter.match(urlPermissions.get(perm), () -> StpDoctorHelperUtil.checkPermission(perm));
                    } else if (AccountTypeEnum.isTreasurer(role)) {
                        SaRouter.match(urlPermissions.get(perm), () -> StpTreasurerUtil.checkPermission(perm));
                    }
                });
            } catch (Exception e) {
                throw new BusinessException(ResultStatus.UNAUTHORIZED);
            }
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return FilterOrder.GLOBAL_PERMISSION_FILTER_ORDER;
    }
}
