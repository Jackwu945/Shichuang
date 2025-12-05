package src.main.java.com.cherrysigma.practise.dto;

             import jakarta.validation.constraints.Email;
             import jakarta.validation.constraints.NotBlank;
             import jakarta.validation.constraints.Pattern;

             public class RegistrationDTO {
                 @NotBlank(message = "用户名不能为空")
                 private String username;

                 @NotBlank(message = "密码不能为空")
                 private String password;

                 private String email;

                 @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
                 private String phone;

                 @NotBlank(message = "学生号/工号不能为空")
//                 @Pattern()
                 private String identityCard;

                 private String role;

                 // Getters and setters
                 public String getUsername() {
                     return username;
                 }

                 public void setUsername(String username) {
                     this.username = username;
                 }

                 public String getPassword() {
                     return password;
                 }

                 public void setPassword(String password) {
                     this.password = password;
                 }

                 public String getEmail() {
                     return email;
                 }

                 public void setEmail(String email) {
                     this.email = email;
                 }

                 public String getPhone() {
                     return phone;
                 }

                 public void setPhone(String phone) {
                     this.phone = phone;
                 }

                 public String getIdentityCard() {
                     return identityCard;
                 }

                 public void setIdentityCard(String identityCard) {
                     this.identityCard = identityCard;
                 }

                 public String getRole() {
                     return role;
                 }

                 public void setRole(String role) {
                     this.role = role;
                 }
             }