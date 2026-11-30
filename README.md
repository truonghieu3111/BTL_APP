# 🍳 CookBook – Sổ tay nấu ăn, tủ lạnh thông minh & thực đơn tuần

> Bài tập lớn môn **Phát triển ứng dụng cho các thiết bị di động**
> Ứng dụng Android giúp lưu công thức nấu ăn, quản lý nguyên liệu trong tủ lạnh, lên thực đơn tuần và tự động tạo danh sách đi chợ chỉ gồm phần còn thiếu.

---

## 📌 Mục lục

1. [Giới thiệu](#1-giới-thiệu)
2. [Công nghệ sử dụng](#2-công-nghệ-sử-dụng)
3. [Tính năng](#3-tính-năng)
4. [Danh sách màn hình](#4-danh-sách-màn-hình)
5. [Thiết kế cơ sở dữ liệu](#5-thiết-kế-cơ-sở-dữ-liệu)
6. [Kiến trúc & cấu trúc thư mục](#6-kiến-trúc--cấu-trúc-thư-mục)
7. [Hướng dẫn cài đặt & chạy](#7-hướng-dẫn-cài-đặt--chạy)
8. [Hướng dẫn sử dụng](#8-hướng-dẫn-sử-dụng)
9. [Các điểm kỹ thuật nổi bật](#9-các-điểm-kỹ-thuật-nổi-bật)
10. [Kế hoạch thực hiện](#10-kế-hoạch-thực-hiện)
11. [Hạn chế & hướng phát triển](#11-hạn-chế--hướng-phát-triển)
12. [Tài liệu tham khảo](#12-tài-liệu-tham-khảo)

---

## 1. Giới thiệu

### 1.1. Bối cảnh & vấn đề
Nhiều người có thói quen ghi công thức nấu ăn rải rác trong ghi chú điện thoại, ảnh chụp màn hình hoặc sổ tay giấy. Cách này khó tìm kiếm, khó chỉnh sửa và không hỗ trợ việc chuẩn bị nguyên liệu. Việc đi chợ cũng thường lặp lại những vấn đề quen thuộc: mua trùng thứ đã có, quên mua thứ còn thiếu, để nguyên liệu hết hạn mà không hay.

### 1.2. Mục tiêu
- Xây dựng ứng dụng Android **hoạt động offline hoàn toàn**, lưu trữ dữ liệu cục bộ bằng SQLite.
- Quản lý công thức nấu ăn một cách có hệ thống: tìm kiếm, lọc, yêu thích, quy đổi khẩu phần.
- Quản lý **nguyên liệu đang có trong tủ lạnh** kèm hạn sử dụng và cảnh báo sắp hết hạn.
- Lên **thực đơn theo tuần** và tạo danh sách đi chợ chỉ gồm phần nguyên liệu còn thiếu.
- Áp dụng kiến thức môn học: Activity/Fragment, RecyclerView, ViewPager2, SQLite, Intent, Notification, WorkManager, quản lý bộ nhớ và quyền truy cập.

### 1.3. Đối tượng sử dụng
Người nấu ăn tại nhà, sinh viên ở trọ, người mới học nấu ăn, gia đình nhỏ muốn lên kế hoạch bữa ăn.

### 1.4. Luồng sử dụng tổng quát

```mermaid
flowchart LR
    A[Công thức] --> B[Thực đơn tuần]
    B --> C[Danh sách đi chợ<br/>chỉ phần còn thiếu]
    C -->|Đánh dấu đã mua| D[Tủ lạnh]
    D -->|Gợi ý món sắp hết hạn| A
    D -.->|Trừ tồn kho| C
```

---

## 2. Công nghệ sử dụng

| Hạng mục | Chi tiết |
|----------|----------|
| IDE | Android Studio (bản ổn định mới nhất) |
| Ngôn ngữ | Java (JDK 11 trở lên) |
| Build system | Gradle (Groovy DSL – `build.gradle`) |
| Cơ sở dữ liệu | SQLite qua `SQLiteOpenHelper` |
| Min SDK / Target SDK | 24 (Android 7.0) / 34 |
| Giao diện | Material Components, ConstraintLayout, RecyclerView, CardView, ViewPager2 |
| Hiển thị ảnh | Glide |
| Tác vụ nền | WorkManager (kiểm tra hạn sử dụng hằng ngày) |
| Điều hướng | Fragment + BottomNavigationView |
| Quản lý mã nguồn | Git & GitHub |

### Thư viện (khai báo trong `app/build.gradle`)

```groovy
dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.cardview:cardview:1.0.0'
    implementation 'androidx.viewpager2:viewpager2:1.0.0'
    implementation 'androidx.work:work-runtime:2.9.0'
    implementation 'com.github.bumptech.glide:glide:4.16.0'
    annotationProcessor 'com.github.bumptech.glide:compiler:4.16.0'
}
```

> Phiên bản thư viện mang tính tham khảo, hãy dùng phiên bản mà Android Studio gợi ý cho dự án của bạn.

---

## 3. Tính năng

### 3.1. Nhóm chức năng cơ bản

| Mã | Chức năng | Mô tả |
|----|-----------|-------|
| F01 | Quản lý công thức | Thêm, xem, sửa, xóa công thức (tên, mô tả, ảnh, thời gian nấu, khẩu phần, độ khó) |
| F02 | Quản lý nguyên liệu | Gắn nhiều nguyên liệu với số lượng và đơn vị cho mỗi công thức |
| F03 | Quản lý các bước nấu | Thêm/sửa/xóa/sắp xếp các bước thực hiện |
| F04 | Quản lý danh mục | Món chính, canh, tráng miệng, đồ uống, món chay… |
| F05 | Yêu thích | Đánh dấu và xem danh sách công thức yêu thích |
| F06 | Tìm kiếm & lọc | Tìm theo tên; lọc theo danh mục, độ khó, thời gian nấu |

### 3.2. Nhóm chức năng nâng cao

| Mã | Chức năng | Mô tả |
|----|-----------|-------|
| F07 | Tìm theo nguyên liệu | Chọn các nguyên liệu đang có, app trả về món nấu được (khớp hoàn toàn hoặc khớp nhiều nhất) |
| F08 | Danh sách đi chợ | Chọn nhiều công thức, app gộp nguyên liệu, cộng dồn số lượng, có checkbox "đã mua" |
| F09 | Quy đổi khẩu phần | Đổi số người ăn, số lượng nguyên liệu tự điều chỉnh theo tỉ lệ |
| F10 | Hẹn giờ nấu | Mỗi bước có thể gắn thời gian, đếm ngược và báo bằng Notification |
| F11 | Chia sẻ công thức | Gửi công thức dạng văn bản qua các ứng dụng khác (Zalo, Messenger, Mail…) |
| F12 | Sao lưu & khôi phục | Xuất/nhập dữ liệu ra file (bao gồm cả tủ lạnh và thực đơn) |
| F13 | Chế độ sáng/tối | Đổi giao diện theo lựa chọn người dùng |

### 3.3. Nhóm chức năng mở rộng

#### F14 – Tủ lạnh thông minh (Pantry)
Quản lý nguyên liệu đang có ở nhà.

- Thêm/sửa/xóa nguyên liệu trong tủ: số lượng, đơn vị, ngày hết hạn.
- Màu cảnh báo theo hạn sử dụng:
  - 🟢 Xanh: còn hạn dài
  - 🟡 Vàng: còn từ 0 đến 3 ngày
  - 🔴 Đỏ: đã hết hạn
- Thông báo mỗi sáng, ví dụ "Có 3 nguyên liệu sắp hết hạn".
- Nút **"Món nên nấu hôm nay"**: ưu tiên công thức dùng nhiều nguyên liệu sắp hết hạn.
- Chức năng "Tìm theo nguyên liệu" (F07) có thể nạp sẵn nguyên liệu từ tủ lạnh.

#### F15 – Thực đơn tuần (Meal Planner)
Xếp món cho từng bữa trong tuần.

- Màn hình xem theo tuần, mỗi ngày một tab, mỗi ngày có 3 bữa: sáng, trưa, tối.
- Chạm vào bữa để chọn công thức và số người ăn của bữa đó.
- Sao chép thực đơn tuần này sang tuần sau.
- Xóa hoặc đổi món cho từng bữa.

#### F16 – Đi chợ thông minh (liên kết F08, F14, F15)
- Nút **"Tạo danh sách đi chợ cho tuần"**: gộp nguyên liệu của mọi bữa trong tuần, tính theo số người ăn.
- Tự **trừ phần đã có trong tủ lạnh**, chỉ liệt kê phần còn thiếu. Ví dụ thực đơn cần 6 quả trứng, tủ còn 2 quả thì ghi cần mua 4 quả.
- Khi đánh dấu "đã mua", số lượng tự cộng vào tủ lạnh.

---

## 4. Danh sách màn hình

| STT | Màn hình | Nội dung chính |
|:---:|----------|----------------|
| 1 | Splash | Logo, tên ứng dụng, khởi tạo CSDL lần đầu |
| 2 | Trang chủ | Danh sách công thức, ô tìm kiếm, chip lọc danh mục |
| 3 | Chi tiết công thức | Ảnh, thông tin, nguyên liệu, các bước, nút yêu thích, thêm vào giỏ đi chợ, thêm vào thực đơn, chia sẻ |
| 4 | Thêm/Sửa công thức | Form nhập, thêm/xóa động dòng nguyên liệu và bước |
| 5 | Tìm theo nguyên liệu | Chọn nguyên liệu (hoặc lấy từ tủ lạnh), hiển thị món gợi ý |
| 6 | Yêu thích | Danh sách công thức đã đánh dấu |
| 7 | Thực đơn tuần | ViewPager2 theo ngày, 3 bữa mỗi ngày, nút tạo danh sách đi chợ |
| 8 | Chọn món cho bữa ăn | Dialog/Activity chọn công thức và số người ăn |
| 9 | Tủ lạnh | Danh sách nguyên liệu có màu cảnh báo hạn, nút "Món nên nấu hôm nay" |
| 10 | Thêm/Sửa nguyên liệu trong tủ | Form nhập số lượng, đơn vị, hạn sử dụng (DatePicker) |
| 11 | Danh sách đi chợ | Nguyên liệu đã gộp, phần còn thiếu, checkbox đã mua |
| 12 | Quản lý danh mục | Thêm/sửa/xóa danh mục |
| 13 | Cài đặt | Chế độ sáng/tối, bật/tắt thông báo, sao lưu, khôi phục |

### Sơ đồ luồng điều hướng

```mermaid
flowchart LR
    A[Splash] --> B[Trang chủ]
    B --> C[Chi tiết công thức]
    B --> D[Thêm / Sửa công thức]
    C --> D
    C --> L[Chọn món cho bữa ăn]
    B --> E[Tìm theo nguyên liệu]
    B --> F[Yêu thích]
    B --> M[Thực đơn tuần]
    M --> L
    M --> G[Danh sách đi chợ]
    B --> P[Tủ lạnh]
    P --> Q[Thêm / Sửa nguyên liệu]
    P --> C
    G -->|Đã mua| P
    B --> G
    B --> H[Cài đặt]
    H --> I[Quản lý danh mục]
```

> Điều hướng chính qua `BottomNavigationView` gồm 5 tab: **Công thức, Thực đơn, Tủ lạnh, Đi chợ, Cài đặt**. Mục Yêu thích và Tìm theo nguyên liệu đặt trong tab Công thức.

---

## 5. Thiết kế cơ sở dữ liệu

### 5.1. Sơ đồ quan hệ (ERD)

```mermaid
erDiagram
    CATEGORY ||--o{ RECIPE : "chứa"
    RECIPE ||--o{ RECIPE_INGREDIENT : "có"
    INGREDIENT ||--o{ RECIPE_INGREDIENT : "được dùng trong"
    RECIPE ||--o{ STEP : "gồm"
    RECIPE ||--o{ MEAL_PLAN : "được xếp lịch"
    INGREDIENT ||--o{ SHOPPING_ITEM : "được mua"
    INGREDIENT ||--o{ PANTRY : "có trong tủ"

    CATEGORY {
        int id PK
        string name
    }
    RECIPE {
        int id PK
        string name
        string description
        string image_path
        int cook_time
        int servings
        int difficulty
        int is_favorite
        int category_id FK
        string created_at
    }
    INGREDIENT {
        int id PK
        string name
        string default_unit
    }
    RECIPE_INGREDIENT {
        int id PK
        int recipe_id FK
        int ingredient_id FK
        real quantity
        string unit
    }
    STEP {
        int id PK
        int recipe_id FK
        int step_order
        string content
        int timer_minutes
    }
    SHOPPING_ITEM {
        int id PK
        int ingredient_id FK
        real quantity
        string unit
        int is_bought
    }
    PANTRY {
        int id PK
        int ingredient_id FK
        real quantity
        string unit
        string expiry_date
    }
    MEAL_PLAN {
        int id PK
        int recipe_id FK
        string date
        string meal_type
        int servings
    }
```

### 5.2. Mô tả các bảng

| Bảng | Vai trò |
|------|---------|
| `Category` | Danh mục món ăn |
| `Recipe` | Thông tin chung của công thức |
| `Ingredient` | Danh mục nguyên liệu dùng chung (tránh trùng lặp tên) |
| `RecipeIngredient` | Bảng trung gian quan hệ **nhiều–nhiều** giữa công thức và nguyên liệu, lưu kèm số lượng và đơn vị |
| `Step` | Các bước nấu của từng công thức, có thứ tự và thời gian hẹn giờ tùy chọn |
| `ShoppingItem` | Các mục trong danh sách đi chợ |
| `Pantry` | Nguyên liệu đang có trong tủ lạnh, kèm số lượng và hạn sử dụng |
| `MealPlan` | Thực đơn theo ngày và bữa (`sáng`, `trưa`, `tối`), kèm số người ăn |

### 5.3. Câu lệnh tạo bảng

```sql
CREATE TABLE Category (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE Recipe (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    description TEXT,
    image_path TEXT,
    cook_time INTEGER DEFAULT 0,        -- phút
    servings INTEGER DEFAULT 1,
    difficulty INTEGER DEFAULT 1,       -- 1: dễ, 2: vừa, 3: khó
    is_favorite INTEGER DEFAULT 0,      -- 0/1
    category_id INTEGER,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES Category(id) ON DELETE SET NULL
);

CREATE TABLE Ingredient (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    default_unit TEXT
);

CREATE TABLE RecipeIngredient (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    recipe_id INTEGER NOT NULL,
    ingredient_id INTEGER NOT NULL,
    quantity REAL NOT NULL,
    unit TEXT,
    FOREIGN KEY (recipe_id) REFERENCES Recipe(id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES Ingredient(id) ON DELETE CASCADE
);

CREATE TABLE Step (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    recipe_id INTEGER NOT NULL,
    step_order INTEGER NOT NULL,
    content TEXT NOT NULL,
    timer_minutes INTEGER DEFAULT 0,
    FOREIGN KEY (recipe_id) REFERENCES Recipe(id) ON DELETE CASCADE
);

CREATE TABLE ShoppingItem (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ingredient_id INTEGER NOT NULL,
    quantity REAL NOT NULL,
    unit TEXT,
    is_bought INTEGER DEFAULT 0,
    FOREIGN KEY (ingredient_id) REFERENCES Ingredient(id) ON DELETE CASCADE
);

CREATE TABLE Pantry (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ingredient_id INTEGER NOT NULL,
    quantity REAL NOT NULL,
    unit TEXT,
    expiry_date TEXT,                   -- định dạng yyyy-MM-dd, có thể NULL
    FOREIGN KEY (ingredient_id) REFERENCES Ingredient(id) ON DELETE CASCADE
);

CREATE TABLE MealPlan (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    recipe_id INTEGER NOT NULL,
    date TEXT NOT NULL,                 -- định dạng yyyy-MM-dd
    meal_type TEXT NOT NULL,            -- 'breakfast' | 'lunch' | 'dinner'
    servings INTEGER DEFAULT 1,
    FOREIGN KEY (recipe_id) REFERENCES Recipe(id) ON DELETE CASCADE
);
```

> Cần bật khóa ngoại trong `onConfigure()` của `SQLiteOpenHelper`: `db.setForeignKeyConstraintsEnabled(true);`

### 5.4. Các truy vấn quan trọng

**Tìm món nấu được từ các nguyên liệu đã chọn** (ví dụ id 1, 2, 3 – phải có đủ cả 3):

```sql
SELECT r.*
FROM Recipe r
JOIN RecipeIngredient ri ON r.id = ri.recipe_id
WHERE ri.ingredient_id IN (1, 2, 3)
GROUP BY r.id
HAVING COUNT(DISTINCT ri.ingredient_id) = 3;
```

Muốn xếp hạng theo độ khớp, bỏ `HAVING` và thêm `ORDER BY COUNT(DISTINCT ri.ingredient_id) DESC`.

**Gộp nguyên liệu cho danh sách đi chợ từ các công thức đã chọn:**

```sql
SELECT i.id, i.name, ri.unit, SUM(ri.quantity) AS total
FROM RecipeIngredient ri
JOIN Ingredient i ON i.id = ri.ingredient_id
WHERE ri.recipe_id IN (5, 8, 12)
GROUP BY ri.ingredient_id, ri.unit;
```

**Tìm kiếm và lọc kết hợp:**

```sql
SELECT * FROM Recipe
WHERE name LIKE '%' || ? || '%'
  AND (? = 0 OR category_id = ?)
  AND (? = 0 OR difficulty = ?)
ORDER BY created_at DESC;
```

**Nguyên liệu sắp hết hạn trong 3 ngày tới (dùng cho thông báo và màu cảnh báo):**

```sql
SELECT p.*, i.name
FROM Pantry p
JOIN Ingredient i ON i.id = p.ingredient_id
WHERE p.expiry_date IS NOT NULL
  AND p.expiry_date <= date('now', '+3 day')
ORDER BY p.expiry_date ASC;
```

**"Món nên nấu hôm nay" – ưu tiên món dùng nguyên liệu sắp hết hạn:**

```sql
SELECT r.*, COUNT(DISTINCT ri.ingredient_id) AS expiring_count
FROM Recipe r
JOIN RecipeIngredient ri ON ri.recipe_id = r.id
JOIN Pantry p ON p.ingredient_id = ri.ingredient_id
WHERE p.expiry_date IS NOT NULL
  AND p.expiry_date >= date('now')
  AND p.expiry_date <= date('now', '+3 day')
GROUP BY r.id
ORDER BY expiring_count DESC, r.cook_time ASC;
```

**Thực đơn của một tuần:**

```sql
SELECT mp.*, r.name, r.image_path
FROM MealPlan mp
JOIN Recipe r ON r.id = mp.recipe_id
WHERE mp.date BETWEEN ? AND ?
ORDER BY mp.date, CASE mp.meal_type
    WHEN 'breakfast' THEN 1
    WHEN 'lunch' THEN 2
    ELSE 3 END;
```

**Danh sách đi chợ cho tuần: nhu cầu của thực đơn trừ đi tồn kho trong tủ lạnh:**

```sql
SELECT i.id, i.name, need.unit,
       need.total - IFNULL(p.quantity, 0) AS missing
FROM (
    SELECT ri.ingredient_id, ri.unit,
           SUM(ri.quantity * mp.servings * 1.0 / r.servings) AS total
    FROM MealPlan mp
    JOIN Recipe r ON r.id = mp.recipe_id
    JOIN RecipeIngredient ri ON ri.recipe_id = r.id
    WHERE mp.date BETWEEN ? AND ?
    GROUP BY ri.ingredient_id, ri.unit
) need
JOIN Ingredient i ON i.id = need.ingredient_id
LEFT JOIN (
    SELECT ingredient_id, unit, SUM(quantity) AS quantity
    FROM Pantry
    GROUP BY ingredient_id, unit
) p ON p.ingredient_id = need.ingredient_id AND p.unit = need.unit
WHERE need.total - IFNULL(p.quantity, 0) > 0;
```

---

## 6. Kiến trúc & cấu trúc thư mục

Ứng dụng tổ chức theo hướng phân lớp **Model – DAO – UI** để tách biệt truy cập dữ liệu và giao diện.

```
app/src/main/
├── java/com/example/cookbook/
│   ├── model/                 # Các lớp thực thể (POJO)
│   │   ├── Recipe.java
│   │   ├── Ingredient.java
│   │   ├── RecipeIngredient.java
│   │   ├── Step.java
│   │   ├── Category.java
│   │   ├── ShoppingItem.java
│   │   ├── PantryItem.java
│   │   └── MealPlan.java
│   ├── database/
│   │   ├── DatabaseHelper.java      # SQLiteOpenHelper, tạo bảng, seed data
│   │   ├── RecipeDAO.java
│   │   ├── IngredientDAO.java
│   │   ├── StepDAO.java
│   │   ├── CategoryDAO.java
│   │   ├── ShoppingDAO.java
│   │   ├── PantryDAO.java
│   │   └── MealPlanDAO.java
│   ├── adapter/               # RecyclerView / ViewPager2 adapters
│   │   ├── RecipeAdapter.java
│   │   ├── IngredientRowAdapter.java
│   │   ├── StepRowAdapter.java
│   │   ├── ShoppingAdapter.java
│   │   ├── PantryAdapter.java
│   │   ├── MealPlanPagerAdapter.java
│   │   └── MealSlotAdapter.java
│   ├── ui/
│   │   ├── SplashActivity.java
│   │   ├── MainActivity.java        # chứa BottomNavigationView
│   │   ├── HomeFragment.java
│   │   ├── FavoriteFragment.java
│   │   ├── MealPlanFragment.java
│   │   ├── PantryFragment.java
│   │   ├── ShoppingFragment.java
│   │   ├── SettingsFragment.java
│   │   ├── RecipeDetailActivity.java
│   │   ├── RecipeEditActivity.java
│   │   ├── PantryEditActivity.java
│   │   ├── PickRecipeActivity.java
│   │   └── FindByIngredientActivity.java
│   ├── worker/
│   │   └── ExpiryCheckWorker.java   # WorkManager kiểm tra hạn sử dụng hằng ngày
│   └── utils/
│       ├── ImageUtils.java          # copy ảnh vào bộ nhớ trong
│       ├── BackupUtils.java         # sao lưu/khôi phục
│       ├── NotificationHelper.java
│       ├── DateUtils.java           # định dạng yyyy-MM-dd, tính đầu/cuối tuần
│       └── ServingConverter.java    # quy đổi khẩu phần
└── res/
    ├── layout/
    ├── drawable/
    ├── values/                # colors, strings, themes
    └── values-night/          # theme chế độ tối
```

---

## 7. Hướng dẫn cài đặt & chạy

### 7.1. Yêu cầu
- Android Studio bản ổn định mới nhất
- JDK 11 trở lên (đi kèm Android Studio)
- Máy ảo (AVD) Android 7.0 trở lên hoặc điện thoại thật bật chế độ nhà phát triển

### 7.2. Các bước

```bash
# 1. Clone dự án
git clone https://github.com/<ten-tai-khoan>/cookbook.git

# 2. Mở bằng Android Studio
#    File > Open > chọn thư mục "cookbook"

# 3. Chờ Gradle Sync hoàn tất

# 4. Chạy ứng dụng
#    Chọn thiết bị > nhấn Run (Shift + F10)
```

### 7.3. Cài đặt bằng file APK
Build APK tại `Build > Build Bundle(s) / APK(s) > Build APK(s)`, file nằm ở `app/build/outputs/apk/debug/`.

### 7.4. Xử lý lỗi thường gặp

| Lỗi | Cách xử lý |
|-----|-----------|
| Gradle sync thất bại | Kiểm tra kết nối mạng, chọn `File > Invalidate Caches / Restart` |
| Ảnh không hiển thị | Kiểm tra quyền đọc ảnh và đường dẫn được lưu trong bảng `Recipe` |
| Xóa công thức nhưng nguyên liệu còn sót | Kiểm tra đã bật `setForeignKeyConstraintsEnabled(true)` |
| Không nhận được Notification | Từ Android 13, cần xin quyền `POST_NOTIFICATIONS` lúc chạy |
| Thông báo hạn sử dụng không hiện đúng giờ | WorkManager không đảm bảo chính xác từng phút; kiểm tra chế độ tiết kiệm pin của máy |
| Danh sách đi chợ báo thiếu dù tủ có đủ | Kiểm tra đơn vị: tủ ghi `kg` còn công thức ghi `g` sẽ không được trừ vào nhau |

---

## 8. Hướng dẫn sử dụng

1. **Xem công thức:** mở ứng dụng, chọn một món ở trang chủ để xem chi tiết.
2. **Thêm công thức:** nhấn nút `+`, nhập thông tin, thêm nguyên liệu và các bước, chọn ảnh rồi lưu.
3. **Tìm kiếm:** gõ tên món vào ô tìm kiếm hoặc chạm vào chip danh mục để lọc.
4. **Tìm theo nguyên liệu:** vào mục "Tìm theo nguyên liệu", chọn nguyên liệu (hoặc nạp từ tủ lạnh) và xem món gợi ý.
5. **Đổi khẩu phần:** ở màn hình chi tiết, tăng/giảm số người ăn, số lượng nguyên liệu tự cập nhật.
6. **Hẹn giờ:** chạm vào biểu tượng đồng hồ ở bước có thời gian để bắt đầu đếm ngược.
7. **Quản lý tủ lạnh:** vào tab Tủ lạnh, nhấn `+` để thêm nguyên liệu kèm số lượng và hạn sử dụng. Nguyên liệu sắp hết hạn được tô màu vàng, đã hết hạn tô màu đỏ.
8. **Món nên nấu hôm nay:** trong tab Tủ lạnh, nhấn nút gợi ý để xem các món dùng nguyên liệu sắp hết hạn.
9. **Lên thực đơn:** vào tab Thực đơn, chọn ngày, chạm vào bữa sáng/trưa/tối, chọn công thức và số người ăn.
10. **Sao chép thực đơn:** dùng nút "Sao chép sang tuần sau" để tái sử dụng thực đơn.
11. **Đi chợ:** trong tab Thực đơn nhấn "Tạo danh sách đi chợ", app chỉ liệt kê phần còn thiếu so với tủ lạnh. Mở tab Đi chợ và tích vào những thứ đã mua, số lượng sẽ tự cộng vào tủ lạnh.
12. **Sao lưu:** vào Cài đặt > Sao lưu để xuất dữ liệu, hoặc Khôi phục để nhập lại.

---

## 9. Các điểm kỹ thuật nổi bật

- **Lưu ảnh bằng đường dẫn, không dùng BLOB:** ảnh được copy vào `getFilesDir()` của ứng dụng, chỉ lưu đường dẫn trong SQLite. Cách này giữ CSDL nhẹ và truy vấn nhanh, đồng thời ảnh không mất khi ảnh gốc trong thư viện bị xóa.
- **Quan hệ nhiều–nhiều:** `RecipeIngredient` cho phép một nguyên liệu dùng ở nhiều công thức và truy vấn ngược để gợi ý món.
- **Toàn vẹn dữ liệu:** dùng `FOREIGN KEY` kết hợp `ON DELETE CASCADE`, xóa công thức sẽ xóa luôn các bước, nguyên liệu và các bữa trong thực đơn liên quan.
- **Tránh nguyên liệu trùng tên:** ô nhập nguyên liệu dùng `AutoCompleteTextView` gợi ý từ bảng `Ingredient`; cột `name` có ràng buộc `UNIQUE`. Bảng `Pantry` và `RecipeIngredient` cùng tham chiếu một bảng `Ingredient` nên hai bên so khớp được với nhau.
- **Form động:** phần thêm/xóa dòng nguyên liệu và bước dùng `RecyclerView` với adapter riêng, giữ dữ liệu trong danh sách tạm rồi ghi vào CSDL trong một **transaction** khi bấm Lưu.
- **Quy đổi khẩu phần:** số lượng mới = `quantity × (khẩu phần mới / khẩu phần gốc)`, làm tròn khi hiển thị. Cùng công thức này được dùng khi tính nhu cầu nguyên liệu của thực đơn.
- **Gộp đơn vị:** chỉ cộng dồn và trừ tồn kho khi cùng đơn vị; khác đơn vị sẽ hiển thị thành dòng riêng để tránh sai số.
- **Cảnh báo hạn sử dụng bằng WorkManager:** `ExpiryCheckWorker` chạy định kỳ mỗi ngày (`PeriodicWorkRequest`), truy vấn `Pantry` và gửi Notification. WorkManager ít bị hệ điều hành hạn chế hơn `AlarmManager` và vẫn chạy lại sau khi khởi động máy.
- **Xử lý ngày tháng thống nhất:** mọi ngày lưu dạng `yyyy-MM-dd` để dùng được `BETWEEN` và hàm `date()` của SQLite; việc tính đầu/cuối tuần gom vào `DateUtils`.
- **Thực đơn dạng ViewPager2:** mỗi trang là một ngày, `TabLayoutMediator` hiển thị thứ/ngày trên thanh tab.
- **Dữ liệu mẫu (seed data):** `DatabaseHelper.onCreate()` nạp sẵn danh mục và 10–15 công thức, cùng một ít nguyên liệu trong tủ để demo được ngay.

### Ví dụ 1: ghi công thức bằng transaction

```java
public long insertRecipeFull(Recipe recipe, List<RecipeIngredient> items, List<Step> steps) {
    SQLiteDatabase db = getWritableDatabase();
    db.beginTransaction();
    try {
        long recipeId = db.insert("Recipe", null, recipe.toContentValues());
        for (RecipeIngredient ri : items) {
            ri.setRecipeId(recipeId);
            db.insert("RecipeIngredient", null, ri.toContentValues());
        }
        for (Step s : steps) {
            s.setRecipeId(recipeId);
            db.insert("Step", null, s.toContentValues());
        }
        db.setTransactionSuccessful();
        return recipeId;
    } finally {
        db.endTransaction();
    }
}
```

### Ví dụ 2: đánh dấu "đã mua" thì cộng vào tủ lạnh

```java
public void markBought(ShoppingItem item) {
    SQLiteDatabase db = getWritableDatabase();
    db.beginTransaction();
    try {
        ContentValues cv = new ContentValues();
        cv.put("is_bought", 1);
        db.update("ShoppingItem", cv, "id = ?", new String[]{String.valueOf(item.getId())});

        // Nếu tủ đã có cùng nguyên liệu và đơn vị thì cộng dồn, ngược lại thêm dòng mới
        Cursor c = db.rawQuery(
            "SELECT id, quantity FROM Pantry WHERE ingredient_id = ? AND unit = ? LIMIT 1",
            new String[]{String.valueOf(item.getIngredientId()), item.getUnit()});
        if (c.moveToFirst()) {
            ContentValues up = new ContentValues();
            up.put("quantity", c.getDouble(1) + item.getQuantity());
            db.update("Pantry", up, "id = ?", new String[]{String.valueOf(c.getLong(0))});
        } else {
            ContentValues in = new ContentValues();
            in.put("ingredient_id", item.getIngredientId());
            in.put("quantity", item.getQuantity());
            in.put("unit", item.getUnit());
            db.insert("Pantry", null, in);
        }
        c.close();
        db.setTransactionSuccessful();
    } finally {
        db.endTransaction();
    }
}
```

### Ví dụ 3: đặt lịch kiểm tra hạn sử dụng mỗi ngày

```java
PeriodicWorkRequest request =
        new PeriodicWorkRequest.Builder(ExpiryCheckWorker.class, 1, TimeUnit.DAYS)
                .build();

WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "expiry_check",
        ExistingPeriodicWorkPolicy.KEEP,
        request);
```

---

## 10. Kế hoạch thực hiện

| Tuần | Nội dung | Kết quả |
|:----:|----------|---------|
| 1 | Chốt yêu cầu, thiết kế CSDL (8 bảng), vẽ wireframe | ERD, danh sách màn hình |
| 2 | Dựng project, `DatabaseHelper`, model, DAO, seed data | CSDL chạy được |
| 3 | Trang chủ, chi tiết công thức, yêu thích | Xem dữ liệu hoàn chỉnh |
| 4 | Form thêm/sửa công thức, chọn ảnh, quản lý danh mục | CRUD công thức đầy đủ |
| 5 | Tìm kiếm & lọc, tìm theo nguyên liệu, quy đổi khẩu phần | Chức năng nâng cao 1 |
| 6 | Tủ lạnh: CRUD, màu cảnh báo, `WorkManager` thông báo | F14 hoàn chỉnh |
| 7 | Thực đơn tuần: ViewPager2, chọn món, sao chép tuần | F15 hoàn chỉnh |
| 8 | Danh sách đi chợ thông minh, trừ tồn kho, "đã mua" cộng vào tủ | F16 hoàn chỉnh, luồng khép kín |
| 9 | Hẹn giờ nấu, chia sẻ, sao lưu/khôi phục, dark mode | Hoàn thiện tính năng |
| 10 | Kiểm thử, sửa lỗi, báo cáo, slide, quay video demo | Nộp bài |

> Điều chỉnh số tuần cho khớp với thời hạn thực tế của môn học.

### Danh sách kiểm thử gợi ý cho phần mở rộng

- Thêm nguyên liệu vào tủ với hạn đã qua, hôm nay, sau 2 ngày, sau 10 ngày và kiểm tra màu hiển thị.
- Xếp cùng một món vào nhiều bữa, kiểm tra số lượng nguyên liệu được cộng dồn đúng.
- Tủ có đủ, thiếu một phần và hoàn toàn không có nguyên liệu: kiểm tra danh sách đi chợ.
- Đánh dấu "đã mua" hai lần liên tiếp, đảm bảo không cộng trùng vào tủ.
- Xóa công thức đang nằm trong thực đơn, kiểm tra các bữa liên quan bị xóa theo.
- Tuần có ngày chuyển tháng/năm để kiểm tra `BETWEEN` và tính đầu/cuối tuần.
- Sao lưu rồi khôi phục, kiểm tra đủ dữ liệu ở cả 8 bảng.

---

## 11. Hạn chế & hướng phát triển

### Hạn chế hiện tại
- Dữ liệu chỉ lưu trên một thiết bị, chưa đồng bộ giữa nhiều máy.
- Chưa quy đổi tự động giữa các đơn vị khác nhau (g ↔ kg, ml ↔ l), nên phép trừ tồn kho chỉ chính xác khi cùng đơn vị.
- Chưa tự trừ nguyên liệu khỏi tủ lạnh khi đánh dấu đã nấu một món.
- Chưa có tính năng nhập công thức từ website hoặc từ ảnh.

### Hướng phát triển
- Bảng quy đổi đơn vị và tự trừ tồn kho sau khi nấu.
- Đồng bộ đám mây và chia sẻ công thức giữa người dùng (Firebase).
- Chuyển sang **Room** để giảm mã lặp và kiểm tra truy vấn lúc biên dịch.
- Thêm thông tin dinh dưỡng, đánh giá sao, nhật ký nấu ăn và thống kê.
- Chế độ nấu (Cooking Mode): chữ lớn, giữ màn hình sáng, đọc từng bước bằng `TextToSpeech`.
- Quét mã vạch để thêm nguyên liệu vào tủ lạnh.
- Widget màn hình chính hiển thị "món hôm nay".

---

## 12. Tài liệu tham khảo

- Android Developers – [SQLite database](https://developer.android.com/training/data-storage/sqlite)
- Android Developers – [RecyclerView](https://developer.android.com/develop/ui/views/layout/recyclerview)
- Android Developers – [ViewPager2](https://developer.android.com/develop/ui/views/animations/vp2-migration)
- Android Developers – [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- Android Developers – [Notifications](https://developer.android.com/develop/ui/views/notifications)
- Material Design – [Components](https://m3.material.io/components)
- Glide – [Tài liệu chính thức](https://bumptech.github.io/glide/)
- SQLite – [Tài liệu SQL](https://www.sqlite.org/lang.html) và [hàm ngày giờ](https://www.sqlite.org/lang_datefunc.html)
