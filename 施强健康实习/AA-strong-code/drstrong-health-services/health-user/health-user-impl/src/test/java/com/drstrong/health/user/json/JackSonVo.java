package com.drstrong.health.user.json;

import com.drstrong.health.common.annotation.Fen2Yuan;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class JackSonVo {

	private Integer fen;

//	@JsonSerialize(using = FenToYuanSerializer.class)
	@Fen2Yuan
	private Integer fen2;

}