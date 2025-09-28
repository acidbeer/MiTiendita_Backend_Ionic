package com.banckendIonic.ionicBack.controller;


import com.banckendIonic.ionicBack.entity.Order;
import com.banckendIonic.ionicBack.entity.OrderItem;
import com.banckendIonic.ionicBack.entity.Product;
import com.banckendIonic.ionicBack.entity.User;
import com.banckendIonic.ionicBack.repository.OrderRepository;
import com.banckendIonic.ionicBack.repository.ProductRepository;
import com.banckendIonic.ionicBack.repository.UserRepository;
import com.banckendIonic.ionicBack.service.JwtService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/orders")
@CrossOrigin
public class OrderController {

    public record OrderItemReq(Long productId, Integer quantity) {}
    public record CreateOrderReq(List<OrderItemReq> items, Double lat, Double lng) {}

    private final OrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;
    private final JwtService jwt;

    public OrderController(OrderRepository orders, ProductRepository products, UserRepository users, JwtService jwt){
        this.orders=orders; this.products=products; this.users=users; this.jwt=jwt;
    }


    @PostMapping
    public Order create(@RequestBody CreateOrderReq req, @RequestHeader("Authorization") String auth){
        String email = jwt.parse(auth.substring(7)).getBody().getSubject();
        User u = users.findByEmail(email).orElseThrow();


        Order o = new Order(); o.setUser(u);
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemReq it : req.items()){
            Product p = products.findById(it.productId()).orElseThrow();
            OrderItem oi = new OrderItem(); oi.setOrder(o); oi.setProduct(p); oi.setQuantity(it.quantity()); oi.setUnitPrice(p.getPrice());
            o.getItems().add(oi);
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(it.quantity())));
        }
        o.setTotal(total);
        o.setLatitude(req.lat()); o.setLongitude(req.lng());


        // (Opcional) Geocodificación inversa con Nominatim (añadir RestTemplate/WebClient y manejar límites)
        // o.setShippingAddress(reverseGeocode(req.lat(), req.lng()));


        return orders.save(o);
    }
}
