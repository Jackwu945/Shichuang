package src.main.java.com.cherrysigma.practise.service;

import src.main.java.com.cherrysigma.practise.dao.UserMapper;
import src.main.java.com.cherrysigma.practise.dto.LoginDTO;
import src.main.java.com.cherrysigma.practise.dto.RegistrationDTO;
import src.main.java.com.cherrysigma.practise.entity.User;
import src.main.java.com.cherrysigma.practise.exception.BusinessException;
import src.main.java.com.cherrysigma.practise.util.JwtUtil;
import src.main.java.com.cherrysigma.practise.util.PasswordUtil;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SmsService smsService;

    public User getUserById(Integer id) {
        return userMapper.selectById(id);
    }
    public User getUserByName(String username) {
        return userMapper.selectByUsername(username);
    }

    @Transactional
    public User register(RegistrationDTO registrationDTO) {
        // 查询是否已经存在
        if (userMapper.selectByUsername(registrationDTO.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }

        // 根据识别号进行身份验证
        User user_stat = userMapper.selectByIdentityCard(registrationDTO.getIdentityCard());
        if (user_stat == null) {
            throw new BusinessException("认证失败，请联系管理员");
        }


        // 检查手机号
        if (registrationDTO.getPhone() != null && userMapper.selectByPhone(registrationDTO.getPhone()) != null) {
            throw new BusinessException("手机号已被注册");
        }

        System.out.println(registrationDTO.getIdentityCard());

        // 创建新用户
        User user = new User();
        user.setUsername(registrationDTO.getUsername());
        user.setEmail(registrationDTO.getEmail());
        user.setPhone(registrationDTO.getPhone());
        user.setIdentityCard(registrationDTO.getIdentityCard());
        user.setRole(user_stat.getRole());
        user.setEmailVerified(false);
        user.setPhoneVerified(false);
        user.setIdentityVerified(true); // Identity is already verified for registration above
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        // 生成salt和哈希密码
        String salt = UUID.randomUUID().toString();
        user.setSalt(salt);
        user.setPassword(PasswordUtil.hash(registrationDTO.getPassword(), salt));

        // 操作数据库，插入新用户
        userMapper.insert(user);

        // 预留功能： 发送验证邮件和短信
        sendVerificationEmail(user);
        if (user.getPhone() != null) {
            sendVerificationSms(user);
        }

        return user;
    }

    public String login(LoginDTO loginDTO) {
        User user = null;

        // Try to find user by username or email
        if (loginDTO.getLoginName().contains("@")) {
            user = userMapper.selectByEmail(loginDTO.getLoginName());
        } else {
            user = userMapper.selectByUsername(loginDTO.getLoginName());
        }

        // Check if user exists
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // Check if user is enabled
        if (!user.getEnabled()) {
            throw new BusinessException("账号已被禁用");
        }

        // Verify password
        if (!PasswordUtil.verify(loginDTO.getPassword(), user.getPassword(), user.getSalt())) {
            throw new BusinessException("密码错误");
        }

        try {
            // Update last login time and updatedAt
            LocalDateTime now = LocalDateTime.now();
            user.setLastLogin(now);
            user.setUpdatedAt(now);  // Add this line to update the updated_at field
            userMapper.updateById(user);
            user.setLastLogin(LocalDateTime.now());
            userMapper.updateById(user);
        }
        catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException("更新登录时间失败");
        }

// Generate JWT token
        long expirationMillis = loginDTO.getRememberMe() != null && loginDTO.getRememberMe()
                ? 30L * 24 * 60 * 60 * 1000  // 30 days in milliseconds
                : 24 * 60 * 60 * 1000;       // 1 day in milliseconds
        return JwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole(), expirationMillis);
    }

    public void verifyEmail(Integer userId, String code) {
        // Verify email code
        if (emailService.verifyCode(userId, code)) {
            userMapper.updateEmailVerified(userId, true);
        } else {
            throw new BusinessException("验证码无效或已过期");
        }
    }

    public User updateUserAvatar(Integer userId, String avatarUrl) {
        // Get current user data
        User existingUser = userMapper.selectById(userId);

        if (existingUser == null) {
            throw new BusinessException("用户不存在");
        }

        // Update avatar
        existingUser.setAvatarUrl(avatarUrl);
        existingUser.setUpdatedAt(LocalDateTime.now());

        // Save to database
        userMapper.updateById(existingUser);

        // Return fresh copy from DB to ensure callers get persisted values
        return userMapper.selectById(userId);
    }

    @Transactional
    public User updateUser(Integer userId, User updatedUser) {
        // Get current user data
        User existingUser = userMapper.selectById(userId);

        if (existingUser == null) {
            throw new BusinessException("用户不存在");
        }

        boolean changed = false;

        // Update username if provided
        if (updatedUser.getUsername() != null && !updatedUser.getUsername().equals(existingUser.getUsername())) {
            // Check if username is already taken by another user
            User userWithSameUsername = userMapper.selectByUsername(updatedUser.getUsername());
            if (userWithSameUsername != null && !userWithSameUsername.getId().equals(userId)) {
                throw new BusinessException("用户名已被使用");
            }
            existingUser.setUsername(updatedUser.getUsername());
            changed = true;
        }

        // Update email if provided
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(existingUser.getEmail())) {
            // Check if email is already taken by another user
            User userWithSameEmail = userMapper.selectByEmail(updatedUser.getEmail());
            if (userWithSameEmail != null && !userWithSameEmail.getId().equals(userId)) {
                throw new BusinessException("邮箱已被使用");
            }
            existingUser.setEmail(updatedUser.getEmail());
            existingUser.setEmailVerified(false); // Reset verification status
            changed = true;

            // Send verification email for the new address
            sendVerificationEmail(existingUser);
        }

        // Update phone if provided
        if (updatedUser.getPhone() != null && !updatedUser.getPhone().equals(existingUser.getPhone())) {
            // Check if phone is already taken by another user
            User userWithSamePhone = userMapper.selectByPhone(updatedUser.getPhone());
            if (userWithSamePhone != null && !userWithSamePhone.getId().equals(userId)) {
                throw new BusinessException("电话号码已被使用");
            }
            existingUser.setPhone(updatedUser.getPhone());
            existingUser.setPhoneVerified(false); // Reset verification status
            changed = true;

            // Send verification SMS for the new number
            if (existingUser.getPhone() != null) {
                sendVerificationSms(existingUser);
            }
        }

        // Update the database if changes were made
        if (changed) {
            existingUser.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(existingUser);
        }

        return existingUser;
    }

    public void verifyPhone(Integer userId, String code) {
        // Verify SMS code
        if (smsService.verifyCode(userId, code)) {
            userMapper.updatePhoneVerified(userId, true);
        } else {
            throw new BusinessException("验证码无效或已过期");
        }
    }

    public void verifyIdentity(Integer userId, String identityCard, String name) {
        // Call identity verification service
        boolean verified = verifyIdentityCard(identityCard, name);
        if (verified) {
            userMapper.updateIdentityVerified(userId, true);
        } else {
            throw new BusinessException("身份验证失败");
        }
    }

    private void sendVerificationEmail(User user) {
        // Generate verification code and send email
        String code = emailService.generateVerificationCode(user.getId());
        emailService.sendVerificationEmail(user.getEmail(), code);
    }

    private void sendVerificationSms(User user) {
        // Generate verification code and send SMS
        String code = smsService.generateVerificationCode(user.getId());
        smsService.sendVerificationSms(user.getPhone(), code);
    }

    private boolean verifyIdentityCard(String identityCard, String name) {
        // Call external identity verification API
        // This is a placeholder, implement actual verification
        return true;
    }

    @Transactional
public void changePassword(Integer userId, String oldPassword, String newPassword) {
    // 获取当前用户
    User user = userMapper.selectById(userId);
    if (user == null) {
        throw new BusinessException("用户不存在");
    }

    // 验证原密码
    if (!PasswordUtil.verify(oldPassword, user.getPassword(), user.getSalt())) {
        throw new BusinessException("原密码错误");
    }

    // 生成新salt和哈希密码
    String newSalt = UUID.randomUUID().toString();
    String newHashedPassword = PasswordUtil.hash(newPassword, newSalt);

    // 更新用户信息
    user.setSalt(newSalt);
    user.setPassword(newHashedPassword);
    user.setUpdatedAt(LocalDateTime.now());
    
    // 保存到数据库
    userMapper.updateById(user);
  }
}