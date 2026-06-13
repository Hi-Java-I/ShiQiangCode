package com.naiterui.ehp.bs.cms.modules.app.mapper;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bp.domain.BannerInfo;
import com.naiterui.ehp.bp.domain.Feedback;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.vo.FeedbackVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesHistoryQueryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Mapper
@DS(DsName.EHP)
public interface FeedbackManagerMapper extends BaseMapper<Feedback> {


    /**
     * 分页条件查询医生反馈
     * @param page
     * @param ew
     * @return
     */
    @Transactional(readOnly = true)
    Page<FeedbackVO> findByCondition( @Param("page") IPage<FeedbackVO> page,@Param("ew") QueryWrapper<FeedbackVO> ew);

    /**
     * 条件查询医生反馈
     * @param ew
     * @return
     */
    @Transactional(readOnly = true)
    List<FeedbackVO> findByCondition( @Param("ew") QueryWrapper<FeedbackVO> ew);



}
