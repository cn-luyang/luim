//package cn.luim.framework.starter.id.core;
//
///**
// * 分布式 ID 静态访问工具
// * <p>
// * 适用于 MapStruct 表达式等无法直接注入 Spring Bean 的场景，底层委托全局 {@link IdGenerator}
// *
// * @author yang.lu
// */
//public final class IdHelper {
//
//	/** 由自动配置绑定的全局发号器引用 */
//	private static volatile IdGenerator idGenerator;
//
//	/**
//	 * 禁止实例化工具类
//	 */
//	private IdHelper() {
//	}
//
//	/**
//	 * 绑定全局发号器实例，由自动配置在启动期调用
//	 *
//	 * @param generator 分布式 ID 发号器
//	 */
//	public static void setIdGenerator(IdGenerator generator) {
//		idGenerator = generator;
//	}
//
//	/**
//	 * 生成雪花模式 64 位 ID
//	 *
//	 * @return 全局唯一且趋势递增的 64 位正整数 ID
//	 */
//	public static long nextSnowflakeId() {
//		return requireGenerator().nextSnowflakeId();
//	}
//
//	/**
//	 * 生成字符串形式的雪花 ID
//	 *
//	 * @return 十进制字符串形式的雪花 ID
//	 */
//	public static String nextSnowflakeIdStr() {
//		return requireGenerator().nextSnowflakeIdStr();
//	}
//
//	/**
//	 * 获取已初始化的全局发号器
//	 *
//	 * @return 全局发号器实例
//	 * @throws IllegalStateException 发号器尚未完成自动装配时抛出
//	 */
//	private static IdGenerator requireGenerator() {
//		IdGenerator generator = idGenerator;
//		if (generator == null) {
//			throw new IllegalStateException("IdGenerator 尚未初始化，请确认已启用 luim-framework-starter-id");
//		}
//		return generator;
//	}
//}
