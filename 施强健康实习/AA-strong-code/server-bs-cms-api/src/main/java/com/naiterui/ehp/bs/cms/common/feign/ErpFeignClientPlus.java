package com.naiterui.ehp.bs.cms.common.feign;

import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.Result;
import com.drstrong.health.common.exception.BusinessException;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.modules.baseSales.feign.IErpFeignClient;
import com.naiterui.ehp.bs.cms.modules.baseSales.utils.BaseSalesCalculationUtil;
import com.naiterui.ehp.bs.cms.modules.baseSales.vo.DeptVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author liping
 * @since 2023/3/9
 */
@Component
@Slf4j
public class ErpFeignClientPlus {

    @Value("${basesales.callErpMaxSize}")
    private Integer callErpMaxSize;

    @Autowired
    private IErpFeignClient erpFeignClient;

    /**
     * 根据deptIdList批量获取部门信息
     *
     * @param deptIdList
     * @return
     */
    public List<DeptVO> getDeptInfoByDeptId(List<Long> deptIdList) {
        List<DeptVO> list = new ArrayList<>();
        try {
            if (deptIdList.size() > callErpMaxSize) {
                List<List<Long>> splitList = Lists.partition(deptIdList, callErpMaxSize);
                splitList.forEach(l -> {
                    Result<List<DeptVO>> result = erpFeignClient.getDptInfoById(BaseSalesCalculationUtil.longListChangeToStr(l));
                    if (null != result && Boolean.TRUE.equals(result.getSuccess()) && CollUtil.isNotEmpty(result.getData())) {
                        list.addAll(result.getData());
                    } else {
                        log.error("根据deptIdList批量获取部门信息，deptIdList：{}，result：{}", l, result);
                    }
                });
            } else {
                Result<List<DeptVO>> result = erpFeignClient.getDptInfoById(BaseSalesCalculationUtil.longListChangeToStr(deptIdList));
                if (null != result && Boolean.TRUE.equals(result.getSuccess()) && CollUtil.isNotEmpty(result.getData())) {
                    list.addAll(result.getData());
                } else {
                    log.error("根据deptIdList批量获取部门信息，deptIdList：{}，result：{}", deptIdList, result);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
        return list;
    }

    /**
     * 根据deptCodeList批量获取部门信息
     *
     * @param deptCodeList
     * @return
     */
    public List<DeptVO> getDeptInfoByDeptCode(List<String> deptCodeList) {
        List<DeptVO> list = new ArrayList<>();
        try {
            if (deptCodeList.size() > callErpMaxSize) {
                List<List<String>> splitList = Lists.partition(deptCodeList, callErpMaxSize);
                splitList.forEach(l -> {
                    Result<List<DeptVO>> result = erpFeignClient.getDptInfoByDeptCode(BaseSalesCalculationUtil.strListChangeToStr(l));
                    if (null != result && Boolean.TRUE.equals(result.getSuccess()) && CollUtil.isNotEmpty(result.getData())) {
                        list.addAll(result.getData());
                    } else {
                        log.error("根据deptCodeList批量获取部门信息，deptCodeList：{}，result：{}", l, result);
                    }
                });
            } else {
                Result<List<DeptVO>> result = erpFeignClient.getDptInfoByDeptCode(BaseSalesCalculationUtil.strListChangeToStr(deptCodeList));
                if (null != result && Boolean.TRUE.equals(result.getSuccess()) && CollUtil.isNotEmpty(result.getData())) {
                    list.addAll(result.getData());
                } else {
                    log.error("根据deptCodeList批量获取部门信息，deptCodeList：{}，result：{}", deptCodeList, result);
                }
            }
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
        return list;
    }

    /**
     * 根据deptName获取部门基本信息
     *
     * @param deptName
     * @return
     */
    public List<DeptVO> getDeptInfoByDeptName(String deptName) {
        List<DeptVO> list = new ArrayList<>();
        Result<List<DeptVO>> result = erpFeignClient.getDptInfoListByDeptName(deptName);
        if (result != null && Boolean.TRUE.equals(result.getSuccess()) && CollUtil.isNotEmpty(result.getData())) {
            list = result.getData();
        } else {
            log.error("根据deptName获取部门基本信息，deptName：{}，result：{}", deptName, result);
        }
        return list;
    }

}
