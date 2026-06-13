package com.naiterui.ehp.bs.cms.modules.maintain.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.cooperation.hospital.analyse.dto.HospitalIdNameDTO;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.maintain.request.HospitalQuery;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.AllExistUnitVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.ModifyUnitVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.SimpleUnitVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface UnitMapper{

    /**
     * 获取所有医院
     * @param page
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    Page<AllExistUnitVO> getAllExistUnitPage(@Param("page") IPage<AllExistUnitVO> page, @Param("ew") Wrapper<AllExistUnitVO> entityWrapper);

    /**
     * 根据指定条件所有医院
     * @param name
     * @return
     */
    @Transactional(readOnly = true)
    List<AllExistUnitVO> getExistUnitByCondition(@Param("name") String name);

    /**
     * 根据指定条件分页搜索医院
     *
     * @param query
     * @return
     */
    @Transactional(readOnly = true)
    Page<AllExistUnitVO> pageExistUnit(@Param("page") IPage<AllExistUnitVO> page, @Param("query") HospitalQuery query);


    @Transactional(readOnly = true)
    List<SimpleUnitVO> getSimpleExistUnitByCondition(@Param("name") String name, @Param("limit") Integer limit);


    /**
     * 根据指定条件所有医院并分页
     * @param hospitalName
     * @param page
     * @param entityWrapper
     * @return
     */
    @Transactional(readOnly = true)
    Page<AllExistUnitVO> getExistUnitByConditionPagination(@Param("hospitalName") String hospitalName,@Param("page") IPage<AllExistUnitVO> page, @Param("ew") Wrapper<AllExistUnitVO> entityWrapper);


    /**
     * 根据Id查询指定医院
     * @param unitId
     * @return
     */
    @Transactional(readOnly = true)
    AllExistUnitVO getExistUnitById(@Param("unitId") Integer unitId);


    /**
     * 根据Ip批量查询指定医院
     * @param unitIds
     * @return
     */
    @Transactional(readOnly = true)
    List<AllExistUnitVO> getExistUnitsById(@Param("unitIds") List<Integer> unitIds);



    /**
     * 更新医院信息
     * @param modifyUnit
     * @param userId
     */
    void updateUnit(@Param("modifyUnit")ModifyUnitVO modifyUnit, @Param("userId") String userId);

    /**
     * 新增医院
     * @param modifyUnitVO
     * @param userId
     */
    void insertUnit(@Param("modifyUnit")ModifyUnitVO modifyUnitVO,  @Param("userId") String userId);

    /**
     * 屏蔽医院
     * @param unitId
     * @param userId
     */
    void hideUnit(@Param("unitId")Long unitId,  @Param("userId") String userId);

    /**
     * 修改医院
     * @param unitName
     * @param cityId
     */
    @Transactional(readOnly = true)
    Long selectUnit(@Param("unitName")String unitName,  @Param("cityId") Long cityId);


    /**
     * 根据id 查询 医院名称
     * @param ids
     * @return
     */
    List<HospitalIdNameDTO> getHospitalNameByIds(@Param("ids") List<Long> ids);

    List<SimpleUnitVO> getSimpleUnitBySourceType(@Param("sourceType")Integer sourceType, @Param("hospitalQueryLimit")Integer hospitalQueryLimit);
}
