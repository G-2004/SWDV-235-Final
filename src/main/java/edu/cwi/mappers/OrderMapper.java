
package edu.cwi.mappers;

import edu.cwi.models.Order;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface OrderMapper {

    @Insert("""
        INSERT INTO orders (user_id, total_amount)
        VALUES (#{user_id}, #{total_amount})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "order_id")
    void createOrder(Order order);

    @Select("""
        SELECT * FROM orders
        WHERE order_id = #{order_id}
        AND user_id = #{user_id}
    """)
    Order getOrderById(
        @Param("order_id") int order_id,
        @Param("user_id") int user_id
    );

    @Select("""
        SELECT * FROM orders
        WHERE user_id = #{user_id}
        ORDER BY order_date DESC
    """)
    List<Order> getOrdersByUser(int user_id);

    @Update("""
        UPDATE orders
        SET total_amount = (
            SELECT COALESCE(SUM(total), 0)
            FROM order_items
            WHERE order_id = #{order_id}
        )
        WHERE order_id = #{order_id}
    """)
    void updateOrderTotal(@Param("order_id") int order_id);
}
