package cn.luim.framework.starter.id.dubbo.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

/**
 * 号段申请响应
 *
 * @author yang.lu
 */
@Getter
@Setter
public class GetSegmentResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	private Integer prefix;
	private Long start;
	private Long end;
}
