package com.naiterui.ehp.bs.cms.modules.represent.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesHistoryQueryVO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.BsUserInfoVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/7
 * @Description:
 */
@DS(DsName.EHP)
public interface OrganizationMapper {
    /**
     * 查询bs_user_info
     * @param erpId
     * @return
     */
    @Transactional(readOnly = true)
    BsUserInfoVO selectBsUserInfo(@Param("erpId") String erpId,@Param("representId") Long representId);
    
    /**
     * 根据部门查询人员
     * @param page
     * @param entityWrapper
     */
    @Transactional(readOnly = true)
    Page<RepresentInfoDTO> selectDeptRepresent(@Param("page") IPage<ProductSalesHistoryQueryVO> page, @Param("ew") Wrapper<RepresentInfoDTO> entityWrapper);
    
    /**
     * 判断代表是否绑定有医生
     * @param representId
     * @return
     */
    @Transactional(readOnly = true)
    Long selectIsBindDoctor(@Param("representId")Long representId);

    /**
     * 查询代表信息
     * @param representList
     * @return
     */
    @Transactional(readOnly = true)
    List<BsUserInfoVO> selectRepresentInfoList(List<Long> representList);
    
    /**
     * 查询之前代表绑定的医生Id
     * @return
     */
    @Transactional(readOnly = true)
    Set<Long> selectRepresentDoctor(@Param("representId")Long representId);

    /**
     * 查询绑定的医生的代表Id
     * @return
     */
    @Transactional(readOnly = true)
    Long selectDoctorRepresent(@Param("doctorIdList")Set<Long> doctorIdList);

    /**
     * 解除之前代表绑定的医生
     * @param userId
     * @param doctorIdList
     */
    void removeRepresentDoctorRelation(@Param("userId")Long userId, @Param("doctorIdList")Set<Long> doctorIdList);

    /**
     * 插入新的代表和医生的关系
     * @param userId
     * @param representId
     * @param doctorIdList
     */
    void insertRepresentDoctor(@Param("userId") Long userId, @Param("representId")Long representId, @Param("doctorIdList")Set<Long> doctorIdList);

    /**
     * 更新bs_user_info数据
     * @param bsUserInfoVO
     */
    void updateBsUserInfo(@Param("bs") BsUserInfoVO bsUserInfoVO);

    void updateBatchBsUserInfo(@Param("list") List<BsUserInfoVO> bsUserInfoList);
}