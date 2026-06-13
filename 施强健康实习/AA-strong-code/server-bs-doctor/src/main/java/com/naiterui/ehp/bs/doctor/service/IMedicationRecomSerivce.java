package com.naiterui.ehp.bs.doctor.service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomDetailBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.GloableConfigVo;

public interface IMedicationRecomSerivce {

    /**
     * 获取指定范围之类的推荐记录
     * IMedicationRecomSerivce.getYesterdayRecom()
     *
     * @param recomStatus 推荐购药状态
     * @param start       开始日期
     * @param end         结束日期
     *
     * @return
     *
     * @Date 2016年3月23日
     * @chang by fanjd v2.8.0
     * @since 2.2.1
     */
    List<MedicationRecomBO> getSpecifydayRecom(Integer recomStatus, Date start, Date end);


    Map<Long, List<MedicationRecomDetailBO>> getRecomDetails(Set<Long> recomIdSet);

    /**
     * 获取自定义及旧版本用法用量
     * @param doctorId
     * @param type
     * @return
     */
    GloableConfigVo getUsage(Long doctorId, Integer type);

    /**
     *  2.21版本 新增自定义用法用量相关
     * @param doctorId
     * @param type
     * @param medicineDosage
     * @param name
     * @return
     */
    GloableConfigVo addUsage(Long doctorId, Integer type, String medicineDosage, String name) throws BusinessException;

    /**
     * 获取常量配置
     * @return
     */
    GloableConfigVo getUsageInfo();
}