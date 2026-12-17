package com.fengwu.exhibit.config;

import com.fengwu.exhibit.entity.*;
import com.fengwu.exhibit.repository.*;
import com.fengwu.exhibit.service.PasswordHasher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class SeedData {
    @Bean
    CommandLineRunner seed(ProductRepository products, CustomerRepository users, SalesOrderRepository orders, ReviewRepository reviews, ReturnRequestRepository returns, CarouselBannerRepository banners, ShippingAddressRepository addresses) {
        return args -> {
            Product p1 = product(products, "苏作螺钿梳妆盒", "漆器", "1280", 32, "匠心制漆，螺钿镶嵌", "jinshu");
            Product p2 = product(products, "景德镇青花瓷瓶", "陶瓷", "860", 18, "手绘青花，雅韵传家", "taoci");
            product(products, "西湖手作藤编篮", "竹藤", "328", 54, "天然藤条，编织温度", "teng");
            product(products, "徽派竹编茶具", "竹藤", "468", 26, "竹影茶香，日常器物", "zhu");

            Customer admin = account(users, "admin", "Admin@123", "系统管理员", "ADMIN");
            Customer merchant = account(users, "merchant", "Merchant@123", "张匠", "MERCHANT");
            Customer customer = account(users, "customer", "User@123", "林夏", "USER");
            Customer u1 = users.findByUsername("linxia").orElseGet(() -> {
                Customer user = new Customer(); user.setUsername("linxia"); user.setNickname("林夏"); user.setPhone("138****1024");
                user.setRole("USER"); user.setStatus("ACTIVE"); return users.save(user);
            });
            users.findByUsername("zhangm").orElseGet(() -> {
                Customer user = new Customer(); user.setUsername("zhangm"); user.setNickname("张匠"); user.setPhone("139****8821");
                user.setRole("MERCHANT"); user.setStatus("ACTIVE"); return users.save(user);
            });

            if (orders.count() == 0) {
                SalesOrder o1 = new SalesOrder(); o1.setOrderNo("FW260318001"); o1.setUserId(u1.getId()); o1.setProductId(p1.getId()); o1.setQuantity(1); o1.setAmount(p1.getPrice()); o1.setStatus("PAID");
                SalesOrder o2 = new SalesOrder(); o2.setOrderNo("FW260318002"); o2.setUserId(u1.getId()); o2.setProductId(p2.getId()); o2.setQuantity(1); o2.setAmount(p2.getPrice()); o2.setStatus("SHIPPED");
                orders.save(o1); orders.save(o2);
            }
            if (reviews.count() == 0) {
                Review review = new Review(); review.setUserId(customer.getId()); review.setProductId(p1.getId()); review.setRating(5); review.setContent("做工精致，包装和送礼体验都很好。");
                reviews.save(review);
            }
            if (banners.count() == 0) {
                CarouselBanner banner = new CarouselBanner();
                banner.setTitle("把匠心带回日常"); banner.setImageUrl(""); banner.setLinkUrl("#products");
                banner.setSortOrder(1); banner.setStatus("ACTIVE"); banners.save(banner);
            }
            if (addresses.findByUserId(customer.getId()).isEmpty()) {
                ShippingAddress address = new ShippingAddress();
                address.setUserId(customer.getId()); address.setReceiver("林夏"); address.setPhone("13800001024");
                address.setProvince("浙江省"); address.setCity("杭州市"); address.setDistrict("西湖区");
                address.setDetail("文三路 100 号"); address.setIsDefault(true); addresses.save(address);
            }
        };
    }

    private Product product(ProductRepository products, String name, String category, String price, int stock, String description, String image) {
        return products.findAll().stream().filter(item -> item.getName().equals(name)).findFirst().orElseGet(() -> {
            Product item = new Product(); item.setName(name); item.setCategory(category); item.setPrice(new BigDecimal(price));
            item.setStock(stock); item.setDescription(description); item.setImage(image); return products.save(item);
        });
    }

    private Customer account(CustomerRepository users, String username, String password, String nickname, String role) {
        return users.findByUsername(username).orElseGet(() -> {
            Customer customer = new Customer(); customer.setUsername(username);
            customer.setPasswordHash(PasswordHasher.hash(password)); customer.setNickname(nickname);
            customer.setRole(role); customer.setStatus("ACTIVE"); return users.save(customer);
        });
    }
}
