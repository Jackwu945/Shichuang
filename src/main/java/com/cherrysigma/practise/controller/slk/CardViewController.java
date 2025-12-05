package src.main.java.com.cherrysigma.practise.controller.slk;

import src.main.java.com.cherrysigma.practise.model.CardLink;
import com.cherrysigma.practise.service.slk.card.CardLinkService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;

/**
 * 卡片视图控制器
 * 处理卡片跳转页面的显示和直跳逻辑
 *
 * 注意：此控制器的所有路径必须在 SecurityConfig 中配置为 permitAll()
 */
@Controller
public class CardViewController {

    private static final Logger logger = LoggerFactory.getLogger(CardViewController.class);

    @Autowired
    private CardLinkService cardLinkService;

    @Value("${server.base-url:http://localhost:8080}")
    private String baseUrl;

    /**
     * 卡片跳转页面
     * GET /c/{shortCode}
     * 
     * 【重要】此接口必须公开访问，不需要认证
     * 用途：用户扫描二维码或点击短链接后访问
     *
     * 逻辑：
     * - directJump=true: 直接302重定向到目标URL（QQ群、微信群、学习通等）
     * - directJump=false: 显示精美的卡片页面，用户点击按钮后跳转
     */
    @GetMapping("/c/{shortCode}")
    public void showCard(
            @PathVariable String shortCode,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {

        logger.info("收到卡片访问请求: shortCode={}, IP={}, UserAgent={}",
            shortCode,
            request.getRemoteAddr(),
            request.getHeader("User-Agent"));

        try {
            // 获取卡片信息
            CardLink cardLink = cardLinkService.getCardByShortCode(shortCode);
            if (cardLink == null) {
                logger.warn("卡片不存在: shortCode={}", shortCode);
                handleError(response, "卡片不存在或已失效");
                return;
            }

            String longUrl = cardLinkService.getCardLongUrl(shortCode);
            logger.info("获取到卡片信息: shortCode={}, longUrl={}, directJump={}",
                shortCode, longUrl, cardLink.getDirectJump());

            // 记录访问
            try {
                cardLinkService.recordCardAccess(shortCode);
                logger.debug("访问记录成功: shortCode={}", shortCode);
            } catch (Exception e) {
                logger.error("记录访问失败（不影响主流程）: shortCode={}, 原因={}", shortCode, e.getMessage());
            }

            // 判断是否直跳
            if (Boolean.TRUE.equals(cardLink.getDirectJump())) {
                // 直跳模式：直接302重定向到目标URL
                logger.info("✓ 直跳模式，重定向到: {}", longUrl);
                response.sendRedirect(longUrl);
            } else {
                // 卡片模式：显示精美的卡片页面
                logger.info("✓ 卡片模式，展示卡片页面: shortCode={}", shortCode);

                // 生成HTML内容
                String html = generateCardHtml(cardLink, longUrl, baseUrl);
                
                response.setContentType("text/html;charset=UTF-8");
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write(html);
            }

        } catch (IncorrectResultSizeDataAccessException e) {
            // 特殊处理：shortCode 对应多条记录
            logger.error("❌ 卡片数据异常：shortCode 对应多条记录，请检查数据库唯一约束. shortCode={}, message={}",
                    shortCode, e.getMessage(), e);
            handleError(response, "卡片配置异常：该短码存在多条记录，请联系管理员处理。");
        } catch (Exception e) {
            logger.error("❌ 处理卡片跳转失败: shortCode={}, 错误类型={}, 原因={}",
                shortCode, e.getClass().getSimpleName(), e.getMessage(), e);
            handleError(response, "卡片访问出错，请稍后重试");
        }
    }

    /**
     * 生成卡片HTML页面
     */
    private String generateCardHtml(CardLink cardLink, String longUrl, String baseUrl) {
        // 根据目标平台选择渐变色
        String gradientColors = getGradientByPlatform(cardLink.getTargetPlatform());
        String gradientClass = getGradientClass(cardLink.getTargetPlatform());
        String coverImageHtml = CardViewHelper.getCoverImageHtml(cardLink.getCoverImage(), cardLink.getTargetPlatform(), baseUrl);
        String cardTypeName = getCardTypeName(cardLink.getCardType());
        String createTime = cardLink.getCreateTime() != null ? cardLink.getCreateTime().toString().substring(0, 10) : "";
        String subtitle = cardLink.getSubtitle() != null ?
            "<p class=\"text-base sm:text-lg text-gray-600 mb-3\">" + cardLink.getSubtitle() + "</p>" : "";
        String description = cardLink.getDescription() != null ?
            "<p class=\"text-sm text-gray-500 leading-relaxed mb-4\">" + cardLink.getDescription() + "</p>" : "";

        // 使用 String.format 代替 formatted()，避免 %% 转义问题
        return String.format("""
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>%s - 卡片链接</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <style>
        @keyframes slideUp {
            from {
                opacity: 0;
                transform: translateY(30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        @keyframes pulse {
            0%%, 100%% {
                transform: scale(1);
            }
            50%% {
                transform: scale(1.05);
            }
        }
        
        body {
            background: %s;
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
        }
        
        .ticket-card {
            position: relative;
            animation: slideUp 0.6s ease-out;
        }
        
        .ticket-card::before,
        .ticket-card::after {
            content: '';
            position: absolute;
            left: 0;
            right: 0;
            height: 20px;
            background-image: radial-gradient(circle at 10px 0, transparent 10px, white 10px);
            background-size: 40px 20px;
            background-repeat: repeat-x;
        }
        
        .ticket-card::before {
            top: -10px;
        }
        
        .ticket-card::after {
            bottom: -10px;
            transform: rotate(180deg);
        }
        
        .ticket-left-edge {
            background-image: radial-gradient(circle at 0 10px, transparent 8px, white 8px);
            background-size: 20px 40px;
            background-repeat: repeat-y;
            background-position: left;
        }
        
        .ticket-right-edge {
            background-image: radial-gradient(circle at 100%% 10px, transparent 8px, white 8px);
            background-size: 20px 40px;
            background-repeat: repeat-y;
            background-position: right;
        }
        
        .dashed-divider {
            border-top: 2px dashed #e5e7eb;
            margin: 24px 0;
            position: relative;
        }
        
        .dashed-divider::before,
        .dashed-divider::after {
            content: '';
            position: absolute;
            top: -12px;
            width: 24px;
            height: 24px;
            background: %s;
            border-radius: 50%%;
        }
        
        .dashed-divider::before {
            left: -32px;
        }
        
        .dashed-divider::after {
            right: -32px;
        }
        
        .hover-lift {
            transition: all 0.3s ease;
        }
        
        .hover-lift:hover {
            transform: translateY(-4px);
            box-shadow: 0 20px 60px rgba(0,0,0,0.15);
        }
        
        .btn-gradient {
            background: %s;
            transition: all 0.3s ease;
        }
        
        .btn-gradient:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
        }
        
        .btn-gradient:active {
            transform: translateY(0);
        }
        
        .loading {
            animation: pulse 2s infinite;
        }
    </style>
</head>
<body class="min-h-screen flex items-center justify-center p-4 sm:p-6">
    <div class="w-full max-w-md">
        <div class="ticket-card ticket-left-edge ticket-right-edge bg-white rounded-2xl shadow-2xl overflow-hidden hover-lift">
            %s
            
            <div class="p-6 sm:p-8">
                <div class="flex items-center gap-2 mb-4">
                    <span class="inline-block px-4 py-1.5 bg-gradient-to-r %s text-white text-sm font-semibold rounded-full shadow-sm">
                        %s
                    </span>
                    <span class="text-xs text-gray-400">
                        %s
                    </span>
                </div>
                
                <h1 class="text-2xl sm:text-3xl font-bold text-gray-800 mb-3 leading-tight">
                    %s
                </h1>
                
                %s
                %s
                
                <div class="dashed-divider"></div>
                
                <div class="text-center mb-6">
                    <div class="inline-block p-4 bg-gray-50 rounded-xl">
                        <img src="%s/api/cards/%s/qrcode" 
                             alt="二维码" 
                             class="w-32 h-32 sm:w-40 sm:h-40"
                             onerror="this.src='data:image/svg+xml,<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"160\" height=\"160\"><rect width=\"160\" height=\"160\" fill=\"#f3f4f6\"/><text x=\"50%%\" y=\"50%%\" font-size=\"14\" fill=\"#999\" text-anchor=\"middle\" dy=\".3em\">二维码加载中...</text></svg>'">
                    </div>
                    <p class="text-sm text-gray-500 mt-3">📱 扫码访问或分享</p>
                </div>
                
                <a href="%s" 
                   class="block w-full py-4 text-center text-white text-lg font-bold rounded-xl btn-gradient mb-4"
                   onclick="recordClick()">
                    <span class="inline-flex items-center gap-2">
                        <span>🚀</span>
                        <span>立即访问</span>
                    </span>
                </a>
                
                <div class="grid grid-cols-2 gap-3">
                    <button onclick="copyLink()" 
                            class="flex items-center justify-center gap-2 px-4 py-3 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition font-medium">
                        <span>📋</span>
                        <span>复制链接</span>
                    </button>
                    <button onclick="shareCard()" 
                            class="flex items-center justify-center gap-2 px-4 py-3 bg-gray-100 text-gray-700 rounded-lg hover:bg-gray-200 transition font-medium">
                        <span>📤</span>
                        <span>分享</span>
                    </button>
                </div>
            </div>
        </div>
        
        <div class="text-center mt-4 text-white text-sm opacity-75">
            <p>💡 Powered by STAR·LINK</p>
        </div>
    </div>

    <script>
        function recordClick() {
            fetch('%s/api/cards/%s/share', { 
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                }
            }).catch(() => {});
        }
        
        function copyLink() {
            const link = '%s/c/%s';
            navigator.clipboard.writeText(link).then(() => {
                showToast('✓ 链接已复制到剪贴板！');
            }).catch(() => {
                const textarea = document.createElement('textarea');
                textarea.value = link;
                document.body.appendChild(textarea);
                textarea.select();
                try {
                    document.execCommand('copy');
                    showToast('✓ 链接已复制！');
                } catch (err) {
                    showToast('❌ 复制失败，请手动复制');
                }
                document.body.removeChild(textarea);
            });
        }
        
        function shareCard() {
            const shareData = {
                title: '%s',
                text: '%s',
                url: window.location.href
            };
            
            if (navigator.share) {
                navigator.share(shareData).catch(() => {
                    copyLink();
                });
            } else {
                copyLink();
            }
        }
        
        function showToast(message) {
            const toast = document.createElement('div');
            toast.className = 'fixed top-4 left-1/2 transform -translate-x-1/2 bg-gray-800 text-white px-6 py-3 rounded-lg shadow-lg z-50';
            toast.style.animation = 'slideUp 0.3s ease-out';
            toast.textContent = message;
            document.body.appendChild(toast);
            
            setTimeout(() => {
                toast.style.opacity = '0';
                toast.style.transition = 'opacity 0.3s';
                setTimeout(() => document.body.removeChild(toast), 300);
            }, 2000);
        }
        
        document.addEventListener('DOMContentLoaded', () => {
            const coverImage = document.querySelector('.cover-image');
            if (coverImage) {
                coverImage.addEventListener('error', function() {
                    this.style.display = 'none';
                });
            }
        });
    </script>
</body>
</html>
                """,
            // 1. 标题
            cardLink.getTitle(),
            // 2. body背景渐变
            gradientColors,
            // 3. 虚线分隔圆点背景
            gradientColors,
            // 4. 按钮背景渐变
            gradientColors,
            // 5. 封面图片HTML
            coverImageHtml,
            // 6. 徽章渐变类
            gradientClass,
            // 7. 卡片类型
            cardTypeName,
            // 8. 创建时间
            createTime,
            // 9. 标题
            cardLink.getTitle(),
            // 10. 副标题
            subtitle,
            // 11. 描述
            description,
            // 12. 二维码baseUrl
            baseUrl,
            // 13. 二维码shortCode
            cardLink.getShortCode(),
            // 14. 访问按钮链接
            longUrl,
            // 15. 记录分享baseUrl
            baseUrl,
            // 16. 记录分享shortCode
            cardLink.getShortCode(),
            // 17. 复制链接baseUrl
            baseUrl,
            // 18. 复制链接shortCode
            cardLink.getShortCode(),
            // 19. 分享标题
            cardLink.getTitle(),
            // 20. 分享描述
            cardLink.getDescription() != null ? cardLink.getDescription() : cardLink.getTitle()
        );
    }

    /**
     * 根据平台获取渐变色
     */
    private String getGradientByPlatform(String platform) {
        return CardViewHelper.getGradientByPlatform(platform);
    }

    /**
     * 根据平台获取Tailwind渐变类
     */
    private String getGradientClass(String platform) {
        return CardViewHelper.getGradientClass(platform);
    }

    /**
     * 获取卡片类型名称
     */
    private String getCardTypeName(String cardType) {
        return switch (cardType) {
            case "recruit" -> "社团招新";
            case "activity" -> "活动推广";
            default -> "通用卡片";
        };
    }

    /**
     * 处理错误
     */
    private void handleError(HttpServletResponse response, String message) {
        try {
            response.setContentType("text/html;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("""
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>STAR·LINK - 提示</title>
    <style>
        :root {
            color-scheme: light dark;
        }
        * {
            box-sizing: border-box;
        }
        body {
            margin: 0;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
            background: radial-gradient(circle at top, #1f2937 0, #020617 55%, #000 100%);
            color: #e5e7eb;
        }
        .card {
            width: 100%;
            max-width: 440px;
            padding: 32px 28px 26px;
            border-radius: 24px;
            background: rgba(15, 23, 42, 0.9);
            box-shadow:
                0 22px 70px rgba(15, 23, 42, 0.85),
                0 0 0 1px rgba(148, 163, 184, 0.12);
            backdrop-filter: blur(18px);
            position: relative;
            overflow: hidden;
        }
        .card::before {
            content: "";
            position: absolute;
            inset: -40%;
            background:
                radial-gradient(circle at 0% 0%, rgba(56, 189, 248, 0.28), transparent 55%),
                radial-gradient(circle at 100% 100%, rgba(168, 85, 247, 0.35), transparent 55%);
            opacity: 0.55;
            mix-blend-mode: screen;
            pointer-events: none;
        }
        .card-inner {
            position: relative;
            z-index: 1;
        }
        .badge {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 4px 12px;
            border-radius: 999px;
            font-size: 11px;
            letter-spacing: 0.08em;
            text-transform: uppercase;
            background: rgba(15, 23, 42, 0.75);
            color: #bfdbfe;
            border: 1px solid rgba(59, 130, 246, 0.5);
        }
        .badge-dot {
            width: 7px;
            height: 7px;
            border-radius: 999px;
            background: radial-gradient(circle at 30% 30%, #a5b4fc, #60a5fa);
            box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.3);
        }
        .title {
            margin: 18px 0 8px;
            font-size: 22px;
            line-height: 1.25;
            font-weight: 700;
            color: #f9fafb;
        }
        .subtitle {
            font-size: 13px;
            color: #9ca3af;
            margin-bottom: 22px;
        }
        .message-box {
            padding: 14px 14px 14px 14px;
            border-radius: 16px;
            background: rgba(15, 23, 42, 0.85);
            border: 1px solid rgba(148, 163, 184, 0.45);
            font-size: 14px;
            line-height: 1.6;
            color: #e5e7eb;
        }
        .message-title {
            font-weight: 600;
            margin-bottom: 4px;
            display: flex;
            align-items: center;
            gap: 6px;
            color: #f97373;
        }
        .message-title-icon {
            width: 18px;
            height: 18px;
            border-radius: 999px;
            background: radial-gradient(circle at 30% 30%, #fecaca, #f87171);
            display: inline-flex;
            align-items: center;
            justify-content: center;
            font-size: 13px;
            color: #111827;
        }
        .message-body {
            font-size: 13px;
            color: #e5e7eb;
        }
        .footer {
            margin-top: 22px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 11px;
            color: #6b7280;
        }
        .brand {
            display: flex;
            align-items: center;
            gap: 6px;
        }
        .brand-mark {
            width: 18px;
            height: 18px;
            border-radius: 999px;
            background:
                radial-gradient(circle at 30% 30%, #fcd34d, #fb7185),
                radial-gradient(circle at 70% 70%, #38bdf8, #6366f1);
            box-shadow: 0 0 18px rgba(129, 140, 248, 0.85);
        }
        .brand-text {
            letter-spacing: 0.14em;
            text-transform: uppercase;
        }
        .hint {
            text-align: right;
        }
        @media (max-width: 480px) {
            .card {
                padding: 24px 18px 18px;
                border-radius: 20px;
            }
            .title {
                font-size: 19px;
            }
            .message-box {
                font-size: 13px;
            }
        }
    </style>
</head>
<body>
    <div class="card">
        <div class="card-inner">
            <div class="badge">
                <span class="badge-dot"></span>
                <span>Link Notice</span>
            </div>
            <h1 class="title">链接暂时无法访问</h1>
            <div class="subtitle">我们检测到该卡片配置存在异常，暂时无法为你打开目标页面。</div>
            <div class="message-box">
                <div class="message-title">
                    <span class="message-title-icon">!</span>
                    <span>提示信息</span>
                </div>
                <div class="message-body">%s</div>
            </div>
            <div class="footer">
                <div class="brand">
                    <div class="brand-mark"></div>
                    <div class="brand-text">Star·Link</div>
                </div>
                <div class="hint">
                    <div>请稍后重试，或联系分享者/管理员</div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
                """.formatted(message));
        } catch (IOException e) {
            logger.error("写入错误响应失败: {}", e.getMessage());
        }
    }
}

