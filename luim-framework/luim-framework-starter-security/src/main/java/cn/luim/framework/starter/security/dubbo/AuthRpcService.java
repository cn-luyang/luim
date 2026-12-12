package cn.luim.framework.starter.security.dubbo;

import cn.luim.framework.starter.security.context.UserContext;

public interface AuthRpcService {

	UserContext validateToken(String token);
}
