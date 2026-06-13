package com.naiterui.ehp.bs.cms.modules.app.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bp.domain.BannerInfo;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.app.vo.BannerInfoVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
@Repository
public interface BannerMapper extends BaseMapper<BannerInfo>  {
    /**
     * 更新banner后续排序
     * @param orderNum
     */
    void updateFollowUp(@Param("orderNum") Integer orderNum);

    @Transactional(readOnly = true)
    Integer getCount(@Param("orderNum") Integer orderNum);

    /**
     * 更新资源位
     * @param bannerInfo
     * @param userName
     */
    void updateBanner(@Param("modifyBanner") BannerInfo bannerInfo, @Param("userName") String userName);

    /**
     * 新增资源位
     * @param bannerInfo
     * @param userName
     */
    void insertBanner(@Param("bannerInfo")BannerInfo bannerInfo,  @Param("userName") String userName);

    @Transactional(readOnly = true)
    BannerInfoVO findById( @Param("id") Long id);

    @Transactional(readOnly = true)
    Page<BannerInfoVO> getPage(@Param("page")IPage<Object> page,@Param("ew") QueryWrapper<BannerInfoVO> entityWrapper);

    @Transactional(readOnly = true)
    Page<BannerInfoVO> getPageOrderCreatAt(@Param("page")IPage<Object> page, @Param("ew") QueryWrapper<BannerInfoVO> entityWrapper);

    @Transactional(readOnly = true)
    List<BannerInfo> getList() ;

    @Transactional(readOnly = true)
    List<BannerInfoVO> getBannerByType(Integer status ,Integer type);
}
