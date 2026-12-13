package cn.luim.platform.server.uac.service;

import cn.luim.platform.server.uac.controller.request.CreateDeptRequest;
import cn.luim.platform.server.uac.controller.request.UpdateDeptRequest;
import cn.luim.platform.server.uac.controller.response.CreateDeptResponse;

/**
 * 部门相关业务接口
 *
 * @author yang.lu
 */
public interface DeptService {

	CreateDeptResponse create(CreateDeptRequest createDeptRequest);

	void update(UpdateDeptRequest updateDeptRequest);

	boolean checkDeptExist(Long deptId);
}
