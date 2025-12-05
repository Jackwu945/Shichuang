package src.main.java.com.cherrysigma.practise.controller.slk;

import com.cherrysigma.practise.service.slk.redirect.RedirectException;
import com.cherrysigma.practise.service.slk.redirect.SimpleRedirectService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * 短链接跳转控制器
 *
 * 职责：
 * 1. 处理短链接跳转请求（302重定向）
 * 2. 处理跳转异常和错误响应
 *
 * 使用简化的重定向服务，不再使用复杂的设计模式
 */
@RestController
@RequestMapping("/r")
public class RedirectController {

    private static final Logger logger = LoggerFactory.getLogger(RedirectController.class);

    @Autowired
    private SimpleRedirectService redirectService;

    /**
     * 短链接跳转（302重定向）
     * GET /r/{shortCode}
     */
    @GetMapping("/{shortCode}")
    public void redirect(
            @PathVariable String shortCode,
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            String longUrl = redirectService.redirect(shortCode, request);
            response.sendRedirect(longUrl);
        } catch (IOException e) {
            logger.error("重定向失败: shortCode={}, 异常={}", shortCode, e.getMessage());
            handleRedirectError(response, new RedirectException("重定向失败", 500), shortCode);
        } catch (RedirectException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 处理重定向错误 - 返回错误页面HTML
     */
    private void handleRedirectError(HttpServletResponse response, RedirectException e, String shortCode) {
        try {
            response.setStatus(e.getErrorCode());
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write(generateErrorPage(e.getErrorCode(), e.getMessage(), shortCode));
            logger.warn("返回错误页面: shortCode={}, errorCode={}, message={}",
                shortCode, e.getErrorCode(), e.getMessage());
        } catch (IOException ex) {
            logger.error("返回错误页面失败: {}", ex.getMessage());
        }
    }

    /**
     * 生成错误页面HTML
     */
    private String generateErrorPage(int errorCode, String message, String shortCode) {
        return String.format(
            "<!DOCTYPE html>" +
            "<html lang='zh-CN'>" +
            "<head>" +
            "  <meta charset='UTF-8'>" +
            "  <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
            "  <title>短链接访问失败</title>" +
            "  <style>" +
            "    * { margin: 0; padding: 0; box-sizing: border-box; }" +
            "    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif; background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 20px; }" +
            "    .error-container { max-width: 500px; width: 100%%; background: white; padding: 50px 40px; border-radius: 20px; box-shadow: 0 20px 60px rgba(0,0,0,0.3); text-align: center; animation: slideUp 0.5s ease-out; }" +
            "    @keyframes slideUp { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: translateY(0); } }" +
            "    .error-icon { font-size: 80px; margin-bottom: 20px; }" +
            "    .error-code { font-size: 48px; font-weight: bold; color: #e74c3c; margin-bottom: 10px; }" +
            "    h1 { font-size: 24px; color: #333; margin-bottom: 15px; font-weight: 600; }" +
            "    .error-message { font-size: 16px; color: #666; line-height: 1.6; margin-bottom: 10px; }" +
            "    .error-detail { font-size: 14px; color: #999; margin-bottom: 30px; padding: 10px; background: #f8f9fa; border-radius: 8px; word-break: break-all; }" +
            "    .btn-group { display: flex; gap: 10px; justify-content: center; flex-wrap: wrap; }" +
            "    .btn { display: inline-block; padding: 12px 30px; color: white; text-decoration: none; border-radius: 8px; font-size: 14px; font-weight: 500; transition: all 0.3s; cursor: pointer; border: none; }" +
            "    .btn-primary { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); }" +
            "    .btn-primary:hover { transform: translateY(-2px); box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4); }" +
            "    .btn-secondary { background: #95a5a6; }" +
            "    .btn-secondary:hover { background: #7f8c8d; transform: translateY(-2px); }" +
            "  </style>" +
            "</head>" +
            "<body>" +
            "  <div class='error-container'>" +
            "    <div class='error-icon'>❌</div>" +
            "    <div class='error-code'>%d</div>" +
            "    <h1>短链接访问失败</h1>" +
            "    <div class='error-message'>%s</div>" +
            "    <div class='error-detail'>短链接: <strong>%s</strong></div>" +
            "  </div>" +
            "</body>" +
            "</html>",
            errorCode,
            escapeHtml(message),
            escapeHtml(shortCode)
        );
    }

    /**
     * HTML转义，防止XSS攻击
     */
    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#x27;");
    }
}
