package src.main.java.com.cherrysigma.practise.dto.slk;

import src.main.java.com.cherrysigma.practise.model.Link;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Link 实体与 DTO 转换器
 *
 * 职责：
 * 1. Link -> CreateLinkResponse
 * 2. Link -> LinkDetailResponse
 * 3. 批量转换
 *
 * 优势：
 * - 单一职责：专注于对象转换
 * - 便于测试：可以单独测试转换逻辑
 * - 易于维护：转换规则集中管理
 */
@Component
public class LinkDtoMapper {

    /**
     * Link -> CreateLinkResponse
     */
    public CreateLinkResponse toCreateResponse(Link link, String baseUrl) {
        return CreateLinkResponse.fromLink(link, baseUrl);
    }

    /**
     * Link -> LinkDetailResponse
     */
    public LinkDetailResponse toDetailResponse(Link link, String baseUrl) {
        return LinkDetailResponse.fromLink(link, baseUrl);
    }

    /**
     * 批量转换 Link -> LinkDetailResponse
     */
    public List<LinkDetailResponse> toDetailResponseList(List<Link> links, String baseUrl) {
        return links.stream()
                .map(link -> toDetailResponse(link, baseUrl))
                .collect(Collectors.toList());
    }
}
