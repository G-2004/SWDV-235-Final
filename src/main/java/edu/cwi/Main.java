
package edu.cwi;

import io.javalin.http.staticfiles.Location;
import io.javalin.Javalin;
import edu.cwi.controllers.UserController;

public class Main {

    public static void main(String[] args) {

        Javalin app = Javalin.create(config -> {

            config.routes.get("/", ctx -> {
                ctx.result("Online Orders Application");
            });

            config.staticFiles.add("/public", Location.CLASSPATH);

            config.routes.post("/register", new UserController()::register);

        });

        app.start(7070);

    }
}
