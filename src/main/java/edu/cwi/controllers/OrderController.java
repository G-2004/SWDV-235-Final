
package edu.cwi.controllers;

import edu.cwi.config.MyBatisConfiguration;
import edu.cwi.mappers.OrderMapper;
import edu.cwi.mappers.OrderItemMapper;
import edu.cwi.mappers.UserMapper;
import edu.cwi.models.Order;
import edu.cwi.models.OrderItem;
import edu.cwi.models.User;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.session.SqlSession;
import io.javalin.http.Context;

public class OrderController {

    public void getOrders(Context ctx) {
        User user = getAuthenticatedUser(ctx);

        if (user == null) {
            ctx.status(401);
            ctx.result("You must be logged in.");
            return;
        }

        if (!hasOrderAccess(user)) {
            ctx.status(403);
            ctx.result("You don't have permission to access orders.");
            return;
        }

        int userId = user.getUser_id();

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);

            List<Order> orders = orderMapper.getOrdersByUser(userId);

            ctx.json(orders);
        }
    }

    public void showOrders(Context ctx) {
        User user = getAuthenticatedUser(ctx);

        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        if (!hasOrderAccess(user)) {
            ctx.status(403);
            ctx.result("You don't have permission to access orders.");
            return;
        }

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);

            List<Order> orders = orderMapper.getOrdersByUser(user.getUser_id());

            ctx.render("edu/cwi/views/orders.jte",
                java.util.Map.of("orders", orders));
        }
    }

    public void showOrderItems(Context ctx) {
        User user = getAuthenticatedUser(ctx);

        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        if (!hasOrderAccess(user)) {
            ctx.status(403);
            ctx.result("You don't have permission to access orders.");
            return;
        }

        int order_id = Integer.parseInt(ctx.pathParam("orderId"));

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);
            OrderItemMapper orderItemMapper = session.getMapper(OrderItemMapper.class);

            Order order = orderMapper.getOrderById(order_id, user.getUser_id());

            if (order == null) {
                ctx.status(404);
                ctx.result("Order not found.");
                return;
            }

            List<OrderItem> items = orderItemMapper.getItemsByOrder(order_id);

            ctx.render("edu/cwi/views/order-items.jte",
                java.util.Map.of(
                    "order", order,
                    "items", items
                ));
        }
    }

    public void createOrder(Context ctx) {
        User user = getAuthenticatedUser(ctx);

        if (user == null) {
            ctx.status(401);
            ctx.result("You must be logged in.");
            return;
        }

        if (!hasOrderAccess(user)) {
            ctx.status(403);
            ctx.result("You don't have permission to access orders.");
            return;
        }

        int userId = user.getUser_id();

        Order order = new Order();
        order.setUser_id(userId);
        order.setTotal_amount(BigDecimal.ZERO);

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);

            orderMapper.createOrder(order);
            session.commit();

            ctx.status(201);
            ctx.json(order);
        }
    }

    public void createOrderAndRedirect(Context ctx) {
        User user = getAuthenticatedUser(ctx);

        if (user == null) {
            ctx.redirect("/login.html");
            return;
        }

        if (!hasOrderAccess(user)) {
            ctx.status(403);
            ctx.result("You don't have permission to create orders.");
            return;
        }

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);

            Order order = new Order();
            order.setUser_id(user.getUser_id());
            order.setTotal_amount(BigDecimal.ZERO);

            orderMapper.createOrder(order);
            session.commit();

            ctx.redirect("/my-orders");
        }
    }

    public void addOrderItem(Context ctx) {
        User user = getAuthenticatedUser(ctx);

        if (user == null) {
            ctx.status(401);
            ctx.result("You must be logged in.");
            return;
        }

        if (!hasOrderAccess(user)) {
            ctx.status(403);
            ctx.result("You don't have permission to access orders.");
            return;
        }

        int userId = user.getUser_id();
        int orderId = Integer.parseInt(ctx.pathParam("orderId"));

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);

            Order order = orderMapper.getOrderById(orderId, userId);

            if (order == null) {
                ctx.status(404);
                ctx.result("Order not found.");
                return;
            }

            String itemName = ctx.formParam("item_name");
            String itemDescription = ctx.formParam("item_description");
            BigDecimal itemPrice = new BigDecimal(ctx.formParam("item_price"));
            int quantity = Integer.parseInt(ctx.formParam("quantity"));

            OrderItem item = new OrderItem();
            item.setOrder_id(orderId);
            item.setItem_name(itemName);
            item.setItem_description(itemDescription);
            item.setItem_price(itemPrice);
            item.setQuantity(quantity);
            item.setTotal(itemPrice.multiply(BigDecimal.valueOf(quantity)));

            OrderItemMapper itemMapper = session.getMapper(OrderItemMapper.class);
            itemMapper.createOrderItem(item);

            orderMapper.updateOrderTotal(orderId);

            session.commit();

            ctx.status(201);
            ctx.json(item);
        }
    }

    public void addOrderItemAndRedirect(Context ctx) {
        addOrderItem(ctx);

        if (ctx.statusCode() == 201) {
            ctx.redirect("/my-orders/" + ctx.pathParam("orderId") + "/items");
        }
    }

    public void deleteOrderItem(Context ctx) {
        User user = getAuthenticatedUser(ctx);

        if (user == null) {
            ctx.status(401);
            ctx.result("You must be logged in.");
            return;
        }

        if (!hasOrderAccess(user)) {
            ctx.status(403);
            ctx.result("You don't have permission to access orders.");
            return;
        }

        int userId = user.getUser_id();
        int orderId = Integer.parseInt(ctx.pathParam("orderId"));
        int itemId = Integer.parseInt(ctx.pathParam("itemId"));

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);

            // Make sure this order belongs to the logged-in user
            Order order = orderMapper.getOrderById(orderId, userId);

            if (order == null) {
                ctx.status(404);
                ctx.result("Order not found.");
                return;
            }

            OrderItemMapper itemMapper = session.getMapper(OrderItemMapper.class);

            // Delete item
            OrderItem item = new OrderItem();
            item.setOrder_item_id(itemId);
            item.setOrder_id(orderId);

            itemMapper.deleteOrderItem(item);

            // Recalculate order total
            orderMapper.updateOrderTotal(orderId);

            session.commit();

            ctx.status(200);
            ctx.result("Order item deleted successfully.");
        }
    }

    public void deleteOrderItemAndRedirect(Context ctx) {
        deleteOrderItem(ctx);

        if (ctx.statusCode() == 200) {
            ctx.redirect("/my-orders/" + ctx.pathParam("orderId") + "/items");
        }
    }

    public void getOrderItems(Context ctx) {
        User user = getAuthenticatedUser(ctx);

        if (user == null) {
            ctx.status(401);
            ctx.result("You must be logged in.");
            return;
        }

        if (!hasOrderAccess(user)) {
            ctx.status(403);
            ctx.result("You don't have permission to access orders.");
            return;
        }

        int userId = user.getUser_id();
        int orderId = Integer.parseInt(ctx.pathParam("orderId"));

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
            OrderMapper orderMapper = session.getMapper(OrderMapper.class);

            // Make sure this order belongs to the logged-in user
            Order order = orderMapper.getOrderById(orderId, userId);

            if (order == null) {
                ctx.status(404);
                ctx.result("Order not found.");
                return;
            }

            OrderItemMapper itemMapper = session.getMapper(OrderItemMapper.class);

            // Retrieve all items belonging to this order
            List<OrderItem> items = itemMapper.getItemsByOrder(orderId);

            ctx.json(items);
        }
    }

    private User getAuthenticatedUser(Context ctx) {
        String userIdCookie = ctx.cookie("user_id");

        if (userIdCookie == null) {
            return null;
        }

        try {
            int userId = Integer.parseInt(userIdCookie);

            try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {
                UserMapper userMapper = session.getMapper(UserMapper.class);
                return userMapper.findById(userId);
            }

        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean hasOrderAccess(User user) {
        return user != null &&
            ("CUSTOMER".equals(user.getRole()) ||
            "ADMIN".equals(user.getRole()));
    }

}
