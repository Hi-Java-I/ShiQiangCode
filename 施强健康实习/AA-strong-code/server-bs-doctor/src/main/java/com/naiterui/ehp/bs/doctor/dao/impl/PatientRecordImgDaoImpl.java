package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientRecord;
import com.naiterui.ehp.bp.domain.PatientRecordImg;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IPatientRecordImgDao;

/**
 * 患者诊疗记录图片持久层实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class PatientRecordImgDaoImpl extends DefaultBaseDaoImpl<PatientRecordImg, Long> implements IPatientRecordImgDao {

    @Override
    public void saveOrUpdate(PatientRecordImg recordImg) {
        super.saveOrUpdate(recordImg);
    }

    @Override
    public Map<Long, List<PatientRecordImg>> getRecordImgs(List<PatientRecord> result) {
        // 返回结果
        Map<Long, List<PatientRecordImg>> mapResult = new HashMap<>();
        // 目标数组为空直接返回
        if (result == null || result.isEmpty()) {
            return mapResult;
        }

        // 目标诊疗记录id数组
        List<Long> recordIds = new ArrayList<>();
        for (PatientRecord record : result) {
            recordIds.add(record.getId());
        }

        // 查询诊疗记录相关图片
        String hql = "from PatientRecordImg where recordId in (" + recordIds.toString().replace("[", "").replace("]", "") + ")";
        List<PatientRecordImg> imgs = this.find(hql);

        // 查询结果按诊疗记录分组
        for (PatientRecordImg img : imgs) {
            List<PatientRecordImg> imgsByRecord = mapResult.get(img.getRecordId());
            if (imgsByRecord == null) {
                imgsByRecord = new ArrayList<>();
                mapResult.put(img.getRecordId(), imgsByRecord);
            }
            imgsByRecord.add(img);
        }

        return mapResult;
    }

    /**
     * 查询医生指定的图片资源
     * IPatientRecordImgDao.findPatientRecordImg()
     * @Author YongYang
     * @Date 2017年6月10日
     * @since 1.0.0
     * @param doctorId
     * @param picIdList
     * @return
     */
    @Override
    public List<PatientRecordImg> findPatientRecordImg(String recordUuid, String picIds) {
        String hql = "";
        if (picIds != null && !"".equals(picIds)) {
            String[] uuids = picIds.split(",");
            String ids = "";
            for (String uuid : uuids) {
                ids += "'" + uuid + "',";
            }
            hql = "FROM PatientRecordImg WHERE recordUuid = ? And uuid IN(" + ids.substring(0, ids.length() - 1) + ") ";
        }

        return this.find(hql, recordUuid);
    }

    /**
     * 删除图片资源
     * IPatientRecordImgDao.delete()
     * @Author YongYang
     * @Date 2017年6月10日
     * @since 1.0.0
     * @param patientRecordImg
     */
    @Override
    public void delete(PatientRecordImg patientRecordImg) {
        super.remove(patientRecordImg);
    }
}
