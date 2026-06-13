package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.entity.Order;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;
import com.naiterui.ehp.bs.cms.modules.report.vo.DailyDayDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.DailyMonthDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.SkuDayDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.SkuMonthDataVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface OrderMapper extends BaseMapper<Order> {

    @Transactional(readOnly = true)
    Page<OrderVO> getPage(@Param("page") IPage<OrderVO> page, @Param("ew") Wrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<OrderVO2> getPage2(@Param("page") IPage<OrderVO> page, @Param("ew") Wrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    List<OrderVO2> getOrderList(@Param("start") long start, @Param("size") long size, @Param("ew") Wrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    Long getOrderCount(@Param("ew") Wrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    List<OrderVO2> getMedicineOrderList(@Param("start") long start, @Param("size") long size, @Param("ew") Wrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    Long getMedicineOrderCount(@Param("ew") Wrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<OrderVO> getCommodityPage(@Param("page") IPage<OrderVO> page, @Param("ew") Wrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<OrderVO2> getCommodityPage2(@Param("page") IPage<OrderVO> page, @Param("ew") Wrapper<OrderVO> entityWrapper);

    /**
     * Excel导出数据，不分页
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<OrderExcelVO> getExcelOrderData(@Param("ew") Wrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    List<CommodityExcelVO> getExcelCommodityData(@Param("ew") Wrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    List<StatisticalVO> getStatistical(@Param("ew") QueryWrapper<OrderVO> entityWrapper);

    @Transactional(readOnly = true)
    List<OrderVO> getByPatientId(@Param("pateintId") Long pateintId);

    @Transactional(readOnly = true)
    OrderVO getById(@Param("orderId") Long orderId);

    @Transactional(readOnly = true)
    List<DailyDayDataVO> getDailyDayDataVO(@Param("day") String day);

    @Transactional(readOnly = true)
    List<DailyMonthDataVO> getDailyMonthDataVO(@Param("month") String month);

    @Transactional(readOnly = true)
    List<SkuDayDataVO> getSkuDayDataVO(@Param("day") String day);

    @Transactional(readOnly = true)
    List<SkuMonthDataVO> getSkuMonthDataVO(@Param("month") String month);

    @Transactional(readOnly = true)
    List<Long> getOrderByRecom(@Param("recomId") Long recomId);

    @Transactional(readOnly = true)
    List<PrescriptionVO> getRecomIdAndSerial(@Param("orderId") Long orderId);
}
