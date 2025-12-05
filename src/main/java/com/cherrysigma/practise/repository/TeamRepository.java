package src.main.java.com.cherrysigma.practise.repository;

import src.main.java.com.cherrysigma.practise.model.Team;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends MongoRepository<Team, String> {
    List<Team> findByOwnerId(String ownerId);
    List<Team> findByMembersContaining(String username);
}

