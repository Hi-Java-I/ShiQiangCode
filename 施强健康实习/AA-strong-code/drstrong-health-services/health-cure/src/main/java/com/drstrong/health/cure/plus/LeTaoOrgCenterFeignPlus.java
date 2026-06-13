package com.drstrong.health.cure.plus;

import cn.strong.common.base.Result;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.cure.feign.ILeTaoOrgCenterFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author chengliangliang
 */
@Slf4j
@Component
public class LeTaoOrgCenterFeignPlus {

    @Resource
    private ILeTaoOrgCenterFeignClient leTaoOrgCenterFeignClient;

    /**
     * 根据员工档案号集合获取对应的集合
     * @param staffSnList 员工档案号集合
     * @return Map<String, Long>
     */
    public Map<String, Long> getCenterUserIdMap(List<String> staffSnList) {
         try
         {
             log.info("获取中台对应的用户 id，请求参数:{}", StringUtils.join(staffSnList,","));
             Result<Map<String, Long>> staffMapResult = leTaoOrgCenterFeignClient.mapByStaffSnList(staffSnList);

             log.info("获取中台对应的用户id，调用远程接口，返回参数:{}", JsonUtils.toJSONString(staffMapResult));
             if (staffMapResult.getSuccess()) {
                 return staffMapResult.getData();
             }
         } catch (Exception ex){
             //显示消息堆栈信息
             log.error("获取中台对应的用户id，出现异常，异常信息:{}", ex.getMessage());
             throw new BusinessException("获取中台对应的用户id，出现异常");
         }
         return null;
    }
}
