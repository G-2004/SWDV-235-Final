package edu.cwi.mappers;

import edu.cwi.models.OrderItem;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface OrderItemMapper {

    @Insert("""
        INSERT INTO order_items
        (order_id, item_name, item_description, item_price, quantity, total)
        VALUES
        (#{order_id}, #{item_name}, #{item_description}, #{item_price}, #{quantity}, #{total})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "order_item_id")
    void createOrderItem(OrderItem item);

    @Select("""
        SELECT * FROM order_items
        WHERE order_id = #{order_id}
        ORDER BY created_at DESC
    """)
    List<OrderItem> getItemsByOrder(int order_id);

    @Delete("""
        DELETE FROM order_items
        WHERE order_item_id = #{order_item_id}
        AND order_id = #{order_id}
    """)
    void deleteOrderItem(OrderItem item);
}