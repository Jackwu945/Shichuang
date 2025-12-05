package src.main.java.com.cherrysigma.practise.service.executor;

/**
 * 语言执行策略接口（策略模式）
 */
public interface LanguageExecutor {

    /**
     * 是否支持当前语言（不区分大小写）
     */
    boolean supports(String language);

    /**
     * 执行代码并返回标准输出，异常则抛出
     */
    String execute(String code, long timeout, String tempDir, int maxOutputSize) throws Exception;
}

