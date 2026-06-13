package com.naiterui.ehp.bs.cms.modules.file.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.strong.storage.client.StorageClient;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.excel.dto.ExportInfoDTO;
import com.naiterui.ehp.bs.cms.modules.file.entity.DoctorResourceFile;
import com.naiterui.ehp.bs.cms.modules.file.enums.FileUploadEnum;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import com.naiterui.ehp.bs.cms.modules.file.service.IDoctorResourceFileService;
import com.naiterui.ehp.bs.cms.modules.file.utils.MultipartFileUtil;
import com.naiterui.ehp.bs.cms.modules.file.utils.UuidUtils;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 文件上传实现类
 *
 * @author liuqiuyi
 * @date 2021/12/15 11:47
 */
@Service
@Slf4j
public class FileServiceImpl implements FileService {

	@Value("${strong.storage.config.domain}")
	private String domain;

	@Resource
	private StorageClient storageClient;

	@Autowired
	private IDoctorResourceFileService iDoctorResourceFileService;

	/**
	 * 文件上传(参照之前的老方法)
	 *
	 * @param type           文件业务类型  {@link FileUploadEnum}
	 * @param multipartFiles 需上传的文件
	 * @return 上传完成后的图片 url
	 * @throws BusinessException 上传问价失败异常
	 * @author liuqiuyi
	 * @date 2021/12/16 10:26
	 */
	@Override
	public List<String> uploadWithFiles(Integer type, MultipartFile[] multipartFiles) throws BusinessException {
		return this.uploadWithFilesAndParam(type, multipartFiles, null, null);
	}

	@Override
	public List<String> uploadWithFilesAndParam(Integer type, MultipartFile[] multipartFiles, String param, Boolean compress) throws BusinessException {
		String path = FileUploadEnum.getValueByCode(type);
		if (StringUtils.isBlank(path)) {
			throw new BusinessException("上传文件的业务类型不存在!");
		}

		if (Objects.nonNull(param)) {
			path = String.format(path, param);
		}

		List<String> urlStrList = new ArrayList<>();
		for (MultipartFile multipartFile : multipartFiles) {
			if (multipartFile.isEmpty()) {
				continue;
			}
			InputStream inputStream = null;
			String uploadUrl = path + UuidUtils.getNextId();
			try {
				//压缩图片
				if (Objects.equals(compress, Boolean.TRUE)) {

					inputStream = MultipartFileUtil.compressImage(multipartFile);
				} else {
					inputStream = multipartFile.getInputStream();
				}
				// 指定文件路径， 上传七牛云
				storageClient.upload(uploadUrl, inputStream);
			} catch (Exception e) {
				log.error("upload qiniuyun failed,caused by:", e);
				throw new BusinessException("上传文件失败!");
			}
			String finalUrl = String.format("%s/%s", domain, uploadUrl);
			log.info("upload file to qiniu success,type:[{}],url:[{}]", type, finalUrl);
			urlStrList.add(finalUrl);
		}
		return urlStrList;
	}

	@Override
	public String uploadDoctorBanner(MultipartFile multipartFile) {
		// 获取上传七牛云路径，路径不要以”/“开头
		String uploadUrl = getDoctorBannerUploadUrl(multipartFile);
		try {
			storageClient.upload(uploadUrl, multipartFile.getInputStream());
		} catch (Exception e) {
			log.error("uploadDoctorBanner qiniuyun failed,caused by:", e);
			throw new RuntimeException("上传文件失败!");
		}
		log.info("uploadDoctorBanner to qiniuyun success, url:[{}]", uploadUrl);

		saveDoctorResourceFile(uploadUrl);

		return String.format("%s/%s", domain, uploadUrl);
	}

	private String getDoctorBannerUploadUrl(MultipartFile multipartFile){
		//获取文件后缀名
		String suffix = MultipartFileUtil.getSuffix(multipartFile);
		String filename = String.valueOf(System.currentTimeMillis());
		if (StringUtils.isNotEmpty(suffix)) {
			filename = System.currentTimeMillis() + suffix;
		}
		return String.format(FileUploadEnum.DOCTOR_BANNER.getValue(), filename);
	}

	private void saveDoctorResourceFile(String uploadUrl){
		DoctorResourceFile entity = new DoctorResourceFile();
		Long userId = UserUtils.getUser().getId();
		entity.setFilePath("/" + uploadUrl);
		entity.setCreatedBy(userId);
		entity.setChangedBy(userId);
		entity.setCreatedByName(UserUtils.getUserName());
		iDoctorResourceFileService.save(entity);
	}

    @Override
    public ExportInfoDTO uploadExcel(InputStream inputStream, String fileName) {
        String path = FileUploadEnum.EXCEL.getValue();
        try {
            path = path + DateUtil.today() + "/";
            String uploadUrl = path + IdUtil.simpleUUID() + "/" + fileName + ".xlsx";
            storageClient.upload(uploadUrl, inputStream);
            return ExportInfoDTO.success(String.format("%s/%s", domain, uploadUrl));
        } catch (Exception e) {
            log.error("uploadExcel failed,caused by:", e);
            return ExportInfoDTO.fail("上传文件失败!");
        }
    }

    @Override
    public void deleteFile(String key) {
        log.info("deleteFile key:{}", key);
        try {
            storageClient.delete(key);
        } catch (Exception e) {
            log.error("deleteFile failed,caused by:", e);
            throw new RuntimeException(e);
        }
    }
}
