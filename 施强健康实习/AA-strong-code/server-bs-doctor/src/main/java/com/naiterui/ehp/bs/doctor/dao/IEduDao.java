package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.naiterui.ehp.bp.domain.education.EduAnalysis;
import com.naiterui.ehp.bp.domain.education.EduDoctorFilter;
import com.naiterui.ehp.bp.domain.education.EduInfo;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IEduDao extends IEntityDao<EduInfo, Long> {

    /**
     * 分页的个性化宣教列表
     * @param doctorId 医生id
     * @param departmentId 科室id
     * @param startIndex 从哪条记录开始
     * @param pageSize
     * @return
     * @Throws 异常信息
     * @History 2017年3月29日 by wangchuan
     */
    List<EduInfo> getPrivateEduList(Long doctorId, Integer departmentId, int startIndex, int pageSize);

    /**
     * 分页查询按科室筛选的宣教
     * @param doctorId
     * @param departmentId 科室ID
     * @param startIndex 从哪条记录开始
     * @param pageSize 记录数
     * @return
     * @Throws 异常信息
     * @History 2017年3月29日 by wangchuan
     */
    List<EduInfo> getPublicEduListByDepartment(Long doctorId, Integer departmentId, int startIndex, int pageSize);

    /**
     * 分页的公共宣教，无科室
     * @param doctorId 医生ID
     * @param startIndex 从哪条记录开始
     * @param pageSize
     * @return
     * @Throws 异常信息
     * @History 2017年3月30日 by wangchuan
     */
    List<EduInfo> getNoDeptPublicEduList(Long doctorId, int startIndex, int pageSize);

    /**
     * 获取普适性宣教
     * @param doctorId
     * @return
     * @Throws 异常信息
     * @History 2017年3月31日 by wangchuan
     */
    List<EduInfo> getCommonEdu(Long doctorId);

    /**
     * 获取公共宣教删除关系
     * @param doctorId 医生id
     * @param eduId 宣教id
     * @return
     * @Throws 异常信息
     * @History 2017年4月1日 by wangchuan
     */
    EduDoctorFilter getEduDelRelation(Long doctorId, Long eduId);

    /**
     * 根据医生的宣教id列表，查询阅读数
     * @Description
     * @param eduIds
     * @param doctorId
     * @return 宣教id-阅读数格式的map
     * @Throws 异常信息
     * @History 2017年4月17日 by wangchuan
     */
    Map<Long, Integer> getEduReadCount(Set<Long> eduIds, Long doctorId);

    /**
     * 宣教总条数
     * @Description 个性化宣教+有科室公共+无科室公共
     * @param doctorId
     * @param departmentId
     * @return
     * @Throws 异常信息
     * @History 2017年4月19日 by wangchuan
     */
    int getEduTotalCount(Long doctorId, Integer departmentId);

    /**
     * <p>Description: 根据宣教URL获取宣教详情</p>
     * IEduDao.getEduInfoByUrl()
     * @Author xudong

     * @date 2017年11月27日
     * @since 1.0.0
     * @param eduUrl
     * @return
     */
    List<EduInfo> getEduInfoByUrl(String eduUrl);

    /**
     * <p>Description:根据宣教id及医生id获取总的阅读数 <／p>
     * IEduDao.getReadCount()
     * @Author xudong

     * @date 2017年11月27日
     * @since 1.0.0
     * @param id
     * @param doctorId
     * @return
     */
    List<EduAnalysis> getReadCount(Long id, Long doctorId);

}
