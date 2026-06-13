package com.naiterui.ehp.bs.cms.modules.bigData.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.SalesStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author lsx
 * @projectName bs-cms
 * @desc TODO
 * @createTime 2022/06/09 13:42
 * @since TODO
 */
@Mapper
@DS("analyse")
public interface ISalesStatisticsMapper extends BaseMapper<SalesStatistics> {

    @Select("SELECT sku_id,sku_name,sku_number,pharmacy_id,pharmacy_name,SUM( sale_cnt ) as sale_cnt" +
                    " FROM `ads_pharmacy_sku_cnt_stat_new`" +
                    "${ew.customSqlSegment}" +
                    " AND DATE_SUB( CURDATE(), INTERVAL 30 DAY ) <= stat_date" +
                    " AND TO_DAYS(NOW()) - TO_DAYS( stat_date ) > 1" +
                    " AND sku_type = 1" +
                    " GROUP BY sku_id")
    List<SalesStatistics> findBeforeMonthSum(@Param(Constants.WRAPPER) QueryWrapper<SalesStatistics> queryWrapper);


    @Select("SELECT sku_id,sku_name,sku_number,pharmacy_id,pharmacy_name,stat_date,SUM( sale_cnt ) as sale_cnt" +
                    " FROM `ads_pharmacy_sku_cnt_stat_new` " +
                    "${ew.customSqlSegment}" +
                    " AND DATE_SUB( CURDATE(), INTERVAL 30 DAY ) <= stat_date" +
                    " AND TO_DAYS(NOW()) - TO_DAYS( stat_date ) > 1" +
                    " AND sku_type = 1" +
                    " GROUP BY sku_id,stat_date")
    List<SalesStatistics> findBeforeMonth(@Param(Constants.WRAPPER) QueryWrapper<SalesStatistics> queryWrapper);
}
