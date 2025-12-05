package src.main.java.com.cherrysigma.practise.controller.slk;

/**
 * 卡片视图辅助类
 * 处理图片URL和HTML生成
 */
public class CardViewHelper {

    /**
     * 获取封面图片HTML
     * 如果是默认图片路径，直接使用Base64内嵌SVG
     * 如果是自定义图片，使用外部URL
     */
    public static String getCoverImageHtml(String coverImage, String targetPlatform, String baseUrl) {
        if (coverImage == null || coverImage.trim().isEmpty()) {
            // 没有封面图，显示默认背景
            return getDefaultBackgroundHtml(targetPlatform);
        }
        
        // 检查是否是默认图片路径
        if (coverImage.startsWith("/images/default/")) {
            // 默认图片通过 DefaultImageController 从 OSS 获取
            String imageUrl = baseUrl + coverImage;
            String fallbackHtml = getDefaultBackgroundHtml(targetPlatform).replace("\"", "&quot;");
            return String.format(
                "<div class=\"relative h-48 sm:h-56 overflow-hidden\"><img src=\"%s\" alt=\"封面\" class=\"cover-image w-full h-full object-cover\" onerror=\"this.parentElement.innerHTML='%s'\"></div>",
                imageUrl,
                fallbackHtml
            );
        }
        
        // 自定义图片，使用完整URL（可能是 OSS 的公开 URL）
        String imageUrl = getFullImageUrl(coverImage, baseUrl);
        return String.format(
            "<div class=\"relative h-48 sm:h-56 overflow-hidden\"><img src=\"%s\" alt=\"封面\" class=\"cover-image w-full h-full object-cover\" onerror=\"this.parentElement.style.display='none'\"></div>",
            imageUrl
        );
    }
    
    /**
     * 获取默认背景HTML（渐变色+图标）
     */
    private static String getDefaultBackgroundHtml(String targetPlatform) {
        String gradientClass = getGradientClass(targetPlatform);
        return String.format(
            "<div class=\"h-48 sm:h-56 bg-gradient-to-br %s flex items-center justify-center\"><div class=\"text-6xl\">🎨</div></div>",
            gradientClass
        );
    }
    
    /**
     * 获取完整的图片URL
     */
    private static String getFullImageUrl(String imagePath, String baseUrl) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return "";
        }
        
        // 如果已经是完整URL，直接返回
        if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
            return imagePath;
        }
        
        // 相对路径，拼接baseUrl
        String cleanBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String cleanImagePath = imagePath.startsWith("/") ? imagePath : "/" + imagePath;
        
        return cleanBaseUrl + cleanImagePath;
    }
    
    /**
     * 根据平台获取Tailwind渐变类
     */
    public static String getGradientClass(String platform) {
        return switch (platform != null ? platform : "other") {
            case "qq" -> "from-cyan-400 to-pink-500";
            case "wechat" -> "from-green-400 to-lime-400";
            case "xuexitong" -> "from-blue-400 to-cyan-400";
            default -> "from-purple-500 to-indigo-600";
        };
    }
    
    /**
     * 根据平台获取CSS渐变色
     */
    public static String getGradientByPlatform(String platform) {
        return switch (platform != null ? platform : "other") {
            case "qq" -> "linear-gradient(135deg, #12c2e9 0%, #c471ed 50%, #f64f59 100%)";
            case "wechat" -> "linear-gradient(135deg, #56ab2f 0%, #a8e063 100%)";
            case "xuexitong" -> "linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)";
            default -> "linear-gradient(135deg, #667eea 0%, #764ba2 100%)";
        };
    }
}
