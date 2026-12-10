
package edu.cwi;

import io.javalin.http.staticfiles.Location;
import io.javalin.Javalin;
import edu.cwi.controllers.OrderController;
import edu.cwi.controllers.UserController;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.json.JavalinJackson;
import io.javalin.rendering.template.JavalinJte;

public class Main {

    public static void main(String[] args) {

        Javalin app = Javalin.create(config -> {

            config.routes.get("/", ctx -> {
                ctx.result("Online Orders Application");
            });

            config.jsonMapper(new JavalinJackson().updateMapper(mapper ->
                mapper.registerModule(new JavaTimeModule())
            ));

            config.fileRenderer(new JavalinJte(
                JavalinJte.Companion.directoryTemplateEngine("src/main/jte")
            ));

            config.staticFiles.add("/public", Location.CLASSPATH);

            config.routes.post("/register", new UserController()::register);
            config.routes.post("/login", new UserController()::login);
            config.routes.post("/logout", new UserController()::logout);

            config.routes.get("/orders", new OrderController()::getOrders);
            config.routes.post("/orders", new OrderController()::createOrder);
            config.routes.post("/orders/{orderId}/items", new OrderController()::addOrderItem);
            config.routes.get("/my-orders", new OrderController()::showOrders);
            config.routes.get("/my-orders/{orderId}/items", new OrderController()::showOrderItems);
            config.routes.post("/my-orders", new OrderController()::createOrderAndRedirect);
            config.routes.post("/my-orders/{orderId}/items", new OrderController()::addOrderItemAndRedirect);
            config.routes.post("/my-orders/{orderId}/items/{itemId}/delete",
                new OrderController()::deleteOrderItemAndRedirect);

            config.routes.delete(
                "/orders/{orderId}/items/{itemId}",
                new OrderController()::deleteOrderItem
            );

            config.routes.get(
                "/orders/{orderId}/items",
                new OrderController()::getOrderItems
            );

        });

        app.start(7070);

    }
}
