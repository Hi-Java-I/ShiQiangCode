package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.strong.common.base.Result;
import cn.strong.common.utils.CollectionUtils;
import com.drstrong.health.common.utils.JsonUtils;
import com.naiterui.ehp.bs.doctor.fegin.DpaCmsUserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class DpaCmsUserFeignPlus {

    @Resource
    private DpaCmsUserFeignClient dpaCmsUserFeignClient;

    /**
     * 根据erpId获取对应的管辖的部门id
     *
     * @param erpId erp 档案号
     * @return List<Long>
     */
    public List<Long> getConfigDeptIdList(String erpId) {
        try {
            log.info("查询某一个人的数据管辖范围，请求参数:{}", erpId);
            Result<List<Long>> result = dpaCmsUserFeignClient.getAuthorityDeptIdListByErpId(erpId);
            log.info("查询某一个人的数据管辖范围，请求参数:{},返回结果:{}", erpId,JsonUtils.toJSONString(result));
            if (Objects.nonNull(result) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
            return Collections.EMPTY_LIST;
        } catch (Exception ex) {
            log.error("查询某一个人的数据管辖范围出现异常，异常信息:{}", ex.getMessage());
            return Collections.EMPTY_LIST;
        }
    }
}
