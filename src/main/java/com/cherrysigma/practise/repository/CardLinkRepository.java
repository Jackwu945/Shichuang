package src.main.java.com.cherrysigma.practise.repository;

import src.main.java.com.cherrysigma.practise.model.CardLink;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 卡片链接数据访问层
 */
@Repository
public interface CardLinkRepository extends MongoRepository<CardLink, String> {

    /**
     * 根据短链接编码查找卡片
     */
    Optional<CardLink> findByShortCode(String shortCode);

    /**
     * 根据创建者查找所有卡片
     */
    List<CardLink> findByCreatedBy(String createdBy);

    /**
     * 根据卡片类型查找
     */
    List<CardLink> findByCardType(String cardType);

    /**
     * 根据目标平台查找
     */
    List<CardLink> findByTargetPlatform(String targetPlatform);

    /**
     * 删除短链接编码对应的卡片
     */
    void deleteByShortCode(String shortCode);
}

