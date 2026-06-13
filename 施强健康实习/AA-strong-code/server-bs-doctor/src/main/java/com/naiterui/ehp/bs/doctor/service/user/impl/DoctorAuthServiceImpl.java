package com.naiterui.ehp.bs.doctor.service.user.impl;

import com.drstrong.health.common.enums.AuditStatusEnum;
import com.drstrong.health.common.enums.AuditTypeEnum;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.domain.record.RecordAgency;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dao.IDoctorDao;
import com.naiterui.ehp.bs.doctor.dao.IDoctorRecordRelationDao;
import com.naiterui.ehp.bs.doctor.dao.user.IRecordAgencyDao;
import com.naiterui.ehp.bs.doctor.domain.AuditRecordLogs;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.service.user.IDoctorAuthService;
import com.naiterui.ehp.bs.doctor.service.user.ILicenceService;
import com.naiterui.ehp.bs.doctor.utils.AttchmentHandle;
import com.naiterui.ehp.bs.doctor.utils.AuditLogUtil;
import com.naiterui.ehp.bs.doctor.vo.LicenseParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Date;

import static com.naiterui.ehp.bp.domain.Licence.TYPE_TO_ATTCHMENT_TYPE;


/**
 * 医生认证相关接口实现
 *
 * @author 王泽浩
 * @since 1.0.0
 */
@Service
public class DoctorAuthServiceImpl implements IDoctorAuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorAuthServiceImpl.class);

    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IDoctorRecordRelationDao doctorRecordRelationDao;
    @Autowired
    private IRecordAgencyDao recordAgencyDao;
    @Autowired
    private ILicenceService licenceService;
    @Resource
    private AuditLogUtil auditLogUtil;

    /**
     * 处理系统中的文件上传和下载的公共服务类
     */
    @Autowired
    private AttchmentHandle attchmentHandle;

    @Override
    public void updateAuth(LicenseParam licenseParam) throws BusinessException {
        Long doctorId = licenseParam.getDoctorId();
        Doctor doctor = doctorMapper.selectById(doctorId);
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        
        // 账户是否被禁用
        if (doctor.getAccountStatus() == 1) {
            throw new BusinessException(ExceptionCodes.USER_NOT_NOMAL);
        }
        
        Integer status = doctor.getStatus();
        if (Doctor.AUTH_STATUS_AUDITING == status || Doctor.AUTH_STATUS_AGAIN == status) {
            LOGGER.warn("医生处于审核中(或再次审核)，不能变更医生资料，医生ID:{}", doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_AUTH_AUDIT);
        }

        // 上传图片
        if (licenceService.updateAuth(licenseParam, doctor)) {
            //资料审核中，直接返回
            return;
        }

        doctor.setStatus(Doctor.AUTH_STATUS_AUDITING);
        doctor.setSubmitAuditTime(new Date());
        doctor.setChangedAt(new Date());
        doctorMapper.updateById(doctor);
        
        //医生互联网医院 FIXME
		DrRecordRelation drRecordRelation = doctorRecordRelationDao.getRecordRelationByDoctorId(doctorId);
		Integer agencyId = licenseParam.getAgencyId();
		if (agencyId == null) {
			RecordAgency recordAgency = recordAgencyDao.findAllAgencysSorted().get(0);
			agencyId = recordAgency.getId();
		}
		if (drRecordRelation == null) {
			drRecordRelation = new DrRecordRelation();
			drRecordRelation.setAgencyId(agencyId);
			drRecordRelation.setDoctorId(doctorId);
			drRecordRelation.setCreatedAt(new Date());
			drRecordRelation.setCreatedBy(String.valueOf(doctorId));
		} else {
			drRecordRelation.setAgencyId(agencyId);
		}
		doctorRecordRelationDao.saveOrUpdate(drRecordRelation);

        //操作留痕
        AuditRecordLogs auditRecordLogs = new AuditRecordLogs();
        auditRecordLogs.setDoctorId(doctor.getId());
        auditRecordLogs.setAuditType(AuditTypeEnum.AUTH.getCode());
        auditRecordLogs.setCreatedBy(doctor.getId().toString());
        auditRecordLogs.setChangedBy(doctor.getId().toString());
        auditRecordLogs.setAuditStatus(AuditStatusEnum.SUBMIT.getCode());
        auditLogUtil.sendAuditLog(auditRecordLogs, doctor);

    }

    /**
     * 通过医生ID和类型上传医生资质
     *
     * @param doctorId      医生ID
     * @param type          资质类型
     * @param multipartFile 资质文件
     * @param compress      是否压缩，默认不压缩
     *
     * @return 保存后的地址
     *
     * @throws BusinessException 文件上传失败
     */
    private String saveOneFile(long doctorId, int type, MultipartFile multipartFile, boolean compress) throws BusinessException {
        return attchmentHandle.upload(TYPE_TO_ATTCHMENT_TYPE.get(type), multipartFile, compress, doctorId + "");
    }


}
