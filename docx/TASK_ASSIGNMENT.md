# 📋 Phân công công việc – CookBook

> **Hạn hoàn thành sản phẩm: 25/12/2026** · Hạn báo cáo: 31/12/2026
> Cập nhật gần nhất: 30/11/2026

Tài liệu này là nguồn chính cho việc phân công, mốc thời gian, hợp đồng hàm giữa hai thành viên và theo dõi tiến độ. Cấu trúc thư mục và quy ước code xem tại [`PROJECT_STRUCTURE.md`](PROJECT_STRUCTURE.md).

---

## 1. Nguyên tắc chia việc

- **Chia theo tính năng (vertical slice):** mỗi thành viên tự làm trọn vẹn từ bảng CSDL/DAO, logic đến giao diện của nhóm tính năng được giao. Cả hai đều làm cả frontend và backend.
- **Giai đoạn nền làm chung** để không ai phải chờ ai.
- **Chốt hợp đồng hàm** giữa hai phần ngay từ đầu; khi phần của người kia chưa xong thì dùng **stub** (hàm trả dữ liệu giả đúng chữ ký).
- **Review chéo** mọi Pull Request.

| Ký hiệu | Thành viên | Phụ trách |
|:-------:|-----------|-----------|
| **A** | _[Tên thành viên A]_ | Công thức & nấu ăn, màn hình Đi chợ (giao diện) |
| **B** | _[Tên thành viên B]_ | Tủ lạnh, Thực đơn tuần, logic Đi chợ, Cài đặt |

---

## 2. Phạm vi theo mức ưu tiên

Do thời gian ngắn (khoảng 3,5 tuần), phạm vi được chia thành 4 mức. Hoàn thành các mức theo thứ tự, không làm mức sau khi mức trước chưa xong.

| Mức | Mã | Chức năng | Người làm |
|-----|----|-----------|:---------:|
| 🔴 **Bắt buộc** | F01–F03 | CRUD công thức, nguyên liệu, các bước | A |
| | F04 | Danh mục (bản đơn giản) | A |
| | F06 | Tìm kiếm và lọc | A |
| | F14 | Tủ lạnh: CRUD + màu cảnh báo hạn | B |
| | F15 | Thực đơn tuần: xếp món vào bữa | B |
| | F16 | Đi chợ thông minh: gộp nhu cầu, trừ tồn kho, "đã mua" cộng vào tủ (gộp luôn F08) | B (logic), A (giao diện) |
| | – | Seed data, khung app | Cả hai |
| 🟠 **Nên có** | F05 | Yêu thích | A |
| | F07 | Tìm theo nguyên liệu (nạp từ tủ lạnh) | A |
| | F09 | Quy đổi khẩu phần | A |
| | – | "Món nên nấu hôm nay" | B |
| 🟡 **Nếu còn thời gian** | F10 | Hẹn giờ nấu | A |
| | F11 | Chia sẻ công thức | A |
| | – | Thông báo hạn sử dụng (WorkManager) | B |
| | – | Sao chép thực đơn sang tuần sau | B |
| ⚪ **Cắt / ghi vào hướng phát triển** | F12 | Sao lưu & khôi phục | – |
| | F13 | Chế độ sáng/tối | – |

> **Quy tắc cắt phạm vi:** nếu đến **10/12** mà chưa ghép được lần 1, cắt ngay mức 🟠 và 🟡. Luồng *Công thức → Thực đơn → Đi chợ → Tủ lạnh* chạy được quan trọng hơn có nhiều tính năng rời nhau.

---

## 3. Mốc thời gian tổng

| Thời gian | Mục tiêu | Mốc |
|-----------|----------|-----|
| 30/11 – 3/12 | Phần nền chung: CSDL, model, DAO cơ bản, seed data, khung app | ✅ **Mốc 1** (3/12): app mở được, có seed data, 5 tab trống |
| 4/12 – 13/12 | Làm tính năng bắt buộc | ✅ **Mốc 2** (10/12): ghép lần 1 |
| 14/12 – 20/12 | Hoàn thiện, làm nhóm "nên có" | ✅ **Mốc 3** (17/12): ghép lần 2, luồng khép kín chạy được |
| **21/12** | **Code freeze**: chỉ sửa lỗi, không thêm tính năng | |
| 21/12 – 23/12 | Kiểm thử tích hợp, sửa lỗi | |
| 23/12 – 25/12 | Báo cáo, slide, quay video demo, nộp | ✅ **Mốc 4** (25/12): bản hoàn chỉnh |
| 26/12 – 31/12 | **Dự phòng**, không lên kế hoạch việc mới | Báo cáo 31/12 |

---

## 4. Giai đoạn 1: Nền chung (30/11 – 3/12)

Cả hai cùng làm, mỗi người nhận một nửa rồi review chéo.

| Mã | Công việc | Người làm | Hạn | Trạng thái |
|----|-----------|:---------:|-----|:----------:|
| S-01 | Tạo project Android Studio, repo GitHub, `.gitignore`, mời thành viên còn lại | A | 30/11 | ☐ |
| S-02 | Thêm dependency vào `app/build.gradle`, tạo các package rỗng | A | 30/11 | ☐ |
| S-03 | `DatabaseHelper`: tạo 8 bảng, bật khóa ngoại, hằng số tên bảng/cột | A | 1/12 | ☐ |
| S-04 | Lớp model: `Recipe`, `Ingredient`, `RecipeIngredient`, `Step` | A | 1/12 | ☐ |
| S-05 | Lớp model: `Category`, `ShoppingItem`, `PantryItem`, `MealPlan` | B | 1/12 | ☐ |
| S-06 | `DateUtils` (định dạng ngày, đầu/cuối tuần) | B | 1/12 | ☐ |
| S-07 | `SeedData`: danh mục, 10–15 công thức kèm nguyên liệu và bước | A | 2/12 | ☐ |
| S-08 | `SeedData`: nguyên liệu trong tủ, vài bữa mẫu trong thực đơn | B | 2/12 | ☐ |
| S-09 | `MainActivity` + `BottomNavigationView` 5 tab (Fragment rỗng), theme, màu, icon | B | 2/12 | ☐ |
| S-10 | Dựng **stub** cho toàn bộ hàm trong hợp đồng ở mục 6 | Cả hai | 3/12 | ☐ |
| S-11 | Review chéo, merge vào `main`, chạy thử trên máy ảo | Cả hai | 3/12 | ☐ |

**Điều kiện hoàn thành giai đoạn:** clone repo về máy sạch, chạy được, thấy 5 tab và dữ liệu mẫu trong SQLite.

---

## 5. Giai đoạn 2–3: Tính năng (4/12 – 20/12)

### 5.1. Thành viên A: Công thức & nấu ăn

| Mã | Công việc | Mức | Hạn | Trạng thái |
|----|-----------|:---:|-----|:----------:|
| A-01 | `RecipeDAO`: getAll, getById, insert/update/delete (transaction gồm nguyên liệu và bước) | 🔴 | 5/12 | ☐ |
| A-02 | `HomeFragment` + `RecipeAdapter`: danh sách công thức, ảnh bằng Glide | 🔴 | 5/12 | ☐ |
| A-03 | `RecipeDetailActivity`: xem thông tin, nguyên liệu, các bước | 🔴 | 5/12 | ☐ |
| A-04 | `RecipeEditActivity`: form thêm/sửa, thêm/xóa động dòng nguyên liệu và bước (`IngredientRowAdapter`, `StepRowAdapter`) | 🔴 | 8/12 | ☐ |
| A-05 | `ImageUtils`: chọn ảnh, copy vào `getFilesDir()`, lưu đường dẫn | 🔴 | 8/12 | ☐ |
| A-06 | `IngredientDAO` + `AutoCompleteTextView` gợi ý tên nguyên liệu, tránh trùng | 🔴 | 8/12 | ☐ |
| A-07 | `CategoryDAO` + `CategoryManageActivity` | 🔴 | 9/12 | ☐ |
| A-08 | Tìm kiếm theo tên, lọc theo danh mục/độ khó/thời gian (truy vấn kết hợp + chip lọc) | 🔴 | 10/12 | ☐ |
| A-09 | **Ghép lần 1**: merge `main`, chạy thử CRUD công thức cùng phần của B | 🔴 | 10/12 | ☐ |
| A-10 | `ShoppingFragment` + `ShoppingAdapter`: hiển thị danh sách đi chợ, checkbox "đã mua" (gọi `ShoppingDAO` của B) | 🔴 | 13/12 | ☐ |
| A-11 | Yêu thích: nút tim ở chi tiết + `FavoriteFragment` | 🟠 | 14/12 | ☐ |
| A-12 | `ServingConverter` + nút tăng/giảm khẩu phần ở màn hình chi tiết | 🟠 | 15/12 | ☐ |
| A-13 | Tìm theo nguyên liệu: truy vấn `HAVING COUNT`, `FindByIngredientActivity`, nạp từ tủ lạnh | 🟠 | 17/12 | ☐ |
| A-14 | Nút "Thêm vào thực đơn" ở chi tiết công thức (nối sang phần của B) | 🟠 | 17/12 | ☐ |
| A-15 | **Ghép lần 2**: chạy được luồng khép kín từ đầu đến cuối | 🟠 | 17/12 | ☐ |
| A-16 | Hẹn giờ nấu (`CountDownTimer` + Notification) | 🟡 | 19/12 | ☐ |
| A-17 | Chia sẻ công thức (`Intent.ACTION_SEND`) | 🟡 | 19/12 | ☐ |
| A-18 | Làm đẹp giao diện, kiểm tra lỗi nhập liệu (trống, số âm, ảnh lỗi) | 🔴 | 20/12 | ☐ |

### 5.2. Thành viên B: Tủ lạnh, Thực đơn, Đi chợ

| Mã | Công việc | Mức | Hạn | Trạng thái |
|----|-----------|:---:|-----|:----------:|
| B-01 | `PantryDAO`: CRUD, truy vấn sắp hết hạn (≤ 3 ngày) | 🔴 | 5/12 | ☐ |
| B-02 | `PantryFragment` + `PantryAdapter`: danh sách, màu cảnh báo xanh/vàng/đỏ theo hạn | 🔴 | 5/12 | ☐ |
| B-03 | `PantryEditActivity`: form thêm/sửa, `DatePicker`, gợi ý tên nguyên liệu | 🔴 | 8/12 | ☐ |
| B-04 | `MealPlanDAO`: insert, delete, lấy thực đơn theo khoảng ngày | 🔴 | 9/12 | ☐ |
| B-05 | `MealPlanFragment` + `MealPlanPagerAdapter`: `ViewPager2` + `TabLayoutMediator`, mỗi ngày một tab, 3 bữa/ngày | 🔴 | 10/12 | ☐ |
| B-06 | **Ghép lần 1**: merge `main`, chạy thử tủ lạnh + xem thực đơn cùng phần của A | 🔴 | 10/12 | ☐ |
| B-07 | `PickRecipeActivity`: chọn công thức (tái dùng `RecipeAdapter`) và số người ăn cho một bữa | 🔴 | 12/12 | ☐ |
| B-08 | `ShoppingDAO.generateForWeek`: gộp nhu cầu theo thực đơn, trừ tồn kho trong tủ, lưu vào `ShoppingItem` | 🔴 | 13/12 | ☐ |
| B-09 | `ShoppingDAO.markBought`: đánh dấu đã mua, cộng vào `Pantry` (transaction) | 🔴 | 15/12 | ☐ |
| B-10 | Nút "Tạo danh sách đi chợ cho tuần" ở màn hình Thực đơn | 🔴 | 15/12 | ☐ |
| B-11 | "Món nên nấu hôm nay" ở tab Tủ lạnh (ưu tiên món dùng nguyên liệu sắp hết hạn) | 🟠 | 16/12 | ☐ |
| B-12 | Nhấn món gợi ý mở `RecipeDetailActivity` (nối sang phần của A) | 🟠 | 16/12 | ☐ |
| B-13 | **Ghép lần 2**: chạy được luồng khép kín từ đầu đến cuối | 🟠 | 17/12 | ☐ |
| B-14 | `ExpiryCheckWorker` (WorkManager) + xin quyền `POST_NOTIFICATIONS` + `NotificationHelper` | 🟡 | 19/12 | ☐ |
| B-15 | Sao chép thực đơn sang tuần sau | 🟡 | 19/12 | ☐ |
| B-16 | `SettingsFragment` (bật/tắt thông báo, thông tin ứng dụng) | 🟡 | 19/12 | ☐ |
| B-17 | Kiểm tra trường hợp biên: tuần chuyển tháng/năm, thiếu đơn vị, tủ trống | 🔴 | 20/12 | ☐ |

### 5.3. Khối lượng dự kiến

| Thành viên | Màn hình | Bảng/DAO chính | Điểm khó nhất |
|-----------|:--------:|----------------|----------------|
| A | 7–8 | `Recipe`, `Step`, `Ingredient`, `Category` | Form động nguyên liệu/bước + transaction, tìm theo nguyên liệu |
| B | 5–6 | `Pantry`, `MealPlan`, `ShoppingItem` | Truy vấn trừ tồn kho, `ViewPager2`, `WorkManager` |

> Nếu A xong form công thức sớm, có thể nhận thêm B-11 ("Món nên nấu hôm nay"). Nếu B xong sớm, có thể nhận A-16/A-17.

---

## 6. Hợp đồng hàm giữa hai phần

Các chữ ký này đã **thống nhất, không đổi nếu chưa báo** người kia. Khi chưa có thực thi thật, bên cung cấp viết stub trả dữ liệu giả để bên gọi chạy được.

```java
// ===== Do B cung cấp, A gọi =====

// MealPlanDAO
long insert(long recipeId, String date, String mealType, int servings);
// date: "yyyy-MM-dd"; mealType: "breakfast" | "lunch" | "dinner"

// PantryDAO
List<Long> getAllIngredientIds();      // nạp sẵn vào màn hình "Tìm theo nguyên liệu"

// ShoppingDAO
List<ShoppingItem> getAll();           // A hiển thị ở ShoppingFragment
void markBought(long shoppingItemId);  // đánh dấu đã mua + cộng vào Pantry
void generateForWeek(String startDate, String endDate); // B gọi từ màn hình Thực đơn

// ===== Do A cung cấp, B gọi =====

// RecipeDAO
List<Recipe> getAll();                 // B dùng để chọn món cho bữa ăn
Recipe getById(long recipeId);         // hiển thị tên/ảnh món trong thực đơn

// Mở màn hình chi tiết công thức (B gọi khi nhấn món gợi ý)
Intent intent = new Intent(context, RecipeDetailActivity.class);
intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipeId);
```

**Quy ước dữ liệu:**

| Dữ liệu | Định dạng |
|---------|-----------|
| Ngày | `yyyy-MM-dd` (ví dụ `2026-12-10`) |
| Loại bữa | `breakfast`, `lunch`, `dinner` |
| Đơn vị | Chuỗi tự do (`g`, `kg`, `quả`, `muỗng`...). Chỉ cộng/trừ khi **cùng đơn vị** |
| Cờ boolean | `0` / `1` |

---

## 7. Quy trình làm việc

### 7.1. Hằng ngày
- Họp ngắn **10 phút** (trực tiếp hoặc nhắn tin): *hôm qua làm gì, hôm nay làm gì, có bị kẹt do phần của người kia không.*
- Cập nhật cột "Trạng thái" trong mục 4 và 5 (☐ chưa làm, 🔄 đang làm, ✅ xong).

### 7.2. Quy trình một tính năng
1. Tạo nhánh `feature/<a|b>-<mô-tả>` từ `main` mới nhất.
2. Code, tự chạy thử.
3. Merge `main` về nhánh của mình, sửa xung đột nếu có.
4. Tạo Pull Request, gán người còn lại review.
5. Người review chạy thử trên máy mình, góp ý hoặc approve.
6. Merge vào `main`, xóa nhánh.

### 7.3. Định nghĩa "hoàn thành" (Definition of Done)
Một công việc chỉ được tick ✅ khi:
- [ ] Build thành công, không crash khi dùng bình thường
- [ ] Đã xử lý trường hợp dữ liệu trống và nhập sai
- [ ] Không có chuỗi tiếng Việt gõ cứng trong layout/Java
- [ ] Cursor được đóng, ghi nhiều bảng dùng transaction
- [ ] Đã được người còn lại review và merge vào `main`

### 7.4. Mẫu mô tả Pull Request

```markdown
## Đã làm
- ...

## Cách kiểm tra
1. ...
2. ...

## Có đụng file dùng chung không?
- [ ] DatabaseHelper  - [ ] AndroidManifest  - [ ] colors/themes  - [ ] Không

## Ảnh chụp màn hình (nếu có thay đổi giao diện)
```

### 7.5. Khi gặp xung đột hoặc bị kẹt
- Xung đột Git: ngồi sửa cùng nhau, không tự ý ghi đè code của người kia.
- Cần đổi schema bảng: báo người kia trước, tăng `DATABASE_VERSION`, cả hai xóa dữ liệu app trên máy ảo.
- Kẹt quá nửa ngày: nhắn người kia ngay, không im lặng đến cuối ngày.

---

## 8. Kế hoạch ghép (merge)

| Mốc | Ngày | Nội dung ghép | Người kiểm tra | Kết quả cần đạt |
|-----|------|---------------|:--------------:|-----------------|
| 1 | 3/12 | Phần nền chung | Cả hai | Clone về chạy được, 5 tab, có seed data |
| 2 | 10/12 | CRUD công thức (A) + Tủ lạnh, xem thực đơn (B) | Cả hai | Thêm/sửa/xóa công thức và nguyên liệu trong tủ, xem thực đơn |
| 3 | 17/12 | Toàn bộ luồng chính | Cả hai | Công thức → Thực đơn → Đi chợ → Tủ lạnh chạy liền mạch |
| 4 | 21/12 | Code freeze, tạo bản APK | Cả hai | Không còn tính năng dở dang trên `main` |

**Kịch bản kiểm tra luồng khép kín (dùng ở mốc 3 và 4):**
1. Tạo mới một công thức có 3 nguyên liệu và 3 bước.
2. Thêm công thức đó vào bữa tối thứ Sáu, 4 người ăn.
3. Vào Thực đơn, nhấn "Tạo danh sách đi chợ cho tuần".
4. Kiểm tra danh sách chỉ ghi phần **còn thiếu** so với tủ lạnh.
5. Tích "đã mua" một nguyên liệu, mở tab Tủ lạnh, kiểm tra số lượng đã được cộng.
6. Tạo lại danh sách đi chợ, kiểm tra nguyên liệu đó không còn bị tính là thiếu.

---

## 9. Kiểm thử (21/12 – 23/12)

Người này kiểm thử phần của người kia để dễ phát hiện lỗi hơn.

| Người kiểm thử | Kiểm thử phần của | Nội dung chính |
|:--------------:|:-----------------:|----------------|
| B | A | Form thêm/sửa công thức, tìm kiếm/lọc, ảnh, quy đổi khẩu phần, xóa công thức |
| A | B | Màu hạn sử dụng, thực đơn tuần, trừ tồn kho, "đã mua", thông báo |

### Danh sách kiểm thử gợi ý
- [ ] Thêm công thức không ảnh, ảnh quá lớn, ảnh bị xóa khỏi thư viện
- [ ] Nhập nguyên liệu trùng tên khác hoa/thường ("Hành" và "hành")
- [ ] Xóa công thức đang nằm trong thực đơn: các bữa liên quan bị xóa theo
- [ ] Nguyên liệu trong tủ: hạn đã qua, hôm nay, sau 2 ngày, sau 10 ngày, không có hạn
- [ ] Cùng một món xếp vào nhiều bữa: số lượng nguyên liệu cộng dồn đúng
- [ ] Tủ có đủ, thiếu một phần, hoàn toàn không có nguyên liệu
- [ ] Khác đơn vị (tủ `kg`, công thức `g`): hiển thị thành dòng riêng, không báo lỗi
- [ ] Đánh dấu "đã mua" hai lần liên tiếp: không cộng trùng vào tủ
- [ ] Tuần có ngày chuyển tháng hoặc năm
- [ ] Xoay màn hình, thoát ra vào lại app: dữ liệu không mất, không crash
- [ ] Cài mới trên máy sạch: seed data xuất hiện đúng một lần

### Bảng ghi lỗi

| # | Mô tả lỗi | Cách tái hiện | Phần của | Mức độ | Người sửa | Trạng thái |
|:-:|-----------|---------------|:--------:|:------:|:---------:|:----------:|
| 1 | | | | | | ☐ |
| 2 | | | | | | ☐ |
| 3 | | | | | | ☐ |

---

## 10. Báo cáo & demo (23/12 – 25/12)

| Hạng mục | Người làm | Ghi chú |
|----------|:---------:|---------|
| Giới thiệu, mục tiêu, phân tích yêu cầu | A | Lấy từ `README.md` |
| Thiết kế CSDL, ERD, mô tả bảng | B | Lấy từ `README.md` mục 5 |
| Mô tả chức năng và ảnh chụp màn hình phần Công thức | A | Chụp dần trong lúc làm |
| Mô tả chức năng và ảnh chụp màn hình phần Tủ lạnh/Thực đơn/Đi chợ | B | Chụp dần trong lúc làm |
| Kiến trúc, điểm kỹ thuật nổi bật, kiểm thử | Cả hai | Nêu rõ truy vấn lõi và transaction |
| Slide báo cáo | Cả hai | Mỗi người trình bày phần mình làm |
| Video demo luồng khép kín (2–3 phút) | Cả hai | Quay phòng khi lỗi lúc báo cáo |
| File APK | B | Build từ `main` sau code freeze |

> **Mẹo:** chụp ảnh màn hình và ghi 5–10 dòng mô tả ngay khi hoàn thành mỗi tính năng, đừng dồn đến cuối.

**Câu hỏi vấn đáp cả hai đều phải trả lời được:**
- Giải thích ERD và vì sao `RecipeIngredient` là bảng trung gian.
- Truy vấn tìm món theo nguyên liệu và truy vấn đi chợ trừ tồn kho hoạt động thế nào.
- Vì sao dùng transaction khi lưu công thức và khi "đã mua".
- Vì sao lưu đường dẫn ảnh thay vì lưu ảnh vào SQLite.
- Vì sao dùng WorkManager thay vì AlarmManager.

---

## 11. Rủi ro & cách xử lý

| Rủi ro | Khả năng | Cách xử lý |
|--------|:--------:|-----------|
| Chậm tiến độ, không kịp 25/12 | Cao | Cắt mức 🟠 và 🟡 theo quy tắc ở mục 2; ghép lần 1 đúng 10/12 |
| Xung đột khi ghép code | Trung bình | Chia thư mục sở hữu, merge `main` về nhánh mỗi 2–3 ngày |
| Đổi schema giữa chừng làm hỏng phần của người kia | Trung bình | Chốt schema ở giai đoạn nền; mọi thay đổi phải báo trước |
| Phần của người kia chưa xong khiến mình bị chặn | Trung bình | Dùng stub theo hợp đồng ở mục 6 |
| Lỗi đơn vị khi trừ tồn kho | Cao | Chỉ cộng/trừ cùng đơn vị, khác đơn vị hiển thị dòng riêng |
| Lỗi quyền thông báo trên Android 13+ | Trung bình | Xin `POST_NOTIFICATIONS` lúc chạy; WorkManager chỉ là phần "nếu còn thời gian" |
| Sự cố khi báo cáo (máy ảo lỗi, crash) | Thấp | Có video demo và APK dự phòng, thử trên máy thật trước |

---

## 12. Bảng theo dõi tiến độ tổng

Cập nhật vào cuối mỗi ngày.

| Ngày | A đã làm | B đã làm | Vướng mắc / Ghi chú |
|------|----------|----------|---------------------|
| 30/11 | | | |
| 1/12 | | | |
| 2/12 | | | |
| 3/12 | | | |
| 4/12 | | | |
| 5/12 | | | |
| ... | | | |

**Tỷ lệ hoàn thành theo mức:**

| Mức | Tổng số việc | Đã xong | Tỷ lệ |
|-----|:------------:|:-------:|:-----:|
| ⚙️ Nền chung (S-01 → S-11) | 11 | 0 | 0% |
| 🔴 Bắt buộc (A + B) | 22 | 0 | 0% |
| 🟠 Nên có (A + B) | 8 | 0 | 0% |
| 🟡 Nếu còn thời gian (A + B) | 5 | 0 | 0% |
