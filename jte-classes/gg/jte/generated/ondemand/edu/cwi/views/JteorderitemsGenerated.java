package gg.jte.generated.ondemand.edu.cwi.views;
import edu.cwi.models.Order;
import edu.cwi.models.OrderItem;
import java.util.List;
@SuppressWarnings("unchecked")
public final class JteorderitemsGenerated {
	public static final String JTE_NAME = "edu/cwi/views/order-items.jte";
	public static final int[] JTE_LINE_INFO = {0,0,1,2,4,4,4,4,14,14,14,14,16,16,16,17,17,17,21,21,23,23,24,24,26,26,26,27,27,27,28,28,28,29,29,29,30,30,30,32,32,32,32,32,32,32,32,36,36,37,37,41,41,41,41,59,59,59,4,5,5,5,5};
	public static void render(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, Order order, List<OrderItem> items) {
		jteOutput.writeContent("\r\n<!DOCTYPE html>\r\n<html lang=\"en\">\r\n<head>\r\n    <meta charset=\"UTF-8\">\r\n    <title>Order Details</title>\r\n</head>\r\n<body>\r\n    <h1>Order #");
		jteOutput.setContext("h1", null);
		jteOutput.writeUserContent(order.getOrder_id());
		jteOutput.writeContent("</h1>\r\n\r\n    <p>Date: ");
		jteOutput.setContext("p", null);
		jteOutput.writeUserContent(order.getOrder_date().toString());
		jteOutput.writeContent("</p>\r\n    <p>Total: $");
		jteOutput.setContext("p", null);
		jteOutput.writeUserContent(order.getTotal_amount());
		jteOutput.writeContent("</p>\r\n\r\n    <h2>Items</h2>\r\n\r\n    ");
		if (items.isEmpty()) {
			jteOutput.writeContent("\r\n        <p>This order has no items yet.</p>\r\n    ");
		} else {
			jteOutput.writeContent("\r\n        ");
			for (OrderItem item : items) {
				jteOutput.writeContent("\r\n            <div>\r\n                <h3>");
				jteOutput.setContext("h3", null);
				jteOutput.writeUserContent(item.getItem_name());
				jteOutput.writeContent("</h3>\r\n                <p>");
				jteOutput.setContext("p", null);
				jteOutput.writeUserContent(item.getItem_description());
				jteOutput.writeContent("</p>\r\n                <p>Price: $");
				jteOutput.setContext("p", null);
				jteOutput.writeUserContent(item.getItem_price());
				jteOutput.writeContent("</p>\r\n                <p>Quantity: ");
				jteOutput.setContext("p", null);
				jteOutput.writeUserContent(item.getQuantity());
				jteOutput.writeContent("</p>\r\n                <p>Total: $");
				jteOutput.setContext("p", null);
				jteOutput.writeUserContent(item.getTotal());
				jteOutput.writeContent("</p>\r\n\r\n                <form action=\"/my-orders/");
				jteOutput.setContext("form", "action");
				jteOutput.writeUserContent(order.getOrder_id());
				jteOutput.setContext("form", null);
				jteOutput.writeContent("/items/");
				jteOutput.setContext("form", "action");
				jteOutput.writeUserContent(item.getOrder_item_id());
				jteOutput.setContext("form", null);
				jteOutput.writeContent("/delete\" method=\"POST\">\r\n                    <button type=\"submit\">Delete</button>\r\n                </form>\r\n            </div>\r\n        ");
			}
			jteOutput.writeContent("\r\n    ");
		}
		jteOutput.writeContent("\r\n\r\n<h2>Add Item</h2>\r\n\r\n    <form action=\"/my-orders/");
		jteOutput.setContext("form", "action");
		jteOutput.writeUserContent(order.getOrder_id());
		jteOutput.setContext("form", null);
		jteOutput.writeContent("/items\" method=\"POST\">\r\n        <label>Item Name:</label>\r\n        <input type=\"text\" name=\"item_name\" required>\r\n\r\n        <label>Description:</label>\r\n        <textarea name=\"item_description\"></textarea>\r\n\r\n        <label>Price:</label>\r\n        <input type=\"number\" name=\"item_price\" step=\"0.01\" min=\"0\" required>\r\n\r\n        <label>Quantity:</label>\r\n        <input type=\"number\" name=\"quantity\" min=\"1\" value=\"1\" required>\r\n\r\n        <button type=\"submit\">Add Item</button>\r\n    </form>\r\n\r\n    <a href=\"/my-orders\">Back to My Orders</a>\r\n</body>\r\n</html>");
	}
	public static void renderMap(gg.jte.html.HtmlTemplateOutput jteOutput, gg.jte.html.HtmlInterceptor jteHtmlInterceptor, java.util.Map<String, Object> params) {
		Order order = (Order)params.get("order");
		List<OrderItem> items = (List<OrderItem>)params.get("items");
		render(jteOutput, jteHtmlInterceptor, order, items);
	}
}
