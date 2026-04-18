package re.ss9_bt1.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class CartController {

    /*
     * ================== PHẦN 1 - PHÂN TÍCH LOGIC ==================
     *
     * Hiện tượng "mất trí nhớ" xảy ra vì giỏ hàng bị lưu sai phạm vi sống.
     *
     * Nếu dùng request.setAttribute("cart", cart) thì cart chỉ tồn tại
     * trong đúng 1 request hiện tại.
     *
     * Luồng lỗi:
     *
     * 1. Người dùng vào /add-to-cart
     *    -> tạo request thứ nhất
     *    -> cart được lưu vào request
     *
     * 2. Controller trả về "redirect:/checkout"
     *    -> trình duyệt gửi request mới sang /checkout
     *
     * 3. /checkout là request thứ hai
     *    -> request mới không còn dữ liệu cart của request cũ
     *    -> request.getAttribute("cart") trả về null
     *    -> cart size = 0
     *
     * Kết luận:
     * - Không phải HttpServletRequest bị lỗi
     * - Không phải redirect sai
     * - Mà do request không giữ dữ liệu qua nhiều request
     *
     * Vì giỏ hàng phải tồn tại trong suốt quá trình người dùng lướt web,
     * nên phải lưu bằng HttpSession.
     */

    @GetMapping("/add-to-cart")
    public String addToCart(HttpSession session) {
        List<String> cart = (List<String>) session.getAttribute("cart");

        if (cart == null) {
            cart = new ArrayList<>();
        }

        cart.add("Iphone 15");

        session.setAttribute("cart", cart);

        return "redirect:/checkout";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        List<String> cart = (List<String>) session.getAttribute("cart");

        if (cart == null) {
            cart = new ArrayList<>();
        }

        model.addAttribute("cart", cart);
        model.addAttribute("size", cart.size());

        return "checkout";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/checkout";
    }
}
