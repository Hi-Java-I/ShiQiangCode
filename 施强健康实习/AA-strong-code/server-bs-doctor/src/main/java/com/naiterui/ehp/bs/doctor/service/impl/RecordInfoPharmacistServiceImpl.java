package com.naiterui.ehp.bs.doctor.service.impl;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dao.IPharmacistDao;
import com.naiterui.ehp.bs.doctor.dao.IStandardDictDao;
import com.naiterui.ehp.bs.doctor.domain.Pharmacist;
import com.naiterui.ehp.bs.doctor.domain.RecordUserInfo;
import com.naiterui.ehp.bs.doctor.domain.StandardDict;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.vo.record.RecordInfoVO;
import com.naiterui.ehp.bs.doctor.vo.record.ReocrdUserBaseInfoVO;

/**
 * @author guoyongxiang
 * @date 2020/2/20 17:03
 * @since 1.0.0
 */
@Service
public class RecordInfoPharmacistServiceImpl extends AbstractRecordInfoServiceImpl {

    private static final Logger LOGGER = LoggerFactory.getLogger(RecordInfoPharmacistServiceImpl.class);

    @Autowired
    private IPharmacistDao pharmacistDao;
    @Autowired
    private RecomFeginClient recomFeginClient;
    @Autowired
    private IStandardDictDao standardDictDao;

    /**
     * 更新基础信息
     * @param baseInfoVO
     * @param operator
     * @return
     * @throws BusinessException
     */
    @Override
    protected String updateBaseInfo(RecordInfoVO recordInfoVO, String operator) throws BusinessException {
        ReocrdUserBaseInfoVO baseInfoVO = recordInfoVO.getUserBaseInfo();
        Pharmacist pharmacist;
        boolean create = false;
        if(baseInfoVO.getUserId() != null){
            pharmacist = this.pharmacistDao.get(baseInfoVO.getUserId());
        } else {
            // 查询身份证号
            pharmacist = pharmacistDao.findByCardNo(baseInfoVO.getIdCardNum());
            if(pharmacist != null){
                LOGGER.warn("药师身份证号重复 name:{}", pharmacist.getName());
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "药师身份证号重复");
            }

            create = true;
            pharmacist = new Pharmacist();
            pharmacist.setCreatedAt(new Date());
            pharmacist.setCreatedBy(operator);
            pharmacist.setChangedAt(new Date());
            pharmacist.setChangedBy(operator);
        }

        if(pharmacist == null){
            LOGGER.warn("药师ID不存在 doctorId:{}", baseInfoVO.getUserId());
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        if(StringUtils.isNotBlank(baseInfoVO.getName()) && create){
            pharmacist.setName(baseInfoVO.getName());
        }
        if(StringUtils.isNotBlank(baseInfoVO.getPhone()) && create){
            pharmacist.setPhone(baseInfoVO.getPhone());
        }
        if(StringUtils.isNotBlank(baseInfoVO.getIdCardNum()) && create){
            pharmacist.setCardNo(baseInfoVO.getIdCardNum());
        }

        if(StringUtils.isNoneBlank(recordInfoVO.getUserInfo().getNationCode())){
            StandardDict standardDict = standardDictDao.findByCodeAndType(recordInfoVO.getUserInfo().getNationCode(), StandardDict.TYPE_NATION);
            pharmacist.setEthnicity(standardDict.getName());
        }

        if(baseInfoVO.getTitleId() != null){
            pharmacist.setTitleId(baseInfoVO.getTitleId());
        }

        if (Integer.parseInt(baseInfoVO.getIdCardNum().substring(16).substring(0, 1)) % 2 == 0) {// 判断性别
            pharmacist.setGender(2);
        } else {
            pharmacist.setGender(1);
        }
        if(StringUtils.isNotBlank(baseInfoVO.getCertNum())) {
            pharmacist.setLicenseNo(baseInfoVO.getCertNum());
        }
        // 资格证
        if(baseInfoVO.getCertUrls() != null && baseInfoVO.getCertUrls().size() > 0){
            pharmacist.setLicenseUrl(String.join(",", baseInfoVO.getCertUrls()));
        }
        if(create){
            this.pharmacistDao.save(pharmacist);
            recordInfoVO.getUserBaseInfo().setUserId(pharmacist.getId());
            // 创建电子签名用户
            recomFeginClient.esignAddPharmacist(pharmacist.getId(), pharmacist.getName(), pharmacist.getCardNo(), pharmacist.getPhone());
        }else{
            pharmacist.setChangedAt(new Date());
            pharmacist.setChangedBy(operator);
            this.pharmacistDao.update(pharmacist);
        }


        return this.getUserCode(pharmacist.getId(), RecordUserInfo.USER_TYPE_PH);
    }


    public String getEducationName(Integer education){
        String name = "";
        switch (education) {
            case 1 :
                name = "专科";
                break;

            case 2 :
                name = "大学";
                break;

            case 3 :
                name = "硕士";
                break;

            case 4 :
                name = "博士";
                break;

            default:
                name = "其它";
        }
        return name;
    }

}
