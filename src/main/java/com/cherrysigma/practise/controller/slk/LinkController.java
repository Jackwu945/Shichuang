package src.main.java.com.cherrysigma.practise.controller.slk;

import com.cherrysigma.practise.dto.slk.*;
import src.main.java.com.cherrysigma.practise.model.Link;
import com.cherrysigma.practise.service.slk.impl.LinkServiceImpl;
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

import java.util.List;

/**
 * 短链接控制器
 * 
 * 职责：
 * 1. 处理短链接CRUD请求（调用Facade）
 * 2. 从 Token 中获取当前用户信息
 *
 * 使用简化的服务层，不再使用复杂的设计模式
 */
@RestController
@RequestMapping("/api/links")
public class LinkController {
    
    private static final Logger logger = LoggerFactory.getLogger(LinkController.class);
    
    @Autowired
    private LinkServiceImpl linkService;

    @Autowired
    private LinkDtoMapper dtoMapper;

    @Autowired
    private QRCodeService qrCodeService;

    @Value("${server.base-url:http://tkg.su}")
    private String baseUrl;
    
    // ==================== 短链接CRUD接口 ====================
    
    /**
     * 创建短链接
     * POST /api/links
     */
    @PostMapping
    public ApiResponse<CreateLinkResponse> createLink(
            @RequestBody CreateLinkRequest request,
            HttpServletRequest httpRequest) {
        try {
            // 从 Token 获取当前用户
            String currentUser = getUsernameFromRequest(httpRequest);

            if (request.getLongUrl() == null || request.getLongUrl().trim().isEmpty()) {
                return ApiResponse.error("长链接URL不能为空");
            }
            
            String strategy = request.getStrategy() != null ? request.getStrategy() : "random";
            
            // 使用 Token 中的用户名作为 createdBy
            Link link = linkService.createShortLink(
                request.getLongUrl(),
                strategy,
                currentUser,  // 从 Token 获取
                request.getDescription(),
                request.getExpireTime(),
                request.getPassword(),
                request.getIpLimit()
            );
            
            CreateLinkResponse response = dtoMapper.toCreateResponse(link, baseUrl);
            logger.info("用户 {} 创建短链接成功: shortCode={}", currentUser, link.getShortCode());
            return ApiResponse.success(response);
            
        } catch (IllegalArgumentException e) {
            logger.warn("创建短链接失败: {}", e.getMessage());
            return ApiResponse.error(401, e.getMessage());
        } catch (Exception e) {
            logger.error("创建短链接失败: {}", e.getMessage(), e);
            return ApiResponse.error("创建短链接失败: " + e.getMessage());
        }
    }
    
    /**
     * 查询短链接详情
     * GET /api/links/{shortCode}
     */
    @GetMapping("/{shortCode}")
    public ApiResponse<LinkDetailResponse> getLinkDetail(
            @PathVariable String shortCode,
            HttpServletRequest httpRequest) {
        try {
            String currentUser = getUsernameFromRequest(httpRequest);

            Link link = linkService.getShortLink(shortCode);

            // 验证权限：只能查看自己创建的短链接
            if (!link.getCreatedBy().equals(currentUser)) {
                return ApiResponse.error(403, "无权访问此短链接");
            }

            LinkDetailResponse response = dtoMapper.toDetailResponse(link, baseUrl);
            return ApiResponse.success(response);
        } catch (IllegalArgumentException e) {
            logger.warn("查询短链接失败: {}", e.getMessage());
            return ApiResponse.error(401, e.getMessage());
        } catch (Exception e) {
            logger.error("查询短链接失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }

    /**
     * 获取短链接的二维码
     * GET /api/links/{shortCode}/qrcode
     */
    @GetMapping("/{shortCode}/qrcode")
    public void getQRCode(
            @PathVariable String shortCode,
            HttpServletResponse response) {
        try {
            // 生成二维码内容
            String url = baseUrl + "/r/" + shortCode;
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
     * 更新短链接
     * PUT /api/links/{shortCode}
     */
    @PutMapping("/{shortCode}")
    public ApiResponse<LinkDetailResponse> updateLink(
            @PathVariable String shortCode,
            @RequestBody UpdateLinkRequest request,
            HttpServletRequest httpRequest) {
        try {
            String currentUser = getUsernameFromRequest(httpRequest);

            // 验证权限
            Link existingLink = linkService.getShortLink(shortCode);
            if (!existingLink.getCreatedBy().equals(currentUser)) {
                return ApiResponse.error(403, "无权修改此短链接");
            }

            Link link = linkService.updateShortLink(
                shortCode,
                request.getDescription(),
                request.getExpireTime(),
                request.getPassword(),
                request.getIpLimit()
            );
            LinkDetailResponse response = dtoMapper.toDetailResponse(link, baseUrl);
            logger.info("用户 {} 更新短链接成功: shortCode={}", currentUser, shortCode);
            return ApiResponse.success(response);
        } catch (IllegalArgumentException e) {
            logger.warn("更新短链接失败: {}", e.getMessage());
            return ApiResponse.error(401, e.getMessage());
        } catch (Exception e) {
            logger.error("更新短链接失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 删除短链接（软删除）
     * DELETE /api/links/{shortCode}
     */
    @DeleteMapping("/{shortCode}")
    public ApiResponse<Void> deleteLink(
            @PathVariable String shortCode,
            HttpServletRequest httpRequest) {
        try {
            String currentUser = getUsernameFromRequest(httpRequest);

            // 验证权限
            Link existingLink = linkService.getShortLink(shortCode);
            if (!existingLink.getCreatedBy().equals(currentUser)) {
                return ApiResponse.error(403, "无权删除此短链接");
            }

            linkService.deleteShortLink(shortCode);
            logger.info("用户 {} 删除短链接成功: shortCode={}", currentUser, shortCode);
            return ApiResponse.success();
        } catch (IllegalArgumentException e) {
            logger.warn("删除短链接失败: {}", e.getMessage());
            return ApiResponse.error(401, e.getMessage());
        } catch (Exception e) {
            logger.error("删除短链接失败: shortCode={}, 原因={}", shortCode, e.getMessage());
            return ApiResponse.error(e.getMessage());
        }
    }
    
    /**
     * 查询当前用户的所有短链接
     * GET /api/links/user/me
     */
    @GetMapping("/user/me")
    public ApiResponse<List<LinkDetailResponse>> getMyLinks(HttpServletRequest httpRequest) {
        try {
            String currentUser = getUsernameFromRequest(httpRequest);

            List<Link> links = linkService.getLinksByCreatedBy(currentUser);
            List<LinkDetailResponse> responses = dtoMapper.toDetailResponseList(links, baseUrl);
            return ApiResponse.success(responses);
        } catch (IllegalArgumentException e) {
            logger.warn("查询用户短链接失败: {}", e.getMessage());
            return ApiResponse.error(401, e.getMessage());
        } catch (Exception e) {
            logger.error("查询用户短链接失败: 原因={}", e.getMessage());
            return ApiResponse.error("查询失败");
        }
    }

    /**
     * 获取有短链接但没有卡片的记录（用于补充卡片信息）
     * GET /api/links/without-cards
     */
    @GetMapping("/without-cards")
    public ApiResponse<List<LinkDetailResponse>> getLinksWithoutCards(HttpServletRequest httpRequest) {
        try {
            String currentUser = getUsernameFromRequest(httpRequest);

            // 获取无卡片的短链接
            List<Link> links = linkService.getLinksWithoutCards(currentUser);
            List<LinkDetailResponse> responses = dtoMapper.toDetailResponseList(links, baseUrl);

            logger.info("用户 {} 查询到 {} 个无卡片的短链接", currentUser, responses.size());
            return ApiResponse.success(responses);
        } catch (IllegalArgumentException e) {
            logger.warn("查询无卡片短链接失败: {}", e.getMessage());
            return ApiResponse.error(401, e.getMessage());
        } catch (Exception e) {
            logger.error("查询无卡片短链接失败: 原因={}", e.getMessage());
            return ApiResponse.error("查询失败");
        }
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 从请求中提取并验证 Token，返回用户名
     */
    private String getUsernameFromRequest(HttpServletRequest request) {
        String token = getTokenFromRequest(request);
        if (token == null) {
            throw new IllegalArgumentException("未找到有效的 Token");
        }

        // 直接使用 JwtUtil 验证 Token 并获取用户名
        JwtUtil.Claims claims = JwtUtil.validateToken(token);
        return claims.getUsername();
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

    // ==================== 异常处理 ====================

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception e) {
        logger.error("系统异常: {}", e.getMessage(), e);
        return ApiResponse.error(500, "系统繁忙，请稍后再试");
    }
}
