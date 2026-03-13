package com.example.shop.controller;

import com.example.shop.model.Order;
import com.example.shop.model.Product;
import com.example.shop.model.User;
import com.example.shop.service.ShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@Controller
public class ShopController {

    @Autowired
    private ShopService shopService;

    @GetMapping("/")
    public String index(HttpSession session) {
        if (session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            if (user.isAdmin()) {
                return "redirect:/admin";
            } else {
                return "redirect:/user";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, HttpSession session, Model model) {
        try {
            User user = shopService.login(username, password);
            if (user != null) {
                session.setAttribute("user", user);
                if (user.isAdmin()) {
                    return "redirect:/admin";
                } else {
                    return "redirect:/user";
                }
            } else {
                model.addAttribute("error", "用户名或密码错误");
                return "login";
            }
        } catch (IOException e) {
            model.addAttribute("error", "系统错误，请稍后重试");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/user")
    public String userPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.isAdmin()) {
            return "redirect:/login";
        }
        try {
            List<Product> products = shopService.getAllProducts();
            List<Order> orders = shopService.getUserOrders(user.getUsername());
            model.addAttribute("products", products);
            model.addAttribute("orders", orders);
            return "user";
        } catch (IOException e) {
            model.addAttribute("error", "加载数据失败");
            return "user";
        }
    }

    @PostMapping("/user/buy")
    @ResponseBody
    public String buyProduct(@RequestParam String productId, @RequestParam int quantity, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.isAdmin()) {
            return "请先登录";
        }
        try {
            boolean success = shopService.createOrder(user.getUsername(), productId, quantity);
            if (success) {
                return "购买成功";
            } else {
                return "库存不足";
            }
        } catch (IOException e) {
            return "购买失败";
        }
    }

    @GetMapping("/admin")
    public String adminPage(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return "redirect:/login";
        }
        try {
            List<Product> products = shopService.getAllProducts();
            List<Order> orders = shopService.getAllOrders();
            model.addAttribute("products", products);
            model.addAttribute("orders", orders);
            return "admin";
        } catch (IOException e) {
            model.addAttribute("error", "加载数据失败");
            return "admin";
        }
    }

    @PostMapping("/admin/product/add")
    public String addProduct(@ModelAttribute Product product, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return "redirect:/login";
        }
        try {
            shopService.addProduct(product);
            return "redirect:/admin";
        } catch (IOException e) {
            return "redirect:/admin";
        }
    }

    @PostMapping("/admin/product/update")
    public String updateProduct(@ModelAttribute Product product, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return "redirect:/login";
        }
        try {
            shopService.updateProduct(product);
            return "redirect:/admin";
        } catch (IOException e) {
            return "redirect:/admin";
        }
    }

    @GetMapping("/admin/product/delete/{id}")
    public String deleteProduct(@PathVariable String id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.isAdmin()) {
            return "redirect:/login";
        }
        try {
            shopService.deleteProduct(id);
            return "redirect:/admin";
        } catch (IOException e) {
            return "redirect:/admin";
        }
    }
}
