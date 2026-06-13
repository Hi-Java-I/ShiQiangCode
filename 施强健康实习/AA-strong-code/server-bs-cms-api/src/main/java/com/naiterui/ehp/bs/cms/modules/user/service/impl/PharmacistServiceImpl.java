package com.naiterui.ehp.bs.cms.modules.user.service.impl;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.RecordInfoBO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.RecordUserInfoBO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.RecordWorkContractBO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.ReocrdUserBaseInfoBO;
import com.naiterui.ehp.bs.cms.modules.user.entity.Licence;
import com.naiterui.ehp.bs.cms.modules.user.entity.Pharmacist;
import com.naiterui.ehp.bs.cms.modules.user.feign.DoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.user.mapper.PharmacistMapper;
import com.naiterui.ehp.bs.cms.modules.user.mapper.RecordUserInfoMapper;
import com.naiterui.ehp.bs.cms.modules.user.mapper.RecordWorkContractMapper;
import com.naiterui.ehp.bs.cms.modules.user.mapper.RecordWorkInfoMapper;
import com.naiterui.ehp.bs.cms.modules.user.service.IPharmacistService;
import com.naiterui.ehp.bs.cms.modules.user.vo.PharmacistVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordHospitalVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordUserInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordWorkContractVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordWorkInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.ReocrdUserBaseInfoVO;

/**
 * @author guoyongxiang
 */
@Service
public class PharmacistServiceImpl extends ServiceImpl<PharmacistMapper, Pharmacist> implements IPharmacistService {

    @Autowired
    private RecordUserInfoMapper recordUserInfoMapper;
    @Autowired
    private RecordWorkContractMapper recordWorkContractMapper;
    @Autowired
    private RecordWorkInfoMapper recordWorkInfoMapper;
    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Value("${file.base.prefix}")
    private String fileBasePrefix;

    @Override
    public PageVO<PharmacistVO> queryPage(PageParamsVO pageParamsVO, PharmacistVO pharmacistVO) {
        QueryWrapper<PharmacistVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, pharmacistVO);
        Page<PharmacistVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        return PageVO.toPageVo(page);
    }

    @Override
    public RecordInfoVO recordInfo(Long userId) {
        RecordInfoVO recordInfoVO = new RecordInfoVO();

        RecordHospitalVO hospitalVO = doctorFeignClient.hospitalInfo();
        recordInfoVO.setHospitalInfo(hospitalVO);

        Pharmacist pharmacist = this.baseMapper.selectById(userId);
        ReocrdUserBaseInfoVO userBaseInfo = new ReocrdUserBaseInfoVO();
        userBaseInfo.setUserType(ReocrdUserBaseInfoVO.USER_TYPE_PH);
        userBaseInfo.setElectronic("/recommend/static/EHP_NTR.PNG");

        if(pharmacist == null){
            recordInfoVO.setUserBaseInfo(userBaseInfo);
            return recordInfoVO;
        }


        userBaseInfo.setPhone(pharmacist.getPhone());
        userBaseInfo.setTitleId(pharmacist.getTitleId());
        userBaseInfo.setName(pharmacist.getName());
        userBaseInfo.setUserId(userId);

        userBaseInfo.setCertNum(pharmacist.getCardNo());
        if(StringUtils.isNoneBlank(pharmacist.getLicenseUrl())){
            userBaseInfo.setCertUrls(Arrays.stream(pharmacist.getLicenseUrl().split(",")).collect(Collectors.toList()));
        }

        userBaseInfo.setIdCardNum(pharmacist.getCardNo());


        recordInfoVO.setUserBaseInfo(userBaseInfo);

        RecordUserInfoVO recordUserInfoVO = recordUserInfoMapper.getByUserId(userId, ReocrdUserBaseInfoVO.USER_TYPE_PH);
        recordInfoVO.setUserInfo(recordUserInfoVO == null ? new RecordUserInfoVO() : recordUserInfoVO);

        List<RecordWorkInfoVO> workInfos = recordWorkInfoMapper.getByUserId(userId);
        recordInfoVO.setWorkInfos(workInfos);

        List<RecordWorkContractVO> workContracts = recordWorkContractMapper.getByUserId(userId);
        recordInfoVO.setWorkContracts(workContracts);
        return recordInfoVO;
    }

    @Override
    public void updateRecordInfo(RecordInfoVO recordInfoVO) throws BusinessException {
        RecordInfoBO recordInfo = new RecordInfoBO();

        BeanUtils.copyProperties(recordInfoVO, recordInfo);

        ReocrdUserBaseInfoBO userBaseInfo = new ReocrdUserBaseInfoBO();
        BeanUtils.copyProperties(recordInfoVO.getUserBaseInfo(), userBaseInfo);
        recordInfo.setUserBaseInfo(userBaseInfo);

        RecordUserInfoBO userInfo = new RecordUserInfoBO();
        BeanUtils.copyProperties(recordInfoVO.getUserInfo(), userInfo);
        recordInfo.setUserInfo(userInfo);
        List<RecordWorkContractBO> workContracts = recordInfoVO.getWorkContracts()
                                                               .stream()
                                                               .map(recordWorkContractVO -> {
                                                                   RecordWorkContractBO recordWorkContractBO = new RecordWorkContractBO();
                                                                   BeanUtils.copyProperties(recordWorkContractVO, recordWorkContractBO);
                                                                   return recordWorkContractBO;
                                                               }).collect(Collectors.toList());

        recordInfo.setWorkContracts(workContracts);

        doctorFeignClient.updateRecordInfoPh(recordInfo);
    }

    @Override
    public String uploadFile(Integer type, MultipartFile file) throws IOException {
        String path = this.getLicencePath(type);
        File filePath = new File(path);
        if(!filePath.exists()){
            filePath.mkdirs();
        }
        String fileName = UUID.randomUUID() + "." + file.getOriginalFilename().split("\\.")[1];
        FileUtils.copyInputStreamToFile(file.getInputStream(), new File(path + fileName));
        return this.getLicenceUrl(type, fileName);
    }

    private String getLicencePath(Integer type) {
        Map<Integer, String> licencePathMap = Collections.unmodifiableMap(new HashMap<Integer, String>() {
            {
                this.put(Licence.DOCTOR_LICENCE_TYPE_AVATAR, "/" + fileBasePrefix + "/doctor/images/photo/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_MEDICAL, "/" + fileBasePrefix + "/doctor/images/vocatecer/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_IDCARD, "/" + fileBasePrefix + "/doctor/images/idCard/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, "/" + fileBasePrefix + "/doctor/images/certificateLicence/%d/");
                this.put(Licence.DOCTOR_LICENCE_TYPE_SIGNATURE, "/" + fileBasePrefix + "/recommend/images/seal/dr/%d/");
                this.put(Licence.DOCTOR_LICENCE_CONTRACT, "/" + fileBasePrefix + "/doctor/images/contract/%d/");
            }
        });
        return String.format(licencePathMap.get(type), 0);
    }

    private String getLicenceUrl(Integer type, String fileName) {
        String imgHost = DictUtil.getNameByTypeAndCode("img_host_type", "1");
        Map<Integer, String> licenceUrlMap = Collections.unmodifiableMap(new HashMap<Integer, String>() {
            {
                this.put(Licence.DOCTOR_LICENCE_TYPE_AVATAR, imgHost + "/doctor/images/photo/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_MEDICAL, imgHost + "/doctor/images/vocatecer/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_IDCARD, imgHost + "/doctor/images/idCard/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE, imgHost + "/doctor/images/certificateLicence/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_TYPE_SIGNATURE, imgHost + "/recommend/images/seal/dr/%d/%s");
                this.put(Licence.DOCTOR_LICENCE_CONTRACT, imgHost + "/doctor/images/contract/%d/%s");
            }
        });
        return String.format(licenceUrlMap.get(type), 0, fileName);
    }

    private QueryWrapper<PharmacistVO> buildEntityWrapper(PageParamsVO pageParamsVO, PharmacistVO pharmacistVO) {
        QueryWrapper<PharmacistVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        return entityWrapper;
    }

}