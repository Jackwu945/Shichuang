package src.main.java.com.cherrysigma.practise.controller.slk;

import src.main.java.com.cherrysigma.practise.dto.slk.ApiResponse;
import src.main.java.com.cherrysigma.practise.dto.slk.CardLinkResponse;
import src.main.java.com.cherrysigma.practise.dto.slk.CreateCardLinkRequest;
import src.main.java.com.cherrysigma.practise.model.CardLink;
import com.cherrysigma.practise.service.slk.card.CardLinkService;
import com.cherrysigma.practise.service.image.ImageUploadService;
import com.cherrysigma.practise.service.qrcode.QRCodeService;
import src.main.java.com.cherrysigma.practise.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 卡片链接控制器
 * 处理卡片链接的创建、查询、删除以及图片上传等功能
 */
@RestController
@RequestMapping("/api/cards")
public class CardLinkController {

    private static final Logger logger = LoggerFactory.getLogger(CardLinkController.class);

    @Autowired
    private CardLinkService cardLinkService;

    @Autowired
    private ImageUploadService imageUploadService;

    @Autowired
    private QRCodeService qrCodeService;

    @Value("${server.base-url:http://tkg.su}")
    private String baseUrl;

    /**
     * 创建卡片链接
     * POST /api/cards
     */
    @PostMapping
    public ApiResponse<CardLinkResponse> createCardLink(@RequestBody CreateCardLinkRequest request) {
        try {
            // 参数验证
            if (request.getLongUrl() == null || request.getLongUrl().trim().isEmpty()) {
                return ApiResponse.error("长链接不能为空");
            }
            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                return ApiResponse.error("卡片标题不能为空");
            }

            // 设置默认值
            if (request.getUseDefaultImage() == null) {
                request.setUseDefaultImage(false);
            }
            if (request.getDirectJump() == null) {
                request.setDirectJump(false);
            }
            if (request.getCardType() == null) {
                request.setCardType("general");
            }
            if (request.getTargetPlatform() == null) {
                request.setTargetPlatform("other");
            }
            if (request.getCreatedBy() == null) {
                request.setCreatedBy("default_user");
            }

            // 创建卡片链接
            CardLink cardLink = cardLinkService.createCardLink(
                request.getLongUrl(),
                request.getTitle(),
                request.getSubtitle(),
                request.getDescription(),
                request.getCoverImage(),
                request.getUseDefaultImage(),
                request.getDirectJump(),
                request.getCardType(),
                request.getTargetPlatform(),
                request.getCreatedBy(),
                request.getRemarks()
            );

            // 获取长链接
            String longUrl = cardLinkService.getCardLongUrl(cardLink.getShortCode());

            CardLinkResponse response = CardLinkResponse.fromCardLink(cardLink, baseUrl, longUrl);
            logger.info("卡片链接创建成功: shortCode={}", cardLink.getShortCode());
            return ApiResponse.success(response);

        } catch (Exception e) {
            logger.error("创建卡片链接失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建卡片链接失败: " + e.getMessage());
        }
    }

    /**
     * 上传卡片封面图片
     * POST /api/cards/upload-image
     */
    @PostMapping("/upload-image")
    public ApiResponse<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = imageUploadService.uploadImage(file);
            logger.info("图片上传成功: {}", imageUrl);
            return ApiResponse.success(imageUrl);
        } catch (Exception e) {
            logger.error("图片上传失败: {}", e.getMessage(), e);
            return ApiResponse.error("图片上传失败: " + e.getMessage());
        }
    }

    /**
     * 获取卡片详情
     * GET /api/cards/{shortCode}
     */
    @GetMapping("/{shortCode}")
    public ApiResponse<CardLinkResponse> getCardDetail(@PathVariable String shortCode) {
        try {
            CardLink cardLink = cardLinkService.getCardByShortCode(shortCode);
            String longUrl = cardLinkService.getCardLongUrl(shortCode);
            CardLinkResponse response = CardLinkResponse.fromCardLink(cardLink, baseUrl, longUrl);
            return ApiResponse.success(response);
        } catch (Exception e) {
            logger.error("查询卡片失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户的所有卡片（基于 Token）
     * GET /api/cards/my
     */
    @GetMapping("/my")
    public ApiResponse<List<CardLinkResponse>> getMyCards(HttpServletRequest request) {
        try {
            String username = getUsernameFromRequest(request);
            List<CardLink> cards = cardLinkService.getUserCards(username);
            List<CardLinkResponse> responses = cards.stream()
                .map(card -> {
                    String longUrl = cardLinkService.getCardLongUrl(card.getShortCode());
                    return CardLinkResponse.fromCardLink(card, baseUrl, longUrl);
                })
                .collect(Collectors.toList());
            logger.info("查询用户卡片成功: username={}, count={}", username, responses.size());
            return ApiResponse.success(responses);
        } catch (Exception e) {
            logger.error("查询当前用户卡片失败: 原因={}", e.getMessage());
            return ApiResponse.error("查询失败: " + e.getMessage());
        }
    }

    /**
     * 删除卡片
     * DELETE /api/cards/{shortCode}
     */
    @DeleteMapping("/{shortCode}")
    public ApiResponse<Void> deleteCard(@PathVariable String shortCode) {
        try {
            cardLinkService.deleteCard(shortCode);
            logger.info("卡片删除成功: shortCode={}", shortCode);
            return ApiResponse.success();
        } catch (Exception e) {
            logger.error("删除卡片失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 生成二维码
     * GET /api/cards/{shortCode}/qrcode
     */
    @GetMapping("/{shortCode}/qrcode")
    public void getQRCode(
            @PathVariable String shortCode,
            HttpServletResponse response) {
        try {
            // 生成二维码内容
            String url = baseUrl + "/c/" + shortCode;
            byte[] qrCodeBytes = qrCodeService.generateQRCodeBytes(url);

            // 设置响应头
            response.setContentType(MediaType.IMAGE_PNG_VALUE);
            response.setContentLength(qrCodeBytes.length);
            response.getOutputStream().write(qrCodeBytes);
            response.getOutputStream().flush();

        } catch (Exception e) {
            logger.error("生成二维码失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 记录卡片分享
     * POST /api/cards/{shortCode}/share
     */
    @PostMapping("/{shortCode}/share")
    public ApiResponse<Void> recordShare(@PathVariable String shortCode) {
        try {
            cardLinkService.recordCardShare(shortCode);
            return ApiResponse.success();
        } catch (Exception e) {
            logger.error("记录分享失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error("记录分享失败");
        }
    }

    /**
     * 从请求中获取用户名
     * 从 JWT Token 中解析
     */
    private String getUsernameFromRequest(HttpServletRequest request) {
        String token = getTokenFromRequest(request);
        if (token == null) {
            throw new IllegalArgumentException("未找到有效的 Token");
        }
        return JwtUtil.validateToken(token).getUsername();
    }

    /**
     * 从请求头中提取 Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
