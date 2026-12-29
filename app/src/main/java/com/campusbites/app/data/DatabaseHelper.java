package com.campusbites.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final int SORT_RECOMMENDED = 0;
    public static final int SORT_PRICE_LOW = 1;
    public static final int SORT_PRICE_HIGH = 2;
    public static final int SORT_TOP_RATED = 3;

    public static final int TABLES_PER_AREA = 6;

    private static final String DB_NAME = "campus_bites.db";
    private static final int DB_VERSION = 1;

    private static final String ITEM_SELECT =
            "SELECT m.id, m.name, m.description, m.price, m.calories, c.name, "
                    + "IFNULL(AVG(r.rating), 0) AS avg_rating, COUNT(r.id) AS review_count "
                    + "FROM menu_items m "
                    + "JOIN categories c ON c.id = m.category_id "
                    + "LEFT JOIN reviews r ON r.item_id = m.id";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE menu_items ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "category_id INTEGER NOT NULL REFERENCES categories(id), "
                + "name TEXT NOT NULL, "
                + "description TEXT, "
                + "price REAL NOT NULL, "
                + "calories INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE cart ("
                + "item_id INTEGER PRIMARY KEY REFERENCES menu_items(id) ON DELETE CASCADE, "
                + "quantity INTEGER NOT NULL CHECK (quantity > 0))");

        db.execSQL("CREATE TABLE orders ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "total REAL NOT NULL, "
                + "status TEXT NOT NULL, "
                + "created_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE order_items ("
                + "order_id INTEGER NOT NULL REFERENCES orders(id) ON DELETE CASCADE, "
                + "item_id INTEGER NOT NULL REFERENCES menu_items(id), "
                + "quantity INTEGER NOT NULL, "
                + "unit_price REAL NOT NULL, "
                + "PRIMARY KEY (order_id, item_id))");

        db.execSQL("CREATE TABLE reviews ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "item_id INTEGER NOT NULL REFERENCES menu_items(id) ON DELETE CASCADE, "
                + "reviewer TEXT NOT NULL, "
                + "rating REAL NOT NULL CHECK (rating BETWEEN 1 AND 5), "
                + "comment TEXT, "
                + "created_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE reservations ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "student_name TEXT NOT NULL, "
                + "student_id TEXT NOT NULL, "
                + "date TEXT NOT NULL, "
                + "time TEXT NOT NULL, "
                + "guests INTEGER NOT NULL, "
                + "area TEXT NOT NULL, "
                + "table_no INTEGER NOT NULL, "
                + "notes TEXT, "
                + "created_at INTEGER NOT NULL, "
                + "UNIQUE (date, time, area, table_no))");

        seedMenu(db);
        seedSampleReviews(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS order_items");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS reviews");
        db.execSQL("DROP TABLE IF EXISTS cart");
        db.execSQL("DROP TABLE IF EXISTS reservations");
        db.execSQL("DROP TABLE IF EXISTS menu_items");
        db.execSQL("DROP TABLE IF EXISTS categories");
        onCreate(db);
    }

    private void seedMenu(SQLiteDatabase db) {
        long meals = insertCategory(db, "Meals");
        long snacks = insertCategory(db, "Snacks");
        long beverages = insertCategory(db, "Beverages");
        long desserts = insertCategory(db, "Desserts");

        insertItem(db, meals, "Chicken Kabsa",
                "Spiced basmati rice with roasted chicken, served with daqoos tomato sauce and fresh salad.", 22.00, 680);
        insertItem(db, meals, "Beef Burger Combo",
                "Grilled beef patty with cheddar, lettuce and house sauce, served with fries.", 25.00, 820);
        insertItem(db, meals, "Chicken Shawarma Wrap",
                "Marinated chicken with garlic sauce and pickles, wrapped in warm saj bread.", 14.00, 520);
        insertItem(db, meals, "Grilled Chicken Salad",
                "Fresh greens, grilled chicken breast, cherry tomatoes and lemon dressing.", 18.00, 390);
        insertItem(db, meals, "Falafel Plate",
                "Crispy falafel with hummus, tahini, salad and pita bread.", 12.00, 560);

        insertItem(db, snacks, "French Fries",
                "Golden crispy fries served with ketchup or garlic dip.", 7.00, 360);
        insertItem(db, snacks, "Cheese Fatayer (3 pcs)",
                "Freshly baked pastries filled with creamy white cheese.", 9.00, 420);
        insertItem(db, snacks, "Vegetable Samosa (4 pcs)",
                "Crunchy pastry triangles filled with spiced potatoes and peas.", 8.00, 300);
        insertItem(db, snacks, "Fresh Fruit Cup",
                "A mix of seasonal fruits, cut fresh every morning.", 10.00, 150);

        insertItem(db, beverages, "Karak Tea",
                "Strong black tea brewed with milk, cardamom and saffron.", 5.00, 180);
        insertItem(db, beverages, "Saudi Coffee",
                "Light-roasted Arabic coffee with cardamom, served with dates.", 6.00, 40);
        insertItem(db, beverages, "Iced Spanish Latte",
                "Espresso with cold milk and condensed milk over ice.", 14.00, 260);
        insertItem(db, beverages, "Fresh Orange Juice",
                "Freshly squeezed orange juice with no added sugar.", 9.00, 120);
        insertItem(db, beverages, "Mineral Water",
                "Chilled 500 ml bottle of mineral water.", 2.00, 0);

        insertItem(db, desserts, "Kunafa Cup",
                "Warm kunafa with sweet cheese and sugar syrup.", 12.00, 430);
        insertItem(db, desserts, "Chocolate Muffin",
                "Soft muffin loaded with chocolate chips.", 8.00, 380);
        insertItem(db, desserts, "Date Cake Slice",
                "Moist date cake topped with toffee sauce.", 9.00, 350);
    }

    private void seedSampleReviews(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        insertReview(db, 1, "Abdullah", 5, "Generous portion and very tasty.", now);
        insertReview(db, 1, "Omar", 4, "Good, but a little spicy for me.", now);
        insertReview(db, 10, "Khalid", 5, "Perfect between lectures.", now);
        insertReview(db, 12, "Saud", 4, "Nice and refreshing.", now);
    }

    private long insertCategory(SQLiteDatabase db, String name) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        return db.insert("categories", null, v);
    }

    private void insertItem(SQLiteDatabase db, long categoryId, String name, String description,
                            double price, int calories) {
        ContentValues v = new ContentValues();
        v.put("category_id", categoryId);
        v.put("name", name);
        v.put("description", description);
        v.put("price", price);
        v.put("calories", calories);
        db.insert("menu_items", null, v);
    }

    private void insertReview(SQLiteDatabase db, long itemId, String reviewer, float rating,
                              String comment, long createdAt) {
        ContentValues v = new ContentValues();
        v.put("item_id", itemId);
        v.put("reviewer", reviewer);
        v.put("rating", rating);
        v.put("comment", comment);
        v.put("created_at", createdAt);
        db.insert("reviews", null, v);
    }

    public List<String> getCategories() {
        List<String> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT name FROM categories ORDER BY id", null)) {
            while (c.moveToNext()) {
                list.add(c.getString(0));
            }
        }
        return list;
    }

    public List<FoodItem> getMenuItems() {
        String sql = ITEM_SELECT + " GROUP BY m.id ORDER BY c.id, m.id";
        List<FoodItem> items = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                items.add(readItem(c));
            }
        }
        return items;
    }

    public FoodItem getFoodItem(long id) {
        String sql = ITEM_SELECT + " WHERE m.id = ? GROUP BY m.id";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)})) {
            return c.moveToFirst() ? readItem(c) : null;
        }
    }

    private FoodItem readItem(Cursor c) {
        return new FoodItem(c.getLong(0), c.getString(1), c.getString(2), c.getDouble(3),
                c.getInt(4), c.getString(5), c.getDouble(6), c.getInt(7));
    }

    public int getCartQuantity(long itemId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT quantity FROM cart WHERE item_id = ?", new String[]{String.valueOf(itemId)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public void addToCart(long itemId, int quantity) {
        setCartQuantity(itemId, getCartQuantity(itemId) + quantity);
    }

    public void setCartQuantity(long itemId, int quantity) {
        SQLiteDatabase db = getWritableDatabase();
        if (quantity <= 0) {
            removeFromCart(itemId);
            return;
        }
        ContentValues v = new ContentValues();
        v.put("item_id", itemId);
        v.put("quantity", quantity);
        db.insertWithOnConflict("cart", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void removeFromCart(long itemId) {
        getWritableDatabase().delete("cart", "item_id = ?", new String[]{String.valueOf(itemId)});
    }

    public List<CartItem> getCartItems() {
        List<CartItem> list = new ArrayList<>();
        String sql = "SELECT m.id, m.name, c.name, m.price, k.quantity "
                + "FROM cart k "
                + "JOIN menu_items m ON m.id = k.item_id "
                + "JOIN categories c ON c.id = m.category_id "
                + "ORDER BY m.name";
        try (Cursor c = getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                list.add(new CartItem(c.getLong(0), c.getString(1), c.getString(2), c.getDouble(3), c.getInt(4)));
            }
        }
        return list;
    }

    public int getCartCount() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT IFNULL(SUM(quantity), 0) FROM cart", null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public double getCartTotal() {
        String sql = "SELECT IFNULL(SUM(k.quantity * m.price), 0) FROM cart k JOIN menu_items m ON m.id = k.item_id";
        try (Cursor c = getReadableDatabase().rawQuery(sql, null)) {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        }
    }

    public long placeOrder() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            double total = getCartTotal();
            if (total <= 0) {
                return -1;
            }
            ContentValues v = new ContentValues();
            v.put("total", total);
            v.put("status", "Preparing");
            v.put("created_at", System.currentTimeMillis());
            long orderId = db.insert("orders", null, v);
            db.execSQL("INSERT INTO order_items (order_id, item_id, quantity, unit_price) "
                            + "SELECT ?, k.item_id, k.quantity, m.price FROM cart k JOIN menu_items m ON m.id = k.item_id",
                    new Object[]{orderId});
            db.delete("cart", null, null);
            db.setTransactionSuccessful();
            return orderId;
        } finally {
            db.endTransaction();
        }
    }

    public void updateOrderStatus(long orderId, String status) {
        ContentValues v = new ContentValues();
        v.put("status", status);
        getWritableDatabase().update("orders", v, "id = ?", new String[]{String.valueOf(orderId)});
    }

    public void addReview(long itemId, String reviewer, float rating, String comment) {
        insertReview(getWritableDatabase(), itemId, reviewer, rating, comment, System.currentTimeMillis());
    }

    public List<Review> getReviews(long itemId) {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT id, item_id, reviewer, rating, comment, created_at FROM reviews "
                + "WHERE item_id = ? ORDER BY created_at DESC, id DESC";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(itemId)})) {
            while (c.moveToNext()) {
                list.add(new Review(c.getLong(0), c.getLong(1), c.getString(2), c.getFloat(3),
                        c.getString(4), c.getLong(5)));
            }
        }
        return list;
    }

    public int countAvailableTables(String date, String time, String area) {
        return TABLES_PER_AREA - usedTables(date, time, area).size();
    }

    private Set<Integer> usedTables(String date, String time, String area) {
        Set<Integer> used = new HashSet<>();
        String sql = "SELECT table_no FROM reservations WHERE date = ? AND time = ? AND area = ?";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{date, time, area})) {
            while (c.moveToNext()) {
                used.add(c.getInt(0));
            }
        }
        return used;
    }

    public Reservation addReservation(String name, String studentId, String date, String time,
                                      int guests, String area, String notes) {
        Set<Integer> used = usedTables(date, time, area);
        int table = -1;
        for (int i = 1; i <= TABLES_PER_AREA; i++) {
            if (!used.contains(i)) {
                table = i;
                break;
            }
        }
        if (table < 0) {
            return null;
        }
        ContentValues v = new ContentValues();
        v.put("student_name", name);
        v.put("student_id", studentId);
        v.put("date", date);
        v.put("time", time);
        v.put("guests", guests);
        v.put("area", area);
        v.put("table_no", table);
        v.put("notes", notes);
        v.put("created_at", System.currentTimeMillis());
        long id = getWritableDatabase().insert("reservations", null, v);
        if (id < 0) {
            return null;
        }
        return new Reservation(id, name, studentId, date, time, guests, area, table, notes);
    }

    public List<Reservation> getUpcomingReservations(String today) {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT id, student_name, student_id, date, time, guests, area, table_no, notes "
                + "FROM reservations WHERE date >= ? ORDER BY date, time";
        try (Cursor c = getReadableDatabase().rawQuery(sql, new String[]{today})) {
            while (c.moveToNext()) {
                list.add(new Reservation(c.getLong(0), c.getString(1), c.getString(2), c.getString(3),
                        c.getString(4), c.getInt(5), c.getString(6), c.getInt(7), c.getString(8)));
            }
        }
        return list;
    }

    public void deleteReservation(long id) {
        getWritableDatabase().delete("reservations", "id = ?", new String[]{String.valueOf(id)});
    }

    public List<FoodItem> searchMenuItems(String query, String category, int sort) {
        StringBuilder sql = new StringBuilder(ITEM_SELECT);
        List<String> args = new ArrayList<>();
        String like = "%" + (query == null ? "" : query.trim()) + "%";
        sql.append(" WHERE (m.name LIKE ? OR m.description LIKE ?)");
        args.add(like);
        args.add(like);
        if (category != null) {
            sql.append(" AND c.name = ?");
            args.add(category);
        }
        sql.append(" GROUP BY m.id ORDER BY ");
        if (sort == SORT_PRICE_LOW) {
            sql.append("m.price ASC");
        } else if (sort == SORT_PRICE_HIGH) {
            sql.append("m.price DESC");
        } else if (sort == SORT_TOP_RATED) {
            sql.append("avg_rating DESC, review_count DESC, m.name");
        } else {
            sql.append("c.id, m.id");
        }

        List<FoodItem> items = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) {
                items.add(readItem(c));
            }
        }
        return items;
    }
}
