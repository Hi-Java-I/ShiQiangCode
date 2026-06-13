package com.naiterui.ehp.bs.patient.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.PatientBannerInfoReq;
import com.drstrong.health.common.response.PatientBannerInfoVO;
import com.naiterui.ehp.bs.patient.domain.BannerInfoEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author huangpeng
 * @description BackLogEntityMapper
 * @since 2025/8/1
 */
@Mapper
public interface BannerInfoEntityMapper extends BaseMapper<BannerInfoEntity> {

    IPage<PatientBannerInfoVO> pageQueryBannerInfo(Page<PatientBannerInfoVO> page, @Param("req") PatientBannerInfoReq req);

}
