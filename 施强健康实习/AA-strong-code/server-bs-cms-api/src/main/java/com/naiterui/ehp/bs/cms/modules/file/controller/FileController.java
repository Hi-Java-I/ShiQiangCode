package com.naiterui.ehp.bs.cms.modules.file.controller;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.file.enums.FileUploadEnum;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Validated
@Api(tags = "文件上传")
@RestController
@RequestMapping("/file")
public class FileController {

	@Resource
	FileService fileService;

	/**
	 * 文件上传
	 *
	 * @param type           文件业务类型  {@link FileUploadEnum}
	 * @param multipartFiles 需上传的文件
	 * @return 上传完成后的图片 url
	 * @author liuqiuyi
	 * @date 2021/12/16 10:26
	 */
	@PostMapping("/upload/batch")
	public ResponseEntity<List<String>> uploadWithFiles(@RequestParam("type") Integer type, @RequestParam("files") MultipartFile[] multipartFiles) throws BusinessException {
		List<String> urlStringList = fileService.uploadWithFiles(type, multipartFiles);
		return ResponseEntity.ok(urlStringList);
	}


	/**
	 * 上传医生端banner轮播图
	 *
	 * @param multipartFile 文件
	 * @return {@link ResponseEntity}<{@link String}>
	 */
	@PostMapping("/upload/doctor/banner")
	public ResponseEntity<String> uploadDoctorBanner(@RequestParam("file") MultipartFile multipartFile) {
		return ResponseEntity.ok(fileService.uploadDoctorBanner(multipartFile));
	}
}
