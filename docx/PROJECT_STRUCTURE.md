# 🗂️ Cấu trúc project CookBook

Tài liệu này mô tả cách tổ chức mã nguồn, **ai sở hữu thư mục nào** và các quy ước chung để hai thành viên làm song song rồi ghép lại ít xung đột nhất.

**Ký hiệu chủ sở hữu:**

| Ký hiệu | Ý nghĩa |
|:-------:|---------|
| 🟦 **[S]** | Dùng chung. Làm cùng nhau ở giai đoạn nền, sau đó chỉ sửa khi báo cho người kia |
| 🟩 **[A]** | Thành viên A phụ trách (Công thức & nấu ăn) |
| 🟧 **[B]** | Thành viên B phụ trách (Tủ lạnh, Thực đơn, Đi chợ) |

---

## 1. Cấu trúc thư mục gốc của repo

```
cookbook/
├── .gitignore
├── README.md                     # Giới thiệu dự án, tính năng, CSDL
├── build.gradle                  # Gradle cấp project (Groovy)
├── settings.gradle
├── gradle.properties
├── gradle/
│   └── wrapper/
├── docs/
│   ├── PROJECT_STRUCTURE.md      # File này
│   ├── TASK_ASSIGNMENT.md        # Phân công & tiến độ
│   ├── images/                   # Ảnh ERD, wireframe, ảnh chụp màn hình
│   └── report/                   # Báo cáo, slide (nếu muốn lưu trong repo)
└── app/
    ├── build.gradle              # Gradle cấp module (Groovy)
    ├── proguard-rules.pro
    └── src/
        ├── main/                 # Mã nguồn chính (chi tiết ở mục 2)
        ├── test/                 # Unit test (tùy chọn)
        └── androidTest/          # Instrumented test (tùy chọn)
```

---

## 2. Cấu trúc `app/src/main`

### 2.1. Mã Java: `java/com/example/cookbook/`

```
com/example/cookbook/
│
├── model/                                  # Lớp thực thể (POJO)
│   ├── Recipe.java                         [S]
│   ├── Ingredient.java                     [S]
│   ├── RecipeIngredient.java               [S]
│   ├── Step.java                           [S]
│   ├── Category.java                       [S]
│   ├── ShoppingItem.java                   [S]
│   ├── PantryItem.java                     [S]
│   └── MealPlan.java                       [S]
│
├── database/                               # Truy cập dữ liệu
│   ├── DatabaseHelper.java                 [S]  Tạo bảng, bật khóa ngoại, nâng version
│   ├── SeedData.java                       [S]  Dữ liệu mẫu cho lần chạy đầu
│   ├── CategoryDAO.java                    [A]
│   ├── RecipeDAO.java                      [A]  CRUD, tìm kiếm/lọc, yêu thích, tìm theo nguyên liệu
│   ├── StepDAO.java                        [A]
│   ├── IngredientDAO.java                  [A]  Gợi ý tên nguyên liệu, tránh trùng
│   ├── PantryDAO.java                      [B]  CRUD, sắp hết hạn, món nên nấu
│   ├── MealPlanDAO.java                    [B]  CRUD, lấy thực đơn theo tuần
│   └── ShoppingDAO.java                    [B]  Gộp nhu cầu, trừ tồn kho, markBought
│
├── adapter/                                # RecyclerView / ViewPager2 adapters
│   ├── RecipeAdapter.java                  [A]
│   ├── IngredientRowAdapter.java           [A]  Dòng nguyên liệu động trong form
│   ├── StepRowAdapter.java                 [A]  Dòng bước động trong form
│   ├── CategoryAdapter.java                [A]
│   ├── PantryAdapter.java                  [B]
│   ├── MealPlanPagerAdapter.java           [B]  ViewPager2: mỗi trang là một ngày
│   ├── MealSlotAdapter.java                [B]  Ba bữa trong một ngày
│   └── ShoppingAdapter.java                [A]  Hiển thị danh sách đi chợ
│
├── ui/
│   ├── SplashActivity.java                 [A]
│   ├── MainActivity.java                   [S]  BottomNavigationView, 5 tab
│   │
│   ├── recipe/                             # Nhóm màn hình Công thức
│   │   ├── HomeFragment.java               [A]  Danh sách, tìm kiếm, chip lọc
│   │   ├── FavoriteFragment.java           [A]
│   │   ├── RecipeDetailActivity.java       [A]  Chi tiết, quy đổi khẩu phần, hẹn giờ
│   │   ├── RecipeEditActivity.java         [A]  Form thêm/sửa
│   │   ├── CategoryManageActivity.java     [A]
│   │   └── FindByIngredientActivity.java   [A]
│   │
│   ├── pantry/                             # Nhóm màn hình Tủ lạnh
│   │   ├── PantryFragment.java             [B]
│   │   └── PantryEditActivity.java         [B]
│   │
│   ├── meal/                               # Nhóm màn hình Thực đơn
│   │   ├── MealPlanFragment.java           [B]
│   │   ├── DayPageFragment.java            [B]  Một trang trong ViewPager2
│   │   └── PickRecipeActivity.java         [B]  Chọn món + số người cho một bữa
│   │
│   ├── shopping/                           # Màn hình Đi chợ
│   │   └── ShoppingFragment.java           [A]  Chỉ phần giao diện; logic ở ShoppingDAO của B
│   │
│   └── settings/
│       └── SettingsFragment.java           [B]
│
├── worker/
│   └── ExpiryCheckWorker.java              [B]  WorkManager kiểm tra hạn sử dụng
│
└── utils/
    ├── DateUtils.java                      [S]  yyyy-MM-dd, đầu/cuối tuần
    ├── ImageUtils.java                     [A]  Copy ảnh vào getFilesDir()
    ├── ServingConverter.java               [A]  Quy đổi khẩu phần
    ├── NotificationHelper.java             [S]  Dùng cho hẹn giờ (A) và hạn sử dụng (B)
    └── BackupUtils.java                    [B]  (làm nếu còn thời gian)
```

### 2.2. Tài nguyên: `res/`

```
res/
├── layout/
│   ├── activity_main.xml                       [S]
│   ├── activity_splash.xml                     [A]
│   │
│   ├── fragment_home.xml                       [A]
│   ├── fragment_favorite.xml                   [A]
│   ├── activity_recipe_detail.xml              [A]
│   ├── activity_recipe_edit.xml                [A]
│   ├── activity_category_manage.xml            [A]
│   ├── activity_find_by_ingredient.xml         [A]
│   ├── item_recipe.xml                         [A]
│   ├── item_recipe_ingredient_row.xml          [A]
│   ├── item_recipe_step_row.xml                [A]
│   ├── item_category.xml                       [A]
│   │
│   ├── fragment_shopping.xml                   [A]
│   ├── item_shop.xml                           [A]
│   │
│   ├── fragment_pantry.xml                     [B]
│   ├── activity_pantry_edit.xml                [B]
│   ├── item_pantry.xml                         [B]
│   │
│   ├── fragment_meal_plan.xml                  [B]
│   ├── fragment_meal_day.xml                   [B]
│   ├── activity_meal_pick_recipe.xml           [B]
│   ├── item_meal_slot.xml                      [B]
│   │
│   └── fragment_settings.xml                   [B]
│
├── menu/
│   └── bottom_nav_menu.xml                     [S]
│
├── navigation/                                 # (tùy chọn nếu dùng Navigation Component)
│
├── drawable/                                   # Icon, shape, placeholder ảnh món ăn
│   ├── ic_recipe.xml / ic_meal.xml / ic_pantry.xml / ic_shopping.xml / ic_settings.xml   [S]
│   ├── recipe_*.xml                            [A]
│   └── pantry_*.xml, meal_*.xml                [B]
│
├── values/
│   ├── colors.xml                              [S]  Màu chung (+ pantry_status_*)
│   ├── themes.xml                              [S]
│   ├── strings.xml                             [S]  Chuỗi dùng chung
│   ├── strings_recipe.xml                      [A]  Chuỗi riêng của A
│   ├── strings_pantry_meal.xml                 [B]  Chuỗi riêng của B
│   └── dimens.xml                              [S]
│
└── values-night/                               # Theme chế độ tối (làm nếu còn thời gian)
    └── themes.xml                              [S]
```

> **Mẹo giảm xung đột:** thay vì cùng sửa một `strings.xml`, mỗi người dùng file chuỗi riêng (`strings_recipe.xml`, `strings_pantry_meal.xml`). Android tự gộp tất cả file trong `values/`.

### 2.3. File cấu hình khác

```
src/main/
├── AndroidManifest.xml          [S]  Khai báo Activity, quyền, Worker
└── assets/                      # (tùy chọn) ảnh/seed data dạng file
```

---

## 3. Vai trò từng lớp

| Lớp / Gói | Trách nhiệm | Không được làm |
|-----------|-------------|----------------|
| `model` | Chứa dữ liệu, getter/setter, `toContentValues()`, hàm dựng từ `Cursor` | Chứa logic giao diện hoặc truy vấn |
| `database` | Mọi câu lệnh SQL, transaction | Tham chiếu tới `Activity`/`View` |
| `adapter` | Gắn dữ liệu vào view, bắt sự kiện click qua interface/callback | Truy vấn trực tiếp CSDL |
| `ui` | Hiển thị, nhận thao tác người dùng, gọi DAO để lấy/ghi dữ liệu | Viết SQL trực tiếp |
| `worker` | Tác vụ nền định kỳ | Cập nhật giao diện |
| `utils` | Hàm tiện ích không phụ thuộc màn hình | Giữ trạng thái |

**Luồng dữ liệu:** `ui` → `database (DAO)` → SQLite, và ngược lại đưa về `model`. `ui` không gọi SQL, `DAO` không biết gì về giao diện.

---

## 4. Quy ước đặt tên

### 4.1. Java

| Loại | Quy ước | Ví dụ |
|------|---------|-------|
| Lớp | `PascalCase` | `RecipeDetailActivity`, `PantryDAO` |
| Hàm / biến | `camelCase` | `getExpiringSoon()`, `servingCount` |
| Hằng số | `UPPER_SNAKE_CASE` | `TABLE_RECIPE`, `EXTRA_RECIPE_ID` |
| Activity | kết thúc bằng `Activity` | `PantryEditActivity` |
| Fragment | kết thúc bằng `Fragment` | `MealPlanFragment` |
| DAO | `<Tên>DAO` | `MealPlanDAO` |
| Adapter | `<Tên>Adapter` | `RecipeAdapter` |

### 4.2. Tài nguyên XML

| Loại | Quy ước | Ví dụ |
|------|---------|-------|
| Layout Activity | `activity_<tính_năng>_<màn_hình>` | `activity_recipe_edit.xml` |
| Layout Fragment | `fragment_<tên>` | `fragment_pantry.xml` |
| Layout một dòng | `item_<tên>` | `item_meal_slot.xml` |
| ID view | `<loại>_<tên>` (viết tắt loại) | `tv_recipe_name`, `btn_save`, `rv_pantry`, `et_quantity`, `iv_photo` |
| String | `<tiền_tố>_<nội_dung>` | `recipe_title_add`, `pantry_expiring_warning` |
| Màu | `<tiền_tố>_<tên>` | `pantry_status_green`, `pantry_status_red` |
| Drawable | `ic_<tên>` cho icon, `<tiền_tố>_<tên>` còn lại | `ic_pantry`, `meal_slot_bg` |

**Tiền tố theo tính năng:** `recipe_` (A), `shop_` (A), `pantry_` (B), `meal_` (B), `common_` (dùng chung).

### 4.3. CSDL

- Tên bảng `PascalCase` số ít: `Recipe`, `Pantry`, `MealPlan`... (đúng như `DatabaseHelper`). Lớp model tương ứng của bảng `Pantry` là `PantryItem`.
- Tên cột `snake_case`: `recipe_id`, `expiry_date`.
- Ngày luôn lưu dạng `yyyy-MM-dd`; loại bữa lưu `breakfast` / `lunch` / `dinner`.
- Hằng số tên bảng/cột đặt trong `DatabaseHelper`, **không** viết chuỗi tên cột rải rác trong code.

### 4.4. Intent extra

Đặt hằng số ngay trong Activity nhận dữ liệu:

```java
public class RecipeDetailActivity extends AppCompatActivity {
    public static final String EXTRA_RECIPE_ID = "recipe_id";
    ...
}
```

Mở màn hình khác chỉ qua hằng số này, không gõ chuỗi `"recipe_id"` ở nơi khác.

---

## 5. Quy ước viết code

- Mỗi lớp một file, mỗi hàm làm một việc. Hàm dài hơn khoảng 40 dòng thì tách ra.
- Thao tác ghi nhiều bảng cùng lúc luôn bọc trong transaction (`beginTransaction` / `setTransactionSuccessful` / `endTransaction`).
- Luôn đóng `Cursor` sau khi dùng (`try-with-resources` hoặc `close()` trong `finally`).
- Chuỗi hiển thị đặt trong `strings*.xml`, không gõ cứng trong layout/Java.
- Không để code tạm thời (`System.out`, `TODO` không rõ ràng) khi merge vào `main`. Nếu cần để lại thì ghi `// TODO(A): ...` hoặc `// TODO(B): ...`.
- Viết comment ngắn bằng tiếng Việt cho các câu truy vấn phức tạp (gộp đi chợ, trừ tồn kho, tìm theo nguyên liệu) vì đây là phần thầy cô hay hỏi.

---

## 6. Quy ước Git

### 6.1. Nhánh

```
main                       ← luôn chạy được, chỉ merge qua Pull Request
 ├── feature/a-recipe-list
 ├── feature/a-recipe-form
 ├── feature/b-pantry
 ├── feature/b-meal-plan
 └── fix/a-image-not-showing
```

- Đặt tên: `feature/<a|b>-<mô-tả-ngắn>` hoặc `fix/<a|b>-<mô-tả-ngắn>`.
- Không commit trực tiếp lên `main` (trừ giai đoạn nền chung).
- Nhánh sống ngắn: xong tính năng nhỏ thì merge, không giữ nhánh quá 3 ngày.
- **Mỗi 2–3 ngày** merge `main` về nhánh của mình để phát hiện xung đột sớm.

### 6.2. Commit

Dạng: `<loại>: <mô tả ngắn bằng tiếng Việt>`

| Loại | Dùng khi | Ví dụ |
|------|----------|-------|
| `feat` | Thêm tính năng | `feat: thêm màn hình tủ lạnh` |
| `fix` | Sửa lỗi | `fix: lỗi mất ảnh khi sửa công thức` |
| `refactor` | Sửa cấu trúc, không đổi hành vi | `refactor: tách ServingConverter` |
| `style` | Giao diện, định dạng | `style: căn chỉnh item_recipe` |
| `docs` | Tài liệu | `docs: cập nhật tiến độ` |
| `chore` | Cấu hình, thư viện | `chore: thêm dependency work-runtime` |

### 6.3. Pull Request

- Người kia **review trước khi merge**. Review chéo cũng giúp mỗi người hiểu cả hệ thống.
- Trước khi tạo PR: build thành công, chạy thử màn hình mình làm, không còn cảnh báo/lỗi đỏ.
- Mô tả PR ngắn gồm: đã làm gì, cách kiểm tra, có đụng tới file dùng chung không.

---

## 7. File dùng chung và cách sửa an toàn

Các file này dễ xung đột nhất khi ghép:

| File | Cách xử lý |
|------|-----------|
| `DatabaseHelper.java` | Đổi cấu trúc bảng phải **báo người kia**, tăng `DATABASE_VERSION`, xóa dữ liệu app trên máy ảo khi test. Sửa xong merge ngay |
| `AndroidManifest.xml` | Khai báo Activity/Worker của mình bằng commit nhỏ và merge sớm; mỗi người thêm vào khối riêng, có comment `<!-- A -->` / `<!-- B -->` |
| `MainActivity.java`, `bottom_nav_menu.xml` | Chốt xong ở giai đoạn nền, sau đó hạn chế sửa |
| `colors.xml`, `themes.xml`, `dimens.xml` | Màu riêng của tính năng đặt tên có tiền tố (`pantry_status_*`) |
| `strings.xml` | Dùng file chuỗi riêng theo từng người (xem mục 2.2) |
| `SeedData.java` | Người nào thêm bảng mới thì tự thêm dữ liệu mẫu của bảng đó, ở hàm riêng |

---

## 8. Điểm nối giữa phần của A và B

Đây là các chỗ hai phần gặp nhau. Chữ ký hàm phải thống nhất từ đầu và **không đổi** nếu chưa báo.

| Điểm nối | Bên gọi | Bên cung cấp | Hợp đồng |
|----------|---------|--------------|----------|
| Nút "Thêm vào thực đơn" ở chi tiết công thức | A (UI) | B | Mở `PickRecipeActivity` hoặc gọi `MealPlanDAO.insert(recipeId, date, mealType, servings)` |
| Chọn món khi xếp thực đơn | B (UI) | A | `RecipeDAO.getAll()` và tái dùng `RecipeAdapter` |
| Màn hình Đi chợ | A (UI) | B | `ShoppingDAO.getAll()`, `ShoppingDAO.markBought(itemId)` |
| Tạo danh sách đi chợ cho tuần | B (UI) | B | `ShoppingDAO.generateForWeek(startDate, endDate)` |
| "Tìm theo nguyên liệu" nạp từ tủ | A (UI) | B | `PantryDAO.getAllIngredientIds()` |
| Nhấn món gợi ý ở tab Tủ lạnh | B (UI) | A | `Intent` tới `RecipeDetailActivity` với `EXTRA_RECIPE_ID` |

Chi tiết chữ ký hàm và tiến độ nằm trong [`TASK_ASSIGNMENT.md`](TASK_ASSIGNMENT.md).

---

## 9. `.gitignore` khuyến nghị

```gitignore
# Gradle
.gradle/
build/
*/build/

# Android Studio / IntelliJ
.idea/
*.iml
local.properties
captures/

# APK / bundle
*.apk
*.aab
*.ap_

# OS
.DS_Store
Thumbs.db

# Keystore (không đưa chữ ký lên repo)
*.jks
*.keystore
```

> Nên giữ lại `gradle/wrapper/` và `gradlew` trong repo để máy nào cũng build được.

---

## 10. Checklist khởi tạo project

- [ ] Tạo project Android Studio: *Empty Views Activity*, ngôn ngữ **Java**, Build config **Groovy DSL**, Min SDK 24
- [ ] Đặt package `com.example.cookbook` (hoặc tên đã thống nhất)
- [ ] Tạo repo GitHub, đẩy project, thêm `.gitignore`, mời thành viên còn lại
- [ ] Tạo sẵn các package rỗng: `model`, `database`, `adapter`, `ui/recipe`, `ui/pantry`, `ui/meal`, `ui/shopping`, `ui/settings`, `worker`, `utils`
- [ ] Thêm dependency vào `app/build.gradle` (Material, RecyclerView, ViewPager2, WorkManager, Glide)
- [ ] Đặt `docs/` với `PROJECT_STRUCTURE.md` và `TASK_ASSIGNMENT.md`
- [ ] Thiết lập nhánh bảo vệ `main` (yêu cầu Pull Request) nếu dùng GitHub
