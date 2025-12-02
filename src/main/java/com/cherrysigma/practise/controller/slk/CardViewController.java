package com.cherrysigma.practise.controller.slk;

import com.cherrysigma.practise.model.CardLink;
import com.cherrysigma.practise.service.card.CardLinkService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;

/**
 * 卡片视图控制器
 * 处理卡片跳转页面的显示和直跳逻辑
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
        
        try {
            // 获取卡片信息
            CardLink cardLink = cardLinkService.getCardByShortCode(shortCode);
            String longUrl = cardLinkService.getCardLongUrl(shortCode);

            // 记录访问
            cardLinkService.recordCardAccess(shortCode);

            // 判断是否直跳
            if (Boolean.TRUE.equals(cardLink.getDirectJump())) {
                // 直跳模式：直接302重定向到目标URL
                // 用户点击短链接或扫描二维码后，立即跳转到QQ群/微信/学习通等
                logger.info("直跳模式，直接重定向到目标URL: {}", longUrl);
                response.sendRedirect(longUrl);
            } else {
                // 卡片模式：显示精美的卡片页面
                // 展示卡片信息、二维码、分享按钮等，用户点击"立即访问"后跳转
                logger.info("卡片模式，显示卡片页面: shortCode={}", shortCode);
                
                // 生成HTML内容
                String html = generateCardHtml(cardLink, longUrl, baseUrl);
                
                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().write(html);
            }

        } catch (Exception e) {
            logger.error("处理卡片跳转失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            handleError(response, "卡片不存在或已失效");
        }
    }

    /**
     * 生成卡片HTML页面
     */
    private String generateCardHtml(CardLink cardLink, String longUrl, String baseUrl) {
        // 根据目标平台选择渐变色
        String gradientColors = getGradientByPlatform(cardLink.getTargetPlatform());

        return """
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
        
        /* 票券打孔效果 */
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
        
        /* 侧边打孔 */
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
        
        /* 虚线分隔 */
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
        
        /* 加载动画 */
        .loading {
            animation: pulse 2s infinite;
        }
    </style>
</head>
<body class="min-h-screen flex items-center justify-center p-4 sm:p-6">
    <div class="w-full max-w-md">
        <!-- 票券样式卡片 -->
        <div class="ticket-card ticket-left-edge ticket-right-edge bg-white rounded-2xl shadow-2xl overflow-hidden hover-lift">
            <!-- 封面图片区域 -->
            %s
            
            <!-- 内容区域 -->
            <div class="p-6 sm:p-8">
                <!-- 标签徽章 -->
                <div class="flex items-center gap-2 mb-4">
                    <span class="inline-block px-4 py-1.5 bg-gradient-to-r %s text-white text-sm font-semibold rounded-full shadow-sm">
                        %s
                    </span>
                    <span class="text-xs text-gray-400">
                        %s
                    </span>
                </div>
                
                <!-- 标题 -->
                <h1 class="text-2xl sm:text-3xl font-bold text-gray-800 mb-3 leading-tight">
                    %s
                </h1>
                
                <!-- 副标题 -->
                %s
                
                <!-- 描述 -->
                %s
                
                <!-- 虚线分隔 -->
                <div class="dashed-divider"></div>
                
                <!-- 二维码区域 -->
                <div class="text-center mb-6">
                    <div class="inline-block p-4 bg-gray-50 rounded-xl">
                        <img src="%s/api/cards/%s/qrcode" 
                             alt="二维码" 
                             class="w-32 h-32 sm:w-40 sm:h-40"
                             onerror="this.src='data:image/svg+xml,<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"160\" height=\"160\"><rect width=\"160\" height=\"160\" fill=\"%%23f3f4f6\"/><text x=\"50%%\" y=\"50%%\" font-size=\"14\" fill=\"%%23999\" text-anchor=\"middle\" dy=\".3em\">二维码加载中...</text></svg>'">
                    </div>
                    <p class="text-sm text-gray-500 mt-3">📱 扫码访问或分享</p>
                </div>
                
                <!-- 访问按钮 -->
                <a href="%s" 
                   class="block w-full py-4 text-center text-white text-lg font-bold rounded-xl btn-gradient mb-4"
                   onclick="recordClick()">
                    <span class="inline-flex items-center gap-2">
                        <span>🚀</span>
                        <span>立即访问</span>
                    </span>
                </a>
                
                <!-- 分享按钮 -->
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
        
        <!-- 底部提示 -->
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
                // 降级方案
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
        
        // 图片加载失败处理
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
                """.formatted(
            cardLink.getTitle(),
            gradientColors,
            gradientColors,
            gradientColors,
            // 封面图片 - 使用辅助类处理，支持jar包部署
            CardViewHelper.getCoverImageHtml(cardLink.getCoverImage(), cardLink.getTargetPlatform(), baseUrl),
            // 徽章渐变
            CardViewHelper.getGradientClass(cardLink.getTargetPlatform()),
            // 卡片类型
            getCardTypeName(cardLink.getCardType()),
            // 创建时间（格式化）
            cardLink.getCreateTime() != null ?
                cardLink.getCreateTime().toString().substring(0, 10) : "",
            // 标题
            cardLink.getTitle(),
            // 副标题
            cardLink.getSubtitle() != null ?
                "<p class=\"text-base sm:text-lg text-gray-600 mb-3\">" + cardLink.getSubtitle() + "</p>" : "",
            // 描述
            cardLink.getDescription() != null ?
                "<p class=\"text-sm text-gray-500 leading-relaxed mb-4\">" + cardLink.getDescription() + "</p>" : "",
            // 二维码
            baseUrl,
            cardLink.getShortCode(),
            // 访问按钮
            longUrl,
            // 记录分享
            baseUrl,
            cardLink.getShortCode(),
            // 复制链接
            baseUrl,
            cardLink.getShortCode(),
            // 分享数据
            cardLink.getTitle(),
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
    <title>错误</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f5f5f5;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
            margin: 0;
        }
        .error-container {
            text-align: center;
            background: white;
            padding: 40px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .error-title {
            font-size: 24px;
            color: #e74c3c;
            margin-bottom: 10px;
        }
        .error-message {
            font-size: 16px;
            color: #666;
        }
    </style>
</head>
<body>
    <div class="error-container">
        <div class="error-title">❌ 出错了</div>
        <div class="error-message">%s</div>
    </div>
</body>
</html>
                """.formatted(message));
        } catch (IOException e) {
            logger.error("写入错误响应失败: {}", e.getMessage());
        }
    }
}

