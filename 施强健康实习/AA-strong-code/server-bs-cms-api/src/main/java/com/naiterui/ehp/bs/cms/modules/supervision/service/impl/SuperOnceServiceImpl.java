package com.naiterui.ehp.bs.cms.modules.supervision.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.supervision.enums.BusinessTypeEnum;
import com.naiterui.ehp.bs.cms.modules.supervision.enums.SubjectEnum;
import com.naiterui.ehp.bs.cms.modules.supervision.service.IProvinceIndicatorsDateUpdateService;
import com.naiterui.ehp.bs.cms.modules.supervision.service.SuperOnceService;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.FileAuth;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.HisResponseTO;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.PostUtil;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.PostUtilFile;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.DoctorBussReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.OrganBusinessReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.OrganBussReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.OrganProtocolReq;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SuperOnceServiceImpl implements SuperOnceService {
    @Autowired
    private IProvinceIndicatorsDateUpdateService postService;
    
    @Override
    public ResponseEntity<HisResponseTO> openOrganBusiness() {
        BusinessTypeEnum.allCode().forEach(code -> {
            OrganBusinessReq vo = new OrganBusinessReq();
            vo.setBusinessType(code);
            postService.openOrganBusiness(vo);
        });
        return ResponseEntity.ok();
    }
   
    @Override
    public ResponseEntity<HisResponseTO> openDoctorBusiness(String doctorID, String doctorName, String doctorCertID) {
        BusinessTypeEnum.allCode().forEach(code -> {
            DoctorBussReq vo = new DoctorBussReq();
            vo.setDoctorWorkType("1");
            vo.setDoctorID(doctorID);
            vo.setDoctorName(doctorName);
            vo.setDoctorCertID(doctorCertID);
            vo.setBusinessType(code);
            postService.openDoctorBusiness(vo);
        });

        return ResponseEntity.ok();
    }

    @Override
    public ResponseEntity<HisResponseTO> openOrganSubject() {
        List<SubjectEnum> businessTypeEnums = SubjectEnum.allCodeAndName();
        businessTypeEnums.forEach(b->{
            OrganBussReq vo = new OrganBussReq();
            vo.setSubjectCode(b.getCode());
            vo.setSubjectName(b.getName());
            postService.openOrganSubject(vo);
        });
        
        return ResponseEntity.ok();
    }

    @Override
    public ResponseEntity<HisResponseTO> openPharmacistBusiness(String doctorID,String doctorName,String doctorCertID) {
        DoctorBussReq vo = new DoctorBussReq();
        vo.setDoctorWorkType("3");
        vo.setDoctorID(doctorID);
        vo.setDoctorName(doctorName);
        vo.setDoctorCertID(doctorCertID);
        vo.setBusinessType("15");
        return postService.openPharmacistBusiness(vo);
    }

    @Override
    public ResponseEntity<HisResponseTO> pushUserAgreement() {
        OrganProtocolReq vo = new OrganProtocolReq();
        vo.setProtocolType("2");
        vo.setAction("协议创建");
        String uploadFileId = getUploadFileId("F:\\CompanyHealthCode\\server-bs-cms-api\\src\\main\\resources\\pdf\\test2.pdf");
        vo.setFileId(uploadFileId);
        vo.setReleaseDate(DateUtils.parseStrToDate("2020-06-10"));
        return postService.pushUserAgreement(vo);
    }

    /**
     * 上传文件获取文件id
     * @param filePath
     * @return
     */
    public static String getUploadFileId(String filePath) {
        FileAuth fileAuth = new FileAuth(PostUtil.getAppKey(), PostUtil.getAppSecret());
        Map<String, Object> resultMap = PostUtilFile.uploadFileByHTTP(fileAuth, filePath);
        Object data = resultMap.get("data");
        Map map = JSONObject.parseObject(data.toString(), Map.class);
        Object record = map.get("record");
        Map map2 = JSONObject.parseObject(record.toString(), Map.class);
        Object fileId = map2.get("fileId");

        return fileId.toString();
    }
}

