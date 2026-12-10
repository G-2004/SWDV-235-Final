@import edu.cwi.models.Order
@import java.util.List

@param List<Order> orders

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Orders</title>
</head>
<body>
    <h1>My Orders</h1>

    <form action="/my-orders" method="POST">
        <button type="submit">Create New Order</button>
    </form>

    @if(orders.isEmpty())
        <p>You don't have any orders yet.</p>
    @else
        @for(Order order : orders)
            <div>
                <h2>Order #${order.getOrder_id()}</h2>
                <p>Date: ${order.getOrder_date().toString()}</p>
                <p>Total: $${order.getTotal_amount()}</p>
                <a href="/my-orders/${order.getOrder_id()}/items">
                    View Items
                </a>
            </div>
        @endfor
    @endif
</body>
</html>