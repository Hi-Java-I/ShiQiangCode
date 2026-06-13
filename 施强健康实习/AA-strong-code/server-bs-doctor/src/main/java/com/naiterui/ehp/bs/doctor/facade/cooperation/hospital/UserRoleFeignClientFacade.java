package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.permission.center.model.vo.RoleVO;
import cn.strong.letao.permission.center.remote.api.user.UserRoleFeignApi;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.UserRoleVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/18
 * Time: 19:49
 * @author Administrator
 */
@Component
@Slf4j
public class UserRoleFeignClientFacade {

    @Resource
    private UserRoleFeignApi userRoleFeignApi;

    @Value("${strong.feign.letao-permission-center.url}")
    public String url;

    /**
     * 根据机构ID和用户ID获取对应的角色信息
     * @param orgId 机构id
     * @param ucUserId 角色id
     * @return List<RoleVO>
     */
    public List<UserRoleVO> getUserRoleList(Long orgId, Long ucUserId){
        try {
            Result<List<RoleVO>> result = userRoleFeignApi.getUserRoleList(orgId, ucUserId);
            log.info("根据机构id:{},ucUserId:{}获取对应的角色id远程接口,返回信息:{}", orgId, ucUserId, JsonUtils.toJSONString(result));
            if(result.getSuccess() &&  CollectionUtils.isNotEmpty(result.getData())){
               return BeanUtil.copyToList(result.getData(), UserRoleVO.class);
            }
            return Collections.emptyList();
        }catch (Exception ex){
            log.info("根据机构id:{},ucUserId:{}获取对应的角色id远程接口,返回异常信息:{}", orgId, ucUserId, ex.getMessage());
            return Collections.emptyList();
        }
    }
}
