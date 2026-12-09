
package edu.cwi.controllers;

import edu.cwi.config.MyBatisConfiguration;
import edu.cwi.mappers.UserMapper;
import edu.cwi.models.User;
import org.apache.ibatis.session.SqlSession;
import edu.cwi.mappers.UserMapper;

import io.javalin.http.Context;

import org.mindrot.jbcrypt.BCrypt;

public class UserController {


    public void register(Context ctx) {

        String username = ctx.formParam("username");
        String email = ctx.formParam("email");
        String firstName = ctx.formParam("firstName");
        String lastName = ctx.formParam("lastName");
        String password = ctx.formParam("password");
        String confirmPassword = ctx.formParam("confirmPassword");

        if (!password.equals(confirmPassword)) {
            ctx.status(400);
            ctx.result("Passwords do not match.");
            return;
        }

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        User user = new User();
        user.setUsername(username);
        user.setPassword(hashedPassword);
        user.setEmail(email);
        user.setFirst_name(firstName);
        user.setLast_name(lastName);

        try (SqlSession session = MyBatisConfiguration.getSqlSessionFactory().openSession()) {

            UserMapper userMapper = session.getMapper(UserMapper.class);

            userMapper.createUser(user);

            session.commit();

        }

        ctx.status(201);
        ctx.result("Registration successful!");
        
    }

}
