package cn.luim.platform.server.uaa.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * @author yang.lu
 */
@Getter
@Setter
public class CreateUserTokenDTO {
	String userId;
	String accessToken;
	String refreshToken;
	LocalDateTime expiresTime;
}
