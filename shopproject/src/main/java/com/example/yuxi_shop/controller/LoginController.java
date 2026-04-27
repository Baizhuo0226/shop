package com.example.yuxi_shop.controller;
import com.example.yuxi_shop.domain.User;
import com.example.yuxi_shop.mapper.MapperInterface;
import com.example.yuxi_shop.service.LoginService;
import com.example.yuxi_shop.service.RandomService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/shop")
@Log4j2
public class LoginController {
    @GetMapping("/login")
    public String login(){
        return "login";
    }

    private final RandomService randomService;

    private final StringRedisTemplate redisTemplate;

    private final LoginService loginService ;

    private final MapperInterface mapper;
    /*
     * 登录
     * @param phone 手机号
     * @param verificationCode 验证码
     * @param password 密码
     * @param loginType 登录方式
     * @param model 模型
     * @param session session
     * @return 登录页面
     */
    @PostMapping("/login")
    public String login(@RequestParam("phone") String phone,
                        @RequestParam(value = "verificationCode" , required = false) String verificationCode,
                        @RequestParam(value = "password" , required = false) String password ,
                        @RequestParam(value = "loginType" , defaultValue = "sms") String loginType,
                        Model model ,
                        HttpSession session){
        User user = mapper.getUserByPhone(phone) ;
        if (loginType.equals("sms")) {
            if (!redisTemplate.hasKey(phone)) {
                model.addAttribute("error", "验证码已过期") ;
                return "login" ;
            }
            String code = redisTemplate.opsForValue().get(phone) ;
            if (code.equals(verificationCode)) {
                loginService.login(phone , session) ;
                return "redirect:/shop/main" ;
            }
            model.addAttribute("error" , "验证码错误") ;
            return "login";
        }else {
            if (password.equals(user.getPassword())) {
                loginService.login(phone , session) ;
                return "redirect:/shop/main" ;
            }
            model.addAttribute("error" , "密码错误") ;
            return "login";
        }
    }
    @PostMapping("/code")
    public String code(@RequestParam("phone") String phone){
        randomService.sendCode(phone);
        return "login";
    }
}
