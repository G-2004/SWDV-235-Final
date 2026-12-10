@import edu.cwi.models.Order
@import edu.cwi.models.OrderItem
@import java.util.List

@param Order order
@param List<OrderItem> items

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Order Details</title>
</head>
<body>
    <h1>Order #${order.getOrder_id()}</h1>

    <p>Date: ${order.getOrder_date().toString()}</p>
    <p>Total: $${order.getTotal_amount()}</p>

    <h2>Items</h2>

    @if(items.isEmpty())
        <p>This order has no items yet.</p>
    @else
        @for(OrderItem item : items)
            <div>
                <h3>${item.getItem_name()}</h3>
                <p>${item.getItem_description()}</p>
                <p>Price: $${item.getItem_price()}</p>
                <p>Quantity: ${item.getQuantity()}</p>
                <p>Total: $${item.getTotal()}</p>

                <form action="/my-orders/${order.getOrder_id()}/items/${item.getOrder_item_id()}/delete" method="POST">
                    <button type="submit">Delete</button>
                </form>
            </div>
        @endfor
    @endif

<h2>Add Item</h2>

    <form action="/my-orders/${order.getOrder_id()}/items" method="POST">
        <label>Item Name:</label>
        <input type="text" name="item_name" required>

        <label>Description:</label>
        <textarea name="item_description"></textarea>

        <label>Price:</label>
        <input type="number" name="item_price" step="0.01" min="0" required>

        <label>Quantity:</label>
        <input type="number" name="quantity" min="1" value="1" required>

        <button type="submit">Add Item</button>
    </form>

    <a href="/my-orders">Back to My Orders</a>
</body>
</html>