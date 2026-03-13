package com.example.shop.service;

import com.example.shop.model.Order;
import com.example.shop.model.Product;
import com.example.shop.model.User;
import com.example.shop.util.CsvUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ShopService {

    @Autowired
    private CsvUtil csvUtil;

    public User login(String username, String password) throws IOException {
        List<User> users = csvUtil.readUsers();
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public List<Product> getAllProducts() throws IOException {
        return csvUtil.readProducts();
    }

    public Product getProductById(String productId) throws IOException {
        List<Product> products = csvUtil.readProducts();
        for (Product product : products) {
            if (product.getId().equals(productId)) {
                return product;
            }
        }
        return null;
    }

    public boolean createOrder(String username, String productId, int quantity) throws IOException {
        Product product = getProductById(productId);
        if (product == null || product.getStock() < quantity) {
            return false;
        }

        product.setStock(product.getStock() - quantity);
        updateProduct(product);

        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setUsername(username);
        order.setProductId(productId);
        order.setProductName(product.getName());
        order.setQuantity(quantity);
        order.setTotalPrice(product.getPrice().multiply(new BigDecimal(quantity)));
        order.setOrderTime(LocalDateTime.now());

        List<Order> orders = csvUtil.readOrders();
        orders.add(order);
        csvUtil.writeOrders(orders);

        return true;
    }

    public List<Order> getUserOrders(String username) throws IOException {
        List<Order> orders = csvUtil.readOrders();
        return orders.stream()
                .filter(order -> order.getUsername().equals(username))
                .collect(Collectors.toList());
    }

    public List<Order> getAllOrders() throws IOException {
        return csvUtil.readOrders();
    }

    public void addProduct(Product product) throws IOException {
        product.setId(UUID.randomUUID().toString());
        List<Product> products = csvUtil.readProducts();
        products.add(product);
        csvUtil.writeProducts(products);
    }

    public void updateProduct(Product product) throws IOException {
        List<Product> products = csvUtil.readProducts();
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(product.getId())) {
                products.set(i, product);
                break;
            }
        }
        csvUtil.writeProducts(products);
    }

    public void deleteProduct(String productId) throws IOException {
        List<Product> products = csvUtil.readProducts();
        products = products.stream()
                .filter(product -> !product.getId().equals(productId))
                .collect(Collectors.toList());
        csvUtil.writeProducts(products);
    }
}
