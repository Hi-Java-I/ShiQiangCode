package com.naiterui.ehp.bs.recommend.dao.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.MedicationRequire;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRequireDao;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * <pre>
 * 求药相关ORM操作
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/5 下午4:43
 * @since 1.0.0
 */
@Repository
public class MedicationRequireDaoImpl extends DefaultBaseDaoImpl<MedicationRequire, Long> implements IMedicationRequireDao {

    /**
     * 根据外部ID查询求药单数量
     * IMedicationRequireDao.getMedicationRequireByExtIdCount()
     *
     * @param doctorId
     * @param patientId
     * @param extId
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2016年4月20日
     * @since 2.3.0
     */
    @Override
    public long countByDoctorIdAndPatientIdAndExtId(Long doctorId, Long patientId, String extId) {
        return super.getCount("from MedicationRequire where doctorId=? and patientId = ? and extId = ?", doctorId, patientId, extId);
    }


    /**
     * 根据医生患者ID分页查询求药记录
     * MedicationRequireDaoImpl.getRequiresByPage()
     *
     * @param patientId
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2016年4月20日
     * @since 2.3.0
     */
    @Override
    public Page<MedicationRequire> findByPatientIdAndStatus(Long patientId, Integer status, PageParamVO pageVO) {
        return super.pagedQuery(" from MedicationRequire where patientId = ? and status = ?", pageVO.getPage(),
                pageVO.getNum(), patientId, status);
    }

    /**
     * 根据医生和申请状态查询求药列表
     *
     * @param doctorId
     * @param applyStatus
     *
     * @return
     */
    @Override
    public Page<MedicationRequire> findByDoctorIdAndApplyStatusOrderByIdDesc(Long doctorId, Integer applyStatus, PageParamVO pageVO) {
        return super.pagedQuery(" from MedicationRequire where doctorId = ? and applyStatus = ? order by id desc", pageVO.getPage(),
                pageVO.getNum(), doctorId, applyStatus);
    }

    /**
     * 根据医生查询已续方和已暂停用药 求药列表
     *
     * @param doctorId
     * @param applyStatus
     *
     * @return
     */
    @Override
    public Page<MedicationRequire> findByDoctorIdAndApplyStatusGreaterThanOrderByIdDesc(Long doctorId, Integer applyStatus, PageParamVO pageVO) {
        return super.pagedQuery(" from MedicationRequire where doctorId = ? and applyStatus > ? order by id desc", pageVO.getPage(),
                pageVO.getNum(), doctorId, applyStatus);
    }

    @Override
    public List<MedicationRequire> getNotExpireMedicationRequireByFormerRecommendId(Long formerRecommendId) {
        return super.find("from MedicationRequire where formerRecommendId = ? and applyStatus in (0,1,2)", formerRecommendId);
    }

    @Override
    public MedicationRequire getLatestMedicationRequireByFormerRecommendId(Long formerRecommendId) {
        List<MedicationRequire> medicationRequires = super.find("from MedicationRequire where formerRecommendId = ? order by id desc", formerRecommendId);
        if (CollectionUtils.isEmpty(medicationRequires)) {
            return null;
        }
        return medicationRequires.get(0);
    }

    /**
     * 根据医生查询求药列表
     *
     * @param doctorId
     *
     * @return
     */
    @Override
    public Page<MedicationRequire> findByDoctorIdOrderByIdDesc(Long doctorId, PageParamVO pageVO) {
        return super.pagedQuery(" from MedicationRequire where doctorId = ? order by id desc", pageVO.getPage(), pageVO.getNum(), doctorId);
    }

    @Override
    public MedicationRequire findFirstByFormerRecommendId(Long formerRecommendId) {
        List<MedicationRequire> list = super.find("from MedicationRequire where formerRecommendId = ?", formerRecommendId);
        if (!CollectionUtils.isEmpty(list)) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public Integer countByDoctorIdAndApplyStatusIn(Long doctorId, Collection<Integer> status) {
        Long num = super.getCount("from MedicationRequire where doctorId = ? and applyStatus in (" +
                StringUtil.convertListToStr((List<Integer>) status) + ")", doctorId);
        return null != num ? Integer.parseInt(num + "") : 0;
    }

    @Override
    public List<MedicationRequire> findToHandleData() {
        List<MedicationRequire> list = super.find("from MedicationRequire where applyStatus = 0 and ucPatientId > 0");
        return list;
    }

    @Override
    public List<MedicationRequire> getMedicationRequireByDoctorIdList(List<Long> ucDoctorIdList, Integer applyStatus) {
        if (ucDoctorIdList != null && !ucDoctorIdList.isEmpty()) {
            return super.find("from MedicationRequire where applyStatus = ? and ucDoctorId in (" +
                    StringUtil.convertListToStr(ucDoctorIdList) + ") order by id desc", applyStatus);
        }
        return new ArrayList<>();
    }

    @Override
    public List<MedicationRequire> listMedicationRequireByRecommendIds(Set<Long> recommendIds) {
        if (CollUtil.isEmpty(recommendIds)) {
            return Lists.newArrayList();
        }
        return super.find("from MedicationRequire where formerRecommendId in (" + StringUtil.convertListToStr(recommendIds) + ")");
    }

    @Override
    public List<MedicationRequire> listMedicationRequireByParentInstanceSnList(Set<String> parentInstanceSnList) {
        if (CollUtil.isEmpty(parentInstanceSnList)) {
            return Lists.newArrayList();
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parentInstanceSnList.size(); i++) {
            sb.append("?").append(",");
        }
        if (sb.lastIndexOf(",") == sb.length() - 1) {
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        String queryHql = sb.toString();

        String hql = "from MedicationRequire where parentInstanceSn in (" + queryHql + ") order by id desc";
        return super.find(hql,  parentInstanceSnList.toArray());
    }



    @Override
    public List<MedicationRequire> getYesterdayMedicationRequires(Set<Long> ucPatientList) {
        if (!CollectionUtils.isEmpty(ucPatientList)) {
            return super.find("from MedicationRequire where (current_date -1) = DATE (createdAt) and ucPatientId in (" +
                    StringUtil.convertListToStr(ucPatientList) + ")");
        }
        return Lists.newArrayList();
    }


    @Override
    public void updateMedicationRequireApplyStatus(Long requireId, Integer applyStatus, Integer applySubStatus) {
        String sql = "update dr_medication_require set apply_status=?, changed_at=now(), apply_sub_status=? where id=?";
        super.executeSQL(sql, applyStatus, applySubStatus, requireId);
    }

    @Override
    public List<MedicationRequire> getMedicationRequireListByIdList(List<Long> idList) {
        if (CollUtil.isNotEmpty(idList)) {
            return super.find("from MedicationRequire where id in (" + StringUtil.convertListToStr(idList) + ")");
        }
        return new ArrayList<>();
    }

    @Override
    public MedicationRequire getMedicationRequireById(Long requireId) {
        if (Objects.isNull(requireId)) {
            return null;
        }
        return super.findOne("from MedicationRequire where id = ? ", requireId);
    }

    @Override
    public List<MedicationRequire> getNotExpireMedicationRequireByParentInstanceSn(String parentInstanceSn) {
        return super.find("from MedicationRequire where parentInstanceSn = ? and applyStatus in (0,1,2)", parentInstanceSn);
    }

    @Override
    public void updateMedicationRequireApplySubStatus(Long requireId, Integer applySubStatus, String parentInstanceSn) {
        if (StrUtil.isNotBlank(parentInstanceSn)) {
            String sql = "update dr_medication_require set apply_sub_status=?, changed_at=now(),new_parent_instance_sn=? where id=?";
            super.executeSQL(sql, applySubStatus, parentInstanceSn, requireId);
            return;
        }
        String sql = "update dr_medication_require set apply_sub_status=?, changed_at=now() where id=?";
        super.executeSQL(sql, applySubStatus, requireId);
    }

    @Override
    public List<MedicationRequire> listMedicationRequireByNewParentInstanceSnList(Set<String> newParentInstanceSnList) {
        if (CollUtil.isEmpty(newParentInstanceSnList)) {
            return Lists.newArrayList();
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < newParentInstanceSnList.size(); i++) {
            sb.append("?").append(",");
        }
        if (sb.lastIndexOf(",") == sb.length() - 1) {
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        String queryHql = sb.toString();

        String hql = "from MedicationRequire where newParentInstanceSn in (" + queryHql + ")";
        return super.find(hql,  newParentInstanceSnList.toArray());
    }

    @Override
    public List<MedicationRequire> listMedicationRequireByUcPatientIdAndDoctorIdList(Long ucPatientId, List<Long> ucDoctorIdList) {
        if (CollUtil.isNotEmpty(ucDoctorIdList) && ucPatientId != null) {
            return super.find("from MedicationRequire where ucPatientId = ? and ucDoctorId in (" +
                    StringUtil.convertListToStr(ucDoctorIdList) + ") order by id desc", ucPatientId);
        }
        return Lists.newArrayList();
    }
}
