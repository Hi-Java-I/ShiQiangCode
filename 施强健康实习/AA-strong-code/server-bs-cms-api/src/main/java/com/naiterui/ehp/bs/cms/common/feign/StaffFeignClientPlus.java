package com.naiterui.ehp.bs.cms.common.feign;

import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffVo;
import cn.strong.common.base.Page;
import com.drstrong.health.common.exception.BusinessException;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ErpStaffVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2023/3/9
 */
@Component
@Slf4j
public class StaffFeignClientPlus {

    @Value("${basesales.callErpMaxSize}")
    private Integer callErpMaxSize;

    @Autowired
    private IStaffFeignClient staffFeignClient;

    private static final Integer DEFAULT_PAGE_SIZE = 50;
    private static final Integer DEFAULT_PAGE_COUNT = 1;

    /**
     * 根据erpId批量获取员工基本信息
     *
     * @param erpIdList
     * @return
     */
    public List<StaffVo> getStaffByErpIdList(List<String> erpIdList) {
        List<StaffVo> list = new ArrayList<>();
        try {
            if (erpIdList.size() > callErpMaxSize) {
                List<List<String>> splitList = Lists.partition(erpIdList, callErpMaxSize);
                splitList.forEach(l -> {
                    Result<List<StaffVo>> result = staffFeignClient.baseInfoList(l);
                    if (null != result && Boolean.TRUE.equals(result.getSuccess()) && CollUtil.isNotEmpty(result.getData())) {
                        list.addAll(result.getData());
                    } else {
                        log.error("根据erpIdList批量获取员工基本信息，erpIdList：{}，result：{}", l, result);
                    }
                });
            } else {
                Result<List<StaffVo>> result = staffFeignClient.baseInfoList(erpIdList);
                if (null != result && Boolean.TRUE.equals(result.getSuccess()) && CollUtil.isNotEmpty(result.getData())) {
                    list.addAll(result.getData());
                } else {
                    log.error("根据erpIdList批量获取员工基本信息，erpIdList：{}，result：{}", erpIdList, result);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
        return list;
    }

    /**
     * 根据erpId，员工名查询员工信息
     *
     * @param erpId
     * @param staffName
     * @return
     */
    public List<String> baseSalesQueryStaffInfoByErpIdOrName(String erpId, String staffName) {
        List<String> list = new ArrayList<>();
        Result<Page<ErpStaffVo>> result = staffFeignClient.staffInfoQuery(DEFAULT_PAGE_SIZE, DEFAULT_PAGE_COUNT, erpId, staffName, null);
        if (Boolean.TRUE.equals(result.getSuccess()) && result.getData() != null && CollUtil.isNotEmpty(result.getData().getDataList())) {
            list = result.getData().getDataList().stream().map(ErpStaffVo::getStaffSn).collect(Collectors.toList());
        }
        return list;
    }

}
