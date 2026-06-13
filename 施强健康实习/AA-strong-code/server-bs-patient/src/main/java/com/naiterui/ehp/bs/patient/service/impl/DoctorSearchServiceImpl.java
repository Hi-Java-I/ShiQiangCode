package com.naiterui.ehp.bs.patient.service.impl;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.domain.DoctorCharge;
import com.naiterui.ehp.bp.domain.DrChargeConfig;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.dao.IDoctorChargeDao;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.service.IDoctorSearchService;
import com.naiterui.ehp.bs.patient.utils.SearchUtil;
import com.naiterui.ehp.bs.patient.vo.search.ExpertVO;

@Service
public class DoctorSearchServiceImpl implements IDoctorSearchService {

    @Autowired
    private IDoctorDao doctorDao;

    @Autowired
    private IDoctorChargeDao doctorChargeDao;

    @Override
    public PageVO<ExpertVO> getReserveDoctorExpertPage(Long patientId, String keyword, Integer departmentId, Integer cityId, Integer servingType,
            PageParamVO pageVo) throws BusinessException {
        Page<ExpertVO> page = SearchUtil.getReserveDoctorExpertPage(keyword, departmentId, cityId, servingType, pageVo);
        List<ExpertVO> expertList = page.getResult();
        // 获得诊金
        if (expertList.size() > 0 && !expertList.isEmpty()) {
            page = this.getChagrgAndConsultative(page, patientId);
        }
        return CustomizedPageConvertor.pageConvert(page);
    }

    /**
     * 获取诊金和有无在线咨询权限
     * DoctorSearchServiceImpl.getChagrg()
     * @Author fanjiandong
     * @Date 2016年8月3日
     * @since 1.0.0
     * @return
     */
    private Page<ExpertVO> getChagrgAndConsultative(Page<ExpertVO> page, Long patientId) {
        List<ExpertVO> expertList = page.getResult();
        Set<Long> drids = new HashSet<>();
        // 构造医生id集合
        for (ExpertVO vo : expertList) {
            if (vo.getCanReserve() == ExpertVO.RESERVE_TRUE) {
                drids.add(vo.getDoctorId());
            }

        }
        // 判断患者和医生 有无咨询权限
        if (null != patientId) {
            Map<Long, Object> drMap = this.getMyDoctorList(patientId, 0);
            if (null != drMap) {
                for (ExpertVO vo : expertList) {
                    if (null != drMap.get(vo.getDoctorId())) {
                        vo.setCanConsultative(0);
                    }

                }
            }
        }

        // 判断有无需要查诊金的
        if (!drids.isEmpty()) {
            List<DoctorCharge> chagrgList = this.doctorChargeDao.getChargeList(drids, DrChargeConfig.TYPE_VIDEO);
            if (chagrgList != null && !chagrgList.isEmpty()) {
                Map<Long, Object> map = new HashMap<>();
                // 将诊金转换为map
                for (DoctorCharge charge : chagrgList) {
                    map.put(charge.getDoctorId(), charge);
                }

                for (ExpertVO vo : expertList) {
                    if (vo.getCanReserve() == ExpertVO.RESERVE_TRUE && map.get(vo.getDoctorId()) != null) {
                        DoctorCharge doctorChagre = (DoctorCharge) map.get(vo.getDoctorId());
                        Integer charge = doctorChagre.getCharge();// 诊金 单位分
                        StringBuilder payMessage = new StringBuilder();
                        payMessage.append(BigDecimal.valueOf(Long.parseLong(charge + "")).divide(new BigDecimal(100))).append("").append("元/次/");
                        Long chargePeriod = doctorChagre.getChargePeriod();// 收费周期 毫秒值
                        payMessage.append((BigDecimal.valueOf(Long.parseLong(chargePeriod + "")).divide(new BigDecimal(1000)))
                                .divide(new BigDecimal(60))).append("分钟");
                        vo.setPayMessage(payMessage.toString());
                    }
                }

            }
            page.setResult(expertList);
        }

        return page;
    }

    /**
     * 根据患者id查询我关注的医生
     * @Author fanjiandong
     * @Date 2016年8月8日
     * @since 1.0.0
     * @param patientId
     * @param accountStatus
     * @return
     */
    private Map<Long, Object> getMyDoctorList(Long patientId, Integer accountStatus) {
        // 根据条件查询医生集合 page-1 num -10000 目的是查出所有
        Map<String, Object> resultMap = this.doctorDao.getMyPrivateDoctor(patientId, 1, 100000, accountStatus);
        // 获取医生列表
        List<Object[]> list = (List<Object[]>) resultMap.get("list");
        Map<Long, Object> map = new HashMap<>();
        for (Object[] obj : list) {
            map.put(Long.parseLong(obj[0].toString()), obj);

        }
        return map;
    }
}
