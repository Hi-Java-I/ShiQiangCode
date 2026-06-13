package com.drstrong.health.user.service.letao;



import java.util.List;
import java.util.Map;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/03/18
 */
public interface ILeTaoService {

    /**
     * 通过erpId获取乐桃用户id
     * @param erpIdList
     * @return
     */
    Map<String, Long> mapUserIdsByStaffList(List<String> erpIdList);
}
