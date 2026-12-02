# WEEK1-DAY1
lệnh   | Các goal đã chạy theo thứ tự| File hoặc thư mục sinh ra.
| --- | --- | --- |
mvn clean| clean | Xóa folder target
mvn compile| resource -> compile |tạo ra các file có trong folder target\classes
mvn test | resources -> compile -> testResources -> testCompile -> test| tạo ra các file trong folder target\test-classes
mvn package|resources -> compile -> testResources -> testCompile -> test -> jar| tạo ra file java-review-1.0-SNAPSHOT.jar

---

# WEEK1-DAY2
## Phần B: Phân biệt Phase và Goal

### Câu 1: Khác nhau giữa chạy một Phase (`mvn test`) và chạy một Goal (`mvn surefire:test`)
* **Chạy Phase (`mvn test`):** Maven thực thi theo quy trình tích lũy, tự động chạy toàn bộ các phase đứng trước nó trong Default Lifecycle (`validate` → `compile` → `test-compile` → `test`). Điều này đảm bảo source code và test code được biên dịch mới nhất trước khi chạy test.
* **Chạy Goal (`mvn surefire:test`):** Chỉ thực thi duy nhất goal đó một cách độc lập. Maven **không** tự động compile lại code; nếu thư mục `target/classes` hoặc `target/test-classes` chưa có hoặc code chưa cập nhật, lệnh có thể báo lỗi hoặc test trên file `.class` cũ.


## Phần C: Dependency bắc cầu & Quy tắc "Gần gốc nhất thắng"

### 1. Hai quy tắc giải quyết xung đột (Dependency Mediation)
Khi xảy ra xung đột phiên bản giữa các dependency, Maven áp dụng theo thứ tự ưu tiên:
1. **Nearest-Wins (Gần gốc nhất thắng - Ưu tiên cao nhất):** Dependency nào có độ sâu nhỏ hơn (gần file `pom.xml` gốc hơn trong cây dependency tree) sẽ **luôn thắng**, bất kể phiên bản cao hay thấp, khai báo trước hay sau.
2. **First-Declaration-Wins (Khai báo trước thắng - Quy tắc phụ):** Chỉ áp dụng khi các dependency xung đột nằm ở **cùng một độ sâu**. Nhánh nào được khai báo trước trong `pom.xml` thì phiên bản của nhánh đó sẽ được chọn.

### 2. Khi nào cần dùng `<exclusion>`?
* Sử dụng thẻ `<exclusion>` khi muốn **loại bỏ hoàn toàn** một dependency bắc cầu (transitive dependency) không mong muốn (ví dụ: thư viện dính lỗi bảo mật CVE, thư viện quá nặng không dùng tới, hoặc xung đột trùng lặp class do khác `groupId:artifactId` như trong hệ thống Logging).


## Các câu hỏi mở rộng

### Câu 2: Vì sao bản `checker-qual` khai báo trực tiếp lại thắng bản do `guava` kéo theo?
* **Giải thích:**
    * Bản `checker-qual` khai báo trực tiếp trong `pom.xml` là **Direct Dependency** (độ sâu = 1).
    * Bản `checker-qual` do `guava` kéo theo là **Transitive Dependency** (độ sâu = 2).
    * Theo quy tắc **Nearest-Wins** (độ sâu 1 < độ sâu 2), bản `checker-qual` khai báo trực tiếp luôn được Maven chọn mà không bắt buộc phải dùng `<exclusion>`.

### Câu 3: `mvn install` khác `npm install` ở điểm nào?
* **`npm install` (Node.js):** Cài đặt các package từ registry bên ngoài **vào** thư mục cục bộ của dự án (`node_modules/`).
* **`mvn install` (Maven):** Đóng gói sản phẩm của chính dự án này (`.jar` / `.war`) và đem cài **vào** kho lưu trữ dùng chung trên máy tính cá nhân (`~/.m2/repository`) để các dự án khác trên cùng máy có thể sử dụng làm dependency.

---
# Week1-day3: Maven thực hành và vòng đợi Junit

## Phần A: Scope **provide** bằng thực nghiệm
* Scope **Test** không có mặt lúc biên dịch code chính
* Scope **Provided** có mặt lúc biên dịch code chính 

## Phần B : Vòng đời Junit

### 1. vì sao @BeforeAll mặc định phải là static?
* Vì ở chế độ mặc định (PER_METHOD), JUnit chưa khởi tạo bất kỳ instance (đối tượng) nào của class khi bắt đầu chạy. Trong Java, để gọi được một phương thức mà không cần tạo đối tượng, phương thức đó bắt buộc phải là static (thuộc cấp độ Class).

### 2. khi nào dùng @BeforeAll và khi nào dùng @BeforeEach 
* dùng @BeforeAll khi mở kết nối test 1 lần 
* dùng @BeforeEach khi mở kết nối trước mỗi test method

# Week1-day4: JUnit, test biên, assertThrows, TDD

## 1. Vì sao phải test cả hai phía của một mốc (ví dụ 89 và 90)?
* **Bắt lỗi lệch 1 đơn vị (*Off-by-one error*):** Lập trình viên rất dễ gõ nhầm giữa `>` và `>=` (hoặc `<` và `<=`).
* **Xác định chuẩn ranh giới chuyển trạng thái:** Hai giá trị sát nhau ở hai bên mốc ($N$ và $N-1$) là vị trí nhạy cảm nhất. Test `90` để đảm bảo mốc trên nhận đúng, và test `89` để đảm bảo không bị "ăn lấn" sang điều kiện của mốc trên.

## 2. `assertThrows` tốt hơn dùng `try/catch` trong test ở điểm nào?
* **Không bị lọt lỗi:** Nếu code không ném ngoại lệ, `assertThrows` sẽ đánh dấu test **FAIL** ngay lập tức. Trong khi đó, `try/catch` sẽ âm thầm chạy qua và báo **PASS SAI** (nếu lập trình viên quên gọi `fail()`).
* **Ngắn gọn, rõ nghĩa:** Viết gọn gàng trong 1 dòng biểu thức Lambda thay vì phải dựng cả khối `try/catch/fail` rườm rà.
* **Dễ kiểm tra thông tin Exception:** Trả về chính đối tượng Exception để kiểm tra tiếp message hoặc nguyên nhân lỗi (ví dụ: `assertEquals("...", ex.getMessage())`).

## 3. Ba bước của TDD (Chu trình RED – GREEN – REFACTOR)
* **Bước 1 (RED – Đỏ):** Viết test cho tính năng mới trước khi viết code thật. Chạy test và test **phải FAIL** (hoặc lỗi biên dịch vì hàm chưa tồn tại).
* **Bước 2 (GREEN – Xanh):** Viết code nghiệp vụ **tối thiểu vừa đủ** vào class chính để test chuyển sang **PASS**.
* **Bước 3 (REFACTOR – Tối ưu):** Dọn dẹp, tái cấu trúc mã nguồn (xóa code trùng lặp, tối ưu thuật ngữ/tên biến) nhưng đảm bảo toàn bộ bộ test **vẫn tiếp tục xanh**.

# Week1-day5: Tìm lõi bằng test, Git merge và rebase

## 1. tìm lỗi băng test
viết test theo đặc tả để check logic code
## 2. tìm hiểu về merge và rebase
sự khác nhau về mã băm của các nhánh

# Tổng kết

## Chủ đề 1: JUnit 5 và kỹ thuật test

### Câu 1.1: Lỗi khi dùng `null` trong `@ValueSource`
* **Câu hỏi:**
  ```java
  @ParameterizedTest
  @ValueSource(strings = {"", "   ", null})
  void isBlankReturnsTrue(String input) {
      assertTrue(StringUtil.isBlank(input));
  }
  ```
* **Đáp án & Giải thích:** Gặp lỗi biên dịch vì Java không cho phép dùng `null` làm phần tử trong mảng `String[]` của annotation (tham số annotation phải là hằng số lúc biên dịch). Muốn truyền thêm `null` trong JUnit 5 phải dùng `@NullSource` hoặc `@NullAndEmptySource`.

### Câu 1.2: Hành vi của `assertAll` khi có lỗi
* **Câu hỏi:**
  ```java
  @Test
  void checksOrderSummary() {
      assertAll(
          () -> assertEquals(100, 99),
          () -> System.out.println("Step 2"),
          () -> assertEquals("PAID", "PENDING")
      );
  }
  ```
* **Đáp án & Giải thích:**
  1. `"Step 2"` **có** được in ra console.
  2. JUnit báo **2 lỗi** (`100 != 99` và `"PAID" != "PENDING"`).
  3. **Vì sao dùng `assertAll`:** `assertAll` thực thi toàn bộ các khối bên trong rồi gom mọi lỗi lại báo cáo một lần (`MultipleFailuresError`). Nếu viết 3 dòng liên tiếp không bọc `assertAll`, ngay khi dòng 1 fail thì test dừng luôn, `"Step 2"` không chạy và lỗi thứ 3 bị che khuất.

### Câu 1.3: Kế thừa ngoại lệ trong `assertThrows`
* **Câu hỏi:** Xét đoạn code sau, test `throwsOnZero()` sẽ **PASS** hay **FAIL**? Giải thích vì sao.
  ```java
  class NumberParser {
      static int parsePositive(String raw) {
          int value = Integer.parseInt(raw);
          if (value <= 0) {
              throw new IllegalArgumentException("Must be positive");
          }
          return value;
      }
  }

  class NumberParserTest {
      @Test
      void throwsOnZero() {
          assertThrows(RuntimeException.class, () -> NumberParser.parsePositive("0"));
      }
  }
  ```
* **Đáp án & Giải thích:** **PASS**, vì `assertThrows` kiểm tra kiểu ngoại lệ theo quan hệ kế thừa (`isInstance`): `IllegalArgumentException` là lớp con của `RuntimeException` nên khớp. *(Lưu ý: thực tế nên bắt chính xác `IllegalArgumentException.class` để tránh bắt nhầm các `RuntimeException` khác.)*

### Câu 1.4: Test phụ thuộc thời gian thực (`LocalDate.now()`)
* **Câu hỏi:** Tại sao test dưới đây đạt xanh hôm nay nhưng lại là một **test có lỗi thiết kế nghiêm trọng**? Nó vi phạm nguyên tắc nào trong Unit Test?
  ```java
  class Coupon {
      private final LocalDate expiryDate;
      Coupon(LocalDate expiryDate) { this.expiryDate = expiryDate; }
      boolean isExpired() {
          return LocalDate.now().isAfter(expiryDate);
      }
  }

  class CouponTest {
      @Test
      void couponIsValidBeforeExpiryDate() {
          Coupon coupon = new Coupon(LocalDate.of(2026, 12, 31));
          assertFalse(coupon.isExpired());
      }
  }
  ```
* **Đáp án & Giải thích:** Vi phạm nguyên tắc **Repeatable** (trong F.I.R.S.T) / tính tất định (*Deterministic*). Test phụ thuộc vào đồng hồ hệ thống (`LocalDate.now()`), nên từ `2027-01-01` trở đi sẽ tự động FAIL dù không ai sửa code. Cách khắc phục là truyền `Clock` hoặc ngày hiện tại làm tham số.

### Câu 1.5: Ngoại lệ trong `@BeforeEach`
* **Câu hỏi:** Dự đoán chuỗi in ra console và trạng thái (`PASS`/`FAIL`) của `sampleTest`:
  ```java
  class BeforeEachFailureTest {
      @BeforeAll
      static void initAll() { System.out.print("BA "); }

      @BeforeEach
      void init() {
          System.out.print("BE ");
          throw new RuntimeException("Setup failed");
      }

      @Test
      void sampleTest() { System.out.print("T "); }

      @AfterEach
      void cleanup() { System.out.print("AE "); }

      @AfterAll
      static void cleanupAll() { System.out.print("AA"); }
  }
  ```
* **Đáp án & Giải thích:**
  * **Console:** `BA BE AE AA` (`T ` **không** chạy).
  * **Trạng thái `sampleTest`:** **FAIL**.
  * **Cơ chế:** `@BeforeAll` chạy đầu tiên. `@BeforeEach` thuộc vòng đời setup của `sampleTest`; khi `init()` ném `RuntimeException`, môi trường chuẩn bị bị hỏng nên JUnit bỏ qua thân `@Test` và đánh dấu chính `sampleTest` là **FAIL** (tránh che giấu lỗi setup). `@AfterEach` vẫn luôn chạy (giống `finally`) để dọn dẹp tài nguyên, và `@AfterAll` chạy cuối cùng.

---

## Chủ đề 2: Maven (Lifecycle, Plugin, Dependency, Scope)

### Câu 2.1: Phân biệt `-DskipTests` và `-Dmaven.test.skip=true`
* **Câu hỏi:** Hai lệnh sau khác nhau thế nào và khi nào có thể gây lỗi biên dịch?
  ```bash
  mvn package -DskipTests
  mvn package -Dmaven.test.skip=true
  ```
* **Đáp án & Giải thích:**
  * `-DskipTests`: Vẫn **biên dịch** mã test (`testCompile`), chỉ **bỏ qua chạy test** (`surefire:test`).
  * `-Dmaven.test.skip=true`: Bỏ qua **cả biên dịch lẫn chạy test**.
  * **Khi nào gây lỗi:** Trong dự án multi-module mà module B phụ thuộc vào `test-jar` của module A, dùng `-Dmaven.test.skip=true` khiến `target/test-classes` không được tạo ra, làm module B lỗi biên dịch.

### Câu 2.2: Quên `<scope>test</scope>` khi khai báo JUnit
* **Câu hỏi:** Khai báo sau thiếu `<scope>test</scope>` có làm `mvn test` lỗi không? Hậu quả khi `mvn package` hoặc khi dự án khác phụ thuộc vào dự án này là gì?
  ```xml
  <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <version>6.0.3</version>
  </dependency>
  ```
* **Đáp án & Giải thích:** `mvn test` **không** lỗi. Mặc định khi thiếu `<scope>`, Maven dùng `<scope>compile</scope>`. Hậu quả là JUnit bị coi là dependency của sản phẩm chính: dễ bị đóng gói nhầm vào fat-jar/war và bị kéo bắc cầu (transitive) sang các dự án khác phụ thuộc vào dự án này, gây phình dung lượng và xung đột phiên bản.

### Câu 2.3: `<dependencyManagement>` và Transitive Dependency
* **Câu hỏi:** Biết `lib-a` (độ sâu 1) kéo theo `guava:33.4.0-jre` (độ sâu 2), và `guava` không khai báo trong `<dependencies>` của dự án gốc. `mvn dependency:tree` chọn bản nào?
  ```xml
  <dependencyManagement>
      <dependencies>
          <dependency>
              <groupId>com.google.guava</groupId>
              <artifactId>guava</artifactId>
              <version>32.1.3-jre</version>
          </dependency>
      </dependencies>
  </dependencyManagement>

  <dependencies>
      <dependency>
          <groupId>com.example</groupId>
          <artifactId>lib-a</artifactId>
          <version>1.0.0</version>
      </dependency>
  </dependencies>
  ```
* **Đáp án & Giải thích:** Chọn **`32.1.3-jre`**. Không phải vì độ sâu 1 (vì `<dependencyManagement>` không tự tạo dependency), mà vì `<dependencyManagement>` áp đặt/khóa phiên bản cho cả các transitive dependency khớp `groupId:artifactId` trong cây phụ thuộc.

### Câu 2.4: Import class của thư viện `<scope>runtime</scope>` trong `src/main/java`
* **Câu hỏi:** `mysql-connector-j` khai báo `<scope>runtime</scope>`, nhưng trong `src/main/java/com/example/DbConfig.java` lại viết dòng dưới đây. Khi chạy `mvn compile`, kết quả là gì?
  ```java
  import com.mysql.cj.jdbc.Driver;
  ```
* **Đáp án & Giải thích:** **`BUILD FAILURE`** (lỗi biên dịch không tìm thấy package/class). Lý do: thư viện `<scope>runtime</scope>` **không có mặt trên Compile Classpath** lúc `mvn compile`, chỉ có mặt khi chạy test và chạy ứng dụng thật.

### Câu 2.5: Chạy `mvn test-compile` vs `mvn compiler:testCompile` sau `mvn clean`
* **Câu hỏi:** Ngay sau `mvn clean` (giả sử `src/test/java` có dùng class trong `src/main/java`), lệnh nào thành công, lệnh nào thất bại?
  ```bash
  mvn test-compile
  mvn compiler:testCompile
  ```
* **Đáp án & Giải thích:**
  * `mvn test-compile` **thành công** vì `test-compile` là một **phase** trong Default Lifecycle; Maven tự chạy các phase đứng trước (gồm `compile`) để tạo `target/classes` trước khi biên dịch test.
  * `mvn compiler:testCompile` **thất bại** vì đây là gọi trực tiếp một **goal** của plugin, bỏ qua lifecycle nên không chạy `compile` — dẫn đến thiếu `target/classes`.

---

## Chủ đề 3: Git (Merge, Rebase, Revert, Reset, Conflict, Pull Request)

### Câu 3.1: Vì sao không `rebase` + `push --force` trên nhánh làm việc chung?
* **Câu hỏi:** Nhánh `feature/export` đã `git push` lên remote và có đồng nghiệp cùng làm. Tại sao không nên chạy lệnh sau mà nên dùng `git merge main`?
  ```bash
  git rebase main
  git push --force
  ```
* **Đáp án & Giải thích:** `git rebase` tạo commit mới với mã hash mới (viết lại lịch sử). Khi force-push lên nhánh đang có đồng nghiệp cùng làm, lịch sử remote bị lệch khiến đồng nghiệp bị lỗi diverged khi `git pull`, dễ phát sinh conflict lặp lại hoặc vô tình merge lại commit cũ. Dùng `git merge main` giữ nguyên lịch sử chung.

### Câu 3.2: `git revert B` vs `git reset --hard A` trên nhánh `main`
* **Câu hỏi:** Nhánh `main` (đã push cho cả team) có chuỗi commit `A -> B -> C` (`HEAD` ở `C`), trong đó `B` gây bug. So sánh và chọn lệnh phù hợp cho `main`:
  ```bash
  git revert B
  git reset --hard A
  ```
* **Đáp án & Giải thích:**
  * `git reset --hard A` xóa cả `B` và `C` (viết lại lịch sử, làm mất luôn commit `C` và phải `push --force`) $\rightarrow$ rất nguy hiểm cho nhánh `main`.
  * **Nên dùng `git revert B`:** Giữ nguyên lịch sử cũ (`A -> B -> C`) và tạo thêm commit mới `D` đảo ngược riêng thay đổi của `B` (`A -> B -> C -> D`), giữ nguyên `C` và đẩy lên remote bằng `git push` bình thường.

### Câu 3.3: Quên `git add` sau khi sửa conflict và chạy `git merge --continue`
* **Câu hỏi:** Khi `git merge main` gặp conflict ở `Calculator.java`, lập trình viên xóa các dòng đánh dấu conflict bên dưới, giữ lại `return Math.addExact(a, b);`, lưu file rồi chạy ngay `git merge --continue` mà quên `git add`. Điều gì xảy ra?
  ```java
  <<<<<<< HEAD
  return a + b;
  =======
  return Math.addExact(a, b);
  >>>>>>> main
  ```
* **Đáp án & Giải thích:** Git báo lỗi còn file ở trạng thái unmerged và không cho tạo merge commit. Lý do: `git merge --continue` không tự động `git add`; lập trình viên bắt buộc phải chạy `git add Calculator.java` để đánh dấu trong Staging Area rằng conflict đã được giải quyết xong.

### Câu 3.4: Kết quả của `git reset --soft HEAD~1`
* **Câu hỏi:** Nhánh `feature` có `D -> E` (`HEAD` ở `E`), bạn đang sửa dở `Notes.md` trong Working Directory (chưa `git add`), rồi chạy lệnh:
  ```bash
  git reset --soft HEAD~1
  ```
  1. `HEAD` trỏ vào commit nào?
  2. Thay đổi từng nằm trong commit `E` ở trạng thái nào?
  3. Phần sửa dở trong `Notes.md` có bị mất không?
* **Đáp án & Giải thích:**
  1. `HEAD` lùi về trỏ vào commit **`D`**.
  2. Thay đổi của commit `E` nằm ở **Staging Area** (sẵn sàng để commit lại).
  3. Phần sửa dở trong `Notes.md` ở Working Directory **không bị mất hay ghi đè**.

### Câu 3.5: Giữ lịch sử `main` tuyến tính, mỗi PR thành 1 commit, không `push --force` lên `main`
* **Câu hỏi:** PR từ `feat/invoice` (có 5 commit) vào `main` (đã có thêm 2 commit mới). Cần xử lý thế nào để: lịch sử `main` tuyến tính (không merge commit rẽ nhánh), mỗi PR chỉ thành 1 commit trên `main`, và không `push --force` lên `main`?
* **Đáp án & Giải thích:**
  1. Nếu nhánh `feat/invoice` có conflict với commit mới trên `main`, chạy trên nhánh feature:
     ```bash
     git rebase main
     git push --force-with-lease
     ```
     (chỉ cập nhật nhánh feature, không đụng `main`).
  2. Trên giao diện Pull Request, chọn **Squash and Merge** vào `main`. Cơ chế này gộp toàn bộ các commit của PR thành **1 commit duy nhất** nối thẳng lên đỉnh `main`, đảm bảo lịch sử tuyến tính hoàn toàn mà không cần force-push lên `main`.
