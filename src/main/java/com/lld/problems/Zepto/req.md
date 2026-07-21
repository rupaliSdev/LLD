UML

user-> app


Cart
+addToCart(ProductItem productItems)

ProductItem
Product product;
int productCount;

Product
int sku;
String name;
String description;
double price;


ProductFactory


InventoryStore <<abstract>>

addProduct(product)
removeProduct(product)
checkStock(int sku)
List<Product> allProducts();



InventoryManager

InventoryStore store
