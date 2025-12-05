package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {
    User selectById(Integer id);
    User selectByUsername(String username);
    User selectByEmail(String email);
    User selectByPhone(String phone);
    Integer insert(User user);
    Integer updateById(User user);
    Integer updateEmailVerified(@Param("userId") Integer userId, @Param("verified") Boolean verified);
    Integer updatePhoneVerified(@Param("userId") Integer userId, @Param("verified") Boolean verified);
    Integer updateIdentityVerified(@Param("userId") Integer userId, @Param("verified") Boolean verified);
    User selectByIdentityCard(String identityCard);
    String findNameById(Integer userId);
    String selectNameById(Integer userId);
    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

}