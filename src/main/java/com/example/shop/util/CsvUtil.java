package com.example.shop.util;

import com.example.shop.model.Order;
import com.example.shop.model.Product;
import com.example.shop.model.User;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class CsvUtil {

    @Value("${csv.data.path}")
    private String dataPath;

    private static final String USERS_FILE = "users.csv";
    private static final String PRODUCTS_FILE = "products.csv";
    private static final String ORDERS_FILE = "orders.csv";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @PostConstruct
    public void init() throws IOException {
        Path path = Paths.get(dataPath);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
        initFilesIfNotExist();
    }

    private void initFilesIfNotExist() throws IOException {
        File usersFile = new File(dataPath + USERS_FILE);
        if (!usersFile.exists()) {
            List<User> defaultUsers = new ArrayList<>();
            defaultUsers.add(new User("admin", "admin123", true));
            defaultUsers.add(new User("user1", "user123", false));
            defaultUsers.add(new User("user2", "user123", false));
            writeUsers(defaultUsers);
        }

        File productsFile = new File(dataPath + PRODUCTS_FILE);
        if (!productsFile.exists()) {
            List<Product> defaultProducts = new ArrayList<>();
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "苹果手机", "最新款智能手机", new BigDecimal("6999.00"), 100));
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "笔记本电脑", "高性能轻薄本", new BigDecimal("5999.00"), 50));
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "无线耳机", "主动降噪耳机", new BigDecimal("999.00"), 200));
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "智能手表", "健康监测手表", new BigDecimal("1499.00"), 80));
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "平板电脑", "大屏平板", new BigDecimal("3999.00"), 60));
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "蓝牙音箱", "便携式音箱", new BigDecimal("299.00"), 150));
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "移动电源", "10000mAh", new BigDecimal("129.00"), 300));
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "键盘", "机械键盘", new BigDecimal("399.00"), 120));
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "鼠标", "无线鼠标", new BigDecimal("149.00"), 180));
            defaultProducts.add(new Product(UUID.randomUUID().toString(), "显示器", "27英寸显示器", new BigDecimal("1599.00"), 40));
            writeProducts(defaultProducts);
        }

        File ordersFile = new File(dataPath + ORDERS_FILE);
        if (!ordersFile.exists()) {
            writeOrders(new ArrayList<>());
        }
    }

    public List<User> readUsers() throws IOException {
        List<User> users = new ArrayList<>();
        File file = new File(dataPath + USERS_FILE);
        if (!file.exists()) {
            return users;
        }

        try (Reader reader = new FileReader(file);
             CSVParser parser = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(reader)) {
            for (CSVRecord record : parser) {
                User user = new User();
                user.setUsername(record.get("username"));
                user.setPassword(record.get("password"));
                user.setAdmin(Boolean.parseBoolean(record.get("isAdmin")));
                users.add(user);
            }
        }
        return users;
    }

    public void writeUsers(List<User> users) throws IOException {
        try (Writer writer = new FileWriter(dataPath + USERS_FILE);
             CSVPrinter printer = CSVFormat.DEFAULT.withHeader("username", "password", "isAdmin").print(writer)) {
            for (User user : users) {
                printer.printRecord(user.getUsername(), user.getPassword(), user.isAdmin());
            }
        }
    }

    public List<Product> readProducts() throws IOException {
        List<Product> products = new ArrayList<>();
        File file = new File(dataPath + PRODUCTS_FILE);
        if (!file.exists()) {
            return products;
        }

        try (Reader reader = new FileReader(file);
             CSVParser parser = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(reader)) {
            for (CSVRecord record : parser) {
                Product product = new Product();
                product.setId(record.get("id"));
                product.setName(record.get("name"));
                product.setDescription(record.get("description"));
                product.setPrice(new BigDecimal(record.get("price")));
                product.setStock(Integer.parseInt(record.get("stock")));
                products.add(product);
            }
        }
        return products;
    }

    public void writeProducts(List<Product> products) throws IOException {
        try (Writer writer = new FileWriter(dataPath + PRODUCTS_FILE);
             CSVPrinter printer = CSVFormat.DEFAULT.withHeader("id", "name", "description", "price", "stock").print(writer)) {
            for (Product product : products) {
                printer.printRecord(product.getId(), product.getName(), product.getDescription(), product.getPrice(), product.getStock());
            }
        }
    }

    public List<Order> readOrders() throws IOException {
        List<Order> orders = new ArrayList<>();
        File file = new File(dataPath + ORDERS_FILE);
        if (!file.exists()) {
            return orders;
        }

        try (Reader reader = new FileReader(file);
             CSVParser parser = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(reader)) {
            for (CSVRecord record : parser) {
                Order order = new Order();
                order.setId(record.get("id"));
                order.setUsername(record.get("username"));
                order.setProductId(record.get("productId"));
                order.setProductName(record.get("productName"));
                order.setQuantity(Integer.parseInt(record.get("quantity")));
                order.setTotalPrice(new BigDecimal(record.get("totalPrice")));
                order.setOrderTime(LocalDateTime.parse(record.get("orderTime"), DATE_TIME_FORMATTER));
                orders.add(order);
            }
        }
        return orders;
    }

    public void writeOrders(List<Order> orders) throws IOException {
        try (Writer writer = new FileWriter(dataPath + ORDERS_FILE);
             CSVPrinter printer = CSVFormat.DEFAULT.withHeader("id", "username", "productId", "productName", "quantity", "totalPrice", "orderTime").print(writer)) {
            for (Order order : orders) {
                printer.printRecord(
                        order.getId(),
                        order.getUsername(),
                        order.getProductId(),
                        order.getProductName(),
                        order.getQuantity(),
                        order.getTotalPrice(),
                        order.getOrderTime().format(DATE_TIME_FORMATTER)
                );
            }
        }
    }
}
