package cn.strong.letao.work.task.facade;

import cn.strong.letao.org.center.remote.api.OrgRemoteApi;
import cn.strong.letao.work.order.constants.task.AppLockKeys;
import cn.strong.org.model.dto.org.OrgDTO;
import cn.strong.springboot.redis.utils.CacheLettuceUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 组织 服务
 *
 * @author Mars
 * @date 2023/6/20 15:32
 */
@Component
@Slf4j
public class OrgFacade {

    @Resource
    private OrgRemoteApi orgRemoteApi;

    public String getOrgName(Long orgRootId) {
        if (Objects.isNull(orgRootId) || orgRootId <= 0) {
            return null;
        }
        String orgName = CacheLettuceUtils.get(AppLockKeys.APPLICATION_NAME + ":" + orgRootId);
        if (Objects.isNull(orgName)) {
            OrgDTO orgDTO = orgRemoteApi.getOrgById(orgRootId).getData();
            if (Objects.isNull(orgDTO)) {
                return null;
            }
            orgName = orgDTO.getOrgName();
            CacheLettuceUtils.set(AppLockKeys.APPLICATION_NAME + ":" + orgRootId, 7200, orgName);
        }
        return orgName;
    }

}
