package cn.luim.platform.api.uac;

import cn.luim.framework.starter.base.model.Result;
import cn.luim.platform.api.uac.model.response.GetUserInfoResponse;

public interface UserRpcService {

	Result<GetUserInfoResponse> getUserInfo(String userId);
}
