package yzu.sweetshop.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import yzu.sweetshop.model.Cake;
import yzu.sweetshop.model.Product;
import yzu.sweetshop.repository.CakeRepository;
import yzu.sweetshop.repository.ProductRepository;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final CakeRepository cakeRepository;

    @Override
    public void run(String... args) {
        log.info("開始初始化資料庫...");

        // ==========================================
        // 1. 初始化 Product (庫存系統的核心)
        // ★ 修正重點：名稱與順序已調整為與前端截圖一致
        // ==========================================
        List<Product> products = List.of(
                Product.builder()
                        .name("草莓奶油蛋糕") // ID: 1
                        .price(450)
                        .description("新鮮草莓搭配香濃奶油")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 20))
                        .stock(12)
                        .build(),

                Product.builder()
                        .name("巧克力烤餅蛋糕") // ID: 2
                        .price(500)
                        .description("濃郁巧克力內餡，甜而不膩")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 18))
                        .stock(8)
                        .build(),

                Product.builder()
                        .name("芋泥生乳蛋糕") // ID: 3
                        .price(550)
                        .description("厚實芋泥，綿密生乳")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 25))
                        .stock(15)
                        .build(),

                Product.builder()
                        .name("抹茶紅豆蛋糕") // ID: 4 (原本是檸檬磅蛋糕 -> 改正)
                        .price(480)
                        .description("抹茶香氣與紅豆完美融合")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 22))
                        .stock(10)
                        .build(),

                Product.builder()
                        .name("檸檬起司蛋糕") // ID: 5 (原本是香草海綿 -> 改正)
                        .price(420)
                        .description("檸檬酸甜與起司濃郁的結合")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 30))
                        .stock(20)
                        .build(),

                Product.builder()
                        .name("提拉米蘇蛋糕") // ID: 6 (原本是紅絲絨 -> 改正)
                        .price(520)
                        .description("經典咖啡風味與柔滑口感")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 15))
                        .stock(6)
                        .build(),

                Product.builder()
                        .name("黑森林蛋糕")   // ID: 7 (原本是抹茶生乳 -> 改正)
                        .price(540)
                        .description("巧克力蛋糕配櫻桃與鮮奶油")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 21))
                        .stock(9)
                        .build(),

                Product.builder()
                        .name("水果千層蛋糕") // ID: 8 (原本是蜂蜜 -> 改正)
                        .price(600)
                        .description("多層酥皮搭配新鮮水果")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 12))
                        .stock(5)
                        .build(),

                Product.builder()
                        .name("栗子蒙布朗蛋糕") // ID: 9 (原本是藍莓乳酪 -> 改正)
                        .price(580)
                        .description("香濃栗子泥與綿密蛋糕體")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 17))
                        .stock(7)
                        .build(),

                Product.builder()
                        .name("焦糖布丁蛋糕")   // ID: 10 (原本是提拉米蘇 -> 改正)
                        .price(460)
                        .description("焦糖香氣與布丁滑順口感")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 28))
                        .stock(14)
                        .build()
        );

        products.forEach(productRepository::save);
        log.info("Product 資料初始化完成 - 共 {} 筆", products.size());

        // ==========================================
        // 2. 初始化 Cake (前端顯示用的)
        // 這裡保持您原本截圖正確的資料
        // ==========================================
        List<Cake> cakes = List.of(
                Cake.builder()
                        .name("草莓奶油蛋糕")
                        .price(450)
                        .description("新鮮草莓搭配香濃奶油")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 20))
                        .stock(12)
                        .image("strawberry.jpg")
                        .build(),

                Cake.builder()
                        .name("巧克力烤餅蛋糕")
                        .price(500)
                        .description("濃郁巧克力內餡，甜而不膩")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 18))
                        .stock(8)
                        .image("chocolate.jpg")
                        .build(),

                Cake.builder()
                        .name("芋泥生乳蛋糕")
                        .price(550)
                        .description("厚實芋泥，綿密生乳")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 25))
                        .stock(15)
                        .image("purple.jpg")
                        .build(),

                Cake.builder()
                        .name("抹茶紅豆蛋糕")
                        .price(480)
                        .description("抹茶香氣與紅豆完美融合")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 22))
                        .stock(10)
                        .image("matcha.jpg")
                        .build(),

                Cake.builder()
                        .name("檸檬起司蛋糕")
                        .price(420)
                        .description("檸檬酸甜與起司濃郁的結合")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 30))
                        .stock(20)
                        .image("lemon.jpg")
                        .build(),

                Cake.builder()
                        .name("提拉米蘇蛋糕")
                        .price(520)
                        .description("經典咖啡風味與柔滑口感")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 15))
                        .stock(6)
                        .image("blacktree.jpg") // 截圖看起來是提拉米蘇
                        .build(),

                Cake.builder()
                        .name("黑森林蛋糕")
                        .price(540)
                        .description("巧克力蛋糕配櫻桃與鮮奶油")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 21))
                        .stock(9)
                        .image("blacktree.jpg")
                        .build(),

                Cake.builder()
                        .name("水果千層蛋糕")
                        .price(600)
                        .description("多層酥皮搭配新鮮水果")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 12))
                        .stock(5)
                        .image("puff.jpg")
                        .build(),

                Cake.builder()
                        .name("栗子蒙布朗蛋糕")
                        .price(580)
                        .description("香濃栗子泥與綿密蛋糕體")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 17))
                        .stock(7)
                        .image("vanilla.jpg")
                        .build(),

                Cake.builder()
                        .name("焦糖布丁蛋糕")
                        .price(460)
                        .description("焦糖香氣與布丁滑順口感")
                        .isAvailable(true)
                        .expireDate(LocalDate.of(2026, 1, 28))
                        .stock(14)
                        .image("beecream.jpg")
                        .build()
        );

        cakes.forEach(cakeRepository::save);
        log.info("Cake 資料初始化完成 - 共 {} 筆", cakes.size());
    }
}