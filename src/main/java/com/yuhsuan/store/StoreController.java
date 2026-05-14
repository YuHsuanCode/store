package com.yuhsuan.store;

import com.yuhsuan.store.account.AppUser;
import com.yuhsuan.store.account.AppUserService;
import com.yuhsuan.store.domain.Cart;
import com.yuhsuan.store.domain.Product;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/*
StoreController is a controller that handles the requests for the store.
It maps URLs+HTTP methods to Java methods.
*/
@Controller
public class StoreController {
  private static final String SESSION_CART = "cart";

  private final CatalogService catalogService;
  private final CheckoutService checkoutService;
  private final AppUserService appUserService;

  public StoreController(
      CatalogService catalogService,
      CheckoutService checkoutService,
      AppUserService appUserService) {
    this.catalogService = catalogService;
    this.checkoutService = checkoutService;
    this.appUserService = appUserService;
  }

  /*
  shop: return the shop page.
  */
  @GetMapping("/")
  public String shop(Model model, HttpSession session, Authentication authentication) {
    model.addAttribute("products", catalogService.allProducts());
    model.addAttribute("cart", cart(session));
    boolean signedIn =
        authentication != null
            && authentication.isAuthenticated()
            && !(authentication instanceof AnonymousAuthenticationToken);
    model.addAttribute("signedIn", signedIn);
    if (signedIn) {
      String email = authentication.getName();
      String displayName =
          appUserService
              .findByEmail(email)
              .map(AppUser::getFullName)
              .filter(n -> n != null && !n.isBlank())
              .orElse(email);
      model.addAttribute("userDisplayName", displayName);
    } else {
      model.addAttribute("userDisplayName", null);
    }
    return "shop";
  }

  @PostMapping("/cart/add")
  public String addToCart(
      @RequestParam String productId,
      @RequestParam(defaultValue = "1") int quantity,
      HttpSession session) {
    Optional<Product> product = catalogService.findById(productId);
    product.ifPresent(p -> cart(session).add(p, quantity));
    return "redirect:/";
  }

  @GetMapping("/order")
  public String order(Model model, HttpSession session) {
    Cart cart = cart(session);
    model.addAttribute("cart", cart);
    model.addAttribute("emptyCart", cart.isEmpty());
    return "order";
  }

  @PostMapping("/order/checkout")
  public String checkout(
      Authentication authentication,
      @RequestParam String paymentMethod,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    Cart cart = cart(session);
    if (cart.isEmpty()) {
      redirectAttributes.addFlashAttribute("errorMessage", "Your cart is empty.");
      return "redirect:/order";
    }
    AppUser buyer =
        appUserService
            .findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalStateException("Signed-in user not found in database."));
    try {
      checkoutService.completeOrder(paymentMethod, cart, buyer);
      String label = paymentMethod.equalsIgnoreCase("paypal") ? "PayPal" : "Stripe";
      redirectAttributes.addFlashAttribute(
          "successMessage", "Order placed successfully. Paid with " + label + ".");
      return "redirect:/";
    } catch (IllegalArgumentException ex) {
      redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
      return "redirect:/order";
    }
  }

  private static Cart cart(HttpSession session) {
    Object existing = session.getAttribute(SESSION_CART);
    if (existing instanceof Cart c) {
      return c;
    }
    Cart cart = new Cart();
    session.setAttribute(SESSION_CART, cart);
    return cart;
  }
}
