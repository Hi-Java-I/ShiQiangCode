package com.naiterui.ehp.bs.cms.modules.dataCenter.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.SalesTiledVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2021/1/21
 * @Description:
 */
@DS(DsName.EHP)
public interface SalesTiledMapper {
    /**
     * 获取第一部分数据（查询大区对应医药代表分页）
     * @param page
     * @return
     */
    @Transactional(readOnly = true)
    Page<SalesTiledVO> selectRepreDoctorRelationPage(@Param("page") IPage<SalesTiledVO> page, @Param("ew")QueryWrapper<SalesTiledVO> queryWrapper);
    
    /**
     * 获取第一部分数据（查询大区对应医药代表）
     * @param deptIdSet
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesTiledVO> selectRepreDoctorRelation( @Param("ew")QueryWrapper<SalesTiledVO> queryWrapper);

    /**
     * 获取第二部分数据（也就是条件筛选中可以范围筛选数据）分页
     * @param page
     * @param ids
     * @param dateLte
     * @param dateGte
     * @param queryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    Page<SalesTiledVO> selectRangeDataPage(@Param("page") IPage<SalesTiledVO> page, @Param(value="ids") Set<Long> ids, @Param(value="dateLte") String dateLte , @Param(value="dateGte") String dateGte, @Param("ew")QueryWrapper<SalesTiledVO> queryWrapper);

    /**
     * 获取第二部分数据（也就是条件筛选中可以范围筛选数据）不分页
     * @param ids
     * @param dateLte
     * @param dateGte
     * @param queryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesTiledVO> selectRangeData(@Param(value="ids") Set<Long> ids, @Param(value="dateLte") String dateLte , @Param(value="dateGte") String dateGte, @Param("ew")QueryWrapper<SalesTiledVO> queryWrapper);

    /**
     * 获取第三部分数据
     * @param ids
     * @param dateLte
     * @param dateGte
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesTiledVO> selectThirdPartData(@Param(value="ids") Set<Long> ids, @Param(value="dateLte") String dateLte , @Param(value="dateGte") String dateGte);
    
    /**
     * 获取第四部分数据
     * @param ids
     * @param dateLte
     * @param dateGte
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesTiledVO> selectFourthPartData(@Param(value="ids") Set<Long> ids, @Param(value="dateLte") String dateLte , @Param(value="dateGte") String dateGte);
    
    /**
     * 获取第五部分数据
     * @param ids
     * @param dateLte
     * @param dateGte
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesTiledVO> selectFifthPartData(@Param(value="ids") Set<Long> ids, @Param(value="dateLte") String dateLte , @Param(value="dateGte") String dateGte);
}