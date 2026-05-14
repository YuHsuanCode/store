package com.yuhsuan.store;

import com.yuhsuan.store.account.AppUser;
import com.yuhsuan.store.account.AppUserService;
import com.yuhsuan.store.account.CustomerOrderService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

  private final AppUserService appUserService;
  private final CustomerOrderService customerOrderService;

  public AuthController(AppUserService appUserService, CustomerOrderService customerOrderService) {
    this.appUserService = appUserService;
    this.customerOrderService = customerOrderService;
  }

  @GetMapping("/login")
  public String login(Authentication authentication) {
    if (signedIn(authentication)) {
      return "redirect:/";
    }
    return "login";
  }

  @GetMapping("/register")
  public String registerForm(Authentication authentication) {
    if (signedIn(authentication)) {
      return "redirect:/";
    }
    return "register";
  }

  @PostMapping("/register")
  public String registerSubmit(
      @RequestParam String email,
      @RequestParam String password,
      @RequestParam String fullName,
      @RequestParam(required = false) String phone,
      RedirectAttributes redirectAttributes) {
    try {
      appUserService.registerLocal(email, password, fullName, phone);
      redirectAttributes.addFlashAttribute(
          "successMessage", "Account created. Sign in with your email and password.");
      return "redirect:/?openAuth=signin";
    } catch (IllegalArgumentException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
      return "redirect:/?openAuth=register";
    }
  }

  @GetMapping("/profile")
  public String profile(Authentication authentication, Model model) {
    AppUser user =
        appUserService
            .findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalStateException("Profile requires a persisted user."));
    model.addAttribute("user", user);
    model.addAttribute("orders", customerOrderService.ordersForEmail(authentication.getName()));
    return "profile";
  }

  @PostMapping("/profile")
  public String profileUpdate(
      Authentication authentication,
      @RequestParam String fullName,
      @RequestParam(required = false) String phone,
      RedirectAttributes redirectAttributes) {
    try {
      appUserService.updateProfile(authentication.getName(), fullName, phone);
      redirectAttributes.addFlashAttribute("successMessage", "Profile updated.");
    } catch (RuntimeException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
    }
    return "redirect:/profile";
  }

  private static boolean signedIn(Authentication authentication) {
    return authentication != null
        && authentication.isAuthenticated()
        && !(authentication instanceof AnonymousAuthenticationToken);
  }
}
