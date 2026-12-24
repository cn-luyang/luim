package cn.luim.im.server.gateway.constant;

import io.netty.util.AttributeKey;
import lombok.experimental.UtilityClass;

/**
 * Netty Channel 常量
 *
 * @author yang.lu
 */
@UtilityClass
public class ChannelAttrs {

	/** 鉴权通过后的用户 ID（仅表示 Token 校验通过，不代表已登录） */
	public static final AttributeKey<String> AUTH_USER_ID = AttributeKey.valueOf("im.auth.userId");
}
